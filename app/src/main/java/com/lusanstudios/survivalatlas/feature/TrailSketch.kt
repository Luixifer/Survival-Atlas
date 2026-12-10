package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import java.util.Locale
import kotlin.math.roundToInt

private fun plotOffset(point: TrailXY, plot: TrailPlot, center: Offset, side: Float, zoom: Float, pan: Offset): Offset {
    val scale = side * 0.8f * zoom / plot.spanMeters
    return center + pan + Offset(((point.east-plot.center.east)*scale).toFloat(),
        (-(point.north-plot.center.north)*scale).toFloat())
}

@Composable
internal fun TrailSketch(points: List<TrailPoint>, selected: Int?, onSelect: ((Int)->Unit)?, imported: Boolean = false) {
    val plot = remember(points, imported) { trailPlot(points, imported) }
    if (plot == null) {
        Text("Vista gráfica no disponible para este recorrido. Conserva el listado de puntos y sus coordenadas.")
        return
    }
    val gaps = remember(points) { points.zipWithNext().mapIndexedNotNull { i, (a,b) -> (i+1).takeIf { trailSketchGap(a,b) } }.toSet() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val currentPlot by rememberUpdatedState(plot)
    val choose by rememberUpdatedState(onSelect)
    val colors = MaterialTheme.colorScheme
    val hitRadius = with(LocalDensity.current) { 24.dp.toPx() }
    // Reset viewport on a different starting point, not on every new sample.
    LaunchedEffect(points.first()) { zoom = 1f; pan = Offset.Zero }
    fun setZoom(value: Float) { zoom = value.coerceIn(1f,4f); pan = Offset.Zero }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldSection("Croquis del recorrido")
        Text("Norte arriba · sin mapa de terreno", style = MaterialTheme.typography.labelLarge)
        if (gaps.isNotEmpty()) Text("${gaps.size} intervalos amplios sin conexión dibujada (más de 5 min, 500 m o fechas no crecientes). Pueden ser pausas; no indican el estado del terreno.", color = colors.tertiary, style = MaterialTheme.typography.bodyMedium)
        Box(Modifier.fillMaxWidth().height(270.dp).clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceContainerHigh)) {
            Canvas(Modifier.fillMaxSize()
                .semantics { contentDescription = if (imported) "Croquis de ${points.size} puntos importados, solo consulta." else "Croquis de ${points.size} puntos. Los botones de regreso permiten seleccionar un punto sin usar el gráfico." }
                .pointerInput(Unit) {
                    detectTransformGestures { _, delta, factor, _ ->
                        val next = (zoom * factor).coerceIn(1f,4f)
                        val limit = minOf(size.width,size.height) * (next-1f) / 2f
                        zoom = next
                        pan = Offset((pan.x+delta.x).coerceIn(-limit,limit), (pan.y+delta.y).coerceIn(-limit,limit))
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val p = currentPlot
                        val center = Offset(size.width/2f,size.height/2f)
                        val nearest = p.points.indices.minByOrNull {
                            (plotOffset(p.points[it],p,center,minOf(size.width,size.height).toFloat(),zoom,pan)-tap).getDistance()
                        }
                        if (nearest != null && (plotOffset(p.points[nearest],p,center,minOf(size.width,size.height).toFloat(),zoom,pan)-tap).getDistance() <= hitRadius)
                            choose?.invoke(nearest)
                    }
                }) {
                val side = size.minDimension
                val pathColor = colors.primary
                val muted = colors.onSurfaceVariant.copy(alpha=.20f)
                val grid = size.height/6
                for (i in 1..5) {
                    drawLine(muted,Offset(size.width*i/6,0f),Offset(size.width*i/6,size.height))
                    drawLine(muted,Offset(0f,grid*i),Offset(size.width,grid*i))
                }
                val coords = plot.points.map { plotOffset(it,plot,center,side,zoom,pan) }
                val dashed = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(),5.dp.toPx()))
                for (i in 1 until coords.size) {
                    if (i !in gaps) drawLine(pathColor,coords[i-1],coords[i],strokeWidth=2.dp.toPx(),pathEffect=dashed)
                }
                coords.forEach { at -> drawCircle(pathColor, 2.dp.toPx(), at) }
                // Draw endpoints and selection above all samples, including overlapping points.
                drawCircle(colors.secondary, 7.dp.toPx(), coords.first())
                drawCircle(colors.surfaceContainerHigh, 3.dp.toPx(), coords.first())
                if (coords.size > 1) {
                    val last = coords.last()
                    val r = 6.dp.toPx()
                    drawRect(pathColor, topLeft = last - Offset(r,r),
                        size = androidx.compose.ui.geometry.Size(r*2,r*2))
                }
                selected?.takeIf { it in coords.indices }?.let { index ->
                    val at = coords[index]
                    drawCircle(colors.tertiary, 6.dp.toPx(), at)
                    drawCircle(colors.onSurface, 10.dp.toPx(), at, style = Stroke(2.dp.toPx()))
                }
                // Scale bar: one quarter of plot span at zoom 1, proportionally smaller in meters when zooming.
                val start = Offset(16.dp.toPx(),size.height-15.dp.toPx())
                val end = start+Offset(side*.2f,0f)
                drawLine(colors.onSurface,start,end,strokeWidth=2.dp.toPx())
                for (at in listOf(start,end)) drawLine(colors.onSurface,at-Offset(0f,4.dp.toPx()),at+Offset(0f,4.dp.toPx()),strokeWidth=2.dp.toPx())
            }
            Text("↑ N",Modifier.align(Alignment.TopEnd).padding(10.dp),style=MaterialTheme.typography.labelLarge)
        }
        Text(String.format(Locale.getDefault(),"Barra ≈ %.0f m · zoom %d %%",plot.spanMeters/(4*zoom), (zoom*100).roundToInt()),
            style=MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick={setZoom(zoom/1.5f)},enabled=zoom>1f,modifier=Modifier.weight(1f).heightIn(min=48.dp)) { Text("−") }
            OutlinedButton(onClick={setZoom(zoom*1.5f)},enabled=zoom<4f,modifier=Modifier.weight(1f).heightIn(min=48.dp)) { Text("+") }
            OutlinedButton(onClick={setZoom(1f)},modifier=Modifier.weight(2f).heightIn(min=48.dp)) { Text("Restablecer") }
        }
        Text("○ Inicio · ■ Última muestra · ◎ Punto seleccionado", style = MaterialTheme.typography.labelLarge)
        Text("La línea discontinua une muestras, no demuestra un camino transitable. Los intervalos amplios se dejan sin línea; tampoco los demás tramos están verificados.")
        if(onSelect != null) Text("Toca un punto para consultarlo o usa los botones de regreso.")
    }
}
