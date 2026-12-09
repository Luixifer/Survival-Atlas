package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class FieldNightTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun nightModePersistsAndRestoresPreviousTheme() {
        val activate = "Activar modo nocturno de campo"
        val deactivate = "Desactivar modo nocturno de campo"
        fun awaitAction(label: String) {
            app.waitUntil(timeoutMillis = 10000) {
                app.onAllNodesWithContentDescription(label).fetchSemanticsNodes().isNotEmpty()
            }
        }
        app.onNodeWithContentDescription("Ajustes").performClick()
        app.onNodeWithText("Claro").performScrollTo().performClick()
        app.onNodeWithContentDescription("Atrás").performClick()
        awaitAction(activate)
        app.onNodeWithContentDescription(activate).performClick()
        awaitAction(deactivate)
        app.activityRule.scenario.recreate()
        awaitAction(deactivate)
        app.onNodeWithContentDescription(deactivate).performClick()
        awaitAction(activate)
        app.onNodeWithContentDescription("Ajustes").performClick()
        app.onNodeWithText("Claro").performScrollTo().assertIsSelected()
        app.onNodeWithTag("choice-Tema-Sistema").performScrollTo().performClick()
    }
}
