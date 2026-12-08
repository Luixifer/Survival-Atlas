package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.academyModules
import com.lusanstudios.survivalatlas.data.academyQuestionIds
import com.lusanstudios.survivalatlas.data.academyRecordCorrect
import org.junit.Assert.*
import org.junit.Test

class AcademyTest {
    @Test fun uniqueVersionedQuestionsAndCorrectOptions() {
        val questions = academyModules.flatMap { it.questions }
        assertEquals(9, questions.size)
        assertEquals(questions.size, academyQuestionIds.size)
        questions.forEach { q ->
            assertTrue(q.id.endsWith("_v1"))
            assertTrue(q.isCorrect(q.correct))
            q.options.indices.filter { it != q.correct }.forEach { assertFalse(q.isCorrect(it)) }
        }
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
