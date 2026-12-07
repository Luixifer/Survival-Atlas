package com.lusanstudios.survivalatlas

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogImportTest {
    private val draft = """
        [{"id":"water-demo-01","categoryId":"water","locale":"es",
          "title":"Inventario de agua","reviewStatus":"draft","schemaVersion":1}]
    """.trimIndent()

    @Test fun preservesStableId() {
        val card = parseCatalog(listOf(draft), debug = true).single()
        assertEquals("water-demo-01", card.id)
        assertEquals("water", card.category)
    }

    @Test(expected = IllegalArgumentException::class)
    fun releaseRejectsDraft() {
        parseCatalog(listOf(draft), debug = false)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateSpanishIds() {
        parseCatalog(listOf(draft, draft), debug = true)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownSchemaVersion() {
        parseCatalog(listOf(draft.replace(":1", ":2")), debug = true)
    }
}
