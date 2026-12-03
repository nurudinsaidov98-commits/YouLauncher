package app.youlauncher.data

import app.youlauncher.data.launch.hookCommand
import app.youlauncher.data.system.runCapturedProcess
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.TimeSource

class CapturedProcessTest {
    private val java = Path.of(System.getProperty("java.home"), "bin", if (File.separatorChar == '/') "java" else "java.exe")

    @Test
    fun `instance hooks use the platform shell with the command as a single argument`() {
        val command = "echo \"instance name\""
        assertEquals(listOf("/bin/sh", "-c", command), hookCommand(command, "linux"))
        assertEquals(listOf("cmd.exe", "/c", command), hookCommand(command, "windows"))
    }

    @Test
    fun `hook runs with its instance environment`() = runBlocking {
        val command = if (File.separatorChar == '/') "printf %s \"\$INST_NAME\"" else "echo %INST_NAME%"
        val builder = ProcessBuilder(hookCommand(command))
        builder.environment()["INST_NAME"] = "Example Instance"
        var output = ""
        val exit = runCapturedProcess(builder, Duration.ofSeconds(15)) { output = it.readText().trim() }
        assertEquals(0, exit)
        assertEquals("Example Instance", output)
    }

    @Test
    fun `capture includes stderr and the exit code`() = runBlocking {
        var result = ""
        val exit = runCapturedProcess(ProcessBuilder(java.toString(), "-version"), Duration.ofSeconds(15)) {
            result = it.readText()
        }
        assertEquals(0, exit)
        assertTrue("version" in result)
    }

    @Test
    fun `timeout kills a process that keeps its output open`() = runBlocking {
        val source = Files.createTempFile("youlauncher-sleeper-", ".java")
        try {
            Files.writeString(source, "class Sleeper { public static void main(String[] args) throws Exception { Thread.sleep(20000); } }")
            val start = TimeSource.Monotonic.markNow()
            val exit = runCapturedProcess(ProcessBuilder(java.toString(), source.toString()), Duration.ofSeconds(2)) {}
            assertNull(exit)
            assertTrue(start.elapsedNow().inWholeSeconds < 10)
        } finally {
            Files.deleteIfExists(source)
        }
    }
}
