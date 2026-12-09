package com.lusanstudios.survivalatlas
import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class DynamicReturnTest {
    @Test fun declinationSignsAndWrap() {
        assertEquals(5.0,trueHeading(355.0,10.0)!!,0.001)
        assertEquals(355.0,trueHeading(5.0,-10.0)!!,0.001)
        assertNull(trueHeading(30.0,Double.NaN))
    }
    @Test fun shortestSignedAngle() {
        assertEquals(20.0,relativeBearing(10.0,350.0)!!,0.001)
        assertEquals(-20.0,relativeBearing(350.0,10.0)!!,0.001)
        assertEquals(-180.0,relativeBearing(180.0,0.0)!!,0.001)
        assertNull(relativeBearing(Double.POSITIVE_INFINITY,0.0))
    }
    @Test fun rejectsStaleTiltedAndPoorReadings() {
        assertTrue(returnSensorUsable(true,1.0,1_000_000_000L))
        assertFalse(returnSensorUsable(false,1.0,0L))
        assertFalse(returnSensorUsable(true,0.8,0L))
        assertFalse(returnSensorUsable(true,-1.0,0L))
        assertFalse(returnSensorUsable(true,1.0,2_000_000_001L))
        assertFalse(returnSensorUsable(true,1.0,-1L))
    }
}
