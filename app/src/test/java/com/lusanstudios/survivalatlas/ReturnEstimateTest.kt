package com.lusanstudios.survivalatlas
import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ReturnEstimateTest {
    @Test fun hidesBearingWithinUncertainty() {
        assertNull(returnEstimate(WaypointDirection(20.0,90.0),15.0,15.0).bearing)
        assertNull(returnEstimate(WaypointDirection(5.0,90.0),1.0,1.0).bearing)
        assertEquals(90.0,returnEstimate(WaypointDirection(100.0,90.0),15.0,15.0).bearing!!,0.01)
    }
    @Test fun manualAccuracyRemainsUnknown() {
        val estimate = returnEstimate(WaypointDirection(100.0,45.0),10.0,null)
        assertNull(estimate.accuracySum)
        assertEquals(45.0,estimate.bearing!!,0.01)
    }
    @Test fun cardinalAndWrap() {
        assertEquals("N",bearingLabel(359.9))
        assertEquals("SO",bearingLabel(225.0))
        assertEquals("NE",bearingLabel(45.0))
        assertEquals(0,bearingDisplayDegrees(359.9))
    }
}
