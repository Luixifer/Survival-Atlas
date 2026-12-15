package com.lusanstudios.survivalatlas

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class AtlasTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    private fun awaitCatalogKey(id: String) {
        app.waitUntil(20_000) {
            try {
                app.onNodeWithTag("library-list").performScrollToKey(id)
                true
            } catch (_: IllegalArgumentException) { false }
            catch (_: AssertionError) { false }
        }
    }

    @Test fun homeInstrumentShortcutsOpenExistingTools() {
        val targets = listOf(
            "compass" to "RUMBO MAGNÉTICO",
            "location" to "Consultar posición",
            "torch" to "La linterna se apaga al salir si Survival Atlas la encendió.",
            "pressure" to "Barómetro y altímetro"
        )
        targets.forEach { (route, label) ->
            app.onNodeWithTag("home-tool-$route").performScrollTo().performClick()
            app.onNodeWithText(label).performScrollTo().assertIsDisplayed()
            app.onNodeWithContentDescription("Atrás").performClick()
        }
    }

    @Test fun priorityFieldShortcutsOpenExistingScreens() {
        app.onNodeWithTag("home-return-trail").performScrollTo().performClick()
        app.waitUntil(10_000) { app.onAllNodesWithText("Ruta de regreso").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Ruta de regreso").performScrollTo().assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithTag("home-local-signals").performScrollTo().performClick()
        app.onNodeWithText("Mostrar SOS en pantalla").performScrollTo().assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
    }

    @Test fun searchAndSaveEntryThenOpenSaved() {
        val title = "Lee la hora de un pronóstico"
        app.onNodeWithText("Buscar fichas").performScrollTo().performClick()
        app.onNode(hasText("Buscar por tema")).performTextInput("PRONOSTICO")
        app.onNode(hasText("Buscar por tema")).performImeAction()
        app.waitUntil(10_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText(title).performClick()
        app.onNodeWithTag("entry-review-status").performScrollTo().assertIsDisplayed()
        app.onNodeWithTag("entry-review-status").assertTextEquals("Demo / no revisada")
        val alreadySaved = app.onAllNodesWithContentDescription("Quitar de guardados").fetchSemanticsNodes().isNotEmpty()
        if (!alreadySaved) app.onNodeWithContentDescription("Guardar ficha").performClick()
        app.waitUntil(5_000) { app.onAllNodesWithContentDescription("Quitar de guardados").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Guardados").performClick()
        app.onNodeWithText(title).assertIsDisplayed()
        app.onNodeWithText("Quitar «$title»").performClick()
        app.waitUntil(5_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isEmpty() }
    }

    @Test fun scopedCollectionSearchAndReaderIndex() {
        app.onNodeWithText("Antes de salir").performScrollTo().performClick()
        app.onNodeWithText("Buscar en esta guía").performTextInput("Lee la hora de un pronostico")
        app.onNodeWithText("Buscar en esta guía").performImeAction()
        awaitCatalogKey("weather_intro")
        app.onNodeWithText("Lee la hora de un pronóstico").performClick()
        app.onNodeWithTag("entry-open-index").performScrollTo().assertIsDisplayed().performClick()
        app.onNode(hasText("Fuentes y revisión") and hasClickAction()).performScrollTo().performClick()
        app.onNodeWithText("Fuentes y revisión").assertIsDisplayed()
        app.onNodeWithContentDescription("Guardar ficha").assertIsDisplayed()
        app.onNodeWithContentDescription("Más opciones de la ficha").performClick()
        app.onNodeWithText("Nota personal").assertIsDisplayed()
    }

    @Test fun toolsDashboardOpensReturnTrailAndSignals() {
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Ruta de regreso y lugares").performScrollTo().performClick()
        app.waitUntil(10_000) { app.onAllNodesWithText("Ruta de regreso").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText("Ruta de regreso").performScrollTo().assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithText("Señalización").performScrollTo().performClick()
        app.onNodeWithText("Mostrar SOS en pantalla").performScrollTo().assertIsDisplayed()
    }

    @Test fun catalogOrderCanBeChangedAndRestored() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Fuego").performScrollTo().performClick()
        app.waitUntil(20_000) {
            app.onAllNodesWithTag("catalog-order").fetchSemanticsNodes().isNotEmpty()
        }
        app.onNodeWithTag("catalog-order").performScrollTo().performClick()
        app.onNodeWithTag("catalog-order-shortest").performClick()
        app.onNodeWithText("Orden: Menor tiempo de lectura").assertIsDisplayed()
        app.activityRule.scenario.recreate()
        app.onNodeWithTag("catalog-order").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Orden: Menor tiempo de lectura").assertIsDisplayed()
        app.onNodeWithTag("catalog-order").performClick()
        app.onNodeWithTag("catalog-order-title").performClick()
        app.onNodeWithText("Orden: Título (A–Z)").assertIsDisplayed()
        app.onNodeWithTag("catalog-order").performClick()
        app.onNodeWithTag("catalog-order-relevance").performClick()
        app.onNodeWithText("Orden: Predeterminado").assertIsDisplayed()
    }

    @Test fun categoryAndEmergencyNavigation() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Fuego").performScrollTo().performClick()
        // The catalog is populated asynchronously after activity creation.
        app.waitUntil(10_000) {
            try {
                app.onNodeWithTag("library-list").performScrollToKey("fire_intro")
                true
            } catch (_: IllegalArgumentException) { false }
            catch (_: AssertionError) { false }
        }
        app.onNodeWithText("Revisa las restricciones antes de salir").assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithContentDescription("Herramientas").performClick()
        app.onNodeWithText("Emergencias").performScrollTo().performClick()
        app.onNodeWithText("Abrir marcador con 112").assertIsDisplayed()
        app.onNodeWithText("Me he perdido").performScrollTo().performClick()
        app.onNodeWithText("Todavía no hay fichas revisadas para esta situación. No utilices borradores como instrucciones de emergencia.").assertIsDisplayed()
        app.onNodeWithContentDescription("Atrás").performClick()
        app.onNodeWithText("Abrir marcador con 112").performScrollTo().assertIsDisplayed()
    }

    @Test fun illustrationViewerSupportsAccessibleZoomAndReset() {
        val title = "Lee la hora de un pronóstico"
        app.onNodeWithText("Buscar fichas").performScrollTo().performClick()
        app.onNode(hasText("Buscar por tema")).performTextInput("PRONOSTICO")
        app.onNode(hasText("Buscar por tema")).performImeAction()
        app.waitUntil(10_000) { app.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithText(title).performClick()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().performClick()
        app.onNodeWithTag("illustration-canvas").assertIsDisplayed()
        app.onNodeWithText("Ampliación 100 %").assertIsDisplayed()
        app.onNodeWithText("Ampliar", substring = false).performClick()
        app.onNodeWithText("Ampliación 150 %").assertIsDisplayed()
        app.onNodeWithText("Restablecer vista").performClick()
        app.onNodeWithText("Ampliación 100 %").assertIsDisplayed()
        app.onNodeWithText("Cerrar visor").performClick()
        app.onNodeWithText("Ampliar ilustración").assertIsDisplayed()
    }

    @Test fun ropeGuideCanMoveForwardAndBackWithoutLosingFullGuide() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Nudos").performScrollTo().performClick()
        app.onNodeWithTag("library-list").performScrollToKey("knots_square_decorative")
        app.onNodeWithText("Nudo llano: práctica con dos colores").performClick()
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().performClick()
        app.onNodeWithText("Paso 1 de 4").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("No uses este ejercicio para asegurar personas ni objetos.").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("01").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Siguiente").performScrollTo().performClick()
        app.onNodeWithText("Paso 2 de 4").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Anterior").performScrollTo().performClick()
        app.onNodeWithText("Paso 1 de 4").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ver todos los pasos").performScrollTo().performClick()
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().assertIsDisplayed()
    }

    @Test fun guidedReadingResumesAndReportsCompletionWithoutCertification() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Refugio").performScrollTo().performClick()
        awaitCatalogKey("shelter_condensation")
        app.onNodeWithText("Condensación dentro de la tienda").performClick()
        fun tap(label: String) = app.onNodeWithText(label).performScrollTo().performClick()
        tap("Iniciar práctica guiada")
        tap("Siguiente")
        app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 2 de 3")
        tap("Ver todos los pasos")
        app.onNodeWithTag("guided-paused").performScrollTo().assertIsDisplayed()
        tap("Retomar práctica guiada")
        app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 2 de 3")
        tap("Siguiente")
        app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 3 de 3")
        tap("Finalizar")
        app.onNodeWithTag("guided-completion").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Completar la lectura no acredita dominio de la técnica ni sustituye la formación práctica.")
            .performScrollTo().assertIsDisplayed()
        tap("Iniciar práctica guiada")
        app.onNodeWithTag("guided-step-heading").performScrollTo().assertTextEquals("Paso 1 de 3")
    }

    @Test fun shelterGuideKeepsCategorySpecificPrecautions() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Refugio").performScrollTo().performClick()
        app.onNodeWithTag("library-list").performScrollToKey("shelter_condensation")
        app.onNodeWithText("Condensación dentro de la tienda").performClick()
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().performClick()
        app.onNodeWithText("Consulta guiada de refugio").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Paso 1 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Siguiente").performScrollTo().performClick()
        app.onNodeWithText("Paso 2 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ver todos los pasos").performScrollTo().performClick()
    }

    @Test fun editorialScaleLessonProvidesIllustratedPractice() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Orientación").performScrollTo().performClick()
        app.onNodeWithTag("library-list").performScrollToKey("navigation_map_scale_practice")
        app.onNodeWithText("Calcula una distancia en el mapa").performClick()
        app.onAllNodesWithText("Ilustración de la técnica").onFirst().performScrollTo().assertIsDisplayed()
        app.onNodeWithTag("entry-review-status").performScrollTo().assertTextEquals("Demo / no revisada")
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().performClick()
        app.onNodeWithText("Paso 1 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Siguiente").performScrollTo().performClick()
        app.onNodeWithText("Paso 2 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().assertIsDisplayed()
    }

    @Test fun editorialContourLessonHasSpecificIllustrationsAndMaterialJump() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Orientación").performScrollTo().performClick()
        awaitCatalogKey("navigation_contours_practice")
        app.onNodeWithText("Lee las curvas de nivel").performClick()
        app.onNodeWithText("MANUAL DE CAMPO / ORIENTACIÓN").performScrollTo().assertIsDisplayed()
        app.onAllNodesWithText("Ilustración de la técnica").onFirst().performScrollTo().assertIsDisplayed()
        app.onNodeWithTag("entry-review-status").performScrollTo().assertTextEquals("Demo / no revisada")
        app.onNodeWithTag("entry-jump-equipment").performScrollTo().performClick()
        // Verify the shortcut itself brings the material into view, without manually scrolling to the target.
        app.waitUntil(10_000) {
            runCatching { app.onNodeWithText("Mapa topográfico con leyenda").assertIsDisplayed() }.isSuccess
        }
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().performClick()
        app.onNodeWithText("Paso 1 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Siguiente").performScrollTo().performClick()
        app.onNodeWithText("Paso 2 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().assertIsDisplayed()
    }

    @Test fun navigationPracticeUsesItsOwnSafetyContext() {
        app.onNodeWithContentDescription("Explorar").performClick()
        app.onNodeWithText("Orientación").performScrollTo().performClick()
        app.onNodeWithTag("library-list").performScrollToKey("navigation_bearing_practice")
        app.onNodeWithText("Lee un rumbo en grados").performClick()
        app.onNodeWithText("Iniciar práctica guiada").performScrollTo().performClick()
        app.onNodeWithText("Práctica de orientación").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Paso 1 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Siguiente").performScrollTo().performClick()
        app.onNodeWithText("Paso 2 de 3").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ampliar ilustración").performScrollTo().assertIsDisplayed()
        app.onNodeWithText("Ver todos los pasos").performScrollTo().performClick()
    }
}
