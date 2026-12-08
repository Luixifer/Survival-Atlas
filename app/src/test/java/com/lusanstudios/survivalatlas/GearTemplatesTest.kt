package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class GearTemplatesTest {
    private val existing = GearList("original", "Mi lista", listOf(GearItem("water", "Agua", true)))
    private val state = GearLists(listOf(existing), existing.id)

    @Test fun allTemplatesHaveUniqueValidItems() {
        assertEquals(5, gearTemplates.size)
        assertEquals(gearTemplates.size, gearTemplates.map { it.id }.distinct().size)
        gearTemplates.forEach { template ->
            assertTrue(template.materials.isNotEmpty())
            assertEquals(template.materials.size, missingGearNames(emptyList(), template.materials).size)
        }
    }

    @Test fun creatingTemplatePreservesExistingListAndProgress() {
        var counter = 0
        val next = state.fromTemplate("day", " Mi salida ") { "generated_${counter++}" }
        assertEquals(existing, next.lists.first())
        assertEquals(2, next.lists.size)
        assertEquals("Mi salida", next.active.name)
        assertEquals(10, next.active.items.size)
        assertTrue(next.active.items.none { it.packed })
        assertEquals(10, next.active.items.map { it.id }.toSet().size)
    }

    @Test fun unknownTemplateOrInvalidNameDoesNotChangeState() {
        assertEquals(state, state.fromTemplate("unknown", "Salida") { error("must not allocate") })
        assertEquals(state, state.fromTemplate("day", "  ") { error("must not allocate") })
    }
}
