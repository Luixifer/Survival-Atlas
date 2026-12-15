package com.lusanstudios.survivalatlas.feature

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lusanstudios.survivalatlas.core.FieldIcon

@Composable
internal fun AtlasMasthead(
    root: Boolean,
    reader: Boolean,
    back: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val readerGround = if (reader) readerColors().ground else colors.background
    val stacked = LocalDensity.current.fontScale > 1.35f
    Column(
        Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(colors.surfaceContainerLow, readerGround)))
            .drawWithCache {
                val ink = colors.primary.copy(alpha = 0.075f)
                onDrawBehind {
                    repeat(5) { line ->
                        val inset = line * 10.dp.toPx()
                        drawArc(
                            ink, startAngle = 76f, sweepAngle = 167f, useCenter = false,
                            topLeft = Offset(size.width * .46f + inset, -size.height * .68f + inset / 2),
                            size = Size(size.width * .77f, size.height * 1.53f),
                            style = Stroke(1.dp.toPx()),
                        )
                    }
                }
            }.statusBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = if (reader) 48.dp else 60.dp).padding(start = if (root) 16.dp else 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!root) IconAction("back", "Atrás", back)
            if (root) {
                Box(Modifier.size(34.dp).clip(FieldShape).background(colors.primaryContainer),
                    contentAlignment = Alignment.Center) {
                    FieldIcon("brand", colors.onPrimaryContainer, 23)
                }
                Spacer(Modifier.width(10.dp))
            }
            Text(
                if (root) "Survival Atlas" else if (reader) "Ficha de campo" else "Survival Atlas",
                Modifier.weight(1f).padding(end = 4.dp),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = if (root || reader) FontWeight.Bold else FontWeight.Medium,
                    fontSize = if (root) 22.sp else if (reader) 17.sp else 20.sp,
                    lineHeight = if (reader) 20.sp else MaterialTheme.typography.titleLarge.lineHeight,
                ),
                color = colors.onBackground,
                maxLines = if (stacked) 3 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!stacked) actions()
        }
        if (stacked) Row(
            Modifier.fillMaxWidth().padding(end = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

@Composable
internal fun AtlasTabBar(tabs: @Composable RowScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surfaceContainerLowest).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(colors.outlineVariant))
        Row(
            Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 8.dp, vertical = 4.dp),
            content = tabs,
        )
    }
}

@Composable
internal fun AtlasTab(
    label: String,
    visibleLabel: String,
    icon: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent by animateColorAsState(if (selected) colors.primary else colors.onSurfaceVariant, label = "tab")
    Column(
        modifier.heightIn(min = 60.dp).clip(FieldShape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = 5.dp).semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier.width(46.dp).height(28.dp).clip(FieldShape)
                .background(if (selected) colors.primaryContainer else colors.surfaceContainerLowest),
            contentAlignment = Alignment.Center,
        ) {
            FieldIcon(icon, accent, 20)
        }
        Text(visibleLabel, Modifier.clearAndSetSemantics {}, color = accent,
            style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}


@Composable
internal fun ReaderToolbar(saved: Boolean, toggle: () -> Unit, share: () -> Unit,
    note: () -> Unit, emergency: () -> Unit, settings: () -> Unit,
) {
    var menu by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    IconAction(if (saved) "reader-saved" else "saved", if (saved) "Quitar de guardados" else "Guardar ficha", toggle)
    IconAction("reader-share", "Compartir ficha", share)
    Box {
        IconAction("reader-more", "Más opciones de la ficha") { menu = true }
        androidx.compose.material3.DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            listOf("Nota personal" to note, "Acceso rápido a emergencias" to emergency, "Ajustes" to settings)
                .forEach { (label, action) ->
                    androidx.compose.material3.DropdownMenuItem(text = { Text(label) }, onClick = {
                        menu = false
                        action()
                    })
                }
        }
    }
}
