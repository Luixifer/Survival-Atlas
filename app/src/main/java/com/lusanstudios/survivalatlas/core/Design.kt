package com.lusanstudios.survivalatlas.core

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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

private val Night = darkColorScheme(
    primary = Color(0xFFC6D9A5), onPrimary = Color(0xFF223019),
    secondaryContainer = Color(0xFF405438), onSecondaryContainer = Color(0xFFE6F0D8),
    background = Color(0xFF15231D), onBackground = Color(0xFFF5F2E9),
    surface = Color(0xFF24362B), onSurface = Color(0xFFF5F2E9),
    surfaceVariant = Color(0xFF34483C), onSurfaceVariant = Color(0xFFDEE8D9),
    error = Color(0xFFFFB4AA), onError = Color(0xFF55120D),
)
private val Day = lightColorScheme(
    primary = Color(0xFF3B532B), onPrimary = Color.White,
    secondaryContainer = Color(0xFFD8E5CC), onSecondaryContainer = Color(0xFF223019),
    background = Color(0xFFF5F0E4), onBackground = Color(0xFF182820),
    surface = Color(0xFFFFFAEE), onSurface = Color(0xFF182820),
    surfaceVariant = Color(0xFFE2E9D9), onSurfaceVariant = Color(0xFF354439),
    error = Color(0xFFB53B32), onError = Color.White,
)

@Composable
fun AtlasTheme(settings: Settings, content: @Composable () -> Unit) {
    val dark = when (settings.theme) {
        "Oscuro" -> true
        "Claro" -> false
        else -> isSystemInDarkTheme()
    }
    val density = LocalDensity.current
    val scale = if (settings.textSize == "Grande") 1.2f else 1f
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * scale)) {
        MaterialTheme(colorScheme = if (dark) Night else Day, content = content)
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

@Composable
fun FieldIcon(id: String) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(24.dp)) {
        val scale = size.width / 24
        val path = Path()
        outlines.getValue(id).forEach { points ->
            path.moveTo(points.first().x * scale, points.first().y * scale)
            points.drop(1).forEach { path.lineTo(it.x * scale, it.y * scale) }
        }
        drawPath(path, color, style = Stroke(width = 1.6f * scale, cap = StrokeCap.Round))
    }
}
