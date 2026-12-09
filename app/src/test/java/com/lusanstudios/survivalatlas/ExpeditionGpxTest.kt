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
    @Test fun preservesUnicodeAndInternalCarriageReturn() {
        val item = saved.copy(name = "Montaña 🏔 & río\rNorte")
        assertEquals(item.name, read(exportExpeditionGpx(item)).name)
    }
    @Test fun rejectsInvalidXmlCharactersInsteadOfLosingData() {
        for (name in listOf("Ruta\u0001norte", "Ruta\uFFFE", "Ruta\uD800")) {
            try {
                exportExpeditionGpx(saved.copy(name = name))
                fail("Invalid XML name should be rejected")
            } catch (_: IllegalArgumentException) {}
        }
    }
    @Test fun rejectsDuplicateAndReversedTimestampsOnExport() {
        for (invalidPoints in listOf(
            listOf(point, point.copy(latitude = 42.001)),
            listOf(point.copy(recordedAt = 2000L), point)
        )) {
            try {
                exportExpeditionGpx(saved.copy(points = invalidPoints))
                fail("Non-increasing timestamps should be rejected before export")
            } catch (_: IllegalArgumentException) {}
        }
    }
    @Test fun exportsSmallCoordinatesAsXmlDecimals() {
        val item=saved.copy(points=listOf(point.copy(latitude=0.0000001,longitude=-0.0000002)))
        val xml=exportExpeditionGpx(item)
        assertTrue(xml.contains("lat=\"0.00000010\"") || xml.contains("lat=\"0.0000001\""))
        assertFalse(xml.contains("E-"))
        assertEquals(item.points,read(xml).points)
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
