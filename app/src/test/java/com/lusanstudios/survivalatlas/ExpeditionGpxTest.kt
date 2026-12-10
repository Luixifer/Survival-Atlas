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
    @Test fun fullLengthExpeditionRoundTripsWithoutDroppingPoints() {
        assertEquals(1000, maxTrailPoints)
        val points = List(maxTrailPoints) { index ->
            point.copy(latitude = 42.0 + index * 0.00001,
                longitude = 3.0 + index * 0.00001, recordedAt = (index + 1) * 30_000L)
        }
        val xml = exportExpeditionGpx(saved.copy(points = points))
        assertTrue(xml.toByteArray(Charsets.UTF_8).size <= maxGpxBytes)
        assertEquals(points, read(xml).points)
        try {
            exportExpeditionGpx(saved.copy(points = points + point.copy(recordedAt = 31_000_000L)))
            fail("Over-capacity export should be rejected")
        } catch (_: IllegalArgumentException) {}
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
    @Test fun acceptsUnknownAccuracyWithoutPromotingItToLiveGps() {
        val xml=exportExpeditionGpx(saved).replace("<atlas:accuracyMeters>5.0</atlas:accuracyMeters>","")
        val parsed=read(xml)
        assertTrue(parsed.points.all { it.accuracy == unknownImportedAccuracy })
        assertTrue(parsed.points.all(::validImportedTrailPoint))
        assertTrue(parsed.points.none(::validTrailPoint))
        assertTrue(canImportExpedition(emptyList(),parsed))
        assertFalse(canRestoreExpedition(emptyList(),saved.copy(points=parsed.points,imported=true)))
        val exported=exportExpeditionGpx(saved.copy(points=parsed.points, imported=true))
        assertFalse(exported.contains("<atlas:accuracyMeters>"))
        assertEquals(parsed.points,read(exported).points)
    }
    @Test fun externalWikilocStyleTrackWith3060PointsAndCdata() {
        val xml=buildString {
            append("<gpx xmlns=\"$gpxNamespace\" version=\"1.1\" creator=\"Wikiloc\"><trk><name><![CDATA[Prueba sintética & montaña]]></name><desc><![CDATA[Descripción]]></desc><trkseg>")
            repeat(3060) { i ->
                append("<trkpt lat=\"${42.0+i*0.000001}\" lon=\"3.0\"><ele>25</ele><time>${java.time.Instant.ofEpochSecond(1_700_000_000L+i)}</time></trkpt>")
            }
            append("</trkseg></trk></gpx>")
        }
        val parsed=read(xml)
        assertEquals(3060,parsed.points.size)
        assertEquals("Prueba sintética & montaña",parsed.name)
        assertTrue(parsed.points.all { it.accuracy == unknownImportedAccuracy })
        assertTrue(canImportExpedition(emptyList(), parsed))
        assertFalse(canArchiveExpedition(emptyList(),parsed.points,parsed.name))
        assertNotNull(trailPlot(parsed.points,imported=true))
        assertNull(trailPlot(parsed.points))
        assertEquals(parsed.points,read(exportExpeditionGpx(saved.copy(name=parsed.name,points=parsed.points,imported=true))).points)
    }
    @Test fun externalTrackAcceptsExactlyTenThousandSamples() {
        fun xml(count: Int) = buildString {
            append("<gpx xmlns=\"$gpxNamespace\" version=\"1.1\" creator=\"Atlas QA\"><trk><name>Prueba de capacidad</name><trkseg>")
            repeat(count) { index ->
                val time = java.time.Instant.ofEpochSecond(1_790_000_000L + index)
                append("<trkpt lat=\"42.0\" lon=\"-4.0\"><time>$time</time></trkpt>")
            }
            append("</trkseg></trk></gpx>")
        }
        val parsed = read(xml(10_000))
        assertEquals(10_000, parsed.points.size)
        val expedition = saved.copy(name = parsed.name, points = parsed.points, imported = true)
        val exported = exportExpeditionGpx(expedition)
        assertFalse(exported.contains("<atlas:accuracyMeters>"))
        assertEquals(parsed.points, read(exported).points)
        assertThrows(IllegalArgumentException::class.java) { read(xml(10_001)) }
    }

    @Test fun rejectsInvalidCoordinatesTimestampsAndReportedAccuracy() {
        val xml=exportExpeditionGpx(saved)
        rejected(xml.replace("lat=\"42.0\"","lat=\"91.0\""))
        rejected(xml.replace("1970-01-01T00:00:02Z","1970-01-01T00:00:01Z"))
        rejected(xml.replace("<atlas:accuracyMeters>5.0</atlas:accuracyMeters>","<atlas:accuracyMeters>-1.0</atlas:accuracyMeters>"))
    }
    @Test fun rejectsDtdExtraSegmentsAndOversize() {
        val xml=exportExpeditionGpx(saved)
        rejected(xml.replace("<gpx ","<!DOCTYPE gpx [<!ENTITY x SYSTEM 'file:///etc/passwd'>]><gpx "))
        rejected(xml.replace("</trkseg>","</trkseg><trkseg/>"))
        rejected(" ".repeat(maxGpxBytes+1))
    }
}
