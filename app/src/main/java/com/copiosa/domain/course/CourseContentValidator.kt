package com.copiosa.domain.course

import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.routine.ClozeItem

/**
 * Every form the bundled lexicon can spell, split by whether it belongs to the lesson's tenses.
 * Built once per lesson (it is ~10k conjugations, the same work the golden test does) and handed to
 * each slot's validation.
 */
class ScopeFormIndex(
    private val inScope: Set<String>,
    private val otherTenses: Set<String>,
) {
    /**
     * The verdict on one candidate answer. Deliberately three-valued: the lexicon holds 201 verbs,
     * so "the engine has never heard of this word" is common and innocent — a generated sentence may
     * legitimately use a verb the drill doesn't carry. Only a form the engine positively recognises
     * as belonging to a *different* paradigm is a real error, and that is the one this catches: an
     * imperfect handed to a preterite lesson.
     */
    fun verdict(form: String): Verdict {
        val needle = form.trim().lowercase()
        return when {
            needle in inScope -> Verdict.IN_SCOPE
            needle in otherTenses -> Verdict.WRONG_TENSE
            else -> Verdict.UNKNOWN
        }
    }

    enum class Verdict { IN_SCOPE, WRONG_TENSE, UNKNOWN }

    companion object {
        val EMPTY = ScopeFormIndex(emptySet(), emptySet())

        fun build(spec: ConjugationSpec?, scope: LessonScope): ScopeFormIndex {
            if (spec == null) return EMPTY
            // A lesson with no tenses is not teaching a paradigm, so there is no in-scope side to
            // sort forms into and nothing here has an opinion to offer. Without this guard every
            // conjugation in the lexicon would land under "other tenses" and any generated sentence
            // whose answer happens to be a verb would be thrown away as belonging to the wrong one.
            if (!scope.isMorphological) return EMPTY
            val inScope = mutableSetOf<String>()
            val other = mutableSetOf<String>()
            for (verb in spec.lexicon.verbs) {
                for (tense in spec.tenses) {
                    val target = if (tense in scope.tenses) inScope else other
                    for (person in spec.persons) {
                        spec.engine.conjugate(verb, tense, person)?.let { target += it.form.lowercase() }
                    }
                }
            }
            // A form that is both (vivimos is preterite *and* present) counts as in scope.
            other -= inScope
            return ScopeFormIndex(inScope, other)
        }
    }
}

/**
 * Turns the model's extra sentences into playable items, dropping anything that fails inspection.
 *
 * The conjugation engine decides whether an answer is a form the lesson teaches, so a sentence nobody
 * reviewed cannot contradict what the lesson itself grades. Items are requested over-strength (see
 * [OVER_REQUEST]) and validated down to the authored count.
 */
object CourseContentValidator {

    /** Ask for half again as many items as needed, so rejects don't empty the round. */
    const val OVER_REQUEST = 1.5

    fun requestCount(itemCount: Int): Int = kotlin.math.ceil(itemCount * OVER_REQUEST).toInt()

    /** Validates one slot's items, or null when too few survive to be worth showing. */
    fun validate(
        slot: AuthoredSegment.LlmSlot,
        lessonScope: LessonScope,
        items: List<CourseContentParser.ItemDto>,
        forms: ScopeFormIndex,
    ): ClozeSegment? {
        val allowed = PREPOSITIONS.takeIf { lessonScope.contrastCategory == POR_PARA }
        val kept = items.filter { isUsable(it, forms, allowed) }
            .distinctBy { it.sentence.trim().lowercase() }
            .take(slot.itemCount)
        if (kept.size < MIN_ITEMS) return null

        // Practice in choosing must not be answerable by always choosing the same thing. For a pair
        // like por and para that means the word; for two tenses it means the position.
        if (lessonScope.contrastCategory != null && kept.size >= 3) {
            val sides = kept.map { if (allowed != null) it.options[it.answerIndex].trim().lowercase() else "${it.answerIndex}" }
            if (sides.distinct().size == 1) return null
        }

        return ClozeSegment(
            items = kept.map {
                LessonChoiceItem(
                    sentence = it.sentence.trim(),
                    options = it.options.map(String::trim),
                    answerIndex = it.answerIndex,
                    explanation = it.explanation?.trim()?.takeIf(String::isNotEmpty),
                    translation = it.translation?.trim(),
                )
            },
            category = lessonScope.contrastCategory,
        )
    }

    private fun isUsable(
        item: CourseContentParser.ItemDto,
        forms: ScopeFormIndex,
        allowed: Set<String>?,
    ): Boolean {
        // Exactly one gap, and not at the start, where the answer would need a capital.
        if (item.sentence.split(ClozeItem.BLANK).size != 2) return false
        if (item.sentence.trimStart().startsWith(ClozeItem.BLANK)) return false
        if (item.translation.isNullOrBlank()) return false
        if (item.options.size !in MIN_OPTIONS..MAX_OPTIONS) return false
        if (item.answerIndex !in item.options.indices) return false
        if (item.options.any { it.isBlank() }) return false
        val options = item.options.map { it.trim().lowercase() }
        if (options.distinct().size != options.size) return false
        if (allowed != null && options.toSet() != allowed) return false

        val answer = options[item.answerIndex]
        // The answer standing elsewhere in the sentence gives it away. The prepositions are too
        // common for that to mean anything.
        val rest = item.sentence.lowercase().split(NOT_LETTERS)
        if (allowed == null && answer in rest) return false
        if (answer.none { it.isWhitespace() }) {
            return forms.verdict(answer) != ScopeFormIndex.Verdict.WRONG_TENSE
        }
        return true
    }

    private const val MIN_ITEMS = 2
    private const val MIN_OPTIONS = 2
    private const val MAX_OPTIONS = 4
    private const val POR_PARA = "por_para"
    private val PREPOSITIONS = setOf("por", "para")
    private val NOT_LETTERS = Regex("[^\\p{L}]+")
}
