package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ReturnTrailTest {
    private val first = TrailPoint(42.0,3.0,5.0,1000L)
    @Test fun economyModeDoublesPauseWithoutChangingDefault() {
        assertEquals(30_000L, automaticTrailIntervalMillis(false))
        assertEquals(60_000L, automaticTrailIntervalMillis(true))
        assertTrue(trailSampleFresh(30_000_000_000L))
        assertFalse(trailSampleFresh(60_000_000_000L))
    }
    @Test fun rejectsPoorAccuracyAndRepeatedFixes() {
        assertTrue(canAppendTrail(emptyList(),first))
        assertFalse(canAppendTrail(emptyList(),first.copy(accuracy=31.0)))
        assertFalse(canAppendTrail(listOf(first),first.copy(recordedAt=2000L)))
        assertFalse(canAppendTrail(listOf(first),first.copy(latitude=42.01)))
    }
    @Test fun acceptsSeparatedLaterFixAndEstimatesSegments() {
        val next=first.copy(latitude=42.001,recordedAt=2000L)
        assertTrue(canAppendTrail(listOf(first),next))
        assertTrue(trailSegmentMeters(listOf(first,next)) in 110.0..113.0)
        assertEquals(0.0,trailSegmentMeters(listOf(first)),0.0)
    }
    @Test fun acceptsOnlyRecentMonotonicAge() {
        assertTrue(trailSampleFresh(0L))
        assertTrue(trailSampleFresh(30_000_000_000L))
        assertFalse(trailSampleFresh(-1L))
        assertFalse(trailSampleFresh(30_000_000_001L))
    }
    @Test fun recordingRejectsStaleOrClearedSession() {
        val next = first.copy(latitude = 42.001, recordedAt = 2000L)
        assertEquals(TrailWriteResult.ENDED, recordingWriteDecision(null,"a",listOf(first),next))
        assertEquals(TrailWriteResult.ENDED, recordingWriteDecision("b","a",listOf(first),next))
        assertEquals(TrailWriteResult.SAVED, recordingWriteDecision("a","a",listOf(first),next))
        assertEquals(TrailWriteResult.SKIPPED, recordingWriteDecision("a","a",listOf(first),first))
    }
    @Test fun rejectsInvalidCoordinatesAndFullTrail() {
        assertFalse(canAppendTrail(emptyList(),first.copy(latitude=91.0)))
        assertFalse(canAppendTrail(List(maxTrailPoints){first},first.copy(latitude=42.01,recordedAt=3000L)))
    }
}
