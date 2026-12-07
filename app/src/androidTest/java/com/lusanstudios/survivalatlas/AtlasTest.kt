package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class AtlasTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun searchAndSaveEntryThenOpenSaved() {
        val title = "Lee la hora de un pronóstico"
        app.onNodeWithText("Buscar fichas").performClick()
        app.onNode(hasText("Buscar por tema")).performTextInput("PRONOSTICO")
        app.onNode(hasText("Buscar por tema")).performImeAction()
        app.waitUntil(10_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText(title).performClick()
        app.onNodeWithTag("entry-review-status").performScrollTo().assertIsDisplayed()
        app.onNodeWithTag("entry-review-status").assertTextEquals("Demo / no revisada")
        val alreadySaved = app.onAllNodesWithText("Quitar de guardados").fetchSemanticsNodes().isNotEmpty()
        if (!alreadySaved) app.onNodeWithText("Guardar ficha").performClick()
        app.waitUntil(5_000) { app.onAllNodesWithText("Quitar de guardados").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Guardados").performClick()
        app.onNodeWithText(title).assertIsDisplayed()
        app.onNodeWithText("Quitar «$title»").performClick()
        app.waitUntil(5_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun categoryAndEmergencyNavigation() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Fuego").performScrollTo().performClick()
        app.waitUntil(10_000) {
            app.onAllNodesWithText("Revisa las restricciones antes de salir").fetchSemanticsNodes().isNotEmpty()
        }
        app.onNodeWithText("Revisa las restricciones antes de salir").assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Emergencias").performScrollTo().performClick()
        app.onNodeWithText("Abrir marcador con 112").assertIsDisplayed()
    }
}
