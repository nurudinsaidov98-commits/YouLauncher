package app.youlauncher.core

import app.youlauncher.core.mojang.RuleEnv
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists

/**
 * Каталоги данных лаунчера. По умолчанию %APPDATA%\YouLauncher. Портативный режим: если рядом с exe
 * лежит файл `portable.txt`, всё хранится в папке `data` рядом с приложением.
 * Для тестов и скриншотов корень переопределяется системным свойством `youlauncher.home`.
 */
class AppDirs(val root: Path, val cacheDir: Path = root.resolve("cache")) {
    val settingsFile: Path get() = root.resolve("settings.json")
    val instancesDir: Path get() = root.resolve("instances")
    val accountsFile: Path get() = root.resolve("accounts.json")
    val atmosphereFile: Path get() = root.resolve("atmospheres.json")
    val versionsDir: Path get() = root.resolve("versions")
    val librariesDir: Path get() = root.resolve("libraries")
    val assetsDir: Path get() = root.resolve("assets")
    val runtimesDir: Path get() = root.resolve("runtimes")
    val wallpapersDir: Path get() = root.resolve("wallpapers")
    val logsDir: Path get() = root.resolve("logs")
    val crashReportsDir: Path get() = root.resolve("crash-reports")
    val backupsDir: Path get() = root.resolve("backups")
    val toolsDir: Path get() = root.resolve("tools")
    val iconsCacheDir: Path get() = cacheDir.resolve("images")

    fun ensure(): AppDirs = apply {
        listOf(root, instancesDir, cacheDir, versionsDir, librariesDir, assetsDir, runtimesDir, wallpapersDir, logsDir, backupsDir, toolsDir)
            .forEach { it.createDirectories() }
    }

    companion object {
        const val PORTABLE_MARKER = "portable.txt"

        fun default(): AppDirs {
            System.getProperty("youlauncher.home")?.let { return AppDirs(Path.of(it)) }
            appDirectory()?.let { appDir ->
                if (appDir.resolve(PORTABLE_MARKER).exists()) return AppDirs(appDir.resolve("data"))
            }
            if (RuleEnv.currentOsName() == "linux") {
                return linuxPaths(Path.of(System.getProperty("user.home")), System.getenv())
            }
            val appData = System.getenv("APPDATA")?.let { Path.of(it) }
                ?: Path.of(System.getProperty("user.home"), "AppData", "Roaming")
            return AppDirs(migrateLegacy(appData.resolve(LegacyNames.NAME), appData.resolve("YouLauncher")))
        }

        internal fun linuxPaths(home: Path, environment: Map<String, String>): AppDirs {
            fun xdg(variable: String, fallback: String): Path =
                environment[variable]?.takeIf { it.isNotBlank() }
                    ?.let { runCatching { Path.of(it) }.getOrNull() }
                    ?.takeIf { it.isAbsolute } ?: home.resolve(fallback)

            return AppDirs(
                xdg("XDG_DATA_HOME", ".local/share").resolve("youlauncher"),
                xdg("XDG_CACHE_HOME", ".cache").resolve("youlauncher"),
            )
        }

        /**
         * Папка приложения jpackage. В сборке jpackage ресурсы лежат в `<папка>\app\resources`, jar в `<папка>\app`.
         * Берётся первый существующий вариант: `jpackage.app-path` в не-ASCII пути может прийти искажённым.
         */
        fun appDirectory(): Path? = sequenceOf(
            {
                if (RuleEnv.currentOsName() == "windows") {
                    System.getProperty("compose.application.resources.dir")?.let { Path.of(it).parent?.parent }
                } else null
            },
            {
                System.getProperty("jpackage.app-path")?.let { Path.of(it).parent }?.let { dir ->
                    if (RuleEnv.currentOsName() == "linux" && dir.fileName?.toString() == "bin") dir.parent else dir
                }
            },
            {
                System.getProperty("compose.application.resources.dir")?.let { Path.of(it).parent?.parent }?.let(::appRoot)
            },
            {
                Path.of(AppDirs::class.java.protectionDomain.codeSource.location.toURI()).parent?.let { dir ->
                    appRoot(dir)
                }
            },
        ).mapNotNull { runCatching(it).getOrNull() }.firstOrNull { Files.isDirectory(it) }

        private fun appRoot(dir: Path): Path = when (dir.fileName?.toString()?.lowercase()) {
            "app" -> dir.parent?.let { parent ->
                if (RuleEnv.currentOsName() == "linux" && parent.fileName?.toString() == "lib") parent.parent ?: parent else parent
            } ?: dir
            "lib" -> if (RuleEnv.currentOsName() == "linux" && Files.isDirectory(dir.resolve("app"))) dir.parent ?: dir else dir
            else -> dir
        }

        /** Папка данных прежней версии переносится под новое имя; если перенести нельзя, используется как есть. */
        fun migrateLegacy(old: Path, target: Path): Path {
            if (target.exists() || !old.exists()) return target
            return runCatching { Files.move(old, target); target }.getOrDefault(old)
        }

        fun isPortable(): Boolean = appDirectory()?.resolve(PORTABLE_MARKER)?.exists() == true
    }
}
