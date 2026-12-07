package com.lusanstudios.survivalatlas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

// Pictograms composed on a shared 24-unit grid.
private val outlines = mapOf(
    "fire" to listOf("12,2 16,8 16,11 19,8 21,14 19,20 14,22 8,22 4,18 4,13 8,8 8,13 11,9 12,2", "9,21 9,17 13,13 16,18 15,21"),
    "water" to listOf("12,2 19,11 21,16 19,20 15,22 9,22 5,20 3,16 5,11 12,2", "7,16 8,18 11,19"),
    "knots" to listOf("2,18 8,12 8,6 11,3 15,3 18,6 18,10 12,16 6,16 3,13 3,10 6,7 12,7 21,16"),
    "shelter" to listOf("2,20 12,3 22,20 2,20", "12,3 12,20", "8,20 12,13 16,20"),
    "navigation" to listOf("12,2 19,5 22,12 19,19 12,22 5,19 2,12 5,5 12,2", "16,7 14,14 8,17 10,10 16,7"),
    "plants" to listOf("4,21 18,7", "6,18 4,13 7,7 13,4 21,3 20,11 16,17 10,19"),
    "tracking" to listOf("4,16 8,10 13,9 17,14 17,18 14,21 7,21 4,19 4,16", "3,9 4,6", "8,6 9,3", "14,5 15,2", "19,8 21,5"),
    "fishing" to listOf("3,12 8,6 14,6 19,11 22,7 22,17 19,13 14,18 8,18 3,12", "8,11 9,11"),
    "bushcraft" to listOf("5,7 15,7 15,20 5,20 5,7", "7,6 7,3 13,3 13,6", "5,11 15,11", "15,13 20,13 20,19 15,19"),
    "rescue" to listOf("3,11 14,5 14,19 3,13 3,11", "6,14 8,20 11,20 10,16", "17,9 20,7", "18,12 22,12", "17,15 20,17"),
    "first_aid" to listOf("3,6 21,6 21,20 3,20 3,6", "9,6 9,3 15,3 15,6", "12,9 12,17", "8,13 16,13"),
    "weather" to listOf("4,16 4,12 8,9 12,9 15,12 19,12 21,15 19,18 6,18 4,16", "5,9 4,6 6,3 10,3 12,5", "15,5 17,3", "2,3 1,2"),
    "equipment" to listOf("5,3 19,3 19,21 5,21 5,3", "8,8 10,10 14,6", "8,14 10,16 14,12", "16,9 17,9", "16,15 17,15"),
    "mobility" to listOf("2,16 5,13 9,13 13,16 17,16 22,12", "2,9 7,9 10,6 15,6 18,9 22,9", "5,21 10,21", "14,21 19,21"),
    "environments" to listOf("2,21 10,6 14,13 17,9 22,21 2,21", "7,12 10,10 12,12", "16,4 21,4", "18,2 18,6"),
    "home" to listOf("2,11 12,3 22,11", "5,9 5,21 19,21 19,9", "10,21 10,15 14,15 14,21")
)

@Composable
internal fun CatalogMark(id: String, modifier: Modifier = Modifier) {
    val ink = MaterialTheme.colorScheme.primary
    val paths = outlines[id].orEmpty()
    Canvas(modifier.size(28.dp)) {
        val scale = size.minDimension / 24
        val stroke = Stroke(width = 1.5f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        paths.forEach { outline ->
            val drawing = Path()
            outline.split(' ').forEachIndexed { index, point ->
                val (x, y) = point.split(',')
                if (index == 0) drawing.moveTo(x.toFloat() * scale, y.toFloat() * scale)
                else drawing.lineTo(x.toFloat() * scale, y.toFloat() * scale)
            }
            drawPath(drawing, ink, style = stroke)
        }
    }
}
