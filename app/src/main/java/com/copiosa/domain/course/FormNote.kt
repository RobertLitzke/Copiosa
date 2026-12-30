package com.copiosa.domain.course

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugatedForm
import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.conjugation.IrregularityClass
import com.copiosa.domain.conjugation.IrregularityFamily
import com.copiosa.domain.conjugation.Person

/**
 * Says in one line how a form is built, worked out from the paradigm data. It stands behind every
 * typed answer, so a miss always comes with a reason even where the author wrote none.
 *
 * English, like the rest of the course text, with the app's `**bold**` / `*italic*` markup.
 */
object FormNote {

    fun of(spec: ConjugationSpec, infinitive: String, cell: Cell): String? {
        val verb = spec.lexicon.byInfinitive(infinitive) ?: return null
        val form = spec.engine.conjugate(verb, cell.tense, cell.person) ?: return null
        val pronoun = spec.pronouns[cell.person] ?: return null
        if (!form.isIrregular) return regular(form, pronoun)
        val note = irregular(spec, form, cell)
        return if (form.showsNaive) "$note Not *${form.naiveForm}*." else note
    }

    private fun regular(form: ConjugatedForm, pronoun: String): String {
        val dropped = form.infinitive.takeLast(2)
        val stem = form.infinitive.dropLast(2)
        if (!form.form.startsWith(stem)) return "*$pronoun* -> **${form.form}**."
        return "*${form.infinitive}* drops -$dropped and adds **-${form.form.removePrefix(stem)}** for *$pronoun*."
    }

    private fun irregular(spec: ConjugationSpec, form: ConjugatedForm, cell: Cell): String {
        val classes = form.classes
        return when {
            classes.any { it.family == IrregularityFamily.STRONG_PRETERITE } ->
                strong(spec, form, cell)

            IrregularityClass.STEM_RAISE_PRET in classes ->
                "An -ir verb whose stem changes ${raise(form.infinitive)}, in the third person only."

            IrregularityClass.ORTH_CAR_GAR_ZAR in classes ->
                "Before -é the spelling changes so that the sound can stay the same."

            IrregularityClass.ORTH_Y_HIATUS in classes ->
                "Between two vowels the *i* is written *y*."

            IrregularityClass.ORTH_I_LOSS in classes ->
                "The *i* of the ending disappears into the stem."

            IrregularityClass.ACCENT_SHIFT in classes -> when {
                'ü' in form.form -> "The *ü* keeps the *u* sounded before -é."
                form.form.none { it in ACCENTED } -> "One syllable, so no written accent."
                else -> "The accent keeps the *í* as a syllable of its own."
            }

            else -> wholeRow(spec, form.infinitive, cell)
        }
    }

    /** *Tuve*, *tuviste*, *tuvo*: name the stem, which is the part to remember. */
    private fun strong(spec: ConjugationSpec, form: ConjugatedForm, cell: Cell): String {
        val stem = formAt(spec, form.infinitive, Cell(cell.tense, Person.YO))?.dropLast(1)
        return if (stem != null && form.form.startsWith(stem)) {
            "The past stem of *${form.infinitive}* is **$stem-**, and the ending carries no accent."
        } else {
            "*${form.infinitive}* has a past stem of its own, and here its spelling changes too: **${form.form}**."
        }
    }

    /** The vowel that changes is the last one of the stem: *pedir* e to i, *dormir* o to u. */
    private fun raise(infinitive: String): String =
        if (infinitive.dropLast(2).last { it in "eo" } == 'o') "*o* to *u*" else "*e* to *i*"

    /** With no pattern to point at, showing the verb's whole row is the most useful thing to say. */
    private fun wholeRow(spec: ConjugationSpec, infinitive: String, cell: Cell): String {
        val row = spec.persons.mapNotNull { formAt(spec, infinitive, Cell(cell.tense, it)) }
        return "*$infinitive* is irregular in this tense: ${row.joinToString(" · ") { "*$it*" }}."
    }

    private fun formAt(spec: ConjugationSpec, infinitive: String, cell: Cell): String? =
        spec.lexicon.byInfinitive(infinitive)?.let { spec.engine.conjugate(it, cell.tense, cell.person)?.form }

    private const val ACCENTED = "áéíóú"
}
