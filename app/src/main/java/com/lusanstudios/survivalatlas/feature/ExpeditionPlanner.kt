package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import com.lusanstudios.survivalatlas.core.FieldIcon
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> PlanChoice(title: String, choices: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    Text(title, style = MaterialTheme.typography.titleMedium)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.forEach { choice ->
            FilterChip(selected = selected == choice, onClick = { onSelect(choice) },
                label = { Text(label(choice)) }, modifier = Modifier.heightIn(min = 48.dp))
        }
    }
}

@Composable
internal fun ExpeditionPlanner(
    entries: List<Entry>,
    createList: (String, List<String>, () -> Unit) -> Unit,
    openList: () -> Unit,
    openCategory: (String) -> Unit,
) {
    var terrain by rememberSaveable { mutableStateOf(ExpeditionTerrain.MOUNTAIN) }
    var duration by rememberSaveable { mutableStateOf(ExpeditionDuration.DAY) }
    var weather by rememberSaveable { mutableStateOf(ExpeditionWeather.MILD) }
    var activity by rememberSaveable { mutableStateOf(ExpeditionActivity.WALK) }
    val plan = expeditionPlan(terrain, duration, weather, activity)
    Page {
        FieldTitle("Planificar expedición", "equipment")
        Surface(shape = FieldShape, color = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer) {
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FieldIcon("warning", MaterialTheme.colorScheme.onTertiaryContainer)
                Text("Personaliza un borrador de preparación sin conexión. No comprueba el pronóstico ni la seguridad de una ruta.", Modifier.weight(1f))
            }
        }
        Plate {
            FieldSection("1 · Tu salida")
            PlanChoice("Entorno", ExpeditionTerrain.entries, terrain, { it.label }) { terrain = it }
            PlanChoice("Duración", ExpeditionDuration.entries, duration, { it.label }) { duration = it }
            PlanChoice("Condiciones previstas", ExpeditionWeather.entries, weather, { it.label }) { weather = it }
            PlanChoice("Actividad", ExpeditionActivity.entries, activity, { it.label }) { activity = it }
        }
        Plate {
            FieldSection("2 · Antes de salir")
            Text("${plan.checks.size} comprobaciones sugeridas", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            plan.checks.forEach { Text("• $it") }
        }
        Plate {
            FieldSection("3 · Equipo sugerido")
            InstrumentReadout("Elementos sugeridos para revisar", plan.equipment.size.toString())
            Text(plan.name, style = MaterialTheme.typography.titleMedium)
            plan.equipment.forEach { Text("• $it") }
            Text("La lista es orientativa y no exhaustiva. Podrás añadir, quitar y marcar elementos.")
            Button(onClick = { createList(plan.name, plan.equipment, openList) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text("Crear lista de expedición")
            }
        }
        FieldSection("4 · Guías relacionadas")
        categories.filter { it.id in plan.topics }.forEach { category ->
            val count = entries.count { it.category == category.id }
            FieldQuickAction(category.id, category.title, "$count fichas · Consulta la revisión de cada ficha") { openCategory(category.id) }
        }
    }
}
