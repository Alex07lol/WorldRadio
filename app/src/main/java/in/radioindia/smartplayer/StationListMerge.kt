package `in`.radioindia.smartplayer

import java.util.Locale

/** Merge repeat listings of one page without hiding stations that share a name. */
internal fun mergeStationsPreservingSource(stations: List<WebStation>): List<WebStation> =
    stations
        .groupBy { station -> station.sourceId to station.pageUrl }
        .values
        .map { group -> group.firstOrNull { it.artworkUrl.isNotBlank() } ?: group.first() }
        .sortedBy { it.title.lowercase(Locale.ROOT) }
