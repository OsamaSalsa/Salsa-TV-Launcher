package ps.salsa.tvlauncher

import android.view.KeyEvent
import ps.salsa.tvlauncher.data.model.IptvChannel
import ps.salsa.tvlauncher.ui.iptv.extractRemoteDigitChar
import ps.salsa.tvlauncher.ui.iptv.isRemoteBackspaceKey
import ps.salsa.tvlauncher.ui.iptv.isRemoteConfirmKey
import ps.salsa.tvlauncher.ui.iptv.resolveNumericChannelTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelZappingTest {

    private fun ch(id: Long, name: String) = IptvChannel(
        id = id,
        name = name,
        streamUrl = "https://example.com/$id.m3u8"
    )

    @Test
    fun `extractRemoteDigitChar maps standard and numpad digits`() {
        assertEquals('0', extractRemoteDigitChar(KeyEvent.KEYCODE_0))
        assertEquals('5', extractRemoteDigitChar(KeyEvent.KEYCODE_5))
        assertEquals('9', extractRemoteDigitChar(KeyEvent.KEYCODE_NUMPAD_9))
        assertNull(extractRemoteDigitChar(KeyEvent.KEYCODE_DPAD_UP))
    }

    @Test
    fun `key helpers detect confirm and backspace keys`() {
        assertTrue(isRemoteConfirmKey(KeyEvent.KEYCODE_DPAD_CENTER))
        assertTrue(isRemoteConfirmKey(KeyEvent.KEYCODE_ENTER))
        assertTrue(isRemoteConfirmKey(KeyEvent.KEYCODE_NUMPAD_ENTER))
        assertFalse(isRemoteConfirmKey(KeyEvent.KEYCODE_BACK))

        assertTrue(isRemoteBackspaceKey(KeyEvent.KEYCODE_DEL))
        assertTrue(isRemoteBackspaceKey(KeyEvent.KEYCODE_CLEAR))
        assertFalse(isRemoteBackspaceKey(KeyEvent.KEYCODE_0))
    }

    @Test
    fun `resolveNumericChannelTarget selects 1-based channel and supports leading zeros`() {
        val list = listOf(ch(1, "News"), ch(2, "Sports"), ch(3, "Kids"))

        val first = resolveNumericChannelTarget("1", list)
        assertNotNull(first)
        assertEquals(1L, first?.channel?.id)
        assertFalse(first!!.matchedFromFallback)

        val padded = resolveNumericChannelTarget("03", list)
        assertEquals(3L, padded?.channel?.id)

        val zero = resolveNumericChannelTarget("0", list)
        assertNull(zero?.channel)

        val outOfRange = resolveNumericChannelTarget("99", list)
        assertNull(outOfRange?.channel)
        assertEquals(3, outOfRange?.totalAvailable)
    }

    @Test
    fun `resolveNumericChannelTarget prioritizes favorites on Home and falls back to all channels`() {
        val favs = listOf(ch(10, "Fav 1"), ch(20, "Fav 2"))
        val all = listOf(ch(1, "All 1"), ch(2, "All 2"), ch(3, "All 3"), ch(4, "All 4"))

        val hitFav = resolveNumericChannelTarget("2", favs, all)
        assertEquals(20L, hitFav?.channel?.id)
        assertFalse(hitFav!!.matchedFromFallback)

        val hitAll = resolveNumericChannelTarget("4", favs, all)
        assertEquals(4L, hitAll?.channel?.id)
        assertTrue(hitAll!!.matchedFromFallback)
        assertEquals(4, hitAll.totalAvailable)
    }
}
