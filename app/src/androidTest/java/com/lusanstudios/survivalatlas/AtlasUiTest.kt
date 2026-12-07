package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class AtlasUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun searchByAliasAndSave() {
        val title = "Consultar el parte antes de salir"
        compose.onNodeWithText("Buscar fichas").performClick()
        compose.onNodeWithText("Buscar por palabra").performTextInput("PRONOSTICO")
        compose.onNodeWithText("Buscar por palabra").performImeAction()
        compose.waitUntil(10_000) { compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(title).performClick()
        compose.onNodeWithText("Demo sin revisar").assertExists()
        compose.onNodeWithText("Guardar ficha").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Quitar de favoritos").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Atrás").performClick()
        compose.onNodeWithContentDescription("Atrás").performClick()
        compose.onNodeWithText("Guardados").performClick()
        compose.onNodeWithText(title).assertExists().performClick()
        compose.onNodeWithText("Quitar de favoritos").performClick()
        compose.onNodeWithContentDescription("Atrás").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun emergencyScreenOffersSystemDialer() {
        compose.onNodeWithText("Emergencias").performClick()
        compose.onNodeWithText("Abrir marcador · 112").assertExists()
    }
}
