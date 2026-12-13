package `in`.radioindia.smartplayer.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Dark music player design tokens with high contrast text and a live red accent.
 */
object StudioColors {
    val StudioCanvas = Color(0xFF090909)
    val StudioSurface = Color(0xFF101010)
    val StudioSurfaceLow = Color(0xFF161616)
    val StudioSurfaceContainer = Color(0xFF1B1B1B)
    val StudioSurfaceHigh = Color(0xFF252525)
    val StudioSurfaceHighest = Color(0xFF303030)

    // Warm Alabaster (Light Canvas)
    val StudioPaper = Color(0xFFFAF7F2)
    val LightSurfaceLow = Color(0xFFF5EFE7)
    val LightSurfaceContainer = Color(0xFFF2ECE3)
    val LightSurfaceHigh = Color(0xFFE8DFD3)
    val LightSurfaceHighest = Color(0xFFDDD2C3)

    // Accent tokens shared with the light option and playback indicators.
    val BroadcastAmber = Color(0xFFFF4545)
    val BroadcastCopper = Color(0xFFA14203)
    val SignalTeal = Color(0xFF2DD4BF)
    val SignalTealDeep = Color(0xFF0D6E66)
    val StudioCoral = Color(0xFFFB923C)
    val StudioCoralDeep = Color(0xFFB84514)
    val ErrorSignal = Color(0xFFFB7185)
    val ErrorSignalDeep = Color(0xFFBE123C)
}

val StudioDarkScheme: ColorScheme = darkColorScheme(
    primary = StudioColors.BroadcastAmber,
    onPrimary = Color(0xFF210000),
    primaryContainer = Color(0xFF571A1A),
    onPrimaryContainer = Color(0xFFFFDADA),
    secondary = Color(0xFFE4E4E4),
    onSecondary = Color(0xFF171717),
    secondaryContainer = Color(0xFF353535),
    onSecondaryContainer = Color(0xFFF5F5F5),
    tertiary = Color(0xFFFF8D79),
    onTertiary = Color(0xFF360B00),
    tertiaryContainer = Color(0xFF622315),
    onTertiaryContainer = Color(0xFFFFDAD2),
    error = StudioColors.ErrorSignal,
    onError = Color(0xFF2D0610),
    errorContainer = Color(0xFF521020),
    onErrorContainer = Color(0xFFFFE4E6),
    background = StudioColors.StudioCanvas,
    onBackground = Color(0xFFF7F7F7),
    surface = StudioColors.StudioSurface,
    onSurface = Color(0xFFF7F7F7),
    surfaceVariant = StudioColors.StudioSurfaceHigh,
    onSurfaceVariant = Color(0xFFB9B9B9),
    surfaceContainerLowest = Color(0xFF080808),
    surfaceContainerLow = StudioColors.StudioSurfaceLow,
    surfaceContainer = StudioColors.StudioSurfaceContainer,
    surfaceContainerHigh = StudioColors.StudioSurfaceHigh,
    surfaceContainerHighest = StudioColors.StudioSurfaceHighest,
    outline = Color(0xFF888888),
    outlineVariant = Color(0xFF373737)
)

val StudioLightScheme: ColorScheme = lightColorScheme(
    primary = StudioColors.BroadcastCopper,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDE8CC),
    onPrimaryContainer = Color(0xFF431800),
    secondary = StudioColors.SignalTealDeep,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCF2EC),
    onSecondaryContainer = Color(0xFF032C28),
    tertiary = StudioColors.StudioCoralDeep,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE6D8),
    onTertiaryContainer = Color(0xFF431300),
    error = StudioColors.ErrorSignalDeep,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE4E9),
    onErrorContainer = Color(0xFF4C0519),
    background = StudioColors.StudioPaper,
    onBackground = Color(0xFF1B1714),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1714),
    surfaceVariant = StudioColors.LightSurfaceHigh,
    onSurfaceVariant = Color(0xFF574E46),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = StudioColors.LightSurfaceLow,
    surfaceContainer = StudioColors.LightSurfaceContainer,
    surfaceContainerHigh = StudioColors.LightSurfaceHigh,
    surfaceContainerHighest = StudioColors.LightSurfaceHighest,
    outline = Color(0xFF766B60),
    outlineVariant = Color(0xFFD2C7B9)
)

val StudioTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = "tnum"
    )
)

fun TextStyle.withTabularNumerals(): TextStyle = copy(fontFeatureSettings = "tnum")

object StudioSpacing {
    val screenHorizontal: Dp = 16.dp
    val sectionGap: Dp = 20.dp
    val cardPadding: Dp = 16.dp
    val cardPaddingCompact: Dp = 12.dp
    val itemGap: Dp = 12.dp
    val tightGap: Dp = 8.dp
    val minTouchTarget: Dp = 48.dp
    val maxReadableWidth: Dp = 640.dp
    val maxContentWidth: Dp = 960.dp
}

object StudioRadii {
    val sheet: Dp = 28.dp
    val card: Dp = 16.dp
    val innerBlock: Dp = 14.dp
    val thumbnail: Dp = 10.dp
    val pill: Dp = 24.dp

    val sheetShape = RoundedCornerShape(topStart = sheet, topEnd = sheet)
    val cardShape = RoundedCornerShape(card)
    val innerBlockShape = RoundedCornerShape(innerBlock)
    val thumbnailShape = RoundedCornerShape(thumbnail)
    val pillShape = RoundedCornerShape(pill)
}

val LocalIsDarkTheme = staticCompositionLocalOf { false }

/**
 * Pure neutral translucent 1dp image outline (never tinted) so bright logos on
 * dark surfaces and dark logos on light surfaces hold crisp card edges.
 */
@Composable
fun studioImageOutlineColor(): Color = if (LocalIsDarkTheme.current) {
    Color.White.copy(alpha = 0.10f)
} else {
    Color.Black.copy(alpha = 0.10f)
}

@Composable
fun RadioIndiaStudioTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        ProvideStudioMotion {
            MaterialTheme(
                colorScheme = if (darkTheme) StudioDarkScheme else StudioLightScheme,
                typography = StudioTypography,
                content = content
            )
        }
    }
}
