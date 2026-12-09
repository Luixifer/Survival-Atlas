package com.lusanstudios.survivalatlas.feature

import android.location.Location
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*
import java.util.Locale
import kotlin.math.*

@Composable
internal fun ReturnBearingCard(point: Waypoint, position: Location?) {
    Plate {
        FieldSection("Destino seleccionado")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            com.lusanstudios.survivalatlas.core.FieldIcon("pin", dimension = 30)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(point.name, style = MaterialTheme.typography.headlineSmall)
                Text(point.kind)
            }
        }
        Text(String.format(Locale.US, "%.5f, %.5f", point.latitude, point.longitude))
        Text("Referencia geográfica · no es una ruta de vuelta", style = MaterialTheme.typography.labelLarge)
        if (position == null) {
            Text("Consulta una posición GPS reciente para mostrar la dirección.")
            ReturnOrientationDial(null, null)
        } else {
            val result = returnEstimate(
                waypointDirection(position.latitude, position.longitude, point.latitude, point.longitude),
                position.accuracy.toDouble(), point.accuracy)
            InstrumentReadout("Distancia aproximada en línea recta",
                if (result.meters < 1000) String.format(Locale.getDefault(), "%.0f m", result.meters)
                else String.format(Locale.getDefault(), "%.2f km", result.meters / 1000))
            ReturnOrientationDial(result.bearing, position)
            val bearing = result.bearing
            if (bearing == null) {
                Text("Dirección no disponible: demasiado cerca o geometría imprecisa.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                InstrumentReadout("Rumbo respecto al norte verdadero",
                    "${bearingDisplayDegrees(bearing)}° · ${bearingLabel(bearing)}")
            }
            Text("Precisión estimada de la posición actual: ±${ceil(position.accuracy.toDouble()).toInt()} m")
            Text(result.accuracySum?.let { "Suma orientativa de precisiones: ${ceil(it).toInt()} m; no garantiza el error real." }
                ?: "Precisión del destino desconocida: coordenadas manuales. La distancia y dirección pueden ser erróneas.")
        }
        HorizontalDivider()
        Text("La vista fija señala el norte verdadero. La dinámica usa los sensores del teléfono; no es una ruta navegable.")
        Surface(shape = FieldShape, color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer) {
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.lusanstudios.survivalatlas.core.FieldIcon("warning", MaterialTheme.colorScheme.onTertiaryContainer)
                Text("No detecta obstáculos, precipicios, ríos ni caminos. No sigas una flecha sin verificar el mapa y el terreno.",
                    Modifier.weight(1f))
            }
        }
        Text("Una distancia pequeña no confirma que hayas llegado.")
    }
}

@Composable
internal fun BearingDial(bearing: Double?, relativeMode: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val accent = scheme.primary
    val muted = scheme.onSurfaceVariant
    Box(Modifier.fillMaxWidth().height(220.dp).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(24.dp)) {
                val r = size.minDimension / 2
                val c = center
                fun radial(deg: Double, scale: Float): Offset {
                    val a = Math.toRadians(deg)
                    return c + Offset((sin(a)*r*scale).toFloat(), (-cos(a)*r*scale).toFloat())
                }
                drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(
                    listOf(scheme.surfaceContainerHigh, scheme.surfaceContainerLowest), center = c, radius = r), r, c)
                drawCircle(scheme.outlineVariant, r * .70f, c, style = Stroke(1.dp.toPx()))
                drawCircle(scheme.outlineVariant, r * .40f, c, style = Stroke(1.dp.toPx()))
                drawCircle(muted, r, c, style = Stroke(width = 1.dp.toPx()))
                for (i in 0 until 36) {
                    val major = i % 9 == 0
                    drawLine(muted, radial(i*10.0, if(major) .80f else .91f), radial(i*10.0,.98f),
                        strokeWidth = (if(major) 2.dp else 1.dp).toPx(), cap = StrokeCap.Round)
                }
                if (bearing != null) {
                    val arrow = Path().apply {
                        val tip = radial(bearing,.79f)
                        val left = radial(bearing-145,.24f)
                        val right = radial(bearing+145,.24f)
                        val tail = radial(bearing+180,.55f)
                        moveTo(tip.x,tip.y); lineTo(right.x,right.y)
                        lineTo(tail.x,tail.y); lineTo(left.x,left.y); close()
                    }
                    drawPath(arrow,accent)
                }
                drawCircle(muted, 3.dp.toPx(), c)
            }
            Text(if (relativeMode) "Frente" else "N",Modifier.align(Alignment.TopCenter),style=MaterialTheme.typography.labelLarge)
            Text(if (relativeMode) "Dcha." else "E",Modifier.align(Alignment.CenterEnd),style=MaterialTheme.typography.labelLarge)
            Text(if (relativeMode) "Atrás" else "S",Modifier.align(Alignment.BottomCenter),style=MaterialTheme.typography.labelLarge)
            Text(if (relativeMode) "Izq." else "O",Modifier.align(Alignment.CenterStart),style=MaterialTheme.typography.labelLarge)
        }
    }
}
