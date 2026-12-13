package `in`.radioindia.smartplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundPresetsTest {
    @Test fun presetIdsAreStableAndIncludeMusicAndSpeakers() {
        assertEquals(SoundPresets.all.size, SoundPresets.all.map { it.id }.distinct().size)
        assertTrue(SoundPresets.all.all { it.id < -1 && it.gainsDb.size == 5 })
        assertNotNull(SoundPresets.find(-3)) // Pop
        assertNotNull(SoundPresets.find(-4)) // Jazz
        assertNotNull(SoundPresets.find(-10)) // Car speakers
    }

    @Test fun presetsMapToDeviceBandsAndRespectDeviceLimits() {
        val flat = SoundPresets.find(-2)!!
        val pop = SoundPresets.find(-3)!!
        assertEquals(0, SoundPresets.levelAt(flat, 1_000_000, -1500..1500))
        assertEquals(200, SoundPresets.levelAt(pop, 60_000, -1500..1500))
        assertEquals(100, SoundPresets.levelAt(pop, 12_000_000, -1500..1500))
        assertEquals(50, SoundPresets.levelAt(pop, 60_000, -500..50))
    }
}
