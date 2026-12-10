package com.lusanstudios.survivalatlas.core

import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Typography
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.Settings

private val ink = Color(0xFF182820)
private val sand = Color(0xFFE9DFC7)
private val paper = Color(0xFFF5F0E4)
private val warmWhite = Color(0xFFF5F2E9)
private val oliveLight = Color(0xFFC9D9AB)
private val Night = darkColorScheme(
    primary = Color(0xFFB8D2AF), onPrimary = Color(0xFF17281D),
    primaryContainer = Color(0xFF314838), onPrimaryContainer = Color(0xFFE2EFDC),
    secondary = Color(0xFFD4C8AB), onSecondary = ink,
    secondaryContainer = Color(0xFF293C32), onSecondaryContainer = warmWhite,
    tertiary = Color(0xFFE4BA72), onTertiary = Color(0xFF342614),
    tertiaryContainer = Color(0xFF382E20), onTertiaryContainer = Color(0xFFF2DBB0),
    background = Color(0xFF15221C), onBackground = warmWhite,
    surface = Color(0xFF20342A), onSurface = warmWhite,
    surfaceVariant = Color(0xFF31483B), onSurfaceVariant = Color(0xFFCAD7CD),
    surfaceBright = Color(0xFF3A5143), surfaceDim = Color(0xFF15221C),
    surfaceContainerLowest = Color(0xFF101B16), surfaceContainerLow = Color(0xFF1B2C23),
    surfaceContainer = Color(0xFF20342A), surfaceContainerHigh = Color(0xFF243B2F),
    surfaceContainerHighest = Color(0xFF2E4638), surfaceTint = Color(0xFFB8D2AF),
    outline = Color(0xFFA3B6A8), outlineVariant = Color(0xFF496252),
    inverseSurface = paper, inverseOnSurface = ink, inversePrimary = Color(0xFF3B532B),
    error = Color(0xFFFFB8AB), onError = Color(0xFF501F1B),
    errorContainer = Color(0xFF552F2C), onErrorContainer = Color(0xFFFFDCD4),
)
// Warm, low-luminance palette for optional night-time reading.
private val FieldNight = darkColorScheme(
    primary = Color(0xFFE1A17D), onPrimary = Color(0xFF27140E),
    primaryContainer = Color(0xFF502A20), onPrimaryContainer = Color(0xFFF2C4A5),
    secondary = Color(0xFFCEA58D), onSecondary = Color(0xFF2C1A13),
    secondaryContainer = Color(0xFF412B22), onSecondaryContainer = Color(0xFFE8BFA5),
    tertiary = Color(0xFFD8B279), onTertiary = Color(0xFF2E210F),
    tertiaryContainer = Color(0xFF49351C), onTertiaryContainer = Color(0xFFF1D1A0),
    background = Color(0xFF100B0A), onBackground = Color(0xFFE1B59B),
    surface = Color(0xFF1B1110), onSurface = Color(0xFFE1B59B),
    surfaceVariant = Color(0xFF34231D), onSurfaceVariant = Color(0xFFD2AA93),
    surfaceBright = Color(0xFF38251F), surfaceDim = Color(0xFF100B0A),
    surfaceContainerLowest = Color(0xFF0C0807), surfaceContainerLow = Color(0xFF170E0C),
    surfaceContainer = Color(0xFF211512), surfaceContainerHigh = Color(0xFF2B1C17),
    surfaceContainerHighest = Color(0xFF35241D), surfaceTint = Color(0xFFE1A17D),
    outline = Color(0xFFA5806D), outlineVariant = Color(0xFF65473B),
    inverseSurface = Color(0xFFE1B59B), inverseOnSurface = Color(0xFF211512),
    inversePrimary = Color(0xFF713B29),
    error = Color(0xFFFF9E91), onError = Color(0xFF410D08),
    errorContainer = Color(0xFF58221B), onErrorContainer = Color(0xFFFFC1B5),
)
private val Day = lightColorScheme(
    primary = Color(0xFF3B532B), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8CB), onPrimaryContainer = Color(0xFF243A1B),
    secondary = Color(0xFF4F5847), onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE7D5), onSecondaryContainer = ink,
    tertiary = Color(0xFF69503A), onTertiary = Color.White,
    tertiaryContainer = sand, onTertiaryContainer = Color(0xFF3B2C1A),
    background = paper, onBackground = ink,
    surface = Color(0xFFFFFAEE), onSurface = ink,
    surfaceVariant = Color(0xFFE2E9D9), onSurfaceVariant = Color(0xFF354439),
    surfaceBright = Color(0xFFFFFBF2), surfaceDim = Color(0xFFD9D6C9),
    surfaceContainerLowest = Color(0xFFFFFDF7), surfaceContainerLow = Color(0xFFF9F5EB),
    surfaceContainer = Color(0xFFF0ECDD), surfaceContainerHigh = Color(0xFFEAE6D6),
    surfaceContainerHighest = Color(0xFFE2E0D0), surfaceTint = Color(0xFF3B532B),
    outline = Color(0xFF64705F), outlineVariant = Color(0xFFBCC7B6),
    inverseSurface = Color(0xFF24362B), inverseOnSurface = warmWhite, inversePrimary = oliveLight,
    error = Color(0xFF9B2E27), onError = Color.White,
    errorContainer = Color(0xFFFFDAD4), onErrorContainer = Color(0xFF671A16),
)
private val editorial = FontFamily.Serif
private val typography = Typography(
    displaySmall = TextStyle(fontFamily = editorial, fontSize = 34.sp, lineHeight = 38.sp),
    headlineMedium = TextStyle(fontFamily = editorial, fontSize = 30.sp, lineHeight = 35.sp),
    headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp),
    titleLarge = TextStyle(fontFamily = editorial, fontSize = 21.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
)
val InstrumentText = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 27.sp, lineHeight = 34.sp)

internal val LocalFieldNight = staticCompositionLocalOf { false }

@Composable
fun AtlasTheme(settings: Settings, content: @Composable () -> Unit) {
    val fieldNight = settings.theme == "Campo nocturno"
    val dark = when (settings.theme) {
        "Oscuro", "Campo nocturno" -> true
        "Claro" -> false
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val density = LocalDensity.current
    val scale = if (settings.textSize == "Grande") 1.2f else 1f
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, (density.fontScale * scale).coerceAtMost(2f)),
        LocalFieldNight provides fieldNight,
    ) {
        MaterialTheme(colorScheme = when { fieldNight -> FieldNight; dark -> Night; else -> Day }, typography = typography, content = content)
    }
}

private val outlines = mapOf(
    "fire" to "12,2 16,9 19,7 21,14 19,20 12,22 5,19 4,13 8,8 9,13 12,2",
    "water" to "12,2 19,12 20,16 17,21 12,22 7,21 4,16 5,12 12,2",
    "knots" to "2,17 8,17 16,7 21,7 22,11 18,16 12,16 6,8 3,8 2,12",
    "shelter" to "2,20 12,4 22,20 2,20 12,4 12,20",
    "navigation" to "6,18 10,10 18,6 14,14 6,18",
    "plants" to "4,20 9,14 18,6|6,18 5,12 9,6 20,4 19,14 14,19 6,18",
    "tracking" to "6,2 8,7|11,2 12,7|16,3 16,8|8,13 12,10 16,13 19,18 16,21 8,21 5,18 8,13",
    "fishing" to "3,12 8,7 15,7 21,12 15,17 8,17 3,12 2,7 2,17 3,12",
    "bushcraft" to "3,21 21,3|8,16 4,10 3,5 9,8 12,12|12,12 19,13 21,15 15,18 9,17",
    "rescue" to "12,22 12,3 21,6 12,10|3,22 21,22",
    "first_aid" to "3,5 21,5 21,20 3,20 3,5|12,8 12,17|8,12 16,12",
    "weather" to "3,16 3,12 7,10 8,6 13,5 17,10 21,11 22,15 19,18 6,18 3,16",
    "equipment" to "4,21 4,9 7,6 17,6 20,9 20,21 4,21|9,6 9,3 15,3 15,6|8,15 16,15",
    "mobility" to "3,19 8,14 13,14 20,6|14,6 20,6 20,12",
    "environments" to "2,20 12,3 21,20 2,20|8,10 12,13 16,10",
    "home" to "2,11 12,3 22,11|5,10 5,21 19,21 19,10|10,21 10,15 14,15 14,21",
    "saved" to "6,3 18,3 18,21 12,17 6,21 6,3",
    "tools" to "12,2 22,12 12,22 2,12 12,2|8,16 11,11 16,8 13,13 8,16",
    "browse" to "3,3 10,3 10,10 3,10 3,3|14,3 21,3 21,10 14,10 14,3|3,14 10,14 10,21 3,21 3,14|14,14 21,14 21,21 14,21 14,14",
).mapValues { (_, paths) ->
    paths.split('|').map { path ->
        path.split(' ').map { point ->
            val (x, y) = point.split(',')
            Offset(x.toFloat(), y.toFloat())
        }
    }
}

private val controls = mapOf(
    "reader-level" to "M4 20V16H6V20ZM9 20V12H11V20ZM14 20V8H16V20ZM19 20V4H21V20Z",
    "reader-offline" to "M2 8C7 3 17 3 22 8M5 11C9 8 15 8 19 11M8 14C10 12 14 12 16 14M12 18H12.01M3 3L21 21",
    "reader-review" to "M9 3H15M10 3V10L4 20H20L14 10V3M7 16H17",
    "reader-pack" to "M8 5V3Q8 2 10 2H14Q16 2 16 3V5M7 5H17Q21 5 21 9V21Q21 22 19 22H5Q3 22 3 21V9Q3 5 7 5ZM8 10H16M8 14H16Q18 14 18 16V20H6V16Q6 14 8 14ZM3 12H2V19H3M21 12H22V19H21",
    "reader-layers" to "M12 3L22 9L12 15L2 9ZM2 13L12 19L22 13M2 17L12 23L22 17",
    "reader-play" to "M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12M10 7L17 12L10 17Z",
    "reader-mountains" to "M2 18L8 10L11 14L16 6L23 18M13.5 10L16 13L18 10",
    "reader-check" to "M5 12L10 17L20 6",
    "reader-saved" to "M6 3H18V21L12 17L6 21ZM9 10L11 12L15 7",
    "reader-share" to "M8 11L17 6M8 13L17 18M8 12A3 3 0 1 1 2 12A3 3 0 1 1 8 12M22 5A3 3 0 1 1 16 5A3 3 0 1 1 22 5M22 19A3 3 0 1 1 16 19A3 3 0 1 1 22 19",
    "reader-more" to "M11.5 4H12.5M11.5 12H12.5M11.5 20H12.5",
    "moon" to "M20.5 15.5A9 9 0 0 1 8.5 3.5A9 9 0 1 0 20.5 15.5Z",
    "search" to "M15.5 15.5L21 21M17 10.5A6.5 6.5 0 1 1 4 10.5A6.5 6.5 0 1 1 17 10.5",
    "settings" to "M4 6H20M4 12H20M4 18H20M8 3V9M16 9V15M10 15V21",
    "back" to "M20 12H4M10 6L4 12L10 18",
    "next" to "M4 12H20M14 6L20 12L14 18",
    "chevron" to "M9 5L16 12L9 19",
    "warning" to "M12 3L22 20H2L12 3ZM12 9V14M12 17H12.01",
    "route" to "M6 3A3 3 0 1 0 6 9A3 3 0 1 0 6 3M18 15A3 3 0 1 0 18 21A3 3 0 1 0 18 15M6 9V12H18V15",
    "list" to "M9 5H21M9 12H21M9 19H21M3 5H4M3 12H4M3 19H4",
    "pin" to "M12 22S5 14 5 9A7 7 0 1 1 19 9C19 14 12 22 12 22M14.4 9A2.4 2.4 0 1 1 9.6 9A2.4 2.4 0 1 1 14.4 9",
    "torch" to "M9 22V12L6 8V5H18V8L15 12V22ZM6 8H18M9 2L8 1M15 2L16 1",
    "phone" to "M7 3L4 5C2 8 7 17 14 20C17 22 20 21 21 17L16 14L13 16C10 15 9 13 8 11L10 8Z",
    "close" to "M6 6L18 18M6 18L18 6",
    "clock" to "M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12M12 6V12L16 15",
    "book" to "M12 6C9 3 5 3 2 4V19C6 18 9 18 12 21C15 18 18 18 22 19V4C18 3 15 3 12 6V21",
    "shield" to "M12 2L21 5V11C21 16 17 20 12 22C7 20 3 16 3 11V5ZM8 12L11 15L16 9",
    "brand" to "M2 21L8.4 4L13 11L17 6.5L22 21ZM6.6 9L8.4 4L13 11",
    "journal" to "M14 4H5V21H11M8 3V6M12 3V6M8 10H13M8 14H11M14 17L19 12L22 15L17 20L13 21Z",
    "signals" to "M5 5A10 10 0 0 0 5 19M19 5A10 10 0 0 1 19 19M8 8A6 6 0 0 0 8 16M16 8A6 6 0 0 1 16 16M14 12A2 2 0 1 1 10 12A2 2 0 1 1 14 12",
).mapValues { PathParser().parsePathString(it.value).toPath() }

@Composable
fun FieldIcon(id: String, color: Color = MaterialTheme.colorScheme.primary, dimension: Int = 24) {
    Canvas(Modifier.size(dimension.dp)) {
        controls[id]?.let { path ->
            scale(size.width / 24, size.height / 24, pivot = Offset.Zero) {
                drawPath(path, color, style = Stroke(width = 1.55f, cap = StrokeCap.Round))
            }
            return@Canvas
        }
        val scale = size.width / 24
        val path = Path()
        outlines.getValue(id).forEach { points ->
            path.moveTo(points.first().x * scale, points.first().y * scale)
            points.drop(1).forEach { path.lineTo(it.x * scale, it.y * scale) }
        }
        drawPath(path, color, style = Stroke(width = 1.6f * scale, cap = StrokeCap.Round))
    }
}
