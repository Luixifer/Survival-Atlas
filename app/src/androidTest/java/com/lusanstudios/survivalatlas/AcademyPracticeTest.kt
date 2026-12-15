package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test

class AcademyPracticeTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun missedQuestionCanBeRetriedWithoutRepeatingCorrectAnswers() {
        fun tap(text: String) = app.onNodeWithText(text).performScrollTo().performClick()
        tap("Academia de campo")
        app.onNodeWithTag("academy-next-module").performScrollTo().assertIsDisplayed()
        tap("Organiza tu salida")
        app.onNodeWithTag("academy-answered").performScrollTo().assertTextEquals("Respondidas: 0 de 3")
        tap("Son lo mismo")
        tap("Comprobar respuesta")
        app.onNodeWithTag("academy-answered").performScrollTo().assertTextEquals("Respondidas: 1 de 3")
        app.onNodeWithText("Vamos a repasarlo").performScrollTo().assertIsDisplayed()
        tap("Siguiente pregunta")
        tap("Duplicar la lista")
        tap("Comprobar respuesta")
        app.onNodeWithText("Respuesta correcta").performScrollTo().assertIsDisplayed()
        tap("Siguiente pregunta")
        tap("Añadir los materiales pertinentes a tu lista y comprobarlos")
        tap("Comprobar respuesta")
        tap("Ver resultado")
        app.onNodeWithText("2 de 3 respuestas correctas en esta sesión").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Aciertos en esta sesión").performScrollTo().assertIsDisplayed()
        tap("Repasar errores")
        app.onNodeWithText("Pregunta 1 de 1").performScrollTo().assertIsDisplayed()
        tap("La lista reúne elementos; la marca registra los que ya has preparado")
        tap("Comprobar respuesta")
        tap("Ver resultado")
        app.onNodeWithText("1 de 1 respuestas correctas en esta sesión").performScrollTo().assertIsDisplayed()
        tap("Repetir práctica")
        app.onNodeWithText("Pregunta 1 de 3").performScrollTo().assertIsDisplayed()
    }
}
