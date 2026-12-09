package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.core.*
import org.junit.Assert.*
import org.junit.Test

class FieldTimeMathTest {
    @Test fun elapsedUsesMonotonicDeltaAndPause() {
        assertEquals(2500L, fieldElapsed(500L, 1000L, 3000L))
        assertEquals(500L, fieldElapsed(500L, null, 3000L))
        assertEquals(500L, fieldElapsed(500L, 3000L, 1000L))
        assertEquals(maxFieldTimeMs, fieldElapsed(maxFieldTimeMs - 10L, 100L, 500L))
    }
    @Test fun countdownNeverNegativeAndDisplayRoundsUp() {
        assertEquals(0L, fieldRemaining(60000L, 61000L))
        assertEquals(1L, fieldRemaining(60000L, 59999L))
        assertEquals("00:00:01", fieldTimeLabel(1L, true))
        assertEquals("00:00:00", fieldTimeLabel(999L))
        assertEquals("01:01:01", fieldTimeLabel(3661000L))
        assertEquals("24:00:00", fieldTimeLabel(maxFieldTimeMs))
    }
}
