package com.lusanstudios.survivalatlas

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.exportExpeditionGpx
import com.lusanstudios.survivalatlas.data.gpxNamespace
import com.lusanstudios.survivalatlas.data.importExpeditionGpx
import com.lusanstudios.survivalatlas.data.unknownImportedAccuracy
import java.io.File
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class EditorialDeliveryTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val library get() = Library.open(instrumentation.targetContext)

    @Test fun photographGuides() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("editorialCapture") == "true")
        val ids = listOf("weather_cloud_shapes", "water_source_assessment", "water_treatment_basics",
            "shelter_ground_insulation", "fire_stove_precheck", "equipment_pocket_backup",
            "equipment_daypack", "equipment_light_check", "first_aid_pack_review", "rescue_visibility_kit", "bushcraft_pad_leak", "shelter_condensation", "shelter_drying_storage", "shelter_cold_backup",
            "bushcraft_repair_kit", "bushcraft_fabric_patch", "bushcraft_pack_out")
        app.waitUntil(45_000) {
            app.onAllNodesWithTag("home-catalog-ready", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        runBlocking { library.theme("Oscuro") }
        val catalog = runBlocking { library.entries.first { entries -> ids.all { id -> entries.any { it.id == id } } } }
        var pictures = 0
        for (id in ids) {
            val entry = catalog.first { it.id == id }
            tap("Buscar fichas")
            app.onNode(hasText("Buscar por tema")).performTextInput(entry.title)
            app.onNode(hasText("Buscar por tema")).performImeAction()
            app.onNodeWithTag("library-list").performScrollToKey(id)
            app.onAllNodesWithText("Incluye recreación fotográfica").onFirst().assertIsDisplayed()
            app.runOnIdle {
                app.activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
                    ?.hideSoftInputFromWindow(app.activity.window.decorView.windowToken, 0)
            }
            tap(entry.title)
            app.onNodeWithTag("entry-editorial-title").assertTextEquals(entry.title).assertIsDisplayed()
            app.onNodeWithTag("entry-review-status").assertTextEquals("Demo / no revisada").assertIsDisplayed()
            capture("ficha-cabecera-$id")
            app.onAllNodesWithText("Referencia visual de campo").onFirst().performScrollTo().assertIsDisplayed()
            app.onAllNodesWithText("Recreación fotográfica generada por IA")
                .onFirst().performScrollTo().assertIsDisplayed()
            capture("ficha-$id")
            if (id == ids.first()) {
                for ((theme, slug) in listOf("Claro" to "claro", "Campo nocturno" to "nocturno")) {
                    runBlocking { library.theme(theme) }
                    android.os.SystemClock.sleep(650)
                    capture("ficha-tema-$slug")
                }
                runBlocking { library.theme("Oscuro") }
            }
            tap("Iniciar práctica guiada")
            entry.steps.forEachIndexed { index, step ->
                app.waitUntil(5_000) {
                    runCatching {
                        app.onNodeWithTag("guided-step-heading")
                            .assertTextEquals("Paso ${index + 1} de ${entry.steps.size}")
                            .assertIsDisplayed()
                    }.isSuccess
                }
                capture("guided-${id}-${index + 1}")
                val asset = step.asset
                if (asset != null && asset.startsWith("photo_")) {
                    val alt = checkNotNull(step.alt)
                    app.onNodeWithContentDescription(alt).performScrollTo().assertIsDisplayed()
                    tap("Ampliar imagen")
                    app.onNode(hasTestTag("illustration-canvas") and hasContentDescription(alt)).assertIsDisplayed()
                    app.onNodeWithText("Ampliar").performClick()
                    app.onNodeWithText("Ampliación 150 %").assertIsDisplayed()
                    app.onNodeWithText("Restablecer vista").performClick()
                    app.onNodeWithText("Ampliación 100 %").assertIsDisplayed()
                    capture(asset)
                    app.onNodeWithText("Cerrar visor").performClick()
                    pictures++
                }
                if (index < entry.steps.lastIndex) tap("Siguiente")
            }
            back()
            back()
        }
        check(pictures == 20)
    }

    @Test fun shelterVectorGuides() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("editorialCapture") == "true")
        val ids = listOf("shelter_camp_permission_and_facilities", "shelter_sleep_system_inventory",
            "shelter_severe_weather_exit_plan")
        app.waitUntil(45_000) {
            app.onAllNodesWithTag("home-catalog-ready", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        val catalog = runBlocking { library.entries.first { entries -> ids.all { id -> entries.any { it.id == id } } } }
        for (id in ids) {
            val entry = catalog.single { it.id == id }
            val visual = entry.steps[1]
            val asset = checkNotNull(visual.asset)
            check(asset.startsWith("diagram_"))
            val alt = checkNotNull(visual.alt)
            tap("Buscar fichas")
            app.onNode(hasText("Buscar por tema")).performTextInput(entry.title)
            app.onNode(hasText("Buscar por tema")).performImeAction()
            app.waitUntil(20_000) {
                runCatching { app.onNodeWithTag("library-list").performScrollToKey(id) }.isSuccess
            }
            tap(entry.title)
            app.onNodeWithTag("entry-editorial-title").assertTextEquals(entry.title)
            app.onNodeWithTag("entry-review-status").assertTextEquals("Demo / no revisada")
            app.onNodeWithTag("reader-photo-hero").assertIsDisplayed()
            capture("premium-reader-header-$id")
            app.onNodeWithTag("reader-summary").performScrollTo().assertIsDisplayed()
            capture("premium-reader-summary-$id")
            app.onNodeWithTag("reader-warnings").performScrollTo().assertIsDisplayed()
            capture("premium-reader-warnings-$id")
            app.onNodeWithTag("reader-equipment").performScrollTo().assertIsDisplayed()
            capture("premium-reader-equipment-$id")
            app.onNodeWithTag("reader-guided-cta").performScrollTo().assertIsDisplayed()
            tap("Iniciar práctica guiada")
            app.onNodeWithTag("guided-step-heading").assertTextEquals("Paso 1 de 3")
            tap("Siguiente")
            app.onNodeWithTag("guided-step-heading").assertTextEquals("Paso 2 de 3")
            app.onNodeWithContentDescription(alt).performScrollTo().assertIsDisplayed()
            capture("shelter-step-$id")
            tap("Ampliar ilustración")
            app.onNode(hasTestTag("illustration-canvas") and hasContentDescription(alt)).assertIsDisplayed()
            app.onNodeWithText("Ampliar", substring = false).performClick()
            app.onNodeWithText("Ampliación 150 %").assertIsDisplayed()
            capture("shelter-zoom-$asset")
            app.onNodeWithText("Restablecer vista").performClick()
            app.onNodeWithText("Ampliación 100 %").assertIsDisplayed()
            app.onNodeWithText("Cerrar visor").performClick()
            tap("Siguiente")
            app.onNodeWithTag("guided-step-heading").assertTextEquals("Paso 3 de 3")
            tap("Finalizar")
            app.onNodeWithText("Iniciar práctica guiada").performScrollTo().assertIsDisplayed()
            back()
            back()
        }
    }

    @Test fun externalGpxAfterReopening() {
        val phase = InstrumentationRegistry.getArguments().getString("gpxCapture")
        assumeTrue(phase == "store" || phase == "reopen")
        val name = "Prueba sintética · 3060 puntos"
        if (phase == "store") {
            val xml = buildString {
                append("<gpx xmlns=\"$gpxNamespace\" version=\"1.1\" creator=\"Atlas QA\"><trk><name><![CDATA[$name]]></name><trkseg>")
                repeat(3060) { i ->
                    append("<trkpt lat=\"${42.0 + i / 1_000_000.0}\" lon=\"-4.0\"><time>${Instant.ofEpochSecond(1_790_000_000L + i)}</time></trkpt>")
                }
                append("</trkseg></trk></gpx>")
            }
            val decoded = importExpeditionGpx(xml.byteInputStream())
            check(decoded.points.size == 3060)
            runBlocking { library.importExpedition(decoded) }
        } else {
            val saved = runBlocking { library.expeditions.first().single { it.name == name } }
            try {
                check(saved.imported && saved.points.size == 3060)
                check(saved.points.all { it.accuracy == unknownImportedAccuracy })
                check(runBlocking { library.trail.first().isEmpty() })
                val exported = exportExpeditionGpx(saved)
                check(!exported.contains("<atlas:accuracyMeters>"))
                check(importExpeditionGpx(exported.byteInputStream()).points == saved.points)
                val restored = runCatching { runBlocking { library.restoreExpedition(saved.id) } }
                check(restored.isFailure)
                app.onNodeWithTag("home-return-trail").performScrollTo().performClick()
                tap("Ver expediciones guardadas")
                app.onNodeWithText("GPX importado · datos no verificados · solo consulta").performScrollTo().assertIsDisplayed()
                app.onNodeWithText("3060 puntos ·", substring = true).performScrollTo().assertIsDisplayed()
                capture("gpx-sintetico-3060")
                app.onNodeWithText("Recuperar copia como recorrido activo").performScrollTo().assertIsNotEnabled()
                tap("Ver croquis")
                app.onNodeWithText("Croquis del recorrido").performScrollTo().assertIsDisplayed()
                capture("gpx-sintetico-croquis")
            } finally {
                runBlocking { library.deleteExpedition(saved.id) }
            }
        }
    }

    private fun tap(text: String) = app.onNode(hasText(text) and hasClickAction() and !hasSetTextAction()).performScrollTo().performClick()
    private fun back() = app.onNodeWithContentDescription("Atrás").performClick()

    private fun capture(name: String) {
        app.waitForIdle()
        instrumentation.waitForIdleSync()
        // Compose semantics may be ready while the system compositor still displays a transition.
        android.os.SystemClock.sleep(750)
        app.waitForIdle()
        instrumentation.waitForIdleSync()
        val path = File(checkNotNull(instrumentation.targetContext.getExternalFilesDir(null)), "editorial")
        check(path.isDirectory || path.mkdirs())
        val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(path, "$name.png").outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        image.recycle()
    }
}
