package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.GearItem
import com.lusanstudios.survivalatlas.data.GearList
import com.lusanstudios.survivalatlas.data.missingGearNames
import com.lusanstudios.survivalatlas.data.withMaterials
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class GearImportTest {
    @Test fun ignoresDuplicatesAndInvalidNames() {
        val existing = listOf(GearItem("1", "Brújula"), GearItem("2", "Mapa de ruta"))
        assertEquals(listOf("Linterna", "Agua"), missingGearNames(existing,
            listOf(" brujula ", "MAPA  DE RUTA", "Linterna", "LINTERNA", "", "x".repeat(81), "Agua")))
    }

    @Test fun preservesPackedItemsAndAddsUnpackedItems() {
        val original = GearList("trip", "Salida", listOf(GearItem("a", "Agua", true)))
        val updated = original.withMaterials(listOf("agua", "Linterna")) { "b" }
        assertEquals(listOf(GearItem("a", "Agua", true), GearItem("b", "Linterna")), updated.items)
        assertEquals(original.id, updated.id)
        assertEquals(original.name, updated.name)
    }

    @Test fun repeatedImportDoesNotChangeList() {
        val original = GearList("trip", "Salida", listOf(GearItem("a", "Agua", true)))
        assertSame(original, original.withMaterials(listOf("AGUA")) { error("Unexpected ID") })
    }
}
