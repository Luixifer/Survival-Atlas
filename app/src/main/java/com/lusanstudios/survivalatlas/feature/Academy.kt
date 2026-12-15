package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.AcademyModule
import com.lusanstudios.survivalatlas.data.academyModules
import com.lusanstudios.survivalatlas.data.academyReviewIndexes

@Composable
internal fun AcademyHome(correctIds: Set<String>, open: (String) -> Unit) {
    val total = academyModules.sumOf { it.questions.size }
    val complete = academyModules.sumOf { it.completed(correctIds) }
    Page {
        Cover(categoryArt("navigation"), Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        FieldTitle("Academia de campo", "book")
        Text("Práctica offline · Prototipo no revisado", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Plate {
            Text("Mi progreso", style = MaterialTheme.typography.titleLarge)
            InstrumentReadout("Preguntas acertadas al menos una vez", "$complete / $total")
            Text("$complete de $total preguntas acertadas al menos una vez")
            Text("${academyModules.count { it.completed(correctIds) == it.questions.size }} de ${academyModules.size} módulos completados", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = { if (total > 0) complete.toFloat() / total else 0f }, modifier = Modifier.fillMaxWidth())
            Text("No es una certificación ni una guía de emergencia.", style = MaterialTheme.typography.bodyMedium)
        }
        val nextModule = academyModules.firstOrNull { it.completed(correctIds) < it.questions.size }
        ReaderContinuation(Modifier.testTag("academy-next-module")) {
            ReaderContinuationHeading(if (nextModule != null) "Tu siguiente módulo" else "Repasa lo aprendido", "book")
            if (nextModule != null) {
                Text("Módulo: ${nextModule.title}", style = MaterialTheme.typography.titleLarge, color = readerColors().text)
                ReaderBodyText(nextModule.summary)
                ReaderAction("Continuar aprendizaje", "reader-play", Modifier.fillMaxWidth(), primary = true) {
                    open(nextModule.id)
                }
            } else {
                ReaderBodyText("Has acertado todas las preguntas disponibles al menos una vez. Puedes volver a practicar cualquier módulo.")
            }
        }
        FieldSection("Todos los módulos")
        academyModules.forEach { module ->
            Card(onClick = { open(module.id) }, shape = FieldShape, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Cover(categoryArt(module.category), Modifier.fillMaxWidth().aspectRatio(16f / 7f))
                    val done = module.completed(correctIds)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FieldIcon(if (done == module.questions.size) "shield" else "book", dimension = 26)
                        Text(module.title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        FieldIcon("chevron")
                    }
                    Text(module.summary)
                    Text("$done / ${module.questions.size} acertadas", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary)
                    LinearProgressIndicator(progress = { done.toFloat() / module.questions.size }, modifier = Modifier.fillMaxWidth())
                    Text(when {
                        done == module.questions.size -> "Completado · Repasar"
                        done == 0 -> "Sin empezar · Practicar"
                        else -> "En progreso · Practicar"
                    }, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun AcademyLesson(module: AcademyModule, recordCorrect: (String) -> Unit) {
    var round by rememberSaveable(module.id) { mutableIntStateOf(0) }
    var indexes by rememberSaveable(module.id) { mutableStateOf(IntArray(module.questions.size) { it }) }
    var missed by rememberSaveable(module.id, round) { mutableStateOf(intArrayOf()) }
    var index by rememberSaveable(module.id, round) { mutableIntStateOf(0) }
    var selected by rememberSaveable(module.id, round, index) { mutableIntStateOf(-1) }
    var submitted by rememberSaveable(module.id, round, index) { mutableStateOf(false) }
    var score by rememberSaveable(module.id, round) { mutableIntStateOf(0) }
    Page {
        FieldTitle(module.title, "book")
        ReaderContinuation {
            ReaderBodyText(if (indexes.size == module.questions.size) "Práctica · Prototipo no revisado" else "Repaso de errores · Prototipo no revisado", quiet = true)
            val answered = (index + if (submitted && index < indexes.size) 1 else 0).coerceIn(0, indexes.size)
            ReaderBodyText("Respondidas: $answered de ${indexes.size}", Modifier.testTag("academy-answered"))
            LinearProgressIndicator(progress = { if (indexes.isEmpty()) 0f else answered.toFloat() / indexes.size },
                modifier = Modifier.fillMaxWidth(), color = readerColors().gold, trackColor = readerColors().ground)
        }
        if (index >= indexes.size) {
            Plate {
                Text("Práctica completada", style = MaterialTheme.typography.headlineSmall)
                InstrumentReadout("Aciertos en esta sesión", "$score / ${indexes.size}")
                Text("$score de ${indexes.size} respuestas correctas en esta sesión",
                    style = MaterialTheme.typography.titleLarge)
                LinearProgressIndicator(progress = { score.toFloat() / indexes.size }, modifier = Modifier.fillMaxWidth())
                Text("Repite el módulo para practicar de nuevo. El progreso no acredita competencias de supervivencia.")
                if (missed.isNotEmpty()) {
                    Text("${missed.size} preguntas para repasar")
                    Button(onClick = {
                        val next = academyReviewIndexes(module.questions.size, missed)
                        if (next.isNotEmpty()) { indexes = next; round++ }
                    }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text("Repasar errores")
                    }
                }
                OutlinedButton(onClick = { indexes = IntArray(module.questions.size) { it }; round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Repetir práctica")
                }
            }
        } else {
            val question = module.questions[indexes[index]]
            Text("Pregunta ${index + 1} de ${indexes.size}", style = MaterialTheme.typography.labelLarge)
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
                    if (!submitted && selected in question.options.indices) {
                        submitted = true
                        if (question.isCorrect(selected)) { score++; recordCorrect(question.id) }
                        else missed = missed + indexes[index]
                    }
                }, enabled = selected in question.options.indices, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Comprobar respuesta")
                }
            } else {
                val correct = question.isCorrect(selected)
                val colors = MaterialTheme.colorScheme
                Surface(shape = FieldShape,
                    color = if (correct) colors.primaryContainer else colors.tertiaryContainer,
                    contentColor = if (correct) colors.onPrimaryContainer else colors.onTertiaryContainer) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FieldIcon(if (correct) "shield" else "book",
                                if (correct) colors.onPrimaryContainer else colors.onTertiaryContainer)
                            Text(if (correct) "Respuesta correcta" else "Vamos a repasarlo",
                                Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        }
                        Text("Respuesta: ${question.options[question.correct]}", style = MaterialTheme.typography.titleMedium)
                        Text(question.explanation, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Button(onClick = { index++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(if (index + 1 == indexes.size) "Ver resultado" else "Siguiente pregunta")
                }
            }
        }
    }
}
