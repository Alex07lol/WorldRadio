package `in`.radioindia.smartplayer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.util.Locale

data class WorldCountry(val code: String, val name: String, val stationCount: Int)
data class WorldStationPage(val stations: List<WorldStation>, val hasMore: Boolean)

data class WorldStation(
    val uuid: String,
    val name: String,
    val streamUrl: String,
    val artworkUrl: String,
    val countryCode: String,
    val latitude: Double?,
    val longitude: Double?,
    val codec: String,
    val bitrate: Int
)

/** Radio Browser's public catalogue; every request can move to another mirror. */
object WorldRadioCatalog {
    private const val agent = "RadioIndiaSmartPlayer/3.3 (Android radio browser)"
    private val fallbackHosts = listOf(
        "de1.api.radio-browser.info",
        "nl1.api.radio-browser.info",
        "at1.api.radio-browser.info"
    )

    private fun hosts(): List<String> = runCatching {
        InetAddress.getAllByName("all.api.radio-browser.info")
            .mapNotNull { it.canonicalHostName.takeIf { host -> host.endsWith(".api.radio-browser.info") } }
            .distinct()
    }.getOrDefault(emptyList()) + fallbackHosts

    private fun get(path: String): String {
        var lastError: Exception? = null
        for (host in hosts().distinct()) {
            try {
                val connection = (URL("https://$host$path").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 5_000
                    readTimeout = 8_000
                    setRequestProperty("User-Agent", agent)
                }
                try {
                    if (connection.responseCode !in 200..299) error("HTTP ${connection.responseCode}")
                    return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } finally {
                    connection.disconnect()
                }
            } catch (error: Exception) {
                lastError = error
            }
        }
        throw lastError ?: IllegalStateException("No radio catalogue server is available")
    }

    suspend fun countries(): List<WorldCountry> = withContext(Dispatchers.IO) {
        parseCountries(get("/json/countrycodes?hidebroken=true"))
    }

    suspend fun globeStations(): List<WorldStation> = withContext(Dispatchers.IO) {
        parseStations(get("/json/stations/search?has_geo_info=true&hidebroken=true&order=clickcount&reverse=true&limit=1000"))
    }

    suspend fun countryStations(code: String, offset: Int = 0): WorldStationPage = withContext(Dispatchers.IO) {
        require(Regex("[A-Z]{2}").matches(code))
        val body = get("/json/stations/bycountrycodeexact/$code?hidebroken=true&order=clickcount&reverse=true&limit=150&offset=$offset")
        WorldStationPage(parseStations(body), JSONArray(body).length() == 150)
    }

    suspend fun clickedStream(station: WorldStation): String = withContext(Dispatchers.IO) {
        runCatching {
            JSONObject(get("/json/url/${station.uuid}")).optString("url")
        }.getOrNull()?.takeIf { it.startsWith("https://") || it.startsWith("http://") }
            ?: station.streamUrl
    }

    internal fun parseCountries(json: String): List<WorldCountry> {
        val array = JSONArray(json)
        return (0 until array.length()).mapNotNull { index ->
            val row = array.optJSONObject(index) ?: return@mapNotNull null
            val code = row.optString("name").uppercase(Locale.ROOT)
            if (!Regex("[A-Z]{2}").matches(code)) return@mapNotNull null
            val name = Locale("", code).displayCountry.takeIf { it.isNotBlank() && it != code } ?: code
            WorldCountry(code, name, row.optInt("stationcount"))
        }.filter { it.stationCount > 0 }.sortedBy { it.name }
    }

    internal fun parseStations(json: String): List<WorldStation> {
        val array = JSONArray(json)
        return (0 until array.length()).mapNotNull { index ->
            val row = array.optJSONObject(index) ?: return@mapNotNull null
            val uuid = row.optString("stationuuid")
            val name = row.optString("name").trim()
            val resolvedUrl = row.optString("url_resolved").trim()
            val url = resolvedUrl.takeIf { it.startsWith("https://") || it.startsWith("http://") }
                ?: row.optString("url").trim()
            val country = row.optString("countrycode").uppercase(Locale.ROOT)
            if (uuid.isBlank() || name.isBlank() ||
                !(url.startsWith("https://") || url.startsWith("http://")) ||
                !Regex("[A-Z]{2}").matches(country)
            ) return@mapNotNull null
            WorldStation(
                uuid = uuid,
                name = name,
                streamUrl = url,
                artworkUrl = row.optString("favicon").takeIf { it.startsWith("https://") }.orEmpty(),
                countryCode = country,
                latitude = row.optDouble("geo_lat").takeIf { it.isFinite() && it in -90.0..90.0 },
                longitude = row.optDouble("geo_long").takeIf { it.isFinite() && it in -180.0..180.0 },
                codec = row.optString("codec"),
                bitrate = row.optInt("bitrate")
            )
        }.distinctBy { it.uuid }
    }
}
