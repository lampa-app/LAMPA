package top.rootu.lampa.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SysViewTelegramUrlTest {
    @Test
    fun detectsTelegramSchemeWithoutRelyingOnDoubleSlash() {
        assertTrue(isTelegramUrl("tg:resolve?domain=x&start=y"))
        assertTrue(isTelegramUrl("tg://resolve?domain=x&start=y"))
        assertTrue(isTelegramUrl("TG://resolve?domain=x"))
        assertTrue(isTelegramUrl("tg:"))
        assertFalse(isTelegramUrl("https://t.me/some_bot?start=tg_1"))
        assertFalse(isTelegramUrl("market://details?id=org.telegram.messenger"))
        assertFalse(isTelegramUrl("intent://resolve#Intent;scheme=tg;end"))
        assertFalse(isTelegramUrl("t.me/some_bot"))
        assertFalse(isTelegramUrl(""))
    }

    @Test
    fun normalizesCanonicalizedSingleColonScheme() {
        assertEquals(
            "tg://resolve?domain=x&start=y",
            normalizeTelegramUrl("tg:resolve?domain=x&start=y")
        )
    }

    @Test
    fun keepsAlreadyNormalizedUrlUnchanged() {
        assertEquals(
            "tg://resolve?domain=x&start=y",
            normalizeTelegramUrl("tg://resolve?domain=x&start=y")
        )
        assertEquals("tg://user?id=123", normalizeTelegramUrl("tg://user?id=123"))
    }

    @Test
    fun normalizesSingleColonUserLink() {
        assertEquals("tg://user?id=123", normalizeTelegramUrl("tg:user?id=123"))
    }

    @Test
    fun normalizesExcessSlashes() {
        assertEquals("tg://resolve?domain=x", normalizeTelegramUrl("tg:///resolve?domain=x"))
    }

    @Test
    fun preservesQueryEncoding() {
        val encoded = "tg:resolve?domain=x&start=a%2Bb%3Dc%26d"
        assertEquals("tg://resolve?domain=x&start=a%2Bb%3Dc%26d", normalizeTelegramUrl(encoded))
    }

    @Test
    fun ignoresHttpOtherSchemesAndBareScheme() {
        assertNull(normalizeTelegramUrl("https://t.me/some_bot?start=tg_1"))
        assertNull(normalizeTelegramUrl("market://details?id=org.telegram.messenger"))
        assertNull(normalizeTelegramUrl("intent://resolve#Intent;scheme=tg;end"))
        assertNull(normalizeTelegramUrl("t.me/some_bot"))
        assertNull(normalizeTelegramUrl("tg:"))
        assertNull(normalizeTelegramUrl("tg://"))
        assertNull(normalizeTelegramUrl(""))
    }

    @Test
    fun spotsTelegramLoginLandingPage() {
        assertTrue(isTelegramWebUrl("https://t.me/relampac_bot?start=tg_tjJWrv9ZFPdz"))
        assertTrue(isTelegramWebUrl("https://t.me/relampac_bot?start=qr_1"))
        assertTrue(isTelegramWebUrl("http://telegram.me/bot?start=tg_1"))
        assertFalse(isTelegramWebUrl("https://t.me/some_channel"))
        assertFalse(isTelegramWebUrl("https://t.me/some_channel?start=other"))
        assertFalse(isTelegramWebUrl("https://example.com/bot?start=tg_1"))
        assertFalse(isTelegramWebUrl("tg://resolve?domain=relampac_bot&start=tg_1"))
        assertFalse(isTelegramWebUrl(""))
    }
}
