package app.youlauncher.data

import app.youlauncher.core.AppDirs
import app.youlauncher.data.java.AdoptiumParsing
import app.youlauncher.data.java.JavaChecks
import app.youlauncher.data.java.JavaManager
import app.youlauncher.data.java.installRuntimeLink
import app.youlauncher.data.mojang.MojangApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class JavaToolsTest {
    @Test
    fun `Linux runtime links are relative confined and safe to retry`() {
        if (!System.getProperty("os.name").startsWith("Linux")) return
        val home = Files.createTempDirectory("java-links")
        try {
            val actual = Files.writeString(home.resolve("actual"), "runtime")
            val link = home.resolve("bin/java")
            val target = Path.of("../actual")
            installRuntimeLink(home, link, target)
            installRuntimeLink(home, link, target)
            assertEquals(actual, link.toRealPath())
            assertFailsWith<IllegalStateException> { installRuntimeLink(home, link, Path.of("../../outside")) }
            assertEquals(target, Files.readSymbolicLink(link))
        } finally {
            Files.deleteIfExists(home.resolve("bin/java"))
            Files.deleteIfExists(home.resolve("bin"))
            Files.deleteIfExists(home.resolve("actual"))
            Files.deleteIfExists(home)
        }
    }

    @Test
    fun `manual Java selection checks the actual executable and resolves a symlink`() {
        val root = Files.createTempDirectory("java-picker")
        val windows = File.separatorChar == '\\'
        try {
            val bin = Files.createDirectories(root.resolve("jdk/bin"))
            val executable = Files.writeString(bin.resolve(if (windows) "java.exe" else "java"), "fixture")
            executable.toFile().setExecutable(true)
            Files.writeString(bin.parent.resolve("release"), "JAVA_VERSION=21.0.4")
            val other = Files.writeString(bin.resolve("other"), "fixture")
            other.toFile().setExecutable(true)
            HttpClient(MockEngine { error("Java inspection does not use HTTP") }).use { http ->
                val dirs = AppDirs(root)
                val manager = JavaManager(MojangApi(http, dirs), dirs, downloaderFactory = { error("No downloads expected") })
                assertEquals(21, manager.inspect(executable)?.major)
                assertNull(manager.inspect(other))
                assertNull(manager.inspect(bin.resolve("missing")))
                if (!windows) {
                    val link = Files.createSymbolicLink(root.resolve("system-java"), executable)
                    assertEquals(bin.parent.toRealPath(), manager.inspect(link)?.home)
                    assertEquals(link, manager.inspect(link)?.executable)
                }
            }
        } finally {
            root.toFile().deleteRecursively()
        }
    }

    @Test
    fun `adoptium zip package is picked with its sha256`() {
        val b = AdoptiumParsing.latest("""[{"release_name":"jdk-21.0.12.1+1","binary":{"installer":{"name":"x.msi"},
            "package":{"name":"OpenJDK21U-jre_x64_windows_hotspot_21.0.12.1_1.zip","link":"https://github.com/adoptium/temurin21-binaries/releases/download/x.zip",
            "checksum":"D35F31E7","size":48999141}}}]""")
        assertEquals("jdk-21.0.12.1+1", b.release)
        assertEquals("d35f31e7", b.sha256)
        assertEquals(48999141, b.size)
        assertFailsWith<java.io.IOException> { AdoptiumParsing.latest("""[{"binary":{"package":{"name":"x.tar.gz","link":"u","checksum":"a"}}}]""") }
        assertFailsWith<java.io.IOException> { AdoptiumParsing.latest("""[{"binary":{"package":{"name":"x.zip","link":"u"}}}]""") }
    }

    @Test
    fun `required java per game version`() {
        mapOf("1.8.9" to 8, "1.12.2" to 8, "1.16.5" to 8, "1.17.1" to 16, "1.18.2" to 17, "1.20.4" to 17, "1.20.5" to 21, "1.21.11" to 21, "26.1" to 25, "26.3-snapshot-2" to 25, "b1.7.3" to 8)
            .forEach { (v, j) -> assertEquals(j, JavaChecks.requiredMajor(v), v) }
    }

    @Test
    fun `first meaningful line of java -version`() {
        assertEquals("""openjdk version "21.0.7" 2025-04-15 LTS""", JavaChecks.firstLine("Picked up JAVA_TOOL_OPTIONS: -Xmx1g\n\nopenjdk version \"21.0.7\" 2025-04-15 LTS\nOpenJDK Runtime"))
    }
}
