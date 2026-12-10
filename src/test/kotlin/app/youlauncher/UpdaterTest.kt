package app.youlauncher

import app.youlauncher.core.settings.UpdateChannel
import app.youlauncher.data.system.UpdateParsing
import app.youlauncher.data.system.UpdatePackage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpdaterTest {
    private fun release(tag: String, prerelease: Boolean = false, draft: Boolean = false, digest: String? = "sha256:${"ABCDEF".repeat(10)}ABCD", asset: String? = null) = """
        {"tag_name":"$tag","prerelease":$prerelease,"draft":$draft,"body":"Notes $tag","html_url":"https://github.com/o/r/releases/$tag",
         "assets":[{"name":"${asset ?: UpdateParsing.assetName(tag.removePrefix("v"))}","size":42,
                    "browser_download_url":"https://github.com/o/r/releases/download/$tag/x.zip"${digest?.let { ",\"digest\":\"$it\"" } ?: ""}}]}
    """.trimIndent()

    private fun list(vararg r: String) = r.joinToString(",", "[", "]")

    @Test
    fun `versions compare numerically`() {
        assertTrue(UpdateParsing.isNewer("1.0.10", "1.0.9"))
        assertTrue(UpdateParsing.isNewer("v1.1.0", "1.0.0"))
        assertFalse(UpdateParsing.isNewer("1.0.0", "1.0.0"))
        assertFalse(UpdateParsing.isNewer("0.9.0", "1.0.0"))
        assertTrue(UpdateParsing.isNewer("0.1.0", "dev"))
    }

    @Test
    fun `release is newer than its prerelease`() {
        assertTrue(UpdateParsing.isNewer("1.1.0", "1.1.0-beta.2"))
        assertTrue(UpdateParsing.isNewer("1.1.0-beta.10", "1.1.0-beta.2"))
        assertTrue(UpdateParsing.isNewer("1.1.0-beta.1", "1.0.0"))
        assertFalse(UpdateParsing.isNewer("1.1.0-beta.1", "1.1.0"))
        val json = list(release("v1.1.0-beta.1", prerelease = true), release("v1.1.0"))
        assertEquals("1.1.0", UpdateParsing.pick(json, UpdateChannel.Beta, "1.0.0")!!.version)
    }

    @Test
    fun `stable channel skips prereleases and drafts`() {
        val json = list(release("v1.2.0", prerelease = true), release("v1.3.0", draft = true), release("v1.1.0"))
        val info = UpdateParsing.pick(json, UpdateChannel.Stable, "1.0.0")!!
        assertEquals("1.1.0", info.version)
        assertEquals("abcdef".repeat(10) + "abcd", info.sha256)
        assertEquals(42, info.size)
        assertEquals("Notes v1.1.0", info.notes)
        assertEquals("1.2.0", UpdateParsing.pick(json, UpdateChannel.Beta, "1.0.0")!!.version)
        assertNull(UpdateParsing.pick(json, UpdateChannel.Off, "1.0.0"))
    }

    @Test
    fun `release without hash or archive is not offered`() {
        assertNull(UpdateParsing.pick(list(release("v2.0.0", digest = null)), UpdateChannel.Stable, "1.0.0"))
        assertNull(UpdateParsing.pick(list(release("v2.0.0", digest = "md5:123")), UpdateChannel.Stable, "1.0.0"))
        assertNull(UpdateParsing.pick(list(release("v2.0.0", digest = "sha256:123")), UpdateChannel.Stable, "1.0.0"))
        assertNull(UpdateParsing.pick(list(release("v../../1.0.0")), UpdateChannel.Stable, "dev"))
        assertNull(UpdateParsing.pick(list(release("v2.0.0", asset = "Other.zip")), UpdateChannel.Stable, "1.0.0"))
        assertNull(UpdateParsing.pick(list(release("v1.0.0")), UpdateChannel.Stable, "1.0.0"))
        assertNull(UpdateParsing.pick("{\"message\":\"Not Found\"}", UpdateChannel.Stable, "1.0.0"))
    }

    @Test
    fun `Linux checks its Debian package and ignores newer Windows releases`() {
        val json = list(
            release("v1.4.0"),
            release("v1.3.1-beta.2", prerelease = true, asset = "YouLauncher-1.3.1-beta.2-linux-amd64.deb"),
        )
        assertEquals("1.3.1-beta.2", UpdateParsing.pick(json, UpdateChannel.Beta, "1.3.1-beta.1", UpdatePackage.Debian)?.version)
        assertNull(UpdateParsing.pick(json, UpdateChannel.Stable, "1.3.1-beta.1", UpdatePackage.Debian))
        assertEquals("1.4.0", UpdateParsing.pick(json, UpdateChannel.Beta, "1.3.1-beta.1")?.version)
    }

    @Test
    fun `Arch ignores releases without an Arch package and accepts package revisions`() {
        val json = list(
            release("v1.4.0", asset = "YouLauncher-1.4.0-linux-amd64.deb"),
            release("v1.3.2", asset = "youlauncher-1.3.2-2-x86_64.pkg.tar.zst"),
        )
        assertEquals("1.3.2", UpdateParsing.pick(json, UpdateChannel.Stable, "1.3.1", UpdatePackage.Arch)?.version)
        assertEquals("1.4.0", UpdateParsing.pick(json, UpdateChannel.Stable, "1.3.1", UpdatePackage.Debian)?.version)
        assertEquals(UpdatePackage.Arch, UpdateParsing.linuxPackage("ID=arch\n"))
        assertEquals(UpdatePackage.Debian, UpdateParsing.linuxPackage("ID=ubuntu\nID_LIKE=debian\n"))
        assertNull(UpdateParsing.linuxPackage("ID=fedora\n"))
    }
}
