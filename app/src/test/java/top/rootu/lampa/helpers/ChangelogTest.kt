package top.rootu.lampa.helpers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangelogTest {
    private val body = """
        **SHA-256**

        ```
        e299  app-lite-release.apk
        ```

        ## What's Changed
        * fix: a <b> thing by @user in https://github.com/lampa-app/LAMPA/pull/100
        * plain entry

        ## New Contributors
        * @user made their first contribution in https://github.com/lampa-app/LAMPA/pull/100

        **Full Changelog**: https://github.com/lampa-app/LAMPA/compare/v1...v2
    """.trimIndent()

    @Test
    fun formatsEntriesAndDropsNoise() {
        val html = Changelog.toHtml("v1.14.0", "2026-12-11T14:18:34Z", body, true)
        assertTrue(html.contains("2026-12-11"))
        assertTrue(html.contains("• fix: a &lt;b&gt; thing"))
        assertTrue(html.contains("#100"))
        assertTrue(html.contains("• plain entry"))
        assertFalse(html.contains("e299"))
        assertFalse(html.contains("http"))
        assertFalse(html.contains("New Contributors"))
        assertFalse(html.contains("Full Changelog"))
    }
}
