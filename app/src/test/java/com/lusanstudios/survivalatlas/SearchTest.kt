package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.normalized
import com.lusanstudios.survivalatlas.data.rankedSearch
import com.lusanstudios.survivalatlas.data.spellingSuggestions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {
    @Test fun normalizationIgnoresCaseAndAccents() {
        assertEquals("orientacion", normalized("ORIENTACIÓN"))
        assertEquals("senalizacion", normalized("Señalización"))
    }

    @Test fun searchRequiresAllWordsInAnyOrder() {
        val entry = Entry(
            id = "weather_intro", category = "weather", title = "Pronóstico de montaña",
            summary = "", difficulty = "Inicial", minutes = 3, materials = emptyList(),
            warnings = emptyList(), steps = emptyList(), limitations = "", mistakes = emptyList(),
            environments = emptyList(), type = "", related = emptyList(), sources = emptyList(),
            demo = true, reviewer = null, revision = null, searchText = normalized("Pronóstico de montaña meteo"),
        )
        assertTrue(entry.matches("MONTAÑA pronostico"))
        assertTrue(entry.matches("  meteo  "))
        assertTrue(entry.matches(""))
        assertFalse(entry.matches("pronostico playa"))
    }

    private fun entry(id: String, title: String, summary: String = "", extra: String = "") = Entry(
        id = id, category = "water", title = title, summary = summary,
        difficulty = "Inicial", minutes = 3, materials = emptyList(),
        warnings = emptyList(), steps = emptyList(), limitations = "", mistakes = emptyList(),
        environments = emptyList(), type = "", related = emptyList(), sources = emptyList(),
        demo = true, reviewer = null, revision = null,
        searchText = normalized(listOf(title, summary, extra).joinToString(" ")),
    )

    @Test fun punctuationAndAccentsDoNotPreventMatches() {
        val entry = entry("a", "Orientación en montaña")
        assertTrue(entry.matches("¡ORIENTACIÓN, montaña!"))
        assertTrue(entry.matches("montaña-orientación"))
        assertFalse(entry.matches("?!"))
    }

    @Test fun exactTitleAndTitleWordsRankBeforeIncidentalMentions() {
        val incidental = entry("1", "Equipo", extra = "agua potable")
        val related = entry("2", "Agua y recipientes", "Agua potable")
        val exact = entry("3", "Agua potable")
        val phrase = entry("4", "Preparación de agua potable")
        val reordered = entry("5", "Potable: agua")
        val catalogue = listOf(incidental, related, reordered, phrase, exact)
        assertEquals(listOf("3", "4", "5", "2", "1"), catalogue.rankedSearch("agua potable").map { it.id })
    }

    @Test fun blankQueriesAndEqualScoresKeepCatalogueOrder() {
        val entries = listOf(entry("b", "Agua"), entry("a", "Agua"))
        assertEquals(entries, entries.rankedSearch(" "))
        assertEquals(entries, entries.rankedSearch("agua"))
        assertEquals(emptyList<Entry>(), entries.rankedSearch("?!"))
        assertEquals(emptyList<Entry>(), entries.rankedSearch("refugio"))
    }

    @Test fun termsCanMatchDifferentIndexedFields() {
        val entry = entry("a", "Agua", "Recipientes", "material limpio")
        assertTrue(entry.matches("recipientes limpio"))
        assertEquals(listOf(entry), listOf(entry).rankedSearch("limpio agua"))
    }

    @Test fun spellingSuggestionsRequireExplicitSelection() {
        val catalogue = listOf(entry("a", "Orientación"), entry("b", "Refugio"), entry("c", "Agua"))
        assertTrue(catalogue.rankedSearch("orientacoin").isEmpty())
        assertEquals(listOf("orientacion"), catalogue.spellingSuggestions("orientacoin"))
        assertEquals(listOf("refugio"), catalogue.spellingSuggestions("refugo"))
        assertTrue(catalogue.spellingSuggestions("agua").isEmpty())
        assertTrue(catalogue.spellingSuggestions("agu").isEmpty())
        assertTrue(catalogue.spellingSuggestions("agua potable").isEmpty())
        assertTrue(catalogue.spellingSuggestions("?!").isEmpty())
        assertTrue(catalogue.filter { it.id == "b" }.spellingSuggestions("orientacoin").isEmpty())
    }
}
