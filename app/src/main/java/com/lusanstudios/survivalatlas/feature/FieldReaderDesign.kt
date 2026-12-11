package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lusanstudios.survivalatlas.R
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.core.LocalFieldNight
import com.lusanstudios.survivalatlas.data.Entry
import java.util.Locale

internal data class ReaderColors(
    val ground: Color, val surface: Color, val edge: Color, val text: Color,
    val quiet: Color, val gold: Color, val caution: Color, val glint: Color,
)

@Composable
internal fun readerColors(): ReaderColors = when {
    LocalFieldNight.current -> ReaderColors(
        Color(0xFF160F0C), Color(0xFF302017), Color(0xFF77513A), Color(0xFFF0C3A6),
        Color(0xFFD8A68A), Color(0xFFE6A678), Color(0xFF3B2618), Color(0xFFAC6D47),
    )
    MaterialTheme.colorScheme.background.luminanceForReader() > 0.5f -> ReaderColors(
        Color(0xFFF1EDDF), Color(0xFFE6E9D8), Color(0xFF6D7B5D), Color(0xFF202C20),
        Color(0xFF415137), Color(0xFF76501E), Color(0xFFF1E2BC), Color(0xFFB88C4B),
    )
    else -> ReaderColors(
        Color(0xFF102017), Color(0xFF26392A), Color(0xFF657563), Color(0xFFF6F0DF),
        Color(0xFFC9D4B4), Color(0xFFE6BC75), Color(0xFF44402A), Color(0xFFF3CF8B),
    )
}

private fun Color.luminanceForReader() = red * .21f + green * .72f + blue * .07f
private val cardShape = RoundedCornerShape(11.dp)
private val pillShape = RoundedCornerShape(50)
private val serif = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
private val readerBody = TextStyle(fontSize = 11.sp, lineHeight = 14.sp)

@Composable
internal fun ReaderHero(entry: Entry, category: String) {
    val c = readerColors()
    val night = LocalFieldNight.current
    val ink = if (night) Color(0xFF20130C) else Color(0xFF112316)
    val ivory = if (night) c.text else Color(0xFFF6F0DC)
    val gold = if (night) c.gold else Color(0xFFE4BA72)
    BoxWithConstraints(Modifier.fillMaxWidth().clip(cardShape)
        .background(ink).border(1.dp, c.edge, cardShape).testTag("entry-editorial-header")) {
        val scale = LocalDensity.current.fontScale
        val compact = maxWidth < 310.dp || scale > 1.3f
        val titleFraction = if (compact) 1f else if (maxWidth > 420.dp) .61f else .70f
        val art = if (entry.category == "shelter") R.drawable.reader_camp_hero else categoryArt(entry.category)
        Image(painterResource(art), null, Modifier.matchParentSize().testTag("reader-photo-hero"),
            contentScale = ContentScale.Crop, alignment = Alignment.CenterEnd, alpha = if (night) .45f else 1f)
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
            0f to ink.copy(alpha = .99f), .37f to ink.copy(alpha = .94f),
            .61f to ink.copy(alpha = if (compact) .87f else .30f), 1f to ink.copy(alpha = if (compact) .65f else .03f),
        )))
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to ink.copy(alpha = .15f), .65f to Color.Transparent, 1f to ink.copy(alpha = .60f),
        )))
        Column(Modifier.fillMaxWidth().heightIn(min = 156.dp).padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                FieldIcon(if (entry.category == "shelter") "reader-mountains" else entry.category, gold, 19)
                Text("MANUAL DE CAMPO / " + category.uppercase(Locale.forLanguageTag("es")),
                    Modifier.weight(1f), color = ivory, fontSize = 10.sp, lineHeight = 13.sp)
            }
            Box(Modifier.fillMaxWidth(if (compact) 1f else .56f).height(1.dp).background(
                Brush.horizontalGradient(listOf(gold.copy(alpha = .58f), Color.Transparent))))
            Text(entry.title, Modifier.fillMaxWidth(titleFraction)
                .testTag("entry-editorial-title").semantics { heading() },
                color = ivory, style = serif.copy(fontSize = 20.sp, lineHeight = 20.sp))
            if (compact) {
                Text("${entry.difficulty} · ${entry.minutes} min · Sin conexión", color = ivory, style = readerBody)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ReaderBadge("reader-level", entry.difficulty, ivory)
                    ReaderBadge("clock", "${entry.minutes} min", ivory)
                    ReaderBadge("reader-offline", "Sin conexión", ivory)
                }
            }
            if (entry.demo) ReaderBadge("reader-review", "Demo / no revisada", ivory, demo = true)
        }
    }
}

@Composable
private fun ReaderBadge(icon: String, text: String, ink: Color, demo: Boolean = false) {
    val edge = if (demo) Color(0xFFC59A5D) else Color(0xFF8A9B79)
    val ground = if (demo) Color(0xFF49391E) else Color(0xFF32452E)
    Row(Modifier.clip(pillShape).background(ground.copy(alpha = .94f)).border(1.dp, edge.copy(alpha = .72f), pillShape)
        .padding(horizontal = 7.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        FieldIcon(icon, ink, 11)
        Text(text, if (demo) Modifier.testTag("entry-review-status") else Modifier,
            color = ink, fontSize = 9.sp, lineHeight = 11.sp)
    }
}

@Composable
internal fun ReaderShortcuts(entry: Entry, warnings: () -> Unit, index: () -> Unit, equipment: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val horizontal = maxWidth >= 330.dp && LocalDensity.current.fontScale <= 1.03f
        val buttons: @Composable (Modifier) -> Unit = { modifier ->
            if (entry.warnings.isNotEmpty())
                ReaderShortcut("warning", "Consultar precauciones", modifier.testTag("entry-jump-warnings"),
                    warning = true, compact = horizontal, click = warnings)
            ReaderShortcut("reader-layers", "Ver apartados", modifier.testTag("entry-open-index"),
                compact = horizontal, click = index)
            if (entry.materials.isNotEmpty())
                ReaderShortcut("reader-pack", "Material necesario", modifier.testTag("entry-jump-equipment"),
                    compact = horizontal, click = equipment)
        }
        if (horizontal) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            buttons(Modifier.weight(1f))
        } else Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            buttons(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ReaderShortcut(icon: String, title: String, modifier: Modifier,
    warning: Boolean = false, compact: Boolean, click: () -> Unit,
) {
    val c = readerColors()
    val accent = if (warning) c.gold else c.quiet
    val start = if (warning) c.caution else c.surface
    Row(modifier.heightIn(min = 48.dp).clip(cardShape)
        .background(Brush.linearGradient(listOf(start, c.ground)))
        .border(1.dp, if (warning) c.gold else c.edge, cardShape)
        .clickable(role = Role.Button, onClick = click)
        .padding(horizontal = if (compact) 6.dp else 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FieldIcon(icon, accent, if (compact) 17 else 21)
        Text(title, Modifier.weight(1f),
            style = readerBody.copy(fontSize = if (compact) 10.sp else 13.sp, fontWeight = FontWeight.Medium),
            color = c.text)
        FieldIcon("chevron", accent, if (compact) 8 else 12)
    }
}

@Composable
internal fun ReaderPanel(title: String, icon: String, modifier: Modifier = Modifier,
    warning: Boolean = false, art: Int? = null, content: @Composable ColumnScope.() -> Unit,
) {
    val c = readerColors()
    val accent = if (warning) c.gold else c.text
    Box(modifier.fillMaxWidth().clip(cardShape).background(Brush.linearGradient(listOf(
        if (warning) c.caution else c.surface, c.ground,
    ))).border(1.dp, if (warning) c.gold.copy(alpha = .48f) else c.edge.copy(alpha = .75f), cardShape)) {
        if (warning) ReaderContours(Modifier.matchParentSize(), c.gold.copy(alpha = .17f))
        if (art != null) {
            val muted = LocalFieldNight.current || LocalDensity.current.fontScale > 1.15f
            Image(painterResource(art), null,
                Modifier.align(if (icon == "book") Alignment.BottomStart else Alignment.BottomEnd).width(106.dp),
                alpha = if (muted) .18f else .39f)
        }
        val badge: @Composable () -> Unit = {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)).background(c.ground.copy(alpha = .62f)),
                contentAlignment = Alignment.Center) { FieldIcon(icon, accent, 22) }
        }
        val heading: @Composable () -> Unit = {
            Text(title, Modifier.semantics { heading() }, color = c.text,
                style = serif.copy(fontSize = 16.sp, lineHeight = 20.sp))
        }
        if (warning) {
            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    badge()
                    heading()
                }
                Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp), content = content)
            }
        } else {
            Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                badge()
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    heading()
                    content()
                }
            }
        }
    }
}

@Composable
internal fun ReaderSummary(entry: Entry) {
    val c = readerColors()
    Text(entry.summary, style = readerBody, color = c.text)
    Text((listOf(entry.type) + entry.environments).joinToString(" · "), style = readerBody, color = c.quiet)
}

@Composable
internal fun ReaderWarnings(entry: Entry) {
    val c = readerColors()
    entry.warnings.forEachIndexed { index, text ->
        if (index > 0) HorizontalDivider(color = c.gold.copy(alpha = .25f))
        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val icon = if (entry.id == "shelter_camp_permission_and_facilities")
                if (index == 0) "pin" else "signals" else "warning"
            Box(Modifier.size(23.dp).clip(RoundedCornerShape(6.dp)).background(c.gold.copy(alpha = .14f)),
                contentAlignment = Alignment.Center) { FieldIcon(icon, c.gold, 15) }
            Text(text, Modifier.weight(1f), style = readerBody, color = c.text)
        }
    }
}

@Composable
internal fun ReaderMaterial(text: String, checked: Boolean, change: (Boolean) -> Unit) {
    val c = readerColors()
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(6.dp))
        .testTag("reader-material-$text").toggleable(checked, role = Role.Checkbox, onValueChange = change).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val shape = RoundedCornerShape(4.dp)
        Box(Modifier.size(15.dp).clip(shape).background(if (checked) c.quiet else c.ground.copy(alpha = .88f))
            .border(1.dp, c.quiet, shape), contentAlignment = Alignment.Center) {
            if (checked) FieldIcon("reader-check", c.ground, 12)
        }
        Text(text, Modifier.weight(1f), style = readerBody, color = c.text)
    }
}

@Composable
internal fun ReaderPracticeButton(click: () -> Unit) {
    val night = LocalFieldNight.current
    val start = if (night) Color(0xFFC3865B) else Color(0xFFF5D493)
    val end = if (night) Color(0xFFAA6740) else Color(0xFFD9A654)
    val ink = Color(0xFF21180C)
    Row(Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(pillShape)
        .background(Brush.linearGradient(listOf(start, end))).border(1.dp, start, pillShape)
        .clickable(role = Role.Button, onClick = click).testTag("reader-guided-cta")
        .padding(horizontal = 15.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Spacer(Modifier.weight(.12f))
        FieldIcon("reader-play", ink, 22)
        Text("Iniciar práctica guiada", Modifier.weight(1f), color = ink,
            style = TextStyle(fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold))
        FieldIcon("chevron", ink, 17)
    }
}

@Composable
internal fun ReaderContours(modifier: Modifier, tint: Color) {
    Canvas(modifier) {
        repeat(8) { i ->
            val f = i * .041f
            val contour = Path().apply {
                moveTo(size.width * (.64f + f), -5f)
                cubicTo(size.width * (.70f + f), size.height * .63f, size.width * (.80f + f),
                    size.height * .09f, size.width * (.89f + f), size.height * .43f)
                cubicTo(size.width * (1.01f + f), size.height * .70f, size.width * (.73f + f),
                    size.height * .73f, size.width * (.83f + f), size.height * 1.24f)
            }
            drawPath(contour, tint, style = Stroke(.65.dp.toPx()))
        }
    }
}


/** Continuation of the approved reader: same palette, edges and textures, full-width body. */
@Composable
internal fun ReaderContinuation(modifier: Modifier = Modifier, warning: Boolean = false,
    content: @Composable ColumnScope.() -> Unit) {
    val c = readerColors()
    Box(modifier.fillMaxWidth().clip(cardShape)
        .background(Brush.linearGradient(listOf(if (warning) c.caution else c.surface, c.ground)))
        .border(1.dp, if (warning) c.gold.copy(alpha = .48f) else c.edge.copy(alpha = .75f), cardShape)) {
        ReaderContours(Modifier.matchParentSize(), (if (warning) c.gold else c.quiet).copy(alpha = .08f))
        Column(Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp), content = content)
    }
}

@Composable
internal fun ReaderContinuationHeading(title: String, icon: String, warning: Boolean = false) {
    val c = readerColors()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)).background(c.ground.copy(alpha = .62f)),
            contentAlignment = Alignment.Center) {
            FieldIcon(icon, if (warning) c.gold else c.text, 22)
        }
        Text(title, Modifier.weight(1f).semantics { heading() }, color = c.text,
            style = serif.copy(fontSize = 17.sp, lineHeight = 21.sp))
    }
}

@Composable
internal fun ReaderBodyText(text: String, modifier: Modifier = Modifier, quiet: Boolean = false) {
    val c = readerColors()
    Text(text, modifier, style = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
        color = if (quiet) c.quiet else c.text)
}

@Composable
internal fun ReaderStepHeading(index: Int) {
    val c = readerColors()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.clip(RoundedCornerShape(8.dp))
            .background(Brush.linearGradient(listOf(c.caution, c.ground)))
            .border(1.dp, c.gold.copy(alpha = .65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
            Text((index + 1).toString().padStart(2, '0'), color = c.gold,
                style = serif.copy(fontSize = 22.sp, lineHeight = 24.sp))
        }
        Text("PASO", color = c.quiet, style = readerBody.copy(fontWeight = FontWeight.Bold))
        Spacer(Modifier.weight(1f))
        FieldIcon("book", c.gold, 20)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(
        Brush.horizontalGradient(listOf(c.gold.copy(alpha = .60f), Color.Transparent))))
}

@Composable
internal fun ReaderAction(title: String, icon: String, modifier: Modifier = Modifier,
    primary: Boolean = false, enabled: Boolean = true, click: () -> Unit) {
    val c = readerColors()
    val night = LocalFieldNight.current
    val goldStart = if (night) Color(0xFFC3865B) else Color(0xFFF5D493)
    val goldEnd = if (night) Color(0xFFAA6740) else Color(0xFFD9A654)
    val fg = if (primary && enabled) Color(0xFF21180C) else if (enabled) c.text else c.quiet.copy(alpha = .72f)
    val colors = if (primary && enabled) listOf(goldStart, goldEnd) else listOf(c.surface, c.ground)
    Row(modifier.heightIn(min = 48.dp).clip(pillShape)
        .background(Brush.linearGradient(colors))
        .border(1.dp, if (primary && enabled) goldStart else c.edge, pillShape)
        .clickable(enabled = enabled, role = Role.Button, onClick = click)
        .padding(horizontal = 11.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        FieldIcon(icon, fg, 18)
        Text(title, Modifier.weight(1f), color = fg,
            style = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
internal fun ReaderBullet(text: String, icon: String = "warning") {
    val c = readerColors()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldIcon(icon, c.gold, 18)
        ReaderBodyText(text, Modifier.weight(1f))
    }
}

@Composable
internal fun ReaderRelated(entry: Entry, open: (String) -> Unit) {
    val c = readerColors()
    Row(Modifier.fillMaxWidth().clip(cardShape).border(1.dp, c.edge.copy(alpha = .75f), cardShape)
        .clickable(role = Role.Button) { open(entry.id) }.padding(9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (LocalDensity.current.fontScale <= 1.3f) {
            Image(painterResource(categoryArt(entry.category)), null,
                Modifier.size(58.dp).clip(RoundedCornerShape(7.dp)), contentScale = ContentScale.Crop)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(entry.title, style = serif.copy(fontSize = 15.sp, lineHeight = 19.sp), color = c.text)
            ReaderBodyText("${entry.difficulty} · ${entry.minutes} min", quiet = true)
            if (entry.demo) Text("Demo / no revisada", style = readerBody, color = c.gold)
        }
        FieldIcon("chevron", c.gold, 16)
    }
}
