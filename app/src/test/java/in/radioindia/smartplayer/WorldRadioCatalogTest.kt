package `in`.radioindia.smartplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorldRadioCatalogTest {
    @Test
    fun parsesCountriesAndGeolocatedStations() {
        val countries = WorldRadioCatalog.parseCountries("""[
            {"name":"IN","stationcount":42},
            {"name":"US","stationcount":12},
            {"name":"XX","stationcount":0}
        ]""")
        assertEquals(setOf("IN", "US"), countries.map { it.code }.toSet())

        val stations = WorldRadioCatalog.parseStations("""[
            {"stationuuid":"one","name":"World FM","url_resolved":"https://example.org/live",
             "countrycode":"IN","geo_lat":12.9,"geo_long":77.6,"codec":"AAC","bitrate":128},
            {"stationuuid":"two","name":"Elsewhere","url":"http://example.org/radio",
             "countrycode":"US","codec":"MP3"},
            {"stationuuid":"bad","name":"No stream","countrycode":"IN"}
        ]""")
        assertEquals(2, stations.size)
        assertEquals(77.6, stations.first().longitude!!, 0.001)
        assertNull(stations[1].latitude)
    }
}
