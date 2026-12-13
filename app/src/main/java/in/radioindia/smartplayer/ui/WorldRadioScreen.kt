package `in`.radioindia.smartplayer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.radioindia.smartplayer.WorldCountry
import `in`.radioindia.smartplayer.WorldRadioCatalog
import `in`.radioindia.smartplayer.WorldStation
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun WorldRadioScreen(
    modifier: Modifier = Modifier,
    onPlay: (WorldStation) -> Unit
) {
    var countries by remember { mutableStateOf<List<WorldCountry>>(emptyList()) }
    var mapStations by remember { mutableStateOf<List<WorldStation>>(emptyList()) }
    var countryStations by remember { mutableStateOf<List<WorldStation>>(emptyList()) }
    var countryOffset by remember { mutableIntStateOf(0) }
    var hasMoreStations by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var reload by remember { mutableIntStateOf(0) }
    var countryReload by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(reload) {
        loading = true
        error = ""
        runCatching {
            countries = WorldRadioCatalog.countries()
            mapStations = WorldRadioCatalog.globeStations()
        }.onFailure { error = "Could not load world stations. Check your connection and retry." }
        loading = false
    }
    LaunchedEffect(selectedCountry, countryReload) {
        if (selectedCountry.isBlank()) return@LaunchedEffect
        loading = true
        error = ""
        countryStations = emptyList()
        countryOffset = 0
        hasMoreStations = false
        loadingMore = false
        runCatching {
            val page = WorldRadioCatalog.countryStations(selectedCountry)
            countryStations = page.stations
            hasMoreStations = page.hasMore
            countryOffset = 150
        }
            .onFailure { error = "Could not load stations for this country." }
        loading = false
    }

    val countryName = countries.firstOrNull { it.code == selectedCountry }?.name ?: selectedCountry
    val visibleCountries = remember(countries, search) {
        countries.filter { it.name.contains(search.trim(), true) || it.code.contains(search.trim(), true) }
    }
    val visibleStations = remember(countryStations, search) {
        countryStations.filter { it.name.contains(search.trim(), true) }
    }
    val globeHeight = minOf(240.dp, (LocalConfiguration.current.screenHeightDp * 0.28f).dp)

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = StudioSpacing.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Explore the world", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Spin the globe or choose a country · Radio Browser",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selectedCountry.isNotBlank()) {
                IconButton(onClick = { selectedCountry = ""; search = "" }) {
                    Icon(StudioIcons.Close, contentDescription = "Show all countries")
                }
            }
        }
        WorldGlobe(
            stations = mapStations,
            selectedCountry = selectedCountry,
            onSelectCountry = { selectedCountry = it; search = "" },
            modifier = Modifier.fillMaxWidth().height(globeHeight)
        )
        Text(
            if (selectedCountry.isBlank()) "Tap a station dot to explore its country"
            else "Popular stations in $countryName",
            style = MaterialTheme.typography.titleSmall
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            label = { Text(if (selectedCountry.isBlank()) "Search countries" else "Search loaded stations") },
            leadingIcon = { Icon(StudioIcons.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (loading) {
            Box(Modifier.fillMaxWidth().height(60.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp))
            }
        }
        if (error.isNotBlank()) {
            Text(error, color = MaterialTheme.colorScheme.error)
            Button(onClick = {
                if (selectedCountry.isBlank()) reload++ else countryReload++
            }) { Text("Retry") }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (selectedCountry.isBlank()) {
                items(visibleCountries, key = { it.code }) { country ->
                    Surface(
                        shape = StudioRadii.cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedCountry = country.code
                            search = ""
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(country.name, modifier = Modifier.weight(1f))
                            Text("${country.stationCount}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                if (!loading && error.isBlank() && visibleStations.isEmpty()) {
                    item(key = "world_empty_stations") {
                        Text("No stations found here. Try another country or search term.")
                    }
                }
                items(visibleStations, key = { it.uuid }) { station ->
                    Surface(
                        shape = StudioRadii.cardShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().clickable { onPlay(station) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StudioStationArtwork(station.artworkUrl, null, 48.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(station.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    listOf(station.codec, station.bitrate.takeIf { it > 0 }?.let { "$it kbps" }.orEmpty())
                                        .filter { it.isNotBlank() }.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(StudioIcons.PlayArrow, contentDescription = "Play ${station.name}")
                        }
                    }
                }
                if (hasMoreStations && search.isBlank()) {
                    item(key = "load_more_world_stations") {
                        Button(
                            enabled = !loadingMore,
                            onClick = {
                                loadingMore = true
                                error = ""
                                val requestedCountry = selectedCountry
                                val requestedOffset = countryOffset
                                scope.launch {
                                    runCatching {
                                        WorldRadioCatalog.countryStations(requestedCountry, requestedOffset)
                                    }.onSuccess { page ->
                                        if (selectedCountry == requestedCountry) {
                                            countryStations = (countryStations + page.stations).distinctBy { it.uuid }
                                            hasMoreStations = page.hasMore
                                            countryOffset = requestedOffset + 150
                                        }
                                    }.onFailure { error = "Could not load more stations. Try again." }
                                    loadingMore = false
                                }
                            }
                        ) { Text(if (loadingMore) "Loading…" else "Load more stations") }
                    }
                }
            }
        }
    }
}

private fun projectPoint(lat: Double, lon: Double, centerLon: Float, width: Float, height: Float): Offset? {
    val latitude = lat * PI / 180.0
    val delta = (lon - centerLon) * PI / 180.0
    val centerLat = 12.0 * PI / 180.0
    val depth = sin(centerLat) * sin(latitude) + cos(centerLat) * cos(latitude) * cos(delta)
    if (depth <= 0.0) return null
    val radius = min(width, height) * 0.46f
    return Offset(
        width / 2f + (radius.toDouble() * cos(latitude) * sin(delta)).toFloat(),
        height / 2f - (radius.toDouble() * (cos(centerLat) * sin(latitude) - sin(centerLat) * cos(latitude) * cos(delta))).toFloat()
    )
}

@Composable
private fun WorldGlobe(
    stations: List<WorldStation>,
    selectedCountry: String,
    onSelectCountry: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var centerLon by remember { mutableFloatStateOf(75f) }
    Canvas(
        modifier = modifier
            .semantics {
                contentDescription = "World radio globe. Drag to rotate or tap a station dot to explore its country."
            }
            .pointerInput(Unit) {
                detectDragGestures { change, drag ->
                    change.consume()
                    centerLon -= drag.x / size.width * 180f
                }
            }
            .pointerInput(stations) {
                detectTapGestures { tap ->
                    val nearest = stations.asSequence().mapNotNull { station ->
                        val point = projectPoint(
                            station.latitude ?: return@mapNotNull null,
                            station.longitude ?: return@mapNotNull null,
                            centerLon, size.width.toFloat(), size.height.toFloat()
                        ) ?: return@mapNotNull null
                        val distance = (point - tap).getDistance()
                        if (distance < 28.dp.toPx()) station to distance else null
                    }.minByOrNull { it.second }
                    nearest?.let { onSelectCountry(it.first.countryCode) }
                }
            }
    ) {
        val radius = min(size.width, size.height) * 0.46f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF245268), Color(0xFF102D3E), Color(0xFF071820)), center, radius),
            radius = radius,
            center = center
        )
        for (latitude in -60..60 step 30) {
            for (longitude in -180..177 step 3) {
                val a = projectPoint(latitude.toDouble(), longitude.toDouble(), centerLon, size.width, size.height)
                val b = projectPoint(latitude.toDouble(), (longitude + 3).toDouble(), centerLon, size.width, size.height)
                if (a != null && b != null) drawLine(Color.White.copy(alpha = 0.10f), a, b, 1f)
            }
        }
        for (longitude in -180..150 step 30) {
            for (latitude in -90..87 step 3) {
                val a = projectPoint(latitude.toDouble(), longitude.toDouble(), centerLon, size.width, size.height)
                val b = projectPoint((latitude + 3).toDouble(), longitude.toDouble(), centerLon, size.width, size.height)
                if (a != null && b != null) drawLine(Color.White.copy(alpha = 0.10f), a, b, 1f)
            }
        }
        stations.forEach { station ->
            val point = projectPoint(
                station.latitude ?: return@forEach,
                station.longitude ?: return@forEach,
                centerLon, size.width, size.height
            ) ?: return@forEach
            drawCircle(
                color = if (station.countryCode == selectedCountry) Color(0xFFFF7171) else Color(0xFF9EF6A4),
                radius = if (station.countryCode == selectedCountry) 5.dp.toPx() else 3.dp.toPx(),
                center = point
            )
        }
        drawCircle(Color.White.copy(alpha = 0.28f), radius, center, style = Stroke(width = 1.dp.toPx()))
    }
}
