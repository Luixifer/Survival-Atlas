package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.core.relativeBarometricHeight
import com.lusanstudios.survivalatlas.core.validPressure
import org.junit.Assert.*
import org.junit.Test

class PressureTest {
    @Test fun noAltitudeChangeAtSamePressure() {
        assertEquals(0.0, relativeBarometricHeight(900.0, 900.0)!!, 0.0001)
    }
    @Test fun lowerPressureMeansHigherEstimatedHeight() {
        assertTrue(relativeBarometricHeight(1013.25, 1000.0)!! > 100)
        assertTrue(relativeBarometricHeight(1000.0, 1013.25)!! < 0)
        assertEquals(0.0, relativeBarometricHeight(900.0, 850.0)!! + relativeBarometricHeight(850.0, 900.0)!!, 0.0001)
    }
    @Test fun noInventedValuesForInvalidPressure() {
        assertFalse(validPressure(Double.NaN))
        assertFalse(validPressure(0.0))
        assertNull(relativeBarometricHeight(900.0, Double.POSITIVE_INFINITY))
    }
}
