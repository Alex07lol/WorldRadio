package `in`.radioindia.smartplayer

import kotlin.math.ln
import kotlin.math.roundToInt

/** Stable preset IDs below -1 leave existing device preset indexes intact. */
data class SoundPreset(
    val id: Int,
    val name: String,
    val category: String,
    val gainsDb: List<Float>
)

object SoundPresets {
    private val anchorHz = listOf(60f, 250f, 1_000f, 4_000f, 12_000f)

    val all = listOf(
        SoundPreset(-2, "Flat", "Music", listOf(0f, 0f, 0f, 0f, 0f)),
        SoundPreset(-3, "Pop", "Music", listOf(2f, 0f, 0f, 2f, 1f)),
        SoundPreset(-4, "Jazz", "Music", listOf(1f, 1f, 0f, 1f, 2f)),
        SoundPreset(-5, "Rock", "Music", listOf(3f, 1f, -1f, 2f, 3f)),
        SoundPreset(-6, "Classical", "Music", listOf(0f, 0f, 0f, 1f, 2f)),
        SoundPreset(-7, "Electronic", "Music", listOf(3f, 1f, -1f, 1f, 3f)),
        SoundPreset(-8, "Vocals", "Music", listOf(-1f, 0f, 2f, 2f, 0f)),
        SoundPreset(-9, "Headphones", "Speakers", listOf(-1f, 0f, 0f, 1f, 1f)),
        SoundPreset(-10, "Car speakers", "Speakers", listOf(1f, 1f, 0f, 1f, 2f)),
        SoundPreset(-11, "Small speakers", "Speakers", listOf(0f, 1f, 1f, 2f, 2f)),
        SoundPreset(-12, "Home speakers", "Speakers", listOf(1f, 0f, 0f, 0f, 1f)),
        SoundPreset(-13, "Bluetooth speaker", "Speakers", listOf(0f, 1f, 0f, 1f, 2f))
    )

    fun find(id: Int): SoundPreset? = all.firstOrNull { it.id == id }

    /** Android frequencies are milli-hertz and levels are milli-bels. */
    fun levelAt(preset: SoundPreset, frequencyMilliHz: Int, range: IntRange): Int {
        val frequency = (frequencyMilliHz / 1_000f).coerceAtLeast(1f)
        val upper = anchorHz.indexOfFirst { it >= frequency }
        val gain = when {
            upper == 0 -> preset.gainsDb.first()
            upper < 0 -> preset.gainsDb.last()
            else -> {
                val lower = upper - 1
                val fraction = (ln(frequency) - ln(anchorHz[lower])) /
                    (ln(anchorHz[upper]) - ln(anchorHz[lower]))
                preset.gainsDb[lower] + fraction * (preset.gainsDb[upper] - preset.gainsDb[lower])
            }
        }
        return (gain * 100f).roundToInt().coerceIn(range)
    }
}
