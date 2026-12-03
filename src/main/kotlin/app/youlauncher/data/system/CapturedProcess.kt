package app.youlauncher.data.system

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.nio.file.Files
import java.time.Duration
import java.util.concurrent.TimeUnit

/** Посылает EOF на stdin и ограничивает ожидание процесса, даже если его потомок унаследовал stdout. */
internal suspend fun runCapturedProcess(
    builder: ProcessBuilder,
    timeout: Duration,
    readOutput: (BufferedReader) -> Unit,
): Int? = withContext(Dispatchers.IO) {
    val output = Files.createTempFile("youlauncher-process-", ".log")
    try {
        val process = builder.redirectErrorStream(true).redirectOutput(output.toFile()).start()
        val finished = try {
            process.outputStream.close()
            runInterruptible { process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS) }
        } finally {
            if (process.isAlive) {
                process.descendants().use { children -> children.forEach { it.destroyForcibly() } }
                process.destroyForcibly()
                process.waitFor(1, TimeUnit.SECONDS)
            }
        }
        val bytes = Files.newInputStream(output).use { it.readNBytes(1024 * 1024) }
        bytes.inputStream().bufferedReader().use(readOutput)
        if (finished) process.exitValue() else null
    } finally {
        runCatching { Files.deleteIfExists(output) }.onFailure { output.toFile().deleteOnExit() }
    }
}
