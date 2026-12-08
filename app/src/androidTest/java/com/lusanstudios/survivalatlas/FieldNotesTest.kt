package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class FieldNotesTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun writeFindAndRemoveAPrivateNoteWithoutFavoriting() {
        app.onNodeWithContentDescription("Explorar").performClick()
        scrollTap("Fuego")
        val title = "Revisa las restricciones antes de salir"
        app.onNodeWithTag("library-list").performScrollToKey("fire_intro")
        scrollTap(title)
        scrollTap("Añadir nota personal")
        val note = "Chaqueta térmica de repuesto"
        app.onNodeWithText("Apunte de campo").performTextInput(note)
        scrollTap("Guardar nota")
        await("Leer o editar tu nota")
        app.activityRule.scenario.recreate()
        await(note)
        back()
        back()
        app.onNodeWithContentDescription("Guardados").performClick()
        scrollTap("Notas personales")
        await(note)
        app.onNodeWithText("Buscar en notas").performTextInput("termica")
        app.onNodeWithText("Buscar en notas").performImeAction()
        app.onNodeWithText(note).assertIsDisplayed()

        scrollTap("Leer o editar tu nota")
        app.onNodeWithText("Apunte de campo").performTextClearance()
        val updated = "Revisar el material en casa"
        app.onNodeWithText("Apunte de campo").performTextInput(updated)
        scrollTap("Guardar nota")
        await("Ninguna nota coincide con la búsqueda.")
        app.onNodeWithText("Buscar en notas").performTextClearance()
        await(updated)
        scrollTap("Leer o editar tu nota")
        scrollTap("Borrar nota")
        app.onNodeWithText("Borrar").performClick()
        await("Abre una ficha y toca «Añadir nota personal» para guardar tu primer apunte.")
    }

    private fun scrollTap(text: String) = app.onNodeWithText(text).performScrollTo().performClick()
    private fun back() = app.onNodeWithContentDescription("Atrás").performClick()
    private fun await(text: String) = app.waitUntil(10_000) {
        app.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
}
