package com.lusanstudios.survivalatlas

import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

class FieldRuntimeTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun await(text: String, substring: Boolean = false) {
        app.waitUntil(25_000) { app.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun denyLocationInSystemDialog() {
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Coordenadas").performScrollTo().performClick()
        app.onNodeWithText("Consultar posición").performScrollTo().performClick()
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        app.waitUntil(20_000) {
            val root = automation.rootInActiveWindow
            val packages = listOf("com.android.permissioncontroller", "com.google.android.permissioncontroller")
            packages.any { packageName ->
                root?.findAccessibilityNodeInfosByViewId("$packageName:id/permission_deny_button")
                    .orEmpty().any { it.performAction(AccessibilityNodeInfo.ACTION_CLICK) }
            }
        }
        await("Permiso denegado", substring = true)
        app.onNodeWithText("Permiso denegado", substring = true).assertIsDisplayed()
    }

    @Test fun storeFavoriteBeforeRestart() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("restartProbe") == "true")
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Fuego").performScrollTo().performClick()
        app.onNodeWithTag("library-list").performScrollToKey("fire_intro")
        val title = "Revisa las restricciones antes de salir"
        await(title)
        app.onNodeWithText(title).performScrollTo().performClick()
        app.waitUntil(10_000) {
            app.onAllNodesWithContentDescription("Guardar ficha").fetchSemanticsNodes().isNotEmpty()
        }
        app.onNodeWithContentDescription("Guardar ficha").assertIsDisplayed().performClick()
        app.waitUntil(10_000) {
            app.onAllNodesWithContentDescription("Quitar de guardados").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun verifyFavoriteAfterRestart() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("restartProbe") == "true")
        app.onNodeWithContentDescription("Guardados").performClick()
        val title = "Revisa las restricciones antes de salir"
        await(title)
        app.onNodeWithText(title).performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Quitar «$title»").performScrollTo().performClick()
        app.waitUntil(15_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun pausedCompassDoesNotInventHeading() {
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Brújula").performScrollTo().performClick()
        app.onNodeWithText("RUMBO MAGNÉTICO").assertIsDisplayed()
        app.onNodeWithText("Sin rumbo disponible").assertIsDisplayed()
        app.onNodeWithText("—°").assertIsDisplayed()
    }

    @Test fun positionStartsWithoutInventedCoordinates() {
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Coordenadas").performScrollTo().performClick()
        app.onNodeWithText("Consultar posición").assertIsDisplayed()
        app.onNodeWithText("Todavía no hay una lectura de ubicación.").assertIsDisplayed()
        app.onNodeWithText("Altitud").assertDoesNotExist()
    }

    @Test fun signalScreenRequiresExplicitActivationAndCloses() {
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Señalización").performScrollTo().performClick()
        app.onNodeWithText("Sonido desactivado").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Mostrar SOS en pantalla").performScrollTo().performClick()
        app.onNodeWithText("AYUDA").assertIsDisplayed()
        app.onNodeWithText("Cerrar señal visual").performScrollTo().performClick()
        app.onNodeWithText("Mostrar SOS en pantalla").performScrollTo().assertIsDisplayed()
    }
}
