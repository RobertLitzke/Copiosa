package com.copiosa.domain.course

import com.copiosa.domain.cloze.ClozeTyped
import com.copiosa.domain.cloze.TypedVerdict
import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpec

/** What a typed verb form turned out to be. */
data class CheckedAnswer(
    val verdict: Verdict,
    /** For a miss that is a real form of the same verb: the cell it belongs to. */
    val otherCell: Cell? = null,
    /** The miss is the form the regular rules would have given. */
    val regularised: Boolean = false,
) {
    enum class Verdict {
        RIGHT,

        /** The right form with an accent missing or misplaced, and no other word spelled that way. */
        ACCENT_SLIP,

        WRONG,
    }

    /** An accent slip scores as right. It still comes back at the end of the sitting. */
    val correct: Boolean get() = verdict != Verdict.WRONG
}

/**
 * Checks a typed verb form.
 *
 * Accents are where this has to be stricter than [ClozeTyped]. *Hablo* for *habló* is a different
 * person in a different tense, which is the very thing the lesson is about, so it is a miss. *Comi*
 * for *comí* is not a word at all; the learner knew the form and slipped on the spelling. The verb's
 * own paradigm tells the two apart: if what was typed is another of its forms, it is a miss and the
 * learner is told which form they wrote.
 */
object AnswerCheck {

    fun check(input: String, answer: String, infinitive: String?, spec: ConjugationSpec?): CheckedAnswer {
        val typed = withoutPronoun(input, spec)
        val verdict = ClozeTyped.judge(typed, answer)
        if (verdict == TypedVerdict.EXACT) return CheckedAnswer(CheckedAnswer.Verdict.RIGHT)

        val verb = infinitive?.let { spec?.lexicon?.byInfinitive(it) }
        if (verb != null && spec != null) {
            val word = typed.trim().lowercase()
            for (tense in spec.tenses) {
                for (person in spec.persons) {
                    if (spec.engine.conjugate(verb, tense, person)?.form == word) {
                        return CheckedAnswer(CheckedAnswer.Verdict.WRONG, otherCell = Cell(tense, person))
                    }
                }
            }
        }
        if (verdict == TypedVerdict.ACCENTS) return CheckedAnswer(CheckedAnswer.Verdict.ACCENT_SLIP)

        val regularised = verb != null && spec != null && spec.tenses.any { tense ->
            spec.persons.any { person ->
                val form = spec.engine.conjugate(verb, tense, person)
                form != null && form.form == answer.lowercase() && form.naiveForm != form.form &&
                    ClozeTyped.judge(typed, form.naiveForm) != TypedVerdict.WRONG
            }
        }
        return CheckedAnswer(CheckedAnswer.Verdict.WRONG, regularised = regularised)
    }

    /** "yo hablé" is the same answer as "hablé". */
    private fun withoutPronoun(input: String, spec: ConjugationSpec?): String {
        val words = input.trim().split(SPACES)
        if (words.size != 2 || spec == null) return input
        val pronouns = spec.pronouns.values.flatMap { it.split(NOT_LETTERS) }.filter { it.isNotEmpty() }
        return if (pronouns.any { ClozeTyped.judge(words[0], it) != TypedVerdict.WRONG }) words[1] else input
    }

    private val SPACES = Regex("\\s+")
    private val NOT_LETTERS = Regex("[^\\p{L}]+")
}
