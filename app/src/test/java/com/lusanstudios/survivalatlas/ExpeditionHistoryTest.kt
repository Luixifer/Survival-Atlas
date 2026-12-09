package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpeditionHistoryTest {
    private val point=TrailPoint(42.0,3.0,5.0,1000L)
    private val saved=SavedExpedition("a","Bosque",2000L,listOf(point))
    @Test fun archiveRequiresValidNameAndNonEmptyPoints() {
        assertTrue(canArchiveExpedition(emptyList(),listOf(point)," Bosque "))
        assertFalse(canArchiveExpedition(emptyList(),listOf(point)," "))
        assertFalse(canArchiveExpedition(emptyList(),emptyList(),"Bosque"))
        assertFalse(canArchiveExpedition(emptyList(),listOf(point.copy(accuracy=31.0)),"Bosque"))
    }
    @Test fun neverOverwritesFullHistory() {
        assertFalse(canArchiveExpedition(List(maxSavedExpeditions){saved},listOf(point),"Nueva"))
    }
    @Test fun restoreRequiresEmptyActiveTrail() {
        assertTrue(canRestoreExpedition(emptyList(),saved))
        assertFalse(canRestoreExpedition(listOf(point),saved))
        assertFalse(canRestoreExpedition(emptyList(),saved.copy(points=emptyList())))
    }
}
