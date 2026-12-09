package com.lusanstudios.survivalatlas

import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class TrailPersistenceTest {
    @Test fun archiveRestoreImportAndSessionInvalidation() = runBlocking {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val library=Library.open(context)
        val name="Prueba de ruta "+UUID.randomUUID()
        val point=TrailPoint(42.0,3.0,5.0,1000L)
        val next=point.copy(latitude=42.001,recordedAt=2000L)
        val ids=mutableListOf<String>()
        // Dedicated emulator: do not erase an existing active trail.
        assertTrue(library.trail.first().isEmpty())
        assertTrue(library.expeditions.first().size <= maxSavedExpeditions-2)
        try {
            TrailStore.begin(context,"test-session")
            assertEquals(TrailWriteResult.SAVED,TrailStore.appendRecording(context,"test-session",point))
            assertEquals(TrailWriteResult.SAVED,TrailStore.appendRecording(context,"test-session",next))
            assertTrue(library.unfinishedTrailSession.first())
            TrailStore.end(context,"older-session")
            assertTrue(TrailStore.isCurrent(context,"test-session"))
            assertTrue(library.unfinishedTrailSession.first())
            TrailStore.end(context,"test-session")
            assertFalse(library.unfinishedTrailSession.first())
            assertEquals(listOf(point,next),TrailStore.snapshot(context))
            assertEquals(TrailWriteResult.ENDED,TrailStore.appendRecording(context,"test-session",next.copy(recordedAt=3000L)))
            // A new explicit start retains the existing route and invalidates the old token.
            TrailStore.begin(context,"replacement-session")
            TrailStore.end(context,"test-session")
            assertTrue(TrailStore.isCurrent(context,"replacement-session"))
            assertEquals(listOf(point,next),TrailStore.snapshot(context))
            library.archiveExpedition(name)
            assertTrue(library.trail.first().isEmpty())
            assertFalse(library.unfinishedTrailSession.first())
            assertEquals(TrailWriteResult.ENDED,TrailStore.appendRecording(context,"replacement-session",next.copy(recordedAt=3000L)))
            val archive=library.expeditions.first().single { it.name==name }
            ids.add(archive.id)
            assertEquals(listOf(point,next),archive.points)
            assertEquals(TrailWriteResult.ENDED,TrailStore.appendRecording(context,"test-session",next.copy(recordedAt=3000L)))
            val parsed=importExpeditionGpx(exportExpeditionGpx(archive).byteInputStream())
            library.importExpedition(parsed.copy(name=name+" GPX"))
            val imported=library.expeditions.first().single { it.name==name+" GPX" }
            ids.add(imported.id)
            assertTrue(imported.imported)
            try {
                library.restoreExpedition(imported.id)
                fail("Imported data must not become an active return trail")
            } catch (_:IllegalArgumentException) {}
            library.restoreExpedition(archive.id)
            assertEquals(listOf(point,next),library.trail.first())
            assertEquals(listOf(point,next),library.expeditions.first().single { it.id==archive.id }.points)
        } finally {
            library.clearTrail()
            for(id in ids) library.deleteExpedition(id)
        }
    }
}
