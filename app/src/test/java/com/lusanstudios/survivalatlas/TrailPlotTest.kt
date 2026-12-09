package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class TrailPlotTest {
    private val a=TrailPoint(42.0,3.0,5.0,1000L)
    @Test fun preservesNorthAndEastAndEqualScale() {
        val p=trailPlot(listOf(a,a.copy(latitude=42.001,recordedAt=2000),a.copy(longitude=3.001,recordedAt=3000)))!!
        assertEquals(0.0,p.points[0].east,0.01)
        assertTrue(p.points[1].north in 110.0..113.0)
        assertTrue(p.points[2].east in 81.0..84.0)
        assertTrue(p.spanMeters in 110.0..113.0)
    }
    @Test fun handlesDatelineAndSinglePoint() {
        val x=a.copy(latitude=0.0,longitude=179.999)
        val p=trailPlot(listOf(x,x.copy(longitude=-179.999,recordedAt=2000)))!!
        assertTrue(p.points[1].east in 221.0..224.0)
        assertEquals(40.0,trailPlot(listOf(a))!!.spanMeters,0.01)
    }
    @Test fun longIntervalsAreNotDrawnAsConnectedSegments() {
        assertFalse(trailSketchGap(a,a.copy(latitude=42.001,recordedAt=31_000L)))
        assertFalse(trailSketchGap(a,a.copy(latitude=42.001,recordedAt=301_000L)))
        assertTrue(trailSketchGap(a,a.copy(latitude=42.001,recordedAt=301_001L)))
        assertTrue(trailSketchGap(a,a.copy(latitude=42.006,recordedAt=31_000L)))
        assertTrue(trailSketchGap(a,a.copy(latitude=42.001)))
        assertTrue(trailSketchGap(a,a.copy(latitude=42.001,recordedAt=999L)))
    }
    @Test fun rejectsUnsupportedExtents() {
        assertNull(trailPlot(emptyList()))
        assertNull(trailPlot(listOf(a,a.copy(latitude=43.0))))
        assertNull(trailPlot(listOf(a.copy(latitude=85.0))))
    }
}
