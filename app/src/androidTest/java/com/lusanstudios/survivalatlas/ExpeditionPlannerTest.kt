package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class ExpeditionPlannerTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun coastalOvernightPlanCreatesEditableListOffline() {
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        tap("Planificar expedición")
        tap("Costa")
        tap("Con pernoctación")
        tap("Frío o lluvia")
        app.onNodeWithText("• Tienda").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("• Chaqueta impermeable").performScrollTo().assertIsDisplayed()
        tap("Crear lista de expedición")
        app.waitUntil(10_000) {
            app.onAllNodesWithText("Costa · Con pernoctación").fetchSemanticsNodes().isNotEmpty()
        }
        app.onNodeWithText("Costa · Con pernoctación").assertIsDisplayed()
        app.onNodeWithText("Añadir material").assertIsDisplayed()
        app.onNodeWithText("Mis listas").performClick()
        app.onNodeWithContentDescription("Editar lista Costa · Con pernoctación").performScrollTo().performClick()
        app.onNodeWithText("Borrar lista").performClick()
        app.onNodeWithText("Borrar").performClick()
        app.waitUntil(10_000) { app.onAllNodesWithContentDescription("Abrir Costa · Con pernoctación").fetchSemanticsNodes().isEmpty() }
        app.onNodeWithContentDescription("Abrir Salida de día").performScrollTo().performClick()
    }
}
