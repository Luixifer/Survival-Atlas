package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.academyModules
import com.lusanstudios.survivalatlas.data.academyQuestionIds
import com.lusanstudios.survivalatlas.data.academyRecordCorrect
import com.lusanstudios.survivalatlas.data.academyReviewIndexes
import org.junit.Assert.*
import org.junit.Test

class AcademyTest {
    @Test fun uniqueVersionedQuestionsAndCorrectOptions() {
        val questions = academyModules.flatMap { it.questions }
        assertEquals(18, questions.size)
        assertEquals(6, academyModules.size)
        assertEquals(questions.size, academyQuestionIds.size)
        questions.forEach { q ->
            assertTrue(q.id.endsWith("_v1"))
            assertTrue(q.isCorrect(q.correct))
            q.options.indices.filter { it != q.correct }.forEach { assertFalse(q.isCorrect(it)) }
        }
    }

    @Test fun reviewKeepsOnlyValidUniqueOriginalIndexes() {
        assertArrayEquals(intArrayOf(2, 0), academyReviewIndexes(3, intArrayOf(2, 0, 2, -1, 3)))
        assertArrayEquals(intArrayOf(), academyReviewIndexes(3, intArrayOf()))
        assertArrayEquals(intArrayOf(), academyReviewIndexes(0, intArrayOf(0)))
    }

    @Test fun progressIsIdempotentAndRejectsUnknownIds() {
        val module = academyModules.first()
        val id = module.questions.first().id
        val progress = academyRecordCorrect(emptySet(), id)
        assertEquals(setOf(id), progress)
        assertEquals(progress, academyRecordCorrect(progress, id))
        assertEquals(progress, academyRecordCorrect(progress, "unknown"))
        assertEquals(1, module.completed(progress))
        assertEquals(0, academyModules.last().completed(progress))
    }
}
