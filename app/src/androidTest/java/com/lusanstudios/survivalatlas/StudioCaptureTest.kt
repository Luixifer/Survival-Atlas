package com.lusanstudios.survivalatlas

import android.Manifest
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.core.TrailRecorder
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.TrailPoint
import com.lusanstudios.survivalatlas.data.journalKinds
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class StudioCaptureTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun captureWorkingStates() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue(InstrumentationRegistry.getArguments().getString("studioCapture") == "true")
        val context = instrumentation.targetContext
        val library = Library.open(context)
        val output = File(checkNotNull(context.getExternalFilesDir(null)), "studio")
        check(output.isDirectory || output.mkdirs())

        fun capture(file: String, label: String, scroll: Boolean = true, revealBelow: Boolean = false) {
            val node = app.onNodeWithText(label)
            if (scroll) node.performScrollTo()
            if (revealBelow) app.onRoot().performTouchInput {
                swipeUp(startY = height * .84f, endY = height * .53f, durationMillis = 600)
            }
            node.assertIsDisplayed()
            app.waitForIdle()
            instrumentation.waitForIdleSync()
            SystemClock.sleep(500)
            val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
            File(output, "$file.png").outputStream().use {
                check(image.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            image.recycle()
        }
        fun tap(label: String) = app.onNode(hasText(label) and hasClickAction()).performScrollTo().performClick()
        fun back() = app.onNodeWithContentDescription("Atrás").performClick()
        fun await(label: String) = app.waitUntil(30_000) {
            app.onAllNodesWithText(label).fetchSemanticsNodes().isNotEmpty()
        }

        val initialTheme = runBlocking { library.settings.first().theme }
        val initialGear = runBlocking { library.settings.first().gearLists.active.id }
        val point = TrailPoint(42.9082, -4.6950, 7.0, 1_798_000_000_000L)
        val route = listOf(
            point,
            point.copy(latitude = 42.9090, longitude = -4.6943, recordedAt = point.recordedAt + 70_000),
            point.copy(latitude = 42.9097, longitude = -4.6934, recordedAt = point.recordedAt + 150_000),
        )
        check(runBlocking { library.trail.first().isEmpty() && library.expeditions.first().isEmpty() &&
            library.journal.first().isEmpty() })
        try {
            for ((theme, slug) in listOf("Claro" to "claro", "Campo nocturno" to "nocturno", "Oscuro" to "oscuro")) {
                runBlocking { library.theme(theme) }
                app.activityRule.scenario.recreate()
                await("Guía de campo")
                capture("01-inicio-$slug", "Guía de campo", scroll = false)
            }

            app.onNodeWithContentDescription("Guardados").performClick()
            capture("02-favoritos-vacios", "Tu biblioteca de campo")
            tap("Notas personales")
            capture("03-notas-vacias", "Aún no tienes notas", scroll = false)
            back()
            app.onNodeWithContentDescription("Inicio").performClick()
            tap("Diario de expedición")
            capture("04-diario-vacio", "Todavía no tienes anotaciones.")
            runBlocking {
                library.saveJournal(null, "Mirador del bosque · ejemplo", journalKinds.first(),
                    "Niebla al amanecer. Dejamos secar la capa exterior antes de guardarla.", "", "")
                library.saveJournal(null, "Vuelta al refugio · ejemplo", journalKinds.last(),
                    "La senda de vuelta estaba húmeda. Volvimos con margen de luz.", "", "")
            }
            await("Mirador del bosque · ejemplo")
            capture("05-diario-con-anotaciones", "Mirador del bosque · ejemplo", revealBelow = true)
            back()

            runBlocking {
                library.createExpeditionList("Salida al bosque · ejemplo", listOf("Agua", "Mapa", "Linterna", "Ropa de abrigo"))
                val gear = library.settings.first().gearLists.active
                gear.items.take(2).forEach { library.checkGear(gear.id, it.id, true) }
            }
            tap("Preparar mi equipo")
            await("2 de 4 preparados")
            capture("06-lista-con-progreso", "2 de 4 preparados")
            back()

            runBlocking {
                route.forEach { check(library.appendTrail(it)) }
                library.archiveExpedition("Vuelta al refugio · ejemplo")
                route.forEach { check(library.appendTrail(it)) }
            }
            app.onNodeWithTag("home-return-trail").performScrollTo().performClick()
            tap("Ver expediciones guardadas")
            capture("07-historial-con-expedicion", "Vuelta al refugio · ejemplo", revealBelow = true)
            instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.ACCESS_COARSE_LOCATION)
            instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.ACCESS_FINE_LOCATION)
            tap("Iniciar regreso desde el último punto")
            await("Regreso asistido")
            tap("Actualizar GPS automáticamente")
            await("Posición de referencia actualizada.")
            capture("08-regreso-asistido", "Regreso asistido")
            tap("Detener actualización GPS")
            tap("Iniciar registro automático")
            await("Registro GPS activo")
            capture("09-registro-gps-activo", "Registro GPS activo")
            tap("Detener registro automático")
        } finally {
            TrailRecorder.stop(context)
            runBlocking {
                library.clearTrail()
                library.expeditions.first().filter { it.name.endsWith("· ejemplo") }.forEach { library.deleteExpedition(it.id) }
                library.journal.first().filter { it.title.endsWith("· ejemplo") }.forEach { library.deleteJournal(it.id) }
                val gear = library.settings.first().gearLists
                gear.lists.filter { it.name.endsWith("· ejemplo") }.forEach { library.removeGearList(it.id) }
                library.selectGearList(initialGear)
                library.theme(initialTheme)
            }
        }
    }
}
