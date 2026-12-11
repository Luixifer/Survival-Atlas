package com.lusanstudios.survivalatlas

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class PremiumCaptureTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun captureNavigation() {
        val profile = InstrumentationRegistry.getArguments().getString("captureProfile").orEmpty()
        assumeTrue(profile.isNotEmpty())
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val path = File(checkNotNull(instrumentation.targetContext.getExternalFilesDir(null)), "m11/$profile")
        check(path.mkdirs() || path.isDirectory)
        fun capture(name: String, visible: String) {
            val candidates = app.onAllNodesWithText(visible)
            check(candidates.fetchSemanticsNodes().indices.any { candidates[it].isDisplayed() }) { "No visible node for $visible" }
            app.waitForIdle()
            instrumentation.waitForIdleSync()
            // UiAutomation reads SurfaceFlinger after Compose semantics have settled.
            SystemClock.sleep(650)
            val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
            File(path, "$name.png").outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            image.recycle()
        }
        fun tap(label: String) { app.onNodeWithContentDescription(label).performClick() }
        fun scrollTap(label: String) { app.onNodeWithText(label).performScrollTo().performClick() }
        fun back() { app.onNodeWithContentDescription("Atrás").performClick() }

        tap("Ajustes")
        val theme = if (profile.startsWith("claro")) "Claro" else if (profile.startsWith("nocturno")) "Campo nocturno" else "Oscuro"
        app.onNodeWithTag("choice-Tema-$theme").performScrollTo().performClick()
        back()
        listOf("Inicio", "Explorar", "Herramientas", "Guardados").forEach { label ->
            app.onNodeWithContentDescription(label).assertHasClickAction().assertHeightIsAtLeast(48.dp)
        }
        app.waitUntil(30_000) { app.onAllNodesWithTag("home-catalog-ready", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Acceso rápido en campo").performScrollTo()
        capture("01-inicio", "Acceso rápido en campo")
        app.onNodeWithTag("home-tool-compass").performScrollTo()
        capture("21-accesos-instrumentos", "Brújula")
        app.onNodeWithText("Buscar fichas").performScrollTo()
        scrollTap("Buscar fichas")
        capture("02-busqueda", "Buscar por tema")
        back()
        scrollTap("Antes de salir")
        capture("19-coleccion", "Antes de salir")
        back()
        scrollTap("Planificar expedición")
        capture("22-planificador", "Planificar expedición")
        back()
        scrollTap("Diario de expedición")
        capture("23-diario", "Diario de expedición")
        back()
        scrollTap("Academia de campo")
        capture("24-academia", "Academia de campo")
        back()
        app.onNodeWithTag("home-return-trail").performScrollTo().performClick()
        capture("25-puntos", "Puntos de referencia")
        app.onNodeWithText("Ruta de regreso").performScrollTo()
        capture("26-regreso", "Ruta de regreso")
        app.onNodeWithText("Historial de expediciones").performScrollTo()
        capture("27-historial", "Historial de expediciones")
        back()
        tap("Explorar")
        // Derive the expected Spanish catalog count from the packaged assets, not a stale literal.
        val assets = instrumentation.targetContext.assets
        val count = assets.list("").orEmpty().filter { it.endsWith(".json") }.sumOf { file ->
            val rows = org.json.JSONArray(assets.open(file).bufferedReader(Charsets.UTF_8).use { it.readText() })
            (0 until rows.length()).count { rows.getJSONObject(it).getString("locale") == "es" }
        }
        check(count >= 208)
        capture("03-explorar", "16 categorías · $count fichas")
        app.onNodeWithText("Emergencias domésticas").performScrollTo()
        capture("04-explorar-final", "Emergencias domésticas")
        scrollTap("Orientación")
        capture("05-categoria", "Orientación")
        val entry = "Guarda el punto de inicio"
        app.onNodeWithTag("library-list").performScrollToKey("navigation_intro")
        scrollTap(entry)
        capture("06-ficha", entry)
        app.onNodeWithTag("entry-open-index").performScrollTo().performClick()
        capture("20-indice", "Índice de la ficha")
        app.onNode(hasText("Guía") and hasClickAction()).performClick()
        capture("07-ficha-guia", "Iniciar práctica guiada")
        back()
        back()
        tap("Herramientas")
        capture("08-herramientas", "Herramientas")
        scrollTap("Brújula")
        capture("09-brujula", "Brújula")
        back()
        scrollTap("Coordenadas")
        capture("10-coordenadas", "Consultar posición")
        back()
        scrollTap("Linterna")
        capture("11-linterna", "Linterna")
        back()
        scrollTap("Lista de equipo")
        capture("12-equipo", "Lista de equipo")
        scrollTap("Mis listas")
        capture("17-mis-listas", "Mis listas de equipo")
        back()
        back()
        scrollTap("Emergencias")
        capture("13-emergencias", "Emergencias")
        back()
        tap("Guardados")
        capture("14-guardados", "Tu biblioteca de campo")
        scrollTap("Notas personales")
        capture("18-notas", "Notas personales")
        back()
        app.onNodeWithContentDescription("Ajustes").performClick()
        capture("15-ajustes", "Ajustes")
        app.onNodeWithText("LUSAN STUDIOS").performScrollTo()
        capture("16-ajustes-acerca-de", "LUSAN STUDIOS")
    }
}
