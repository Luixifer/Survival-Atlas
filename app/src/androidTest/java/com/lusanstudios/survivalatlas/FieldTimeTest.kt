package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class FieldTimeTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun canStartPauseResetAndChooseTimerOffline() {
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        app.onNodeWithContentDescription("Herramientas").performClick()
        tap("Tiempo de campo")
        app.onNodeWithText("00:00:00").performScrollTo().assertIsDisplayed()
        tap("Iniciar")
        app.onNodeWithText("En marcha").performScrollTo().assertIsDisplayed()
        tap("Pausar")
        tap("Reiniciar")
        tap("Temporizador")
        tap("1 min")
        app.onNodeWithText("00:01:00").performScrollTo().assertIsDisplayed()
        tap("Iniciar")
        app.onNodeWithText("En marcha").performScrollTo().assertIsDisplayed()
        tap("Pausar")
        tap("Reiniciar")
        app.onNodeWithText("00:01:00").performScrollTo().assertIsDisplayed()
    }
}
