package app.youlauncher.data.java

import app.youlauncher.core.AppDirs
import app.youlauncher.core.YouLauncherJson
import app.youlauncher.core.mojang.FileTask
import app.youlauncher.core.mojang.JavaRuntimeManifest
import app.youlauncher.core.mojang.JavaVersionRef
import app.youlauncher.core.mojang.RuleEnv
import app.youlauncher.data.download.Downloader
import app.youlauncher.data.mojang.MojangApi
import app.youlauncher.data.system.runCapturedProcess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readLines
import kotlin.io.path.writeText

enum class JavaSource { Mojang, Temurin, Zulu, Microsoft, Corretto, Liberica, Oracle, System, Custom }

data class JavaInstall(
    /** Путь к javaw.exe (на Windows) или java. */
    val executable: Path,
    val home: Path,
    val major: Int,
    val version: String,
    val vendor: String,
    val source: JavaSource,
    val component: String? = null,
)

private val demoInstalls: List<JavaInstall> = listOf(
    Triple(25, "25.0.1", listOf("Eclipse Adoptium", "jdk-25.0.1.8-hotspot")) to JavaSource.Temurin,
    Triple(21, "21.0.9", listOf("Eclipse Adoptium", "jdk-21.0.9.10-hotspot")) to JavaSource.Temurin,
    Triple(17, "17.0.16", listOf("Microsoft", "jdk-17.0.16.8-hotspot")) to JavaSource.Microsoft,
).map { (v, source) ->
    val home = Path.of("C:/Program Files", *v.third.toTypedArray())
    JavaInstall(home.resolve("bin").resolve("javaw.exe"), home, v.first, v.second, v.third.first(), source)
}

/** Разбор версии из файла release: JAVA_VERSION="1.8.0_412" или "21.0.7". */
object JavaVersions {
    fun major(version: String): Int {
        val v = version.trim('"')
        val parts = v.split('.', '_', '-', '+')
        val first = parts.firstOrNull()?.toIntOrNull() ?: return 0
        return if (first == 1) parts.getOrNull(1)?.toIntOrNull() ?: 0 else first
    }

    /** Подходит ли Java для версии игры: Java 8 строго 8 (старые версии ломаются на 9+), остальным не ниже нужной. */
    fun compatible(required: Int, actual: Int): Boolean = if (required <= 8) actual == 8 else actual >= required
}

/**
 * Java для игры: рантаймы из реестра Mojang (piston-meta, компонент из version JSON, проверка SHA-1
 * каждого файла) и найденные в системе установки. Ручной выбор пути в настройках важнее всего.
 */
class JavaManager(
    private val api: MojangApi,
    private val dirs: AppDirs,
    private val downloaderFactory: () -> Downloader,
    /** Демо и скриншоты: выдуманные установки Java вместо найденных на этом компьютере (в путях было бы имя пользователя). */
    private val demo: Boolean = false,
) {
    private val windows = RuleEnv.currentOsName() == "windows"
    private val runtimeInstalls = ConcurrentHashMap<String, Mutex>()

    private fun javaExecutable(bin: Path): Path? {
        val names = if (windows) listOf("javaw.exe", "java.exe") else listOf("java")
        return names.asSequence().map(bin::resolve).firstOrNull { it.isRegularFile() && (windows || Files.isExecutable(it)) }
    }

    fun platformKey(): String {
        val env = RuleEnv()
        return when (env.osName) {
            "windows" -> when (env.arch) { "x86" -> "windows-x86"; "arm64" -> "windows-arm64"; else -> "windows-x64" }
            "osx" -> if (env.arch == "arm64") "mac-os-arm64" else "mac-os"
            else -> if (env.arch == "x86") "linux-i386" else "linux"
        }
    }

    fun runtimeDir(component: String): Path = dirs.runtimesDir.resolve(component)

    /** Уже скачанный рантайм Mojang для компонента. */
    fun installedMojang(component: String): JavaInstall? {
        val home = runtimeDir(component)
        if (RuleEnv.currentOsName() == "linux" && !home.resolve(".youlauncher-version").exists()) return null
        return describe(home, JavaSource.Mojang)?.copy(component = component)
    }

    suspend fun ensureMojangRuntime(ref: JavaVersionRef, onProgress: (Float?, String) -> Unit = { _, _ -> }): JavaInstall =
        runtimeInstalls.computeIfAbsent(ref.component) { Mutex() }.withLock { installMojangRuntime(ref, onProgress) }

    private suspend fun installMojangRuntime(ref: JavaVersionRef, onProgress: (Float?, String) -> Unit): JavaInstall = coroutineScope {
        installedMojang(ref.component)?.let { if (it.major == ref.majorVersion || ref.majorVersion == 0) return@coroutineScope it }
        val index = api.javaRuntimes()
        val entry = index[platformKey()]?.get(ref.component)?.firstOrNull()
            ?: error("Mojang не публикует ${ref.component} для ${platformKey()}")
        val manifestText = api.fetchText(entry.manifest.url)
        entry.manifest.sha1?.let { check(Downloader.sha1(manifestText.byteInputStream()).equals(it, true)) { "SHA-1 манифеста Java не совпал" } }
        val manifest = YouLauncherJson.decodeFromString(JavaRuntimeManifest.serializer(), manifestText)
        val home = runtimeDir(ref.component).toAbsolutePath().normalize()
        fun runtimePath(relative: String): Path = home.resolve(relative).normalize().also {
            check(!Path.of(relative).isAbsolute && it != home && it.startsWith(home)) { "Invalid Java runtime path: $relative" }
        }
        withContext(Dispatchers.IO) {
            Files.deleteIfExists(home.resolve(".youlauncher-version"))
            manifest.files.filter { it.value.type == "directory" }.keys.forEach { Files.createDirectories(runtimePath(it)) }
        }
        val tasks = manifest.files.filter { it.value.type == "file" }.mapNotNull { (path, f) ->
            val raw = f.downloads?.raw ?: return@mapNotNull null
            FileTask(raw.url, runtimePath(path), raw.sha1, raw.size)
        }
        val downloader = downloaderFactory()
        val watcher = launch { downloader.progress.collectLatest { onProgress(it.fraction, "${it.doneFiles}/${it.totalFiles}") } }
        try { downloader.downloadAll(tasks) } finally { watcher.cancel() }
        withContext(Dispatchers.IO) {
            manifest.files.filter { it.value.executable }.keys.forEach { path ->
                val executable = runtimePath(path)
                check(executable.toFile().setExecutable(true) || Files.isExecutable(executable)) { "Cannot make Java executable: $path" }
            }
            if (RuleEnv.currentOsName() != "windows") {
                manifest.files.filterValues { it.type == "link" }.forEach { (path, file) ->
                    installRuntimeLink(home, runtimePath(path), Path.of(requireNotNull(file.target)))
                }
            }
            check(javaExecutable(home.resolve("bin")) != null) { "Java runtime does not contain an executable launcher" }
            home.resolve(".youlauncher-version").writeText(entry.version.name)
        }
        installedMojang(ref.component) ?: error("Java ${ref.component} не установилась")
    }

    /** Поиск Java в системе: JAVA_HOME, PATH, типичные папки производителей и наши рантаймы. */
    suspend fun detect(extra: List<String> = emptyList()): List<JavaInstall> = withContext(Dispatchers.IO) {
        if (demo) return@withContext demoInstalls
        val homes = mutableSetOf<Path>()
        System.getenv("JAVA_HOME")?.let { homes.add(Path.of(it)) }
        System.getenv("PATH")?.split(java.io.File.pathSeparator)?.filter { it.isNotBlank() }?.forEach { p ->
            runCatching {
                val bin = Path.of(p).toAbsolutePath().normalize()
                javaExecutable(bin)?.toRealPath()?.parent?.parent
            }.getOrNull()?.let { homes.add(it) }
        }
        val roots = listOfNotNull(System.getenv("ProgramFiles"), System.getenv("ProgramFiles(x86)"), System.getenv("ProgramW6432"))
            .flatMap { pf -> listOf("Java", "Eclipse Adoptium", "Eclipse Foundation", "Zulu", "Microsoft", "Amazon Corretto", "BellSoft", "AdoptOpenJDK", "Semeru").map { Path.of(pf, it) } } +
            listOf(Path.of(System.getProperty("user.home"), ".jdks"), Path.of(System.getProperty("user.home"), ".gradle", "jdks"), dirs.runtimesDir) +
            if (RuleEnv.currentOsName() == "linux") listOf(Path.of("/usr/lib/jvm")) else emptyList()
        for (root in roots) {
            if (!root.isDirectory()) continue
            runCatching { root.listDirectoryEntries() }.getOrDefault(emptyList()).filter { it.isDirectory() }.forEach { homes.add(it) }
        }
        extra.forEach { runCatching { homes.add(Path.of(it)) } }
        homes.mapNotNull { home ->
            val source = sourceOf(home)
            if (source == JavaSource.Mojang && RuleEnv.currentOsName() == "linux") installedMojang(home.name) else describe(home, source)
        }.distinctBy { it.home.toAbsolutePath().normalize() }.sortedByDescending { it.major }
    }

    fun describe(home: Path, source: JavaSource): JavaInstall? {
        val exe = javaExecutable(home.resolve("bin")) ?: return null
        val release = home.resolve("release")
        val props = if (release.exists()) runCatching {
            release.readLines().mapNotNull { l -> l.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1].trim('"') } }.toMap()
        }.getOrDefault(emptyMap()) else emptyMap()
        val version = props["JAVA_VERSION"] ?: listOf(".youlauncher-version", ".${app.youlauncher.core.LegacyNames.ID}-version").map(home::resolve).firstOrNull { it.exists() }?.let { Files.readString(it).trim() } ?: return null
        return JavaInstall(exe, home, JavaVersions.major(version), version, props["IMPLEMENTOR"] ?: source.name, source, component = if (source == JavaSource.Mojang) home.name else null)
    }

    private fun sourceOf(home: Path): JavaSource {
        val p = home.toString().lowercase()
        return when {
            home.startsWith(dirs.runtimesDir) && home.name.startsWith("temurin") -> JavaSource.Temurin
            home.startsWith(dirs.runtimesDir) -> JavaSource.Mojang
            "adoptium" in p || "temurin" in p || "adoptopenjdk" in p -> JavaSource.Temurin
            "zulu" in p -> JavaSource.Zulu
            "microsoft" in p -> JavaSource.Microsoft
            "corretto" in p -> JavaSource.Corretto
            "bellsoft" in p || "liberica" in p -> JavaSource.Liberica
            "\\java\\" in p || "/java/" in p -> JavaSource.Oracle
            else -> JavaSource.System
        }
    }

    /** Проверка выбранной вручную Java: существует ли и какой версии. */
    fun inspect(executable: Path): JavaInstall? {
        val candidate = executable.toAbsolutePath().normalize()
        if (!candidate.isRegularFile() || (!windows && !Files.isExecutable(candidate))) return null
        val resolved = runCatching { candidate.toRealPath() }.getOrNull() ?: return null
        val home = resolved.parent?.parent ?: return null
        val install = describe(home, JavaSource.Custom) ?: return null
        val validExecutable = if (windows) {
            resolved.name.equals("javaw.exe", ignoreCase = true) || resolved.name.equals("java.exe", ignoreCase = true)
        } else resolved == runCatching { install.executable.toRealPath() }.getOrNull()
        return install.takeIf { validExecutable }?.copy(executable = candidate)
    }

    /**
     * Проверка запуском: `java -version` (консольный java.exe рядом с javaw.exe), до 15 секунд.
     * Ловит сломанные и неподходящие по разрядности установки, которые выглядят целыми по файлам.
     */
    suspend fun verify(install: JavaInstall): JavaCheck = withContext(Dispatchers.IO) {
        val console = install.executable.resolveSibling(if (RuleEnv.currentOsName() == "windows") "java.exe" else "java")
        val exe = if (console.exists()) console else install.executable
        try {
            var firstLine = ""
            val exit = runCapturedProcess(ProcessBuilder(exe.toString(), "-version"), Duration.ofSeconds(15)) { reader ->
                firstLine = reader.lineSequence().map(String::trim).firstOrNull(JavaChecks::isVersionLine).orEmpty()
            }
            if (exit == null) JavaCheck(false, "timeout") else JavaCheck(exit == 0, firstLine)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            JavaCheck(false, e.message ?: e::class.simpleName.orEmpty())
        }
    }
}

internal fun installRuntimeLink(home: Path, link: Path, target: Path) {
    check(!target.isAbsolute && link.parent.resolve(target).normalize().startsWith(home)) {
        "Invalid Java runtime link: $link -> $target"
    }
    Files.createDirectories(link.parent)
    if (Files.isSymbolicLink(link)) {
        if (Files.readSymbolicLink(link) == target) return
        Files.delete(link)
    }
    Files.createSymbolicLink(link, target)
}

data class JavaCheck(val ok: Boolean, val output: String)

object JavaChecks {
    /** Первая содержательная строка вывода `java -version`, например `openjdk version "21.0.7" 2025-04-15 LTS`. */
    fun firstLine(output: String): String = output.lineSequence().map(String::trim).firstOrNull(::isVersionLine).orEmpty()

    internal fun isVersionLine(line: String): Boolean = line.isNotEmpty() && !line.startsWith("Picked up")

    /** Какая Java нужна версии игры, если в version JSON нет поля javaVersion (очень старые версии). */
    fun requiredMajor(gameVersion: String): Int {
        val p = gameVersion.substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        return when {
            p.firstOrNull() ?: 0 >= 26 -> 25
            p.getOrElse(0) { 0 } != 1 -> 8
            p.getOrElse(1) { 0 } >= 21 || (p.getOrElse(1) { 0 } == 20 && p.getOrElse(2) { 0 } >= 5) -> 21
            p.getOrElse(1) { 0 } >= 18 -> 17
            p.getOrElse(1) { 0 } == 17 -> 16
            else -> 8
        }
    }
}
