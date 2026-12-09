package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class WaypointDirectionTest {
    @Test fun eastAndNorth() {
        val east = waypointDirection(0.0,0.0,0.0,1.0)
        assertEquals(111195.0,east.meters,2.0)
        assertEquals(90.0,east.bearing!!,0.01)
        assertEquals(0.0,waypointDirection(0.0,0.0,1.0,0.0).bearing!!,0.01)
    }
    @Test fun antimeridianAndCoincident() {
        val crossed = waypointDirection(0.0,179.9,0.0,-179.9)
        assertEquals(22239.0,crossed.meters,2.0)
        assertEquals(90.0,crossed.bearing!!,0.01)
        assertNull(waypointDirection(40.0,2.0,40.0,2.0).bearing)
        assertNull(waypointDirection(0.0,0.0,0.0,180.0).bearing)
    }
    @Test fun rejectsInvalidCoordinates() {
        assertFalse(validPoint(Double.NaN,0.0))
        assertFalse(validPoint(91.0,0.0))
        assertFalse(validPoint(0.0,181.0))
        assertTrue(validPoint(-90.0,180.0))
    }
}
