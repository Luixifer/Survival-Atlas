package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpeditionGpxTest {
    private val point=TrailPoint(42.0,3.0,5.0,1000L)
    private val saved=SavedExpedition("a","Bosque & costa <día>",2000L,listOf(point,point.copy(latitude=42.001,recordedAt=2000L)))
    private fun read(xml:String)=importExpeditionGpx(xml.byteInputStream())
    private fun rejected(xml:String) {
        try { read(xml); fail("GPX should be rejected") } catch (_:Exception) {}
    }
    @Test fun roundTripPreservesNameAndSamples() {
        val parsed=read(exportExpeditionGpx(saved))
        assertEquals(saved.name,parsed.name)
        assertEquals(saved.points,parsed.points)
    }
    @Test fun rejectsUnknownAccuracyAndInvalidCoordinates() {
        val xml=exportExpeditionGpx(saved)
        rejected(xml.replace("<atlas:accuracyMeters>5.0</atlas:accuracyMeters>",""))
        rejected(xml.replace("lat=\"42.0\"","lat=\"91.0\""))
        rejected(xml.replace("1970-01-01T00:00:02Z","1970-01-01T00:00:01Z"))
    }
    @Test fun rejectsDtdExtraSegmentsAndOversize() {
        val xml=exportExpeditionGpx(saved)
        rejected(xml.replace("<gpx ","<!DOCTYPE gpx [<!ENTITY x SYSTEM 'file:///etc/passwd'>]><gpx "))
        rejected(xml.replace("</trkseg>","</trkseg><trkseg/>"))
        rejected(" ".repeat(maxGpxBytes+1))
    }
}
