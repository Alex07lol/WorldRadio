package `in`.radioindia.smartplayer

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import `in`.radioindia.smartplayer.ui.GlobeCoordinate
import `in`.radioindia.smartplayer.ui.GlobeGeometry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GlobeAssetInstrumentedTest {
    @Test fun offlineBoundariesContainRealCountriesAndSupportSelection() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val countries = context.assets.open("world_countries.json").bufferedReader().use {
            GlobeGeometry.parse(it.readText())
        }
        assertTrue(countries.size >= 200)
        assertEquals("IN", GlobeGeometry.countryAt(countries, GlobeCoordinate(28.6, 77.2))?.code)
        assertEquals("US", GlobeGeometry.countryAt(countries, GlobeCoordinate(40.0, -100.0))?.code)
    }
}
