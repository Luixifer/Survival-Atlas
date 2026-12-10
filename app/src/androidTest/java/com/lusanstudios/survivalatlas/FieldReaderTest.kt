package com.lusanstudios.survivalatlas

import android.graphics.Bitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.fieldMaterialKey
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class FieldReaderTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun campReaderDisplaysNativeLayoutAndRetainsChecklist() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        val visualTheme = args.getString("readerTheme", "Oscuro")
        val evidenceOnly = args.getString("readerEvidenceOnly") == "true"
        val library = Library.open(instrumentation.targetContext)
        val id = "shelter_camp_permission_and_facilities"
        val title = "Comprueba permisos y servicios del campamento"
        val item = "Información oficial del área"
        val original = runBlocking { library.settings.first() }
        fun capture(name: String) {
            if (args.getString("readerCapture") != "true") return
            app.mainClock.advanceTimeBy(500)
            app.waitForIdle()
            instrumentation.waitForIdleSync()
            // The emulator compositor can present the previous navigation frame after Compose settles.
            android.os.SystemClock.sleep(1200)
            val parent = File(checkNotNull(instrumentation.targetContext.getExternalFilesDir(null)), "reader")
            check(parent.isDirectory || parent.mkdirs())
            val screen = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
            File(parent, "$name.png").outputStream().use { check(screen.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            screen.recycle()
        }
        try {
            runBlocking {
                library.theme(visualTheme)
                library.setFieldMaterial(id, item, false)
            }
            app.waitUntil(45_000) { app.onAllNodesWithTag("home-catalog-ready", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty() }
            app.onNodeWithContentDescription("Explorar").performClick()
            app.onNodeWithText("Refugio").performScrollTo().performClick()
            app.waitUntil(20_000) {
                runCatching { app.onNodeWithTag("library-list").performScrollToKey(id) }.isSuccess
            }
            app.onNodeWithText(title).performClick()
            app.onNodeWithTag("entry-editorial-title").assertTextEquals(title).assertIsDisplayed()
            app.onNodeWithTag("entry-review-status").assertTextEquals("Demo / no revisada").assertIsDisplayed()
            app.onNodeWithTag("reader-photo-hero").assertIsDisplayed()
            app.onNodeWithContentDescription("Compartir ficha").assertIsDisplayed()
            capture(args.getString("readerShot", "01-campamento"))
            if (evidenceOnly) return
            app.onNodeWithTag("entry-open-index").performScrollTo().performClick()
            app.onNode(hasText("Fuentes y revisión") and hasClickAction()).performScrollTo().assertIsDisplayed()
            app.onNodeWithText("Cerrar").performClick()
            app.onNodeWithTag("entry-jump-warnings").performScrollTo().performClick()
            app.waitUntil(10_000) { runCatching { app.onNodeWithTag("reader-warnings").assertIsDisplayed() }.isSuccess }
            val material = app.onNodeWithTag("reader-material-$item")
            material.performScrollTo().assertIsOff().performClick()
            app.waitUntil(10_000) { runCatching { material.assertIsOn() }.isSuccess }
            check(fieldMaterialKey(id, item) in runBlocking { library.settings.first().checkedFieldMaterials })
            app.activityRule.scenario.recreate()
            material.performScrollTo().assertIsOn().performClick()
            app.waitUntil(10_000) { runCatching { material.assertIsOff() }.isSuccess }
            capture("02-equipo")
            app.onNodeWithTag("reader-step-1").performScrollTo().assertIsDisplayed()
            capture("04-paso-premium")
            app.onNodeWithTag("reader-step-2").performScrollTo().assertIsDisplayed()
            capture("05-paso-ilustrado-premium")
            app.onNodeWithTag("reader-limits").performScrollTo().assertIsDisplayed()
            app.onNodeWithTag("reader-sources").performScrollTo().assertIsDisplayed()
            capture("06-fuentes-premium")
            app.onNodeWithTag("reader-personal-note").performScrollTo().assertIsDisplayed()
            app.onNodeWithTag("reader-guided-cta").performScrollTo().performClick()
            app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 1 de 3")
            app.onNodeWithTag("reader-guided-panel").performScrollTo().assertIsDisplayed()
            capture("07-modo-guiado-premium")
            app.onNodeWithText("Siguiente").performScrollTo().performClick()
            app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 2 de 3")
            app.onNodeWithText("Ampliar ilustración").performScrollTo().performClick()
            app.onNodeWithTag("illustration-canvas").assertIsDisplayed()
            app.onNodeWithTag("reader-illustration-viewer").assertIsDisplayed()
            app.onNodeWithTag("reader-viewer-controls").assertIsDisplayed()
            app.onNodeWithText("Ampliar", substring = false).performClick()
            app.onNodeWithText("Ampliación 150 %").assertIsDisplayed()
            capture("08-visor-premium-ampliado")
            app.onNodeWithText("Restablecer vista").performClick()
            app.onNodeWithText("Ampliación 100 %").assertIsDisplayed()
            capture("03-diagrama-en-paso")
            app.onNodeWithText("Cerrar visor").performClick()
        } finally {
            runBlocking {
                library.setFieldMaterial(id, item, fieldMaterialKey(id, item) in original.checkedFieldMaterials)
                library.theme(original.theme)
            }
        }
    }
}
