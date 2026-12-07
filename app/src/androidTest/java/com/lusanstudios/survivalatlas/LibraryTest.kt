package com.lusanstudios.survivalatlas

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.AtlasDatabase
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.categories
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryTest {
    @Test fun importIsIdempotentAndPreservesSavedIds() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        try {
            val library = Library(context, db)
            library.importCatalog(allowDemo = true)
            val entries = library.entries.first()
            assertEquals(16, entries.size)
            assertEquals(categories.map { it.id }.toSet(), entries.map { it.category }.toSet())
            assertTrue(entries.all { it.demo })
            val id = entries.first().id
            library.toggleFavorite(id)
            library.importCatalog(allowDemo = true)
            assertEquals(entries, library.entries.first())
            assertEquals(setOf(id), library.favorites.first())
            library.toggleFavorite(id)
            assertTrue(library.favorites.first().isEmpty())
        } finally {
            db.close()
        }
    }
}
