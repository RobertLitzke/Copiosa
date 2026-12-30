package com.copiosa.domain.course

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpecs
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormNoteTest {

    private val spec = ConjugationSpecs.SPANISH

    private fun note(infinitive: String, tense: Tense, person: Person) =
        FormNote.of(spec, infinitive, Cell(tense, person))

    @Test
    fun `a regular form names what is dropped and what is added`() {
        val note = note("hablar", Tense.PRETERITE, Person.YO)!!
        assertTrue(note, "drops -ar" in note && "**-é**" in note)
    }

    @Test
    fun `an irregular form gives its reason and the form it is not`() {
        val strong = note("tener", Tense.PRETERITE, Person.YO)!!
        assertTrue(strong, "**tuv-**" in strong && "Not *tení*" in strong)
        val spelling = note("buscar", Tense.PRETERITE, Person.YO)!!
        assertTrue(spelling, "spelling" in spelling)
    }

    @Test
    fun `the note names what changes`() {
        val hizo = note("hacer", Tense.PRETERITE, Person.EL)!!
        assertTrue(hizo, "**hizo**" in hizo)
        val pidio = note("pedir", Tense.PRETERITE, Person.EL)!!
        assertTrue(pidio, "*e* to *i*" in pidio)
        val durmio = note("dormir", Tense.PRETERITE, Person.EL)!!
        assertTrue(durmio, "*o* to *u*" in durmio)
        val iba = note("ir", Tense.IMPERFECT, Person.YO)!!
        assertTrue(iba, "*iba* · *ibas* · *iba* · *íbamos*" in iba)
    }

    @Test
    fun `every form the courses can ask about has a note`() {
        for (verb in spec.lexicon.verbs) {
            for (tense in listOf(Tense.PRESENT, Tense.PRETERITE, Tense.IMPERFECT)) {
                for (person in spec.persons) {
                    if (spec.engine.conjugate(verb, tense, person) == null) continue
                    val note = note(verb.infinitive, tense, person)
                    assertTrue("${verb.infinitive} $tense $person", !note.isNullOrBlank())
                    assertEquals("unbalanced bold in '$note'", 0, note!!.split("**").size.minus(1) % 2)
                }
            }
        }
    }

    @Test
    fun `an unknown verb has none`() {
        assertNull(note("gritar", Tense.PRETERITE, Person.YO))
    }
}
