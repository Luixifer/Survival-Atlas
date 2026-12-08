package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.core.headingDegrees
import com.lusanstudios.survivalatlas.core.headingSector
import com.lusanstudios.survivalatlas.core.normalizeHeading
import org.junit.Assert.assertEquals
import org.junit.Test

class CompassPresentationTest {
    @Test fun headingsWrapWithoutDisplaying360() {
        assertEquals(359.0, normalizeHeading(-1.0), 0.0001)
        assertEquals(1.0, normalizeHeading(721.0), 0.0001)
        assertEquals(0, headingDegrees(359.8))
        assertEquals(0, headingDegrees(360.0))
        assertEquals(90, headingDegrees(89.8))
    }

    @Test fun compassSectorsCoverAllEightDirections() {
        listOf("Norte", "Nordeste", "Este", "Sudeste", "Sur", "Sudoeste", "Oeste", "Noroeste").forEachIndexed { i, label ->
            assertEquals(label, headingSector(i * 45.0))
        }
        assertEquals("Norte", headingSector(359.9))
        assertEquals("Norte", headingSector(22.499))
        assertEquals("Nordeste", headingSector(22.5))
        assertEquals("Norte", headingSector(337.5))
    }
}
