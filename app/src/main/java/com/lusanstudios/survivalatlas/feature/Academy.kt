package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lusanstudios.survivalatlas.data.AcademyModule
import com.lusanstudios.survivalatlas.data.academyModules

@Composable
internal fun AcademyHome(correctIds: Set<String>, open: (String) -> Unit) {
    val total = academyModules.sumOf { it.questions.size }
    val complete = academyModules.sumOf { it.completed(correctIds) }
    Page {
        Cover(categoryArt("navigation"), Modifier.fillMaxWidth().height(150.dp))
        Heading("Academia de campo")
        Text("Práctica offline · Prototipo no revisado", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Plate {
            Text("Mi progreso", style = MaterialTheme.typography.titleLarge)
            Text("$complete de $total preguntas acertadas al menos una vez")
            LinearProgressIndicator(progress = { complete.toFloat() / total }, modifier = Modifier.fillMaxWidth())
            Text("No es una certificación ni una guía de emergencia.", style = MaterialTheme.typography.bodyMedium)
        }
        academyModules.forEach { module ->
            Card(onClick = { open(module.id) }, shape = FieldShape, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Cover(categoryArt(module.category), Modifier.fillMaxWidth().height(100.dp))
                    Text(module.title, style = MaterialTheme.typography.titleLarge)
                    Text(module.summary)
                    val done = module.completed(correctIds)
                    LinearProgressIndicator(progress = { done.toFloat() / module.questions.size }, modifier = Modifier.fillMaxWidth())
                    Text("$done / ${module.questions.size} acertadas · Practicar", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun AcademyLesson(module: AcademyModule, recordCorrect: (String) -> Unit) {
    var index by rememberSaveable(module.id) { mutableIntStateOf(0) }
    var selected by rememberSaveable(module.id, index) { mutableIntStateOf(-1) }
    var submitted by rememberSaveable(module.id, index) { mutableStateOf(false) }
    var score by rememberSaveable(module.id) { mutableIntStateOf(0) }
    Page {
        Heading(module.title)
        Text("Práctica · Prototipo no revisado", color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(progress = { index.toFloat() / module.questions.size }, modifier = Modifier.fillMaxWidth())
        if (index >= module.questions.size) {
            Plate {
                Text("Práctica completada", style = MaterialTheme.typography.headlineSmall)
                Text("$score de ${module.questions.size} respuestas correctas en esta sesión",
                    style = MaterialTheme.typography.titleLarge)
                Text("Repite el módulo para practicar de nuevo. El progreso no acredita competencias de supervivencia.")
                Button(onClick = { index = 0; score = 0 }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Repetir práctica")
                }
            }
        } else {
            val question = module.questions[index]
            Text("Pregunta ${index + 1} de ${module.questions.size}", style = MaterialTheme.typography.labelLarge)
            Heading(question.prompt)
            question.options.forEachIndexed { answer, text ->
                OutlinedButton(
                    onClick = { selected = answer }, enabled = !submitted,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RadioButton(selected = selected == answer, onClick = null, enabled = !submitted)
                        Text(text, Modifier.weight(1f))
                    }
                }
            }
            if (!submitted) {
                Button(onClick = {
                    submitted = true
                    if (question.isCorrect(selected)) { score++; recordCorrect(question.id) }
                }, enabled = selected in question.options.indices, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Comprobar respuesta")
                }
            } else {
                Plate {
                    Text(if (question.isCorrect(selected)) "Respuesta correcta" else "Vamos a repasarlo",
                        style = MaterialTheme.typography.titleLarge)
                    Text("Respuesta: ${question.options[question.correct]}", style = MaterialTheme.typography.titleMedium)
                    Text(question.explanation)
                }
                Button(onClick = { index++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (index + 1 == module.questions.size) "Ver resultado" else "Siguiente pregunta")
                }
            }
        }
    }
}
