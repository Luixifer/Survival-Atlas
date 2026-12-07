package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.normalized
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
}
