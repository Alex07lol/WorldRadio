package `in`.radioindia.smartplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamSourcesTest {
    @Test
    fun ordersKnownBitratesWithoutGuessingUnknownUrls() {
        val unknown = "https://radio.example/stream"
        val low = "https://radio.example/live-64kbps.mp3"
        val high = "https://radio.example/live-192kbps.mp3"
        assertEquals(listOf(unknown, low, high), orderedStreamSources(listOf(unknown, low, high), StreamQuality.AUTO))
        assertEquals(listOf(low, high, unknown), orderedStreamSources(listOf(unknown, low, high), StreamQuality.DATA_SAVER))
        assertEquals(listOf(high, low, unknown), orderedStreamSources(listOf(unknown, low, high), StreamQuality.HIGH))
        assertEquals(null, streamBitrateHint(unknown))
    }

    @Test
    fun acceptsOnlyHttpsBackupSources() {
        assertTrue(isStreamSourceUrl("https://radio.example/live"))
        assertFalse(isStreamSourceUrl("http://radio.example/live"))
        assertFalse(isStreamSourceUrl("https://"))
    }
}
