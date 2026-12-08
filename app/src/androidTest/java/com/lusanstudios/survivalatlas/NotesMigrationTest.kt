package com.lusanstudios.survivalatlas

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.AtlasDatabase
import com.lusanstudios.survivalatlas.data.FieldNote
import com.lusanstudios.survivalatlas.data.migration1To2
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class NotesMigrationTest {
    @Test fun upgradeFromVersionOnePreservesLibraryAndAcceptsNotes() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "notes-migration-${UUID.randomUUID()}.db"
        val file = context.getDatabasePath(name)
        file.parentFile?.mkdirs()
        try {
            SQLiteDatabase.openOrCreateDatabase(file, null).use { legacy ->
                legacy.execSQL("CREATE TABLE CatalogRow (id TEXT NOT NULL PRIMARY KEY, locale TEXT NOT NULL, json TEXT NOT NULL)")
                legacy.execSQL("CREATE TABLE Favorite (id TEXT NOT NULL PRIMARY KEY)")
                legacy.execSQL("CREATE TABLE Visit (id TEXT NOT NULL PRIMARY KEY, timestamp INTEGER NOT NULL)")
                legacy.execSQL("INSERT INTO CatalogRow VALUES ('water_intro:es', 'es', '{}')")
                legacy.execSQL("INSERT INTO Favorite VALUES ('water_intro')")
                legacy.execSQL("INSERT INTO Visit VALUES ('water_intro', 123)")
                legacy.version = 1
            }
            val database = Room.databaseBuilder(context, AtlasDatabase::class.java, name)
                .addMigrations(migration1To2)
                .build()
            try {
                val dao = database.library()
                assertEquals("water_intro:es", dao.catalog().first().single().id)
                assertEquals(listOf("water_intro"), dao.favorites().first())
                assertEquals(listOf("water_intro"), dao.visits().first())
                val note = FieldNote("water_intro", "Agua", "Revisar botellas", 456)
                dao.upsertNote(note)
                assertEquals(note, dao.notes().first().single())
            } finally {
                database.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }
}
