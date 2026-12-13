package `in`.radioindia.smartplayer.ui

import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal data class GlobeCoordinate(val latitude: Double, val longitude: Double)
internal data class GlobePoint(val x: Double, val y: Double, val depth: Double) {
    val visible: Boolean get() = depth >= 0.0
}

internal data class CountryGeometry(
    val code: String,
    val name: String,
    val polygons: List<List<List<GlobeCoordinate>>>
)

internal object GlobeGeometry {
    fun parse(json: String): List<CountryGeometry> {
        val countries = JSONArray(json)
        return (0 until countries.length()).map { countryIndex ->
            val country = countries.getJSONObject(countryIndex)
            val polygonsJson = country.getJSONArray("polygons")
            val polygons = (0 until polygonsJson.length()).map { polygonIndex ->
                val rings = polygonsJson.getJSONArray(polygonIndex)
                (0 until rings.length()).map { ringIndex ->
                    val points = rings.getJSONArray(ringIndex)
                    (0 until points.length()).map { pointIndex ->
                        val point = points.getJSONArray(pointIndex)
                        GlobeCoordinate(point.getDouble(1), point.getDouble(0))
                    }
                }
            }
            CountryGeometry(country.optString("code"), country.getString("name"), polygons)
        }
    }

    fun project(coordinate: GlobeCoordinate, centerLatitude: Double, centerLongitude: Double): GlobePoint {
        val latitude = Math.toRadians(coordinate.latitude)
        val delta = Math.toRadians(coordinate.longitude - centerLongitude)
        val center = Math.toRadians(centerLatitude)
        val cosLatitude = cos(latitude)
        val cosCenter = cos(center)
        val sinCenter = sin(center)
        val cosDelta = cos(delta)
        return GlobePoint(
            x = cosLatitude * sin(delta),
            y = cosCenter * sin(latitude) - sinCenter * cosLatitude * cosDelta,
            depth = sinCenter * sin(latitude) + cosCenter * cosLatitude * cosDelta
        )
    }

    fun unproject(x: Double, y: Double, centerLatitude: Double, centerLongitude: Double): GlobeCoordinate? {
        val radius = sqrt(x * x + y * y)
        if (radius > 1.0) return null
        if (radius < 1e-9) return GlobeCoordinate(centerLatitude, normalizeLongitude(centerLongitude))
        val arc = asin(radius)
        val center = Math.toRadians(centerLatitude)
        val latitude = asin(cos(arc) * sin(center) + y * sin(arc) * cos(center) / radius)
        val longitude = Math.toRadians(centerLongitude) + atan2(
            x * sin(arc),
            radius * cos(center) * cos(arc) - y * sin(center) * sin(arc)
        )
        return GlobeCoordinate(Math.toDegrees(latitude), normalizeLongitude(Math.toDegrees(longitude)))
    }

    fun horizonIntersection(
        start: GlobeCoordinate,
        end: GlobeCoordinate,
        centerLatitude: Double,
        centerLongitude: Double
    ): GlobePoint {
        val startVisible = project(start, centerLatitude, centerLongitude).visible
        val deltaLongitude = normalizeLongitude(end.longitude - start.longitude)
        var low = 0.0
        var high = 1.0
        repeat(18) {
            val middle = (low + high) / 2.0
            val coordinate = GlobeCoordinate(
                start.latitude + (end.latitude - start.latitude) * middle,
                start.longitude + deltaLongitude * middle
            )
            if (project(coordinate, centerLatitude, centerLongitude).visible == startVisible) low = middle
            else high = middle
        }
        val coordinate = GlobeCoordinate(
            start.latitude + (end.latitude - start.latitude) * (low + high) / 2.0,
            start.longitude + deltaLongitude * (low + high) / 2.0
        )
        return project(coordinate, centerLatitude, centerLongitude)
    }

    fun countryAt(countries: List<CountryGeometry>, coordinate: GlobeCoordinate): CountryGeometry? =
        countries.firstOrNull { country ->
            country.code.isNotBlank() && country.polygons.any { polygon ->
                polygon.isNotEmpty() && contains(polygon.first(), coordinate) &&
                    polygon.drop(1).none { contains(it, coordinate) }
            }
        }

    private fun contains(ring: List<GlobeCoordinate>, point: GlobeCoordinate): Boolean {
        if (ring.size < 4) return false
        var inside = false
        var previous = ring.last()
        var previousLongitude = normalizeLongitude(previous.longitude - point.longitude)
        for (current in ring) {
            // Unwrap each edge from its predecessor. Normalizing every vertex relative
            // to the touch point creates a false edge through the map at the date line.
            val currentLongitude = previousLongitude +
                normalizeLongitude(current.longitude - previous.longitude)
            if ((previous.latitude > point.latitude) != (current.latitude > point.latitude)) {
                val crossing = previousLongitude +
                    (currentLongitude - previousLongitude) *
                    (point.latitude - previous.latitude) / (current.latitude - previous.latitude)
                if (crossing > 0.0) inside = !inside
            }
            previous = current
            previousLongitude = currentLongitude
        }
        return inside
    }

    fun normalizeLongitude(longitude: Double): Double = ((longitude + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
}
