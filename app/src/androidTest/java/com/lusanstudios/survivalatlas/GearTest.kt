package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class GearTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun editPackFilterAndRemoveMaterial() {
        app.onNodeWithText("Preparar mi equipo").performScrollTo().performClick()
        scrollTo("Añadir material")
        app.onNodeWithText("Añadir material").performClick()
        app.onNodeWithText("Nombre del material").performTextInput("Linterna frontal")
        app.onNodeWithText("Guardar").performClick()
        await("0 de 5 preparados")
        scrollTo("Linterna frontal")
        app.onNodeWithContentDescription("Editar Linterna frontal").performClick()
        app.onNodeWithText("Nombre del material").performTextClearance()
        app.onNodeWithText("Nombre del material").performTextInput("Luz frontal")
        app.onNodeWithText("Guardar").performClick()
        app.waitForIdle()
        scrollTo("Luz frontal")
        app.onNodeWithText("Luz frontal").performClick()
        awaitPacked("Luz frontal")

        app.activityRule.scenario.recreate()
        app.waitForIdle()
        scrollTo("Luz frontal")
        awaitPacked("Luz frontal")
        scrollTo("Solo pendientes (4)")
        app.onNodeWithText("Solo pendientes (4)").performClick()
        app.waitUntil(5_000) { app.onAllNodesWithText("Luz frontal").fetchSemanticsNodes().isEmpty() }

        scrollTo("Desmarcar todo")
        app.onNodeWithText("Desmarcar todo").performClick()
        app.onNodeWithText("Desmarcar").performClick()
        await("0 de 5 preparados")
        app.waitForIdle()
        scrollTo("Luz frontal")
        app.onNodeWithContentDescription("Editar Luz frontal").performClick()
        app.onNodeWithText("Quitar de la lista").performClick()
        app.onNodeWithText("Quitar").performClick()
        scrollTo("0 de 4 preparados")
        await("0 de 4 preparados")
    }

    private fun scrollTo(text: String) {
        app.onNodeWithTag("gear-list").performScrollToNode(hasText(text))
    }

    private fun awaitPacked(text: String) {
        app.waitUntil(15_000) {
            runCatching { scrollTo(text); app.onNodeWithText(text).assertIsOn() }.isSuccess
        }
    }

    private fun await(text: String) {
        app.waitUntil(15_000) {
            runCatching { scrollTo(text) }.isSuccess &&
                app.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
