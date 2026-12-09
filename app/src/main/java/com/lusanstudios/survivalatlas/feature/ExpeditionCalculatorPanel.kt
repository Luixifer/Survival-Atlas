package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.core.expeditionNumber
import com.lusanstudios.survivalatlas.core.expeditionDurationMinutes
import com.lusanstudios.survivalatlas.core.expeditionAverageSpeed
import com.lusanstudios.survivalatlas.core.expeditionSupplies
import java.util.Locale

@Composable
internal fun ExpeditionCalculatorPanel() {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    Heading("Calculadoras de expedición")
    Text("Estimaciones matemáticas sin conexión. Introduce tus propios datos.")
    listOf("Duración de ruta", "Velocidad media", "Provisiones").forEachIndexed { index, label ->
        FilterChip(selected = mode == index, onClick = { mode = index },
            label = { Text(label) }, modifier = Modifier.fillMaxWidth())
    }
    key(mode) {
        when (mode) {
            0 -> RouteDuration()
            1 -> AverageSpeed()
            else -> Supplies()
        }
    }
}

@Composable
private fun ExpeditionInput(label: String, value: String, change: (String) -> Unit, integer: Boolean = false) {
    OutlinedTextField(value = value, onValueChange = { if (it.length <= 12) change(it) },
        modifier = Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (integer) KeyboardType.Number else KeyboardType.Decimal),
        isError = value.isNotBlank() && if (integer) value.toIntOrNull() == null else expeditionNumber(value) == null)
}

@Composable
private fun ExpeditionResult(result: String?, hint: String) {
    Plate {
        Text("Resultado estimado", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        Text(result ?: "—", style = MaterialTheme.typography.headlineMedium)
        Text(hint, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun RouteDuration() {
    var distance by rememberSaveable { mutableStateOf("") }
    var speed by rememberSaveable { mutableStateOf("") }
    var breaks by rememberSaveable { mutableStateOf("0") }
    ExpeditionInput("Distancia (km)", distance, { distance = it })
    ExpeditionInput("Velocidad prevista (km/h)", speed, { speed = it })
    ExpeditionInput("Pausas totales (min)", breaks, { breaks = it })
    val minutes = expeditionDurationMinutes(expeditionNumber(distance) ?: Double.NaN,
        expeditionNumber(speed) ?: Double.NaN, expeditionNumber(breaks) ?: Double.NaN)
    ExpeditionResult(minutes?.let { "${it / 60} h ${it % 60} min" },
        "Distancia ÷ velocidad + pausas. Rangos: 0,01–10.000 km; 0,1–100 km/h; pausas hasta 14.400 min.")
    Text("No incorpora desnivel, obstáculos ni cambios meteorológicos. No determina una hora de llegada segura.")
}

@Composable
private fun AverageSpeed() {
    var distance by rememberSaveable { mutableStateOf("") }
    var minutes by rememberSaveable { mutableStateOf("") }
    ExpeditionInput("Distancia recorrida (km)", distance, { distance = it })
    ExpeditionInput("Tiempo total (min)", minutes, { minutes = it })
    val speed = expeditionAverageSpeed(expeditionNumber(distance) ?: Double.NaN,
        expeditionNumber(minutes) ?: Double.NaN)
    ExpeditionResult(speed?.let { String.format(Locale.forLanguageTag("es-ES"), "%.2f km/h", it) },
        "Distancia ÷ tiempo total en horas. Rangos: 0,01–10.000 km; 1–144.000 min.")
    Text("Incluye en el tiempo las pausas si deseas calcular la velocidad media de toda la salida.")
}

@Composable
private fun Supplies() {
    var people by rememberSaveable { mutableStateOf("") }
    var days by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var extra by rememberSaveable { mutableStateOf("0") }
    ExpeditionInput("Personas", people, { people = it }, integer = true)
    ExpeditionInput("Días", days, { days = it })
    ExpeditionInput("Cantidad por persona y día", amount, { amount = it })
    ExpeditionInput("Margen adicional (%)", extra, { extra = it })
    val total = expeditionSupplies(people.toIntOrNull() ?: 0, expeditionNumber(days) ?: Double.NaN,
        expeditionNumber(amount) ?: Double.NaN, expeditionNumber(extra) ?: Double.NaN)
    ExpeditionResult(total?.let { String.format(Locale.forLanguageTag("es-ES"), "%.2f unidades", it) },
        "Personas × días × cantidad diaria × (1 + margen/100). Conserva la unidad que has elegido: litros, kg o raciones. Rangos: 1–100 personas; 0,01–100 días; cantidad 0,01–1.000; margen 0–100 %.")
    Text("No recomienda cantidades de agua, calorías ni reservas mínimas. Debes establecerlas según necesidades reales y orientación cualificada.")
}
