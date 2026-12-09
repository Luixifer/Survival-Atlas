package com.lusanstudios.survivalatlas
import com.lusanstudios.survivalatlas.data.journalCoordinatesValid
import org.junit.Assert.*
import org.junit.Test
class JournalCoordinatesTest {
    @Test fun optionalAndValidCoordinates() {
        assertTrue(journalCoordinatesValid("", ""))
        assertTrue(journalCoordinatesValid("42,26", "2.96"))
        assertTrue(journalCoordinatesValid("-90", "180"))
    }
    @Test fun rejectsIncompleteAndOutOfRangeCoordinates() {
        assertFalse(journalCoordinatesValid("42", ""))
        assertFalse(journalCoordinatesValid("91", "0"))
        assertFalse(journalCoordinatesValid("0", "-181"))
        assertFalse(journalCoordinatesValid("NaN", "0"))
    }
}
