package com.lusanstudios.survivalatlas

import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
        val profile = InstrumentationRegistry.getArguments().getString("captureProfile")
        assumeTrue(profile != null)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val path = File(checkNotNull(instrumentation.targetContext.getExternalFilesDir(null)), "m11/$profile")
        check(path.mkdirs() || path.isDirectory)
        fun capture(name: String) {
            app.waitForIdle()
            val image = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
            File(path, "$name.png").outputStream().use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            image.recycle()
        }
        fun tap(label: String) { app.onNodeWithText(label).performClick() }
        fun scrollTap(label: String) { app.onNodeWithText(label).performScrollTo().performClick() }
        fun back() { app.onNodeWithContentDescription("Atrás").performClick() }

        app.waitUntil(30_000) { app.onAllNodesWithText("1 ficha demo").fetchSemanticsNodes().isNotEmpty() }
        capture("01-inicio")
        scrollTap("Buscar fichas")
        capture("02-busqueda")
        back()
        tap("Explorar")
        capture("03-explorar")
        app.onNodeWithText("Emergencias domésticas").performScrollTo()
        capture("04-explorar-final")
        scrollTap("Orientación")
        capture("05-categoria")
        val entry = "Guarda el punto de inicio"
        scrollTap(entry)
        capture("06-ficha")
        app.onNodeWithText("Guía").performScrollTo()
        capture("07-ficha-guia")
        back()
        back()
        tap("Herramientas")
        capture("08-herramientas")
        scrollTap("Brújula")
        capture("09-brujula")
        back()
        scrollTap("Coordenadas")
        capture("10-coordenadas")
        back()
        scrollTap("Linterna")
        capture("11-linterna")
        back()
        scrollTap("Lista de equipo")
        capture("12-equipo")
        back()
        scrollTap("Emergencias")
        capture("13-emergencias")
        back()
        tap("Guardados")
        capture("14-guardados")
        app.onNodeWithContentDescription("Ajustes").performClick()
        capture("15-ajustes")
        app.onNodeWithText("LUSAN STUDIOS").performScrollTo()
        capture("16-ajustes-acerca-de")
    }
}
