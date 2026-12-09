package com.lusanstudios.survivalatlas
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertIsDisplayed
import org.junit.Rule
import org.junit.Test
class ExpeditionJournalTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()
    @Test fun recordPersistsAndCanBeDeleted() {
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        fun input(label: String, value: String) = app.onNodeWithText(label).performScrollTo().performTextInput(value)
        tap("Diario de expedición")
        tap("Nuevo registro")
        input("Nombre de la salida", "Ruta de prueba")
        input("Anotación", "Observación de prueba")
        input("Latitud", "42.26")
        input("Longitud", "2.96")
        tap("Guardar registro")
        app.waitUntil(10_000) { app.onAllNodesWithText("Ruta de prueba").fetchSemanticsNodes().isNotEmpty() }
        app.activityRule.scenario.recreate()
        app.waitUntil(10_000) { app.onAllNodesWithText("Ruta de prueba").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Latitud: 42.26 · Longitud: 2.96").performScrollTo().assertIsDisplayed()
        tap("Incidencia")
        app.onNodeWithText("No hay registros que coincidan.").performScrollTo().assertIsDisplayed()
        tap("Limpiar filtros")
        app.onNodeWithText("Ruta de prueba").performScrollTo().assertIsDisplayed()
        input("Buscar registros", "OBSERVACION")
        app.onNodeWithText("Ruta de prueba").performScrollTo().assertIsDisplayed()
        tap("Eliminar registro")
        app.onNodeWithText("Eliminar").performClick()
        app.waitUntil(10_000) { app.onAllNodesWithText("Ruta de prueba").fetchSemanticsNodes().isEmpty() }
    }
}
