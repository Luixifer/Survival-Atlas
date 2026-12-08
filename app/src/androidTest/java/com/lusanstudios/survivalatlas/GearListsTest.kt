package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class GearListsTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun duplicateStartsUnpackedAndOriginalRetainsItsProgress() {
        app.onNodeWithText("Preparar mi equipo").performScrollTo().performClick()
        tap("Agua")
        await("1 de 4 preparados")
        tap("Mis listas")
        action("Duplicar Salida de día")
        app.onNodeWithText("Nombre de la lista").performTextInput("Fin de semana")
        tap("Guardar lista")
        awaitAction("Abrir Fin de semana")
        action("Abrir Fin de semana")
        await("0 de 4 preparados")
        app.activityRule.scenario.recreate()
        await("Fin de semana")
        await("0 de 4 preparados")
        tap("Mis listas")
        action("Abrir Salida de día")
        await("Lista de equipo")
        app.onNodeWithTag("gear-list").performScrollToNode(hasText("Agua"))
        await("1 de 4 preparados")
        app.onNodeWithText("Agua").assertIsOn()
        tap("Agua")
        await("0 de 4 preparados")
        tap("Mis listas")
        action("Editar lista Fin de semana")
        tap("Borrar lista")
        tap("Borrar")
        app.waitUntil(10_000) {
            app.onAllNodesWithContentDescription("Abrir Fin de semana").fetchSemanticsNodes().isEmpty()
        }
    }

    @Test fun createEmptyListAndRenameIt() {
        app.onNodeWithText("Preparar mi equipo").performScrollTo().performClick()
        tap("Mis listas")
        tap("Nueva lista")
        app.onNodeWithText("Nombre de la lista").performTextInput("Travesía")
        tap("Guardar lista")
        awaitAction("Editar lista Travesía")
        action("Editar lista Travesía")
        app.onNodeWithText("Nombre de la lista").performTextClearance()
        app.onNodeWithText("Nombre de la lista").performTextInput("Travesía corta")
        tap("Guardar lista")
        awaitAction("Abrir Travesía corta")
        action("Abrir Travesía corta")
        await("Añade lo que necesitas para tu salida")
        tap("Mis listas")
        action("Editar lista Travesía corta")
        tap("Borrar lista")
        tap("Borrar")
        app.waitUntil(10_000) {
            app.onAllNodesWithContentDescription("Abrir Travesía corta").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun tap(text: String) = app.onNodeWithText(text).performClick()
    private fun action(description: String) = app.onNodeWithContentDescription(description).performScrollTo().performClick()
    private fun await(text: String) = app.waitUntil(10_000) {
        app.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    private fun awaitAction(description: String) = app.waitUntil(10_000) {
        app.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
    }
}
