package top.rootu.lampa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QualityMapTest {

    @Test
    fun parsesPlainStringUrlsPreservingOrder() {
        val json = """{"1080p": "https://host/1080.mp4", "720p": "http://host/720.mp4"}"""
        val result = parseQualityMap(json)
        assertEquals(listOf("1080p", "720p"), result.keys.toList())
        assertEquals("https://host/1080.mp4", result["1080p"])
        assertEquals("http://host/720.mp4", result["720p"])
    }

    @Test
    fun extractsUrlFromObjectQualityEntries() {
        val json = """
            {
              "1080p": {"label": "FHD", "url": "https://host/1080.mp4"},
              "720p": {"label": "HD", "url": "http://host/720.mp4"}
            }
        """.trimIndent()
        val result = parseQualityMap(json)
        assertEquals(
            mapOf(
                "1080p" to "https://host/1080.mp4",
                "720p" to "http://host/720.mp4"
            ),
            result
        )
    }

    @Test
    fun dropsCallbackOnlyObjectEntriesWithoutUrl() {
        val json = """
            {
              "1080p": {"label": "FHD"},
              "720p": {"label": "HD", "url": "http://host/720.mp4"}
            }
        """.trimIndent()
        val result = parseQualityMap(json)
        assertEquals(mapOf("720p" to "http://host/720.mp4"), result)
    }

    @Test
    fun returnsEmptyMapWhenAllEntriesAreCallbackOnly() {
        val json = """{"1080p": {"label": "FHD"}, "720p": {"label": "HD"}}"""
        assertTrue(parseQualityMap(json).isEmpty())
    }

    @Test
    fun dropsCorruptedAndInvalidEntries() {
        val json = """
            {
              "corrupted_no_url": "{\"label\":\"HD\"}",
              "corrupted_with_url": "{\"label\":\"HD\",\"url\":\"http://host/720.mp4\"}",
              "null_val": null,
              "num_val": 1080,
              "bool_val": true,
              "array_val": ["http://host/720.mp4"],
              " ": "https://host/blank-key.mp4",
              "blank_url": "   ",
              "bad_scheme": "javascript:alert(1)",
              "obj_non_string_url": {"label": "SD", "url": 42},
              "valid": "  https://host/valid.mp4  "
            }
        """.trimIndent()
        val result = parseQualityMap(json)
        assertEquals(mapOf("valid" to "https://host/valid.mp4"), result)
    }

    @Test
    fun preservesSpecialCharactersAndSupportedSchemes() {
        val json = """
            {
              "1080p": "https://host/video/Фильм [2026] 1080p.mp4?token=a&b=1",
              "720p": "file:///storage/emulated/0/Movies/sample.mkv",
              "480p": "rtsp://stream.example.com/live"
            }
        """.trimIndent()
        val result = parseQualityMap(json)
        assertEquals(
            mapOf(
                "1080p" to "https://host/video/Фильм [2026] 1080p.mp4?token=a&b=1",
                "720p" to "file:///storage/emulated/0/Movies/sample.mkv",
                "480p" to "rtsp://stream.example.com/live"
            ),
            result
        )
    }

    @Test
    fun handlesNullBlankArrayAndMalformedJson() {
        assertTrue(parseQualityMap(null).isEmpty())
        assertTrue(parseQualityMap("").isEmpty())
        assertTrue(parseQualityMap("   ").isEmpty())
        assertTrue(parseQualityMap("[]").isEmpty())
        assertTrue(parseQualityMap("{not valid json").isEmpty())
    }
}
