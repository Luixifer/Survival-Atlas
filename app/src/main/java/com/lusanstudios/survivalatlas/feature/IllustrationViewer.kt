package com.lusanstudios.survivalatlas.feature

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt

/** Local illustrations only. No image processing, network access or changes to editorial content. */
@Composable
internal fun IllustrationViewer(@DrawableRes resource: Int, alt: String?, close: () -> Unit) {
    var zoom by remember(resource) { mutableFloatStateOf(1f) }
    var offset by remember(resource) { mutableStateOf(Offset.Zero) }
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ilustración", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = close, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cerrar visor") }
                }
                BoxWithConstraints(
                    Modifier.weight(1f).fillMaxWidth().clipToBounds()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow),
                    contentAlignment = Alignment.Center,
                ) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }
                    fun changeZoom(next: Float, pan: Offset = Offset.Zero) {
                        val target = next.coerceIn(1f, 4f)
                        val limitX = widthPx * (target - 1f) / 2f
                        val limitY = heightPx * (target - 1f) / 2f
                        val moved = offset * (target / zoom) + pan
                        offset = Offset(moved.x.coerceIn(-limitX, limitX), moved.y.coerceIn(-limitY, limitY))
                        zoom = target
                    }
                    val transform = rememberTransformableState { zoomChange, panChange, _ ->
                        changeZoom(zoom * zoomChange, panChange)
                    }
                    Image(
                        painterResource(resource), alt,
                        Modifier.fillMaxSize().testTag("illustration-canvas")
                            .transformable(transform)
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offset.x
                                translationY = offset.y
                            },
                        contentScale = ContentScale.Fit,
                    )
                }
                Text("Ampliación ${(zoom * 100).roundToInt()} %", style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { zoom = (zoom / 1.5f).coerceAtLeast(1f); offset = Offset.Zero },
                        enabled = zoom > 1f, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text("Reducir") }
                    OutlinedButton(
                        onClick = { zoom = (zoom * 1.5f).coerceAtMost(4f); offset = Offset.Zero },
                        enabled = zoom < 4f, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text("Ampliar") }
                }
                TextButton(onClick = { zoom = 1f; offset = Offset.Zero }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Restablecer vista")
                }
                Text("Usa dos dedos para ampliar o arrastra para desplazarte cuando la imagen esté ampliada.",
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
