package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lusanstudios.survivalatlas.core.InstrumentText
import kotlin.math.cos
import kotlin.math.sin

/** Decorative instrument face; the accessible text reading lives outside the canvas. */
@Composable
internal fun PrecisionCompassDial(degrees: Double?, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val textMeasurer = rememberTextMeasurer()
    val compactLabels = LocalDensity.current.fontScale > 1.35f
    val points = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
    val labels = points.mapIndexed { index, label ->
        textMeasurer.measure(label, style = InstrumentText.copy(
            fontSize = (if (index % 2 == 0) 17 else 11).sp,
            lineHeight = 20.sp, color = if (index == 0) scheme.primary else scheme.onSurface))
    }
    val numbers = (0 until 360 step 30).associateWith { degree ->
        textMeasurer.measure(degree.toString(), style = InstrumentText.copy(
            fontSize = 10.sp, lineHeight = 12.sp, color = scheme.onSurfaceVariant))
    }
    Canvas(modifier.widthIn(max = 304.dp).fillMaxWidth().aspectRatio(1f)) {
        val radius = size.minDimension * 0.47f
        val heading = degrees?.toFloat() ?: 0f
        fun radial(angle: Float): Offset {
            val radians = Math.toRadians(angle.toDouble())
            return Offset(sin(radians).toFloat(), -cos(radians).toFloat())
        }
        drawCircle(scheme.surfaceContainerHighest, radius)
        drawCircle(scheme.outline, radius, style = Stroke(1.5.dp.toPx()))
        drawCircle(Brush.radialGradient(listOf(scheme.surfaceContainerHigh, scheme.surfaceContainerLowest),
            center = center, radius = radius * 0.96f), radius * 0.96f)
        drawCircle(scheme.outlineVariant, radius * 0.76f, style = Stroke(1.dp.toPx()))
        drawCircle(scheme.outlineVariant, radius * 0.42f, style = Stroke(1.dp.toPx()))
        // The entire bearing scale turns with the measured heading. Labels remain upright.
        for (i in 0 until 72) {
            val angle = i * 5f
            val v = radial(angle - heading)
            val major = i % 6 == 0
            val middle = i % 2 == 0
            val inner = if (major) 0.85f else if (middle) 0.89f else 0.92f
            drawLine(if (major) scheme.onSurface else scheme.outline,
                center + v * radius * inner, center + v * radius * 0.96f,
                strokeWidth = (if (major) 1.8.dp else 1.dp).toPx())
        }
        if (!compactLabels) numbers.forEach { (angle, layout) ->
            val anchor = center + radial(angle - heading) * radius * 0.80f
            drawText(layout, topLeft = anchor - Offset(layout.size.width / 2f, layout.size.height / 2f))
        }
        labels.forEachIndexed { index, layout ->
            if (!compactLabels || index % 2 == 0) {
                val anchor = center + radial(index * 45f - heading) * radius * 0.61f
                drawText(layout, topLeft = anchor - Offset(layout.size.width / 2f, layout.size.height / 2f))
            }
        }
        if (degrees != null) {
            val marker = Path().apply {
                moveTo(center.x, center.y - radius * 0.97f)
                lineTo(center.x - radius * 0.045f, center.y - radius * 1.05f)
                lineTo(center.x + radius * 0.045f, center.y - radius * 1.05f)
                close()
            }
            drawPath(marker, scheme.tertiary)
            rotate(-heading) {
                val tip = radius * 0.46f
                val wing = radius * 0.09f
                val north = Path().apply {
                    moveTo(center.x, center.y - tip)
                    lineTo(center.x - wing, center.y)
                    lineTo(center.x + wing, center.y)
                    close()
                }
                val south = Path().apply {
                    moveTo(center.x, center.y + tip)
                    lineTo(center.x - wing, center.y)
                    lineTo(center.x + wing, center.y)
                    close()
                }
                drawPath(south, scheme.outline)
                drawPath(north, scheme.primary)
                drawPath(north, scheme.onSurface, style = Stroke(0.7.dp.toPx()))
            }
            drawCircle(scheme.surfaceContainerLowest, radius * 0.045f)
            drawCircle(scheme.outline, radius * 0.045f, style = Stroke(1.dp.toPx()))
        } else {
            // No north arrow or active heading marker while paused, unavailable or unreliable.
            drawCircle(scheme.outlineVariant, radius * 0.045f, style = Stroke(1.dp.toPx()))
        }
    }
}
