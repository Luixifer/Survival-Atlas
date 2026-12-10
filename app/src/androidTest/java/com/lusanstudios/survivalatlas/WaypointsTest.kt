package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class WaypointsTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()
    @Test fun manualPointPersistsAndCanBeDeleted() {
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        fun input(label: String, value: String) = app.onNodeWithText(label).performScrollTo().performTextInput(value)
        app.onNodeWithTag("home-return-trail").performScrollTo().performClick()
        app.onNodeWithText("Puntos de referencia").performScrollTo().assertIsDisplayed()
        tap("Introducir coordenadas")
        input("Nombre del lugar", "Campamento de prueba")
        input("Latitud", "42.26")
        input("Longitud", "2.96")
        app.onNode(hasText("Guardar punto") and hasClickAction()).performScrollTo().performClick()
        app.waitUntil(10_000) { app.onAllNodesWithText("Campamento de prueba").fetchSemanticsNodes().isNotEmpty() }
        app.activityRule.scenario.recreate()
        app.waitUntil(10_000) { app.onAllNodesWithText("Campamento de prueba").fetchSemanticsNodes().isNotEmpty() }
        tap("Orientarme hacia este punto")
        app.onNodeWithText("Regreso al punto").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Consulta una posición GPS reciente para mostrar la dirección.").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Activar orientación dinámica").performScrollTo().assertIsNotEnabled()
        tap("Volver a mis puntos")
        tap("Eliminar punto")
        app.onNodeWithText("Eliminar").performClick()
        app.waitUntil(10_000) { app.onAllNodesWithText("Campamento de prueba").fetchSemanticsNodes().isEmpty() }
    }
}
