package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.Entry

// Explicit editorial selection. No automatic diagnosis or generated advice.
internal data class EmergencyTopic(val id: String, val title: String, val icon: String, val entryIds: List<String>) {
    fun reviewedEntries(entries: List<Entry>): List<Entry> {
        val byId = entries.filter { !it.demo && !it.reviewer.isNullOrBlank() &&
            !it.revision.isNullOrBlank() && it.sources.isNotEmpty() }.associateBy { it.id }
        return entryIds.mapNotNull(byId::get)
    }
}

internal val emergencyTopics = listOf(
    EmergencyTopic("lost", "Me he perdido", "navigation", listOf("rescue_first_priorities", "rescue_report_location")),
    EmergencyTopic("water", "Falta de agua", "water", listOf("water_hydration_plan", "water_source_assessment", "water_treatment_basics")),
    EmergencyTopic("injury", "Persona herida o enferma", "first_aid", listOf("rescue_first_priorities", "first_aid_minor_wounds")),
    EmergencyTopic("cold", "Exposición al frío", "shelter", listOf("first_aid_cold_warning", "shelter_cold_backup")),
    EmergencyTopic("heat", "Exposición al calor", "weather", listOf("first_aid_heat_warning", "shelter_desert_shade")),
    EmergencyTopic("storm", "Tormenta o crecida", "weather", listOf("weather_desert_flood", "rescue_report_location")),
    EmergencyTopic("vehicle", "Emergencia con un vehículo", "mobility", listOf("mobility_road_accident", "mobility_snow_stranded")),
    EmergencyTopic("coast", "Emergencia en el agua", "water", listOf("mobility_rip_current", "mobility_float_help", "mobility_cold_water")),
)

@Composable
internal fun EmergencySituationSection(entries: List<Entry>, open: (String) -> Unit) {
    FieldSection("Consulta por situación")
    Text("Accesos a fichas revisadas. No sustituyen la llamada a emergencias ni la atención profesional.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    emergencyTopics.forEach { topic ->
        val count = topic.reviewedEntries(entries).size
        Surface(onClick = { open(topic.id) }, shape = FieldShape,
            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        FieldIcon(topic.icon, MaterialTheme.colorScheme.onPrimaryContainer, 26)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(topic.title, style = MaterialTheme.typography.titleMedium)
                    Text(when (count) {
                        0 -> "Sin fichas revisadas"
                        1 -> "1 ficha revisada"
                        else -> "$count fichas revisadas"
                    }, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FieldIcon("next")
            }
        }
    }
}

@Composable
internal fun EmergencyTopicPage(topic: EmergencyTopic, entries: List<Entry>, open: (String) -> Unit) {
    val context = LocalContext.current
    var dialError by remember { mutableStateOf(false) }
    Page {
        Heading(topic.title)
        Button(onClick = { dialError = !openSystemIntent(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError)) { Text("Abrir marcador con 112") }
        if (dialError) Text("Este dispositivo no dispone de un marcador accesible.")
        val reviewed = topic.reviewedEntries(entries)
        Plate {
            Text("Si necesitas ayuda urgente, utiliza el marcador del 112 (España/UE) o el número local. La app no realiza la llamada automáticamente.")
            if (reviewed.isEmpty()) Text("Todavía no hay fichas revisadas para esta situación. No utilices borradores como instrucciones de emergencia.")
            else Text("Consulta de referencia. Sigue las instrucciones de los profesionales.")
        }
        reviewed.forEach { entry -> EntryCard(entry, open) }
    }
}
