package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.Source
import com.lusanstudios.survivalatlas.feature.EmergencyTopic
import com.lusanstudios.survivalatlas.feature.emergencyTopics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyTopicsTest {
    private fun entry(id: String, demo: Boolean = false, reviewed: Boolean = true) = Entry(
        id = id, category = "rescue", title = id, summary = "", difficulty = "Inicial",
        minutes = 1, materials = emptyList(), warnings = emptyList(), steps = emptyList(),
        limitations = "", mistakes = emptyList(), environments = emptyList(), type = "",
        related = emptyList(), sources = if (reviewed) listOf(Source("Fuente de prueba", "Prueba", "https://example.org", "2026-12-08")) else emptyList(),
        demo = demo, reviewer = if (reviewed) "Prueba" else null,
        revision = if (reviewed) "2026-12-08" else null, searchText = id,
    )

    @Test fun excludesDraftsAndIncompleteReviewAndPreservesCuratedOrder() {
        val topic = EmergencyTopic("test", "Prueba", "rescue", listOf("b", "draft", "missing", "a", "incomplete"))
        val entries = listOf(entry("a"), entry("draft", demo = true), entry("b"), entry("incomplete", reviewed = false), entry("unrelated"))
        assertEquals(listOf("b", "a"), topic.reviewedEntries(entries).map { it.id })
        assertTrue(topic.reviewedEntries(emptyList()).isEmpty())
    }

    @Test fun topicsHaveUniqueStableIdsAndExplicitSelections() {
        assertEquals(8, emergencyTopics.size)
        assertEquals(emergencyTopics.size, emergencyTopics.map { it.id }.distinct().size)
        assertTrue(emergencyTopics.all { it.entryIds.isNotEmpty() && it.entryIds.distinct().size == it.entryIds.size })
    }
}
