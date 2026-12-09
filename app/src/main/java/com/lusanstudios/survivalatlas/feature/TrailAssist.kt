package com.lusanstudios.survivalatlas.feature

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lusanstudios.survivalatlas.core.Coordinates
import com.lusanstudios.survivalatlas.core.Position
import com.lusanstudios.survivalatlas.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@Composable
internal fun TrailAssist(points: List<TrailPoint>, index: Int, manualPosition: Location?, onPrevious: () -> Unit) {
    val context=LocalContext.current
    val owner=LocalLifecycleOwner.current
    val source=remember(context){Coordinates(context)}
    var active by remember { mutableStateOf(false) }
    var live by remember { mutableStateOf<Location?>(null) }
    var status by remember { mutableStateOf("") }
    val fine=Manifest.permission.ACCESS_FINE_LOCATION
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){ grants ->
        if(grants[fine]==true && owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) active=true
        else status="Permiso preciso no disponible. Puedes volver a iniciar la consulta."
    }
    LaunchedEffect(active,owner,source){
        if(!active){live=null;return@LaunchedEffect}
        owner.lifecycle.currentStateFlow.collectLatest { state ->
            if(!state.isAtLeast(Lifecycle.State.RESUMED)){
                active=false;live=null;status="Consulta detenida al abandonar la pantalla activa."
                return@collectLatest
            }
            while(active){
                live=null
                if(context.checkSelfPermission(fine)!=PackageManager.PERMISSION_GRANTED){
                    active=false;status="Consulta detenida: permiso preciso no disponible.";break
                }
                status="Actualizando posición…"
                val result=source.read(true)
                if(result is Position.Disabled || result is Position.Missing || result is Position.Denied || result is Position.Error){
                    active=false;status="Consulta detenida: GPS o permiso no disponible.";break
                }
                live=(result as? Position.Fixed)?.takeIf{it.precisePermission}?.location?.takeIf{it.assistSample()!=null}
                status=if(live==null) "Sin posición suficientemente precisa y reciente." else "Posición de referencia actualizada."
                val age = live?.let { SystemClock.elapsedRealtimeNanos()-it.elapsedRealtimeNanos }
                val visibleFor = age?.let { ((30_000_000_000L-it)/1_000_000L).coerceIn(0L,10_000L) } ?: 0L
                delay(visibleFor)
                live=null
                delay(10_000L-visibleFor)
            }
        }
    }
    val current=(if(active) live else manualPosition)?.takeIf{it.assistSample()!=null}
    val sample=current?.assistSample()
    val hint=sample?.let{trailReturnHint(points,index,it)}
    val target=points[index]
    NavigationPanel("Regreso asistido", "navigation", active) {
        Text("Consulta de posición voluntaria. No es navegación giro a giro ni detección de obstáculos.")
        Text("Punto ${index + 1} de ${points.size}", style = MaterialTheme.typography.titleLarge)
    }
    OutlinedButton(onClick={
        if(active){active=false;live=null;status="Consulta automática detenida."}
        else if(context.checkSelfPermission(fine)==PackageManager.PERMISSION_GRANTED) active=true
        else permission.launch(arrayOf(fine,Manifest.permission.ACCESS_COARSE_LOCATION))
    },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
        Text(if(active) "Detener actualización GPS" else "Actualizar GPS automáticamente")
    }
    if(status.isNotBlank()) Text(status)
    Text(String.format(Locale.getDefault(),"Tramos registrados restantes desde este punto: %.0f m",trailSegmentMeters(points.take(index+1))))
    if(hint==null){
        Text("Sin lectura reciente con precisión estimada de 30 m o mejor. No se calcula dirección ni desviación.")
    } else {
        when {
            hint.possibleDeviation -> Text("Posible separación del tramo recto entre puntos. Detente en un lugar seguro y contrasta el terreno y tus referencias.",
                color=MaterialTheme.colorScheme.error,style=MaterialTheme.typography.titleMedium)
            hint.nearTarget -> Text("Posible proximidad al punto. Confirma visualmente; el GPS no demuestra que hayas llegado.")
            else -> Text("Compara la dirección con el terreno y tus referencias.")
        }
        hint.segmentOffset?.let{
            Text(String.format(Locale.getDefault(),"Separación del segmento recto: ≈ %.0f m",it))
        } ?: Text("Sin comparación de tramo: no existe un punto posterior o la separación entre muestras es demasiado grande.")
        Text("No recibir un aviso no confirma que estés en el camino correcto.")
    }
    ReturnBearingCard(Waypoint("trail-$index","Punto ${index+1}","Referencia",target.latitude,target.longitude,target.accuracy,target.recordedAt),current)
    if(index>0) OutlinedButton(onClick=onPrevious,modifier=Modifier.fillMaxWidth().heightIn(min=52.dp)){
        Text("He comprobado el punto · ver anterior")
    } else Text("Inicio seleccionado. Comprueba físicamente el lugar antes de finalizar.")
}

private fun Location.assistSample(): TrailPoint? {
    if(!hasAccuracy() || !trailSampleFresh(SystemClock.elapsedRealtimeNanos()-elapsedRealtimeNanos)) return null
    return TrailPoint(latitude,longitude,accuracy.toDouble(),time).takeIf(::validTrailPoint)
}
