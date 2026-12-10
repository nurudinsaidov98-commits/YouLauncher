package app.youlauncher.tools

import app.youlauncher.AppGraph
import app.youlauncher.core.AppDirs
import app.youlauncher.core.maskSecrets
import app.youlauncher.core.model.LoaderType
import app.youlauncher.core.model.LogSource
import app.youlauncher.core.repo.LaunchState
import app.youlauncher.core.repo.NewInstanceSpec
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import kotlin.io.path.writeText
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

/**
 * Реальная проверка ядра: создаёт экземпляры, скачивает файлы с серверов Mojang, запускает игру,
 * ждёт признаков загрузки клиента в журнале и останавливает игру. Итог пишется в docs/verification.md.
 * Аргументы: путь к отчёту, затем версии.
 */
fun main(args: Array<String>) {
    val ok = runBlocking { verify(args) }
    kotlin.system.exitProcess(if (ok) 0 else 1)
}

private suspend fun verify(args: Array<String>): Boolean {
    val report = Path.of(args[0])
    val versions = args.drop(1).ifEmpty { listOf("latest", "1.8.9") }
    val home = Path.of(System.getProperty("youlauncher.home"))
    val graph = AppGraph.create(AppDirs(home).ensure())
    val out = StringBuilder()
    out.appendLine("# Проверка запуска")
    out.appendLine()
    out.appendLine("Дата: ${LocalDateTime.now().withNano(0)}. Каталог данных: `${home}`. Аккаунт: офлайн. Система: ${System.getProperty("os.name")} ${System.getProperty("os.version")} ${System.getProperty("os.arch")}.")
    out.appendLine()
    out.appendLine("Для успешной проверки клиент должен оставаться запущенным после загрузки ресурсов. Для модов проверяется журнал самой игры.")
    out.appendLine()
    Files.createDirectories(report.toAbsolutePath().parent)

    var allOk = true
    try {
        for (arg in versions) {
            val passed = try {
                if (arg.startsWith("pack:")) verifyModpack(graph, arg.removePrefix("pack:"), out)
                else verifyInstance(graph, arg, out)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val message = maskSecrets(e.message ?: e.javaClass.simpleName)
                out.appendLine("## $arg: НЕ ПРОЙДЕНО")
                out.appendLine()
                out.appendLine("Ошибка подготовки: $message")
                out.appendLine()
                System.err.println("$arg: $message")
                false
            }
            allOk = allOk && passed
            report.writeText(out.toString())
        }
    } finally {
        graph.shutdown()
    }
    println(if (allOk) "ВСЕ ПРОВЕРКИ ПРОЙДЕНЫ" else "ЕСТЬ НЕПРОЙДЕННЫЕ ПРОВЕРКИ")
    return allOk
}

private suspend fun verifyModpack(graph: AppGraph, slug: String, out: StringBuilder): Boolean {
    val project = graph.modrinth.project(slug)
    val version = graph.modrinth.versions(project.id, "1.21.1", LoaderType.Fabric).firstOrNull()
        ?: error("No Fabric 1.21.1 release for $slug")
    val instance = graph.modpackInstaller.install(graph.modrinth, project, version)
    val mods = graph.instances.gameDir(instance.id).resolve("mods")
    check(instance.gameVersion == "1.21.1" && instance.loader == LoaderType.Fabric && Files.isDirectory(mods))
    val count = Files.list(mods).use { files -> files.filter { it.toString().endsWith(".jar") }.count() }
    check(count > 0) { "Modpack contains no installed mods" }
    out.appendLine("## ${project.title}: успешно")
    out.appendLine()
    out.appendLine("- ${instance.loader.title} ${instance.gameVersion}, $count модов")
    out.appendLine()
    println("${project.title}: installed $count mods")
    return true
}

private suspend fun verifyInstance(graph: AppGraph, arg: String, out: StringBuilder): Boolean {
    // Формат: версия, загрузчик:версия или загрузчик:версия+мод+мод (слаги Modrinth): fabric:1.21.10+sodium.
    val spec = arg.split('+')
    val mods = spec.drop(1)
    val loader = if (":" in spec[0]) LoaderType.entries.first { it.name.equals(spec[0].substringBefore(':'), true) } else LoaderType.Vanilla
    val v = spec[0].substringAfter(':')
    val gameId = if (v == "latest") graph.versions.latestRelease()?.id ?: error("Нет latest release") else v
    val id = if (loader == LoaderType.Vanilla) gameId else "${loader.title} $gameId"
    println("=== $id ===")
    val inst = graph.instances.create(NewInstanceSpec(name = "Проверка $id", gameVersion = gameId, loader = loader, minMemoryMb = 1024, maxMemoryMb = 3072))
    val installedMods = mutableListOf<String>()
    for (slug in mods) {
        // Префикс cf: берёт мод из CurseForge (поиск по слагу), без префикса из Modrinth.
        val project = if (slug.startsWith("cf:")) {
            val s = slug.removePrefix("cf:")
            graph.curseForge.search(app.youlauncher.core.repo.ModQuery(text = s, gameVersion = gameId, loader = loader)).hits.firstOrNull { it.slug == s }
                ?: error("В CurseForge не найден $s")
        } else graph.modrinth.project(slug)
        val names = graph.modInstaller.install(inst.id, project).getOrElse { e -> error("Не удалось установить $slug: ${e.message}") }
        installedMods += names
        println("Установлено: ${names.joinToString()}")
    }
    val checkpoint = graph.log.lines.value.lastOrNull()?.id ?: 0L
    fun instanceLines() = graph.log.lines.value.filter { it.id > checkpoint && it.instanceId == inst.id }
    val markers = listOf("Sound engine started", "Created: ", "Backend library", "LWJGL Version", "Reloading ResourceManager")
    val renderMarkers = listOf("Sound engine started", "Created: ", "Reloading ResourceManager")
    val timeout = Integer.getInteger("youlauncher.verifyTimeoutMinutes", 30).minutes
    val started = TimeSource.Monotonic.markNow()
    var runningAt: kotlin.time.Duration? = null
    var readyAt: kotlin.time.Duration? = null
    val seenMarkers = mutableSetOf<String>()
    val seenMods = mutableSetOf<String>()
    var verdict = "нет признаков загрузки за отведённое время"
    var ok = false
    graph.launcher.launch(inst.id)
    try {
        while (started.elapsedNow() < timeout) {
            delay(1000)
            val elapsed = started.elapsedNow()
            when (val state = graph.launcher.state(inst.id)) {
                is LaunchState.Preparing -> print("\r${state.stage} ${((state.progress ?: 0f) * 100).toInt()}% ${state.detail}      ")
                is LaunchState.Running -> {
                    if (runningAt == null) {
                        runningAt = elapsed
                        println("\nЗапущено, PID ${state.pid}")
                    }
                    val gameLines = instanceLines().filter { it.source == LogSource.Game }
                    seenMarkers += markers.filter { marker -> gameLines.any { marker in it.text } }
                    seenMods += mods.filter { slug -> gameLines.any { it.text.contains(slug.removePrefix("cf:"), ignoreCase = true) } }
                    if (seenMarkers.size >= 2 && seenMarkers.any { it in renderMarkers }) {
                        val firstReady = readyAt ?: elapsed.also { readyAt = it }
                        if (elapsed - firstReady >= 5.seconds) {
                            verdict = "клиент загрузился (в журнале: ${seenMarkers.joinToString()})"
                            ok = true
                            break
                        }
                    }
                }
                is LaunchState.Failed -> { verdict = "ошибка запуска: ${state.message}"; break }
                is LaunchState.Crashed -> { verdict = "сбой игры, код ${state.exitCode}: ${state.summary}"; break }
                LaunchState.Idle -> if (runningAt != null) { verdict = "игра закрылась сама"; break }
            }
            val gameStarted = runningAt
            if (gameStarted != null && elapsed - gameStarted >= 4.minutes) break
        }
    } finally {
        graph.launcher.stop(inst.id)
    }
    val prepareSec = (runningAt ?: started.elapsedNow()).inWholeSeconds
    val lines = instanceLines()
    val missing = mods - seenMods
    if (missing.isNotEmpty()) {
        ok = false
        verdict += "; в журнале нет модов: ${missing.joinToString()}"
    }
    println("\n$id: $verdict")
    out.appendLine("## $id: ${if (ok) "успешно" else "НЕ ПРОЙДЕНО"}")
    out.appendLine()
    out.appendLine("- Итог: $verdict")
    out.appendLine("- Подготовка (загрузка и проверка файлов, Java): $prepareSec с")
    if (installedMods.isNotEmpty()) out.appendLine("- Моды из каталогов (с зависимостями): ${installedMods.joinToString()}")
    out.appendLine("- Строк журнала: ${lines.size}")
    out.appendLine()
    out.appendLine("Начало журнала:")
    out.appendLine("```")
    lines.take(25).forEach { out.appendLine("[${it.level}] ${it.thread?.let { t -> "[$t] " } ?: ""}${maskSecrets(it.text).take(300)}") }
    out.appendLine("```")
    out.appendLine("Конец журнала:")
    out.appendLine("```")
    lines.takeLast(25).forEach { out.appendLine("[${it.level}] ${it.thread?.let { t -> "[$t] " } ?: ""}${maskSecrets(it.text).take(300)}") }
    out.appendLine("```")
    out.appendLine()
    return ok
}
