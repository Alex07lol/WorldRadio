package `in`.radioindia.smartplayer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import `in`.radioindia.smartplayer.WorldStation
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val landColors = listOf(
    Color(0xFF39756A), Color(0xFF45836B), Color(0xFF32776D), Color(0xFF4D816E)
)

/** Orthographic globe with offline country polygons, country hit testing and station markers. */
@Composable
internal fun WorldGlobe(
    stations: List<WorldStation>,
    countries: List<CountryGeometry>,
    selectedCountry: String,
    onSelectCountry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var centerLongitude by remember { mutableFloatStateOf(75f) }
    var centerLatitude by remember { mutableFloatStateOf(12f) }
    var zoom by remember { mutableFloatStateOf(1f) }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier.fillMaxSize()
                .semantics {
                    contentDescription = "World globe with country boundaries and radio stations. Drag to rotate, pinch to zoom, or tap a country."
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val radius = min(size.width, size.height) * 0.46f * zoom
                        if (radius > 0f) {
                            centerLongitude = GlobeGeometry.normalizeLongitude(
                                centerLongitude - pan.x / radius * 75.0
                            ).toFloat()
                            centerLatitude = (centerLatitude + pan.y / radius * 75f)
                                .coerceIn(-85f, 85f)
                        }
                        zoom = (zoom * zoomChange).coerceIn(1f, 5f)
                    }
                }
                .pointerInput(stations, countries) {
                    detectTapGestures(
                        onDoubleTap = { zoom = (zoom * 1.6f).coerceAtMost(5f) },
                        onTap = { tap ->
                            val radius = min(size.width, size.height) * 0.46f * zoom
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val nearest = stations.asSequence().mapNotNull { station ->
                                val latitude = station.latitude ?: return@mapNotNull null
                                val longitude = station.longitude ?: return@mapNotNull null
                                val projected = GlobeGeometry.project(
                                    GlobeCoordinate(latitude, longitude),
                                    centerLatitude.toDouble(), centerLongitude.toDouble()
                                )
                                if (!projected.visible) return@mapNotNull null
                                val point = projected.toOffset(center, radius)
                                val distance = (point - tap).getDistance()
                                if (distance <= 20.dp.toPx()) station to distance else null
                            }.minByOrNull { it.second }
                            if (nearest != null) {
                                onSelectCountry(nearest.first.countryCode)
                            } else if (radius > 0f) {
                                val coordinate = GlobeGeometry.unproject(
                                    (tap.x - center.x).toDouble() / radius,
                                    (center.y - tap.y).toDouble() / radius,
                                    centerLatitude.toDouble(), centerLongitude.toDouble()
                                )
                                coordinate?.let { GlobeGeometry.countryAt(countries, it) }
                                    ?.let { onSelectCountry(it.code) }
                            }
                        }
                    )
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = min(size.width, size.height) * 0.46f * zoom
            val globeClip = Path().apply {
                addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF285D72), Color(0xFF143C55), Color(0xFF071F34)),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
            clipPath(globeClip) {
                countries.forEach { country ->
                    val path = countryPath(
                        country, centerLatitude.toDouble(), centerLongitude.toDouble(), center, radius
                    )
                    val color = if (country.code == selectedCountry) Color(0xFFFFB96D)
                        else landColors[(country.code.hashCode() and Int.MAX_VALUE) % landColors.size]
                    drawPath(path, color)
                    drawPath(path, Color(0xFFA5D3B1).copy(alpha = 0.55f), style = Stroke(width = 0.7.dp.toPx()))
                }
                stations.forEach { station ->
                    val latitude = station.latitude ?: return@forEach
                    val longitude = station.longitude ?: return@forEach
                    val point = GlobeGeometry.project(
                        GlobeCoordinate(latitude, longitude),
                        centerLatitude.toDouble(), centerLongitude.toDouble()
                    )
                    if (point.visible) {
                        drawCircle(
                            color = if (station.countryCode == selectedCountry) Color(0xFFFF7171)
                                else Color(0xFFB8FFA7),
                            radius = if (station.countryCode == selectedCountry) 4.5.dp.toPx()
                                else 2.4.dp.toPx(),
                            center = point.toOffset(center, radius)
                        )
                    }
                }
            }
            drawCircle(
                Color.White.copy(alpha = 0.4f), radius, center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Surface(
            shape = StudioRadii.cardShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onClick = { zoom = (zoom * 1.4f).coerceAtMost(5f) }, modifier = Modifier.size(48.dp)) {
                    Text("+", style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = { zoom = (zoom / 1.4f).coerceAtLeast(1f) }, modifier = Modifier.size(48.dp)) {
                    Text("−", style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = {
                    zoom = 1f
                    centerLatitude = 12f
                    centerLongitude = 75f
                }) {
                    Text("Reset", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

private fun GlobePoint.toOffset(center: Offset, radius: Float): Offset =
    Offset(center.x + x.toFloat() * radius, center.y - y.toFloat() * radius)

private fun countryPath(
    country: CountryGeometry,
    centerLatitude: Double,
    centerLongitude: Double,
    center: Offset,
    radius: Float
): Path = Path().apply {
    fillType = PathFillType.EvenOdd
    country.polygons.forEach { polygon ->
        polygon.forEach { ring ->
            addClippedRing(this, ring, centerLatitude, centerLongitude, center, radius)
        }
    }
}

private fun addClippedRing(
    path: Path,
    ring: List<GlobeCoordinate>,
    centerLatitude: Double,
    centerLongitude: Double,
    center: Offset,
    radius: Float
) {
    val points = if (ring.size > 1 && ring.first() == ring.last()) ring.dropLast(1) else ring
    if (points.size < 3) return
    val projected = points.map { GlobeGeometry.project(it, centerLatitude, centerLongitude) }
    if (projected.all { it.visible }) {
        projected.forEachIndexed { index, point ->
            val offset = point.toOffset(center, radius)
            if (index == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
        }
        path.close()
        return
    }
    val firstHidden = projected.indexOfFirst { !it.visible }
    if (projected.none { it.visible }) return
    var entry: GlobePoint? = null
    for (step in 1..points.size) {
        val previous = (firstHidden + step - 1) % points.size
        val current = (firstHidden + step) % points.size
        val previousPoint = projected[previous]
        val currentPoint = projected[current]
        when {
            !previousPoint.visible && currentPoint.visible -> {
                val intersection = GlobeGeometry.horizonIntersection(
                    points[previous], points[current], centerLatitude, centerLongitude
                )
                entry = intersection
                val start = intersection.toOffset(center, radius)
                val next = currentPoint.toOffset(center, radius)
                path.moveTo(start.x, start.y)
                path.lineTo(next.x, next.y)
            }
            previousPoint.visible && currentPoint.visible -> {
                val next = currentPoint.toOffset(center, radius)
                path.lineTo(next.x, next.y)
            }
            previousPoint.visible && !currentPoint.visible -> {
                val exit = GlobeGeometry.horizonIntersection(
                    points[previous], points[current], centerLatitude, centerLongitude
                )
                val end = exit.toOffset(center, radius)
                path.lineTo(end.x, end.y)
                entry?.let { appendHorizonArc(path, exit, it, center, radius) }
                path.close()
                entry = null
            }
        }
    }
}

private fun appendHorizonArc(path: Path, from: GlobePoint, to: GlobePoint, center: Offset, radius: Float) {
    val start = atan2(from.y, from.x)
    val end = atan2(to.y, to.x)
    val delta = ((end - start + 3.0 * PI) % (2.0 * PI)) - PI
    val steps = ceil(abs(delta) / 0.06).toInt().coerceAtLeast(1)
    for (step in 1..steps) {
        val angle = start + delta * step / steps
        path.lineTo(
            center.x + (cos(angle) * radius).toFloat(),
            center.y - (sin(angle) * radius).toFloat()
        )
    }
}
