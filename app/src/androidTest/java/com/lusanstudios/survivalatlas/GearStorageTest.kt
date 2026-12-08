package com.lusanstudios.survivalatlas

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lusanstudios.survivalatlas.data.GearItem
import com.lusanstudios.survivalatlas.data.encode
import com.lusanstudios.survivalatlas.data.gearListsKey
import com.lusanstudios.survivalatlas.data.readGearLists
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GearStorageTest {
    @Test fun importsEditedLegacyListAndPreservesItWhenEncoded() {
        val old = stringPreferencesKey("gear_v1") to
            """[{"id":"my-item","name":"Luz frontal","packed":true}]"""
        val original = readGearLists(preferencesOf(old))
        assertEquals(listOf(GearItem("my-item", "Luz frontal", true)), original.active.items)
        assertEquals(original, readGearLists(preferencesOf(old, gearListsKey to original.encode())))
        assertEquals(emptyList<GearItem>(), readGearLists(preferencesOf(
            stringPreferencesKey("gear_v1") to "[]",
        )).active.items)
    }

    @Test fun importsOriginalCheckboxMarks() {
        val lists = readGearLists(preferencesOf(booleanPreferencesKey("check_1") to true))
        assertEquals(listOf("map"), lists.active.items.filter(GearItem::packed).map(GearItem::id))
        assertTrue(lists.lists.size == 1)
    }
}
