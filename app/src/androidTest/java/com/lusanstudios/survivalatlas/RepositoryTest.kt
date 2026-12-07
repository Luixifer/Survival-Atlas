package com.lusanstudios.survivalatlas

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RepositoryTest {
    @Test fun importIsIdempotentAndDoesNotDeleteSavedItems() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        try {
            val repository = CatalogRepository(database)
            val source = context.assets.open("demo.json").bufferedReader().use { it.readText() }
            repository.import(listOf(source), debug = true)
            val cards = database.atlas().cards().first()
            assertEquals(16, cards.size)
            val id = cards.first().id
            database.atlas().save(Saved(id))
            repository.import(listOf(source), debug = true)
            assertEquals(cards, database.atlas().cards().first())
            try {
                repository.import(listOf(source), debug = false)
                fail("El importador de release debe rechazar los borradores")
            } catch (_: IllegalArgumentException) {
                assertEquals(cards, database.atlas().cards().first())
            }
            repository.import(listOf(source + "\n"), debug = true)
            assertEquals(listOf(id), database.atlas().saved().first())
        } finally {
            database.close()
        }
    }
}
