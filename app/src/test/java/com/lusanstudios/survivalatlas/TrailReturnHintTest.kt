package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class TrailReturnHintTest {
    private val a=TrailPoint(0.0,0.0,5.0,1000L)
    private val b=a.copy(latitude=0.001,recordedAt=2000L)
    private val points=listOf(a,b)
    @Test fun comparesSelectedSegmentWithoutClaimingArrival(){
        val h=trailReturnHint(points,0,a.copy(latitude=0.0005))!!
        assertEquals(0.0,h.segmentOffset!!,0.1)
        assertFalse(h.possibleDeviation)
        assertFalse(h.nearTarget)
        assertTrue(h.target.meters in 55.0..57.0)
    }
    @Test fun flagsLargeSeparationAndSuppressesUncertainHeading(){
        val h=trailReturnHint(points,0,a.copy(latitude=0.0005,longitude=0.001))!!
        assertTrue(h.possibleDeviation)
        val near=trailReturnHint(points,0,a)!!
        assertTrue(near.nearTarget)
        assertNull(near.target.bearing)
    }
    @Test fun rejectsPoorFixAndSparseSegment(){
        assertNull(trailReturnHint(points,0,a.copy(accuracy=31.0)))
        assertNull(trailReturnHint(points,2,a))
        assertNull(trailReturnHint(points,1,a)!!.segmentOffset)
        assertNull(trailReturnHint(listOf(a,b.copy(latitude=0.01)),0,a)!!.segmentOffset)
    }
}
