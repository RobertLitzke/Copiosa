package com.copiosa.domain.course

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpecs
import com.copiosa.domain.conjugation.DrillItem
import com.copiosa.domain.conjugation.DrillItemCodec
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonQuestionsTest {

    private val spec = ConjugationSpecs.SPANISH

    private fun drill(vararg items: DrillItem) = ConjDrillSegment(items.map(DrillItemCodec::encode), "es")

    private fun typed(choosesTense: Boolean) = TypedSegment(
        listOf(LessonTypedItem("Ayer ___ con ella.", "hablé", "hablar", "pret.1s", choosesTense = choosesTense)),
        category = "preterite_imperfect",
    )

    @Test
    fun `a production card is typed`() {
        val question = LessonQuestions.of(
            drill(DrillItem.Produce("tener", Cell(Tense.PRETERITE, Person.YO))), spec,
        ).single() as LessonQuestion.Typed
        assertEquals("tuve", question.answer)
        assertNull(question.sentence)
        assertNotNull(question.explanation)
    }

    /**
     * *Hablaba* is both I and he, and *hablamos* both now and then. An option spelled like the form
     * on screen would be right too, so none may be offered.
     */
    @Test
    fun `no option of a reading card is a second right answer`() {
        val tenses = setOf(Tense.PRETERITE, Tense.IMPERFECT, Tense.PRESENT)
        for (infinitive in listOf("hablar", "comer", "vivir", "ser", "tener")) {
            val verb = spec.lexicon.byInfinitive(infinitive)!!
            for (tense in tenses) {
                for (person in spec.persons) {
                    val cell = Cell(tense, person)
                    val shown = spec.engine.conjugate(verb, tense, person)!!.form
                    val options = LessonQuestions.readingOptions(
                        DrillItem.Produce(infinitive, cell), shown, spec, tenses, spec.persons.toSet(),
                    )
                    assertTrue("$infinitive $cell", cell in options && options.size == 4)
                    assertEquals(
                        "$shown fits more than one of $options",
                        1,
                        options.count { spec.engine.conjugate(verb, it.tense, it.person)?.form == shown },
                    )
                }
            }
        }
    }

    @Test
    fun `a sentence about the form is evidence for its card`() {
        val question = LessonQuestions.of(typed(choosesTense = false), spec).single()
        assertNotNull(question.drill)
        assertNull(question.category)
        assertEquals("Ayer hablé con ella.", question.filled())
    }

    @Test
    fun `a sentence about the tense is evidence for the choice only`() {
        val question = LessonQuestions.of(typed(choosesTense = true), spec).single()
        assertNull(question.drill)
        assertEquals("preterite_imperfect", question.category)
    }

    @Test
    fun `the hint about who acted is shown but not read aloud`() {
        val item = LessonTypedItem("Anoche ___ una película. (yo)", "vi", "ver", "pret.1s")
        val question = LessonQuestions.of(TypedSegment(listOf(item)), spec).single()
        assertEquals("Anoche vi una película. (yo)", question.filled())
        assertEquals("Anoche vi una película.", question.spoken())
    }

    @Test
    fun `a stored cell this build does not know is skipped`() {
        val segment = TypedSegment(listOf(LessonTypedItem("Ayer ___.", "x", "hablar", "nonsense")))
        assertTrue(LessonQuestions.of(segment, spec).isEmpty())
    }
}
