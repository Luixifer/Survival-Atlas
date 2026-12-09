package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpeditionHistoryTest {
    private val point=TrailPoint(42.0,3.0,5.0,1000L)
    private val saved=SavedExpedition("a","Bosque",2000L,listOf(point))
    @Test fun historySearchIgnoresCaseAccentsAndSurroundingSpaces() {
        val mountain = saved.copy(id="m", name="Montaña y río")
        val coast = saved.copy(id="c", name="Costa")
        val history = listOf(mountain, coast)
        assertEquals(listOf(mountain), filterExpeditions(history," MONTANA ",ExpeditionSource.ALL))
        assertEquals(listOf(mountain), filterExpeditions(history,"rio",ExpeditionSource.ALL))
        assertEquals(history, filterExpeditions(history," ",ExpeditionSource.ALL))
        assertTrue(filterExpeditions(history,"desierto",ExpeditionSource.ALL).isEmpty())
    }
    @Test fun sourceFiltersCombineWithSearchWithoutReorderingHistory() {
        val imported = saved.copy(id="gpx", name="Bosque norte", imported=true)
        val recorded = saved.copy(id="local", name="Bosque sur")
        val history = listOf(imported, recorded)
        assertEquals(listOf(imported), filterExpeditions(history,"bosque",ExpeditionSource.IMPORTED))
        assertEquals(listOf(recorded), filterExpeditions(history,"bosque",ExpeditionSource.RECORDED))
        assertEquals(history, filterExpeditions(history,"bosque",ExpeditionSource.ALL))
        assertTrue(filterExpeditions(history,"norte",ExpeditionSource.RECORDED).isEmpty())
    }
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
