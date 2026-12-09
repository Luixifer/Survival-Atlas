package com.lusanstudios.survivalatlas.feature

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon

internal val FieldShape = RoundedCornerShape(16.dp)

@Composable
internal fun IconAction(icon: String, description: String, onClick: () -> Unit) {
    IconButton(onClick, Modifier.size(48.dp)) {
        Box(Modifier.semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
            FieldIcon(icon)
        }
    }
}

@Composable
internal fun FieldSection(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        if (action != null) TextButton(onClick = onAction) { Text(action) }
    }
}

@Composable
internal fun FieldTitle(title: String, icon: String) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Heading(title, Modifier.weight(1f))
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                FieldIcon(icon, colors.onPrimaryContainer, 22)
            }
        }
        Box(
            Modifier.fillMaxWidth().height(1.dp).background(
                Brush.horizontalGradient(listOf(colors.tertiary, colors.outlineVariant, Color.Transparent))
            )
        )
    }
}

@Composable
internal fun Plate(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = FieldShape, color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        val colors = MaterialTheme.colorScheme
        Column(
            Modifier.background(Brush.verticalGradient(listOf(colors.surfaceContainerHigh, colors.surface)))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp), content = content,
        )
    }
}

@Composable
internal fun ActionTile(icon: String, title: String, detail: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier.heightIn(min = 112.dp), shape = FieldShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        val colors = MaterialTheme.colorScheme
        Column(Modifier.background(Brush.verticalGradient(listOf(colors.surfaceContainerHigh, colors.surfaceContainerLow)))
            .padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center) { FieldIcon(icon, MaterialTheme.colorScheme.onPrimaryContainer) }
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Compact horizontal action, shared by the reader and field dashboard. */
@Composable
internal fun FieldQuickAction(
    icon: String,
    title: String,
    detail: String? = null,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (warning) colors.tertiary else colors.primary
    val background = if (warning) colors.tertiaryContainer else colors.surfaceContainerHigh
    val foreground = if (warning) colors.onTertiaryContainer else colors.onSurface
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 60.dp),
        shape = FieldShape,
        color = background,
        contentColor = foreground,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (warning) accent else colors.outlineVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(listOf(background, if (warning) background else colors.surface))
            ).padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FieldIcon(icon, accent, 26)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = foreground)
                if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium,
                    color = if (warning) foreground else colors.onSurfaceVariant)
            }
            FieldIcon("chevron", accent, 20)
        }
    }
}

/** Shared instrument readout; text remains available to accessibility services. */
@Composable
internal fun InstrumentReadout(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FieldShape,
        color = if (warning) colors.tertiaryContainer else colors.surfaceContainerLowest,
        contentColor = if (warning) colors.onTertiaryContainer else colors.onSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (warning) colors.tertiary else colors.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge,
                color = if (warning) colors.onTertiaryContainer else colors.primary)
            Text(value, style = com.lusanstudios.survivalatlas.core.InstrumentText)
        }
    }
}

@Composable
internal fun SearchField(value: String, setValue: (String) -> Unit, label: String = "Buscar fichas", submit: () -> Unit = {}) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value, setValue, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        leadingIcon = { FieldIcon("search") },
        trailingIcon = if (value.isNotEmpty()) ({ IconAction("close", "Limpiar búsqueda") { setValue("") } }) else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        shape = FieldShape, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { submit(); focus.clearFocus() }),
    )
}

@Composable
internal fun SearchShortcut(open: () -> Unit) {
    Surface(onClick = open, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = FieldShape,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FieldIcon("search")
            Text("Buscar fichas", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            FieldIcon("next")
        }
    }
}

@Composable
internal fun Cover(@DrawableRes art: Int, modifier: Modifier = Modifier, alt: String? = null) {
    Image(painterResource(art), alt, modifier.clip(FieldShape), contentScale = ContentScale.Crop)
}

@Composable
internal fun CategoryCover(@DrawableRes art: Int) {
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 10f)) {
        Image(painterResource(art), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(
            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0x80121F18)))
        ))
    }
}

@Composable
internal fun ExpeditionCover(@DrawableRes art: Int, search: () -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.35f
    Box(Modifier.fillMaxWidth().clip(FieldShape).background(Color(0xFF15231D))) {
        Image(painterResource(art), null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to if (largeText) Color(0xC9101C16) else Color.Transparent,
            0.30f to if (largeText) Color(0xDB101C16) else Color(0x24101C16),
            0.55f to Color(0xDD101C16), 1f to Color(0xFF101C16),
        )))
        Column(
            Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(if (largeText) 32.dp else 82.dp))
            Text("Guía de campo", Modifier.semantics { heading() },
                color = Color(0xFFF5F2E9), style = MaterialTheme.typography.displaySmall)
            Text("Consulta sin conexión", color = Color(0xFFF5F2E9), style = MaterialTheme.typography.bodyLarge)
            SearchShortcut(search)
        }
    }
}

@Composable
internal fun EmptySaved(explore: () -> Unit) {
    Plate {
        Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(78.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center) {
                FieldIcon("saved", MaterialTheme.colorScheme.onPrimaryContainer, 34)
            }
        }
        Text("Tu biblioteca de campo", style = MaterialTheme.typography.headlineSmall)
        Text("Guarda las fichas que quieras consultar durante la próxima salida.")
        Button(onClick = explore) { Text("Explorar fichas") }
    }
}
