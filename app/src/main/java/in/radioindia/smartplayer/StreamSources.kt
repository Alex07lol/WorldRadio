package `in`.radioindia.smartplayer

import java.net.URI

enum class StreamQuality(val label: String) {
    AUTO("Auto"),
    DATA_SAVER("Data saver"),
    HIGH("High quality")
}

/** Only URLs with an explicit bitrate hint can be ranked by quality. */
internal fun streamBitrateHint(url: String): Int? {
    val hint = Regex("(?:^|[/_.-])(32|48|64|96|128|160|192|256|320)(?:k|kbps)(?=$|[/_.?&-])", RegexOption.IGNORE_CASE)
        .find(url)?.groupValues?.get(1)
    return hint?.toIntOrNull()
}

internal fun orderedStreamSources(urls: List<String>, quality: StreamQuality): List<String> {
    val distinct = urls.distinct()
    if (quality == StreamQuality.AUTO) return distinct
    return distinct.withIndex().sortedWith(
        compareBy<IndexedValue<String>> { streamBitrateHint(it.value) == null }
            .thenBy { entry ->
                val bitrate = streamBitrateHint(entry.value) ?: 0
                if (quality == StreamQuality.HIGH) -bitrate else bitrate
            }
            .thenBy { it.index }
    ).map { it.value }
}

internal fun isStreamSourceUrl(url: String): Boolean {
    val parsed = runCatching { URI(url.trim()) }.getOrNull() ?: return false
    return parsed.scheme.equals("https", true) && !parsed.host.isNullOrBlank()
}
