package `in`.radioindia.smartplayer

import org.junit.Assert.assertEquals
import org.junit.Test

class StationListMergeTest {
    @Test
    fun sameTitleDifferentPagesRemainDistinct() {
        val stations = listOf(
            WebStation("AIR FM", "https://example.com/one", "", "radioindia"),
            WebStation("AIR FM", "https://example.com/two", "", "radioindia"),
            WebStation("AIR FM", "https://example.com/one", "https://example.com/art.png", "radioindia")
        )

        val merged = mergeStationsPreservingSource(stations)

        assertEquals(2, merged.size)
        assertEquals(setOf("https://example.com/one", "https://example.com/two"), merged.map { it.pageUrl }.toSet())
        assertEquals("https://example.com/art.png", merged.first { it.pageUrl.endsWith("/one") }.artworkUrl)
    }
}
