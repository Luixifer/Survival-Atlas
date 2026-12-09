package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class ExpeditionCalculatorTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun calculateRouteSpeedAndSuppliesOffline() {
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        fun input(label: String, value: String) {
            val node = app.onNodeWithText(label).performScrollTo()
            node.performTextClearance()
            node.performTextInput(value)
        }
        fun verify(value: String) = app.onNodeWithText(value).performScrollTo().assertIsDisplayed()
        app.onNodeWithContentDescription("Herramientas").performClick()
        tap("Calculadoras de expedición")
        input("Distancia (km)", "10")
        input("Velocidad prevista (km/h)", "5")
        input("Pausas totales (min)", "30")
        verify("2 h 30 min")
        tap("Velocidad media")
        input("Distancia recorrida (km)", "10")
        input("Tiempo total (min)", "150")
        verify("4,00 km/h")
        tap("Provisiones")
        input("Personas", "2")
        input("Días", "3")
        input("Cantidad por persona y día", "2")
        input("Margen adicional (%)", "25")
        verify("15,00 unidades")
    }
}
