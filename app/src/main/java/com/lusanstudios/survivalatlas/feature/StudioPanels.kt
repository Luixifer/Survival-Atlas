package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon

internal enum class PersonalSpace { JOURNAL, SAVED, NOTES }

@Composable
internal fun PersonalEmpty(
    space: PersonalSpace,
    title: String,
    detail: String,
    action: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (space == PersonalSpace.JOURNAL) colors.tertiary else colors.primary
    val icon = when (space) {
        PersonalSpace.JOURNAL -> "journal"
        PersonalSpace.SAVED -> "saved"
        PersonalSpace.NOTES -> "book"
    }
    val shape = if (space == PersonalSpace.JOURNAL) RoundedCornerShape(6.dp, 24.dp, 24.dp, 6.dp)
        else RoundedCornerShape(24.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = if (space == PersonalSpace.JOURNAL) colors.surface else colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(if (space == PersonalSpace.SAVED) 138.dp else 108.dp)) {
                if (space == PersonalSpace.SAVED) {
                    Image(painterResource(categoryArt("environments")), null, Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop)
                    Box(Modifier.matchParentSize().background(
                        Brush.verticalGradient(listOf(colors.surfaceDim.copy(alpha = .20f), colors.surfaceContainerLow))
                    ))
                } else {
                    Canvas(Modifier.matchParentSize()) {
                        val pen = accent.copy(alpha = .26f)
                        if (space == PersonalSpace.JOURNAL) {
                            for (i in 1..5) {
                                val y = size.height * i / 6f
                                drawLine(pen, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                            }
                            drawLine(accent.copy(alpha = .55f), Offset(30.dp.toPx(), 0f),
                                Offset(30.dp.toPx(), size.height), strokeWidth = 1.dp.toPx())
                        } else {
                            repeat(3) { i ->
                                val offset = i * 18.dp.toPx()
                                drawRoundRect(pen, topLeft = Offset(size.width * .55f + offset, 14.dp.toPx() + offset / 3),
                                    size = Size(size.width * .30f, size.height * .58f),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                                    style = Stroke(1.dp.toPx()))
                            }
                        }
                    }
                }
                Surface(
                    Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 8.dp),
                    shape = RoundedCornerShape(15.dp),
                    color = colors.primaryContainer,
                ) {
                    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                        FieldIcon(icon, colors.onPrimaryContainer, 28)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text(detail, color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                action()
            }
        }
    }
}

@Composable
internal fun NavigationPanel(
    title: String,
    icon: String,
    active: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (active) colors.primary else colors.tertiary
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp, 22.dp, 22.dp, 22.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, if (active) accent else colors.outlineVariant),
    ) {
        Column(
            Modifier.fillMaxWidth().drawWithCache {
                val line = accent.copy(alpha = .15f)
                onDrawBehind {
                    repeat(5) { index ->
                        val shift = index * 12.dp.toPx()
                        drawArc(line, 88f, 142f, false,
                            Offset(size.width * .58f + shift, -48.dp.toPx() + shift / 2),
                            Size(size.width * .58f, 142.dp.toPx()), style = Stroke(1.dp.toPx()))
                    }
                }
            }.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                FieldIcon(icon, accent, 20)
                Text(title, Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            }
            content()
        }
    }
}
