package com.copiosa.domain.course

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpecs
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense
import com.copiosa.domain.course.CheckedAnswer.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerCheckTest {

    private val spec = ConjugationSpecs.SPANISH

    private fun check(input: String, answer: String, infinitive: String?) =
        AnswerCheck.check(input, answer, infinitive, spec)

    @Test
    fun `the right form is right, whatever the case and spacing`() {
        for (input in listOf("hablé", " Hablé ", "HABLÉ", "yo hablé", "Yo  hablé")) {
            assertEquals(input, Verdict.RIGHT, check(input, "hablé", "hablar").verdict)
        }
    }

    @Test
    fun `an accent that makes another form is a miss, and says which form`() {
        val result = check("hablo", "habló", "hablar")
        assertEquals(Verdict.WRONG, result.verdict)
        assertEquals(Cell(Tense.PRESENT, Person.YO), result.otherCell)
        assertFalse(result.correct)
    }

    @Test
    fun `an accent that makes no word is a slip and still counts`() {
        for ((typed, answer, verb) in listOf(
            Triple("comi", "comí", "comer"),
            Triple("comia", "comía", "comer"),
            Triple("tuvé", "tuve", "tener"),
        )) {
            val result = check(typed, answer, verb)
            assertEquals(typed, Verdict.ACCENT_SLIP, result.verdict)
            assertTrue(result.correct)
        }
    }

    @Test
    fun `the wrong person or tense is named`() {
        assertEquals(Cell(Tense.PRETERITE, Person.EL), check("tuvo", "tuve", "tener").otherCell)
        assertEquals(Cell(Tense.IMPERFECT, Person.YO), check("tenía", "tuve", "tener").otherCell)
    }

    @Test
    fun `a regularised irregular is recognised`() {
        val result = check("tení", "tuve", "tener")
        assertEquals(Verdict.WRONG, result.verdict)
        assertTrue(result.regularised)
    }

    @Test
    fun `nonsense and blanks are just wrong`() {
        for (input in listOf("", "  ", "xyz")) {
            val result = check(input, "tuve", "tener")
            assertEquals(Verdict.WRONG, result.verdict)
            assertNull(result.otherCell)
            assertFalse(result.regularised)
        }
    }

    @Test
    fun `a verb outside the lexicon still gets checked`() {
        assertEquals(Verdict.RIGHT, check("gritó", "gritó", "gritar").verdict)
        assertEquals(Verdict.WRONG, check("gritaba", "gritó", "gritar").verdict)
    }
}
