package app.youlauncher.data.system

import app.youlauncher.core.Hashes
import app.youlauncher.core.YouLauncherJson
import app.youlauncher.core.mojang.FileTask
import app.youlauncher.core.mojang.RuleEnv
import app.youlauncher.core.settings.UpdateChannel
import app.youlauncher.data.download.Downloader
import app.youlauncher.data.loaders.NumericComparator
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull
import java.io.IOException
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path

data class UpdateInfo(
    val version: String,
    val notes: String,
    val url: String,
    val sha256: String,
    val size: Long,
    val pageUrl: String,
)

enum class UpdatePackage { WindowsZip, Debian, Arch }

object UpdateParsing {
    private val versionPattern = Regex("""[0-9]+\.[0-9]+\.[0-9]+(?:-[A-Za-z0-9]+(?:[.-][A-Za-z0-9]+)*)?""")
    private val hashPattern = Regex("[0-9a-fA-F]{64}")

    fun assetName(version: String, updatePackage: UpdatePackage = UpdatePackage.WindowsZip): String = when (updatePackage) {
        UpdatePackage.WindowsZip -> "YouLauncher-$version-windows.zip"
        UpdatePackage.Debian -> "YouLauncher-$version-linux-amd64.deb"
        UpdatePackage.Arch -> "youlauncher-$version-1-x86_64.pkg.tar.zst"
    }

    internal fun linuxPackage(osRelease: String): UpdatePackage? {
        val values = osRelease.lineSequence().mapNotNull { line ->
            val pair = line.trim().split('=', limit = 2)
            if (pair.size == 2 && pair[0] in setOf("ID", "ID_LIKE")) pair[0] to pair[1].trim().trim('"', '\'') else null
        }.toMap()
        fun known(id: String?) = when (id) {
            "arch" -> UpdatePackage.Arch
            "ubuntu", "debian" -> UpdatePackage.Debian
            else -> null
        }
        return known(values["ID"]) ?: values["ID_LIKE"]?.split(' ')?.firstNotNullOfOrNull(::known)
    }

    fun isNewer(candidate: String, current: String): Boolean = current == "dev" || compareVersions(candidate, current) > 0

    /** Сравнение как в semver: сначала числа до дефиса, затем релиз старше своего пре-релиза (1.1.0 > 1.1.0-beta.2 > 1.1.0-beta.1). */
    fun compareVersions(a: String, b: String): Int {
        val (coreA, preA) = a.removePrefix("v").split('-', limit = 2).let { it[0] to it.getOrNull(1) }
        val (coreB, preB) = b.removePrefix("v").split('-', limit = 2).let { it[0] to it.getOrNull(1) }
        val core = NumericComparator.compare(coreA, coreB)
        return when {
            core != 0 -> core
            preA == preB -> 0
            preA == null -> 1
            preB == null -> -1
            else -> NumericComparator.compare(preA, preB)
        }
    }

    /**
     * Самый новый подходящий релиз: стабильный канал берёт только не-пре-релизы, бета все; черновики пропускаются.
     * Хеш sha256 берётся из поля digest ассета; без хеша обновление не предлагается.
     */
    fun pick(json: String, channel: UpdateChannel, current: String, updatePackage: UpdatePackage = UpdatePackage.WindowsZip): UpdateInfo? {
        if (channel == UpdateChannel.Off) return null
        val arr = YouLauncherJson.parseToJsonElement(json) as? JsonArray ?: return null
        return arr.mapNotNull { it as? JsonObject }
            .filter { it.b("draft") != true && (channel == UpdateChannel.Beta || it.b("prerelease") != true) }
            .mapNotNull { r ->
                val version = r.s("tag_name")?.removePrefix("v") ?: return@mapNotNull null
                if (!versionPattern.matches(version)) return@mapNotNull null
                val archPattern = Regex("""youlauncher-${Regex.escape(version)}-([1-9][0-9]*)-x86_64\.pkg\.tar\.zst""")
                val assets = (r["assets"] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
                val asset = if (updatePackage == UpdatePackage.Arch) {
                    assets.mapNotNull { item ->
                        val revision = item.s("name")?.let(archPattern::matchEntire)?.groupValues?.get(1)?.toIntOrNull()
                        revision?.let { it to item }
                    }.maxByOrNull { it.first }?.second
                } else assets.firstOrNull { it.s("name") == assetName(version, updatePackage) }
                if (asset == null) return@mapNotNull null
                val digest = asset.s("digest")?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")
                    ?.takeIf(hashPattern::matches) ?: return@mapNotNull null
                val url = asset.s("browser_download_url")?.takeIf(::githubLink) ?: return@mapNotNull null
                val page = r.s("html_url")?.takeIf(::githubLink) ?: return@mapNotNull null
                val size = (asset["size"] as? JsonPrimitive)?.longOrNull?.takeIf { it > 0 } ?: return@mapNotNull null
                UpdateInfo(version, r.s("body").orEmpty(), url, digest.lowercase(), size, page)
            }
            .filter { isNewer(it.version, current) }
            .maxWithOrNull { a, b -> compareVersions(a.version, b.version) }
    }

    private fun githubLink(url: String): Boolean = runCatching {
        val uri = URI(url)
        uri.scheme == "https" && uri.host == "github.com" && uri.port == -1 && uri.userInfo == null
    }.getOrDefault(false)

    private fun JsonObject.s(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.b(k: String) = (this[k] as? JsonPrimitive)?.booleanOrNull
}

/**
 * Автообновление из GitHub Releases: проверка, загрузка архива с проверкой sha256 из релиза,
 * замена файлов портативной сборки после выхода и перезапуск. Репозиторий задаётся при сборке.
 */
class Updater(
    private val http: HttpClient,
    private val repo: String?,
    private val cacheDir: Path,
    private val downloaderFactory: () -> Downloader,
) {
    private val env = RuleEnv()
    private val updatePackage = when {
        env.osName == "windows" -> UpdatePackage.WindowsZip
        env.osName == "linux" && env.arch == "x86_64" -> UpdateParsing.linuxPackage(readOsRelease())
        else -> null
    }
    val usesPackageManager: Boolean get() = updatePackage in setOf(UpdatePackage.Debian, UpdatePackage.Arch)
    val configured: Boolean get() = repo != null && updatePackage != null
    private val directory get() = cacheDir.resolve("updates").toAbsolutePath().normalize()

    private fun readOsRelease(): String = sequenceOf("/etc/os-release", "/usr/lib/os-release").firstNotNullOfOrNull {
        runCatching { Files.readString(Path.of(it)) }.getOrNull()
    }.orEmpty()

    suspend fun check(channel: UpdateChannel, current: String): UpdateInfo? {
        val r = repo ?: return null
        val platform = updatePackage ?: return null
        val response = http.get("https://api.github.com/repos/$r/releases?per_page=20") { header("Accept", "application/vnd.github+json") }
        if (!response.status.isSuccess()) throw IOException("GitHub: HTTP ${response.status.value}")
        return UpdateParsing.pick(response.bodyAsText(), channel, current, platform)
    }

    suspend fun download(info: UpdateInfo): Path {
        check(updatePackage == UpdatePackage.WindowsZip) { "Install Linux packages from GitHub Releases" }
        val zip = directory.resolve(UpdateParsing.assetName(info.version))
        downloaderFactory().downloadAll(listOf(FileTask(info.url, zip, null, info.size)))
        return withContext(Dispatchers.IO) {
            val actual = Hashes.sha256(zip)
            if (actual != info.sha256) {
                Files.deleteIfExists(zip)
                throw IOException("Хеш обновления не совпал: $actual вместо ${info.sha256}")
            }
            zip
        }
    }

    /** Распаковка и запуск сценария замены; после вызова лаунчер должен завершиться. */
    suspend fun install(info: UpdateInfo, zip: Path, appDir: Path): Unit = withContext(Dispatchers.IO) {
        check(updatePackage == UpdatePackage.WindowsZip)
        if (Hashes.sha256(zip) != info.sha256) throw IOException("Хеш архива изменился после загрузки")
        val staging = Files.createTempDirectory(directory, "apply-")
        try {
            val target = Files.createDirectory(staging.resolve("unpacked"))
            java.util.zip.ZipFile(zip.toFile()).use { z ->
                z.entries().asSequence().filter { !it.isDirectory }.forEach { e ->
                    val out = target.resolve(e.name.replace('\\', '/')).normalize()
                    if (!out.startsWith(target)) throw IOException("Недопустимый путь в архиве обновления")
                    Files.createDirectories(out.parent)
                    z.getInputStream(e).use { Files.copy(it, out) }
                }
            }
            val newApp = target.resolve("YouLauncher-App").takeIf { Files.isDirectory(it) } ?: target
            if (!Files.isRegularFile(newApp.resolve("YouLauncher.exe")) || !Files.isDirectory(newApp.resolve("app")) ||
                !Files.isRegularFile(newApp.resolve("runtime/bin/server/jvm.dll"))
            ) throw IOException("В архиве отсутствуют файлы лаунчера или Java")
            val script = staging.resolve("apply-update.ps1")
            requireNotNull(javaClass.getResourceAsStream("/apply-update.ps1")).use { Files.copy(it, script) }
            ProcessBuilder("powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", script.toString(),
                "-LauncherPid", ProcessHandle.current().pid().toString(), "-Source", newApp.toString(),
                "-App", appDir.toAbsolutePath().toString(), "-ErrorFile", directory.resolve("apply-update.error").toString())
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start()
        } catch (e: Exception) {
            staging.toFile().deleteRecursively()
            throw e
        }
    }

    fun takeInstallError(): String? {
        val file = directory.resolve("apply-update.error")
        return runCatching {
            if (!Files.isRegularFile(file)) return null
            val message = Files.readString(file).trim()
            Files.deleteIfExists(file)
            message.takeIf(String::isNotBlank)
        }.getOrNull()
    }
}
