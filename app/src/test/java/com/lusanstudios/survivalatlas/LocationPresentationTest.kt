package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.core.*
import org.junit.Assert.*
import org.junit.Test

class LocationPresentationTest {
    @Test fun coordinateFormattingIsLocaleIndependentAndReducesApproximateDigits() {
        assertEquals("42.12346", coordinateText(42.123456, true))
        assertEquals("-3.123", coordinateText(-3.123456, false))
    }

    @Test fun optionalMeasurementsAreNotInvented() {
        assertEquals("No informada", accuracyText(null))
        assertEquals("No informada", accuracyText(Float.NaN))
        assertEquals("±13 m", accuracyText(12.1f))
        assertEquals("No disponible", altitudeText(null))
        assertEquals("-20 m", altitudeText(-20.0))
    }

    @Test fun ageAndCopyPreserveReadingContext() {
        assertEquals(60L, locationAgeSeconds(61_000_000_000L, 1_000_000_000L))
        assertEquals(0L, locationAgeSeconds(1L, 2L))
        val copied = positionClipboard("42.123", "3.123", "±100 m", 60, true)
        assertTrue(copied.contains("Antigüedad: 60 s"))
        assertTrue(copied.contains("ubicación aproximada"))
        assertFalse(positionClipboard("42.12345", "3.12345", "±5 m", 1, false).contains("aproximada"))
    }
}
