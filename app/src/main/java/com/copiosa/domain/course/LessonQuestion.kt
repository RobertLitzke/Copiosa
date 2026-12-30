package com.copiosa.domain.course

import com.copiosa.data.conjugation.conjugate
import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.conjugation.DrillDirection
import com.copiosa.domain.conjugation.DrillItem
import com.copiosa.domain.conjugation.DrillItemCodec
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense
import com.copiosa.domain.routine.ClozeItem
import kotlin.random.Random

/**
 * One question as the lesson player asks it. Every kind of practice segment turns into these two
 * shapes, both of which the app can grade itself, so one screen can run them all, bring the missed
 * ones back, and list them at the end.
 */
sealed interface LessonQuestion {
    /** Unique within a sitting; the review step uses it to avoid repeating a question twice. */
    val key: String

    /** The sentence, blank included, or null for a bare paradigm card. */
    val sentence: String?
    val translation: String?
    val explanation: String?
    val context: String?

    /** The proficiency bucket the answer moves, for a question about a choice. */
    val category: String?
    val lessonId: String?

    /** The correct answer as text; null when it is a cell the screen has to name. */
    val answerText: String?

    /** The conjugation card behind the question, when answering it is evidence about a form. */
    val drill: DrillItem?

    data class Typed(
        override val key: String,
        override val sentence: String?,
        val answer: String,
        val infinitive: String,
        val cell: Cell,
        override val translation: String?,
        override val explanation: String?,
        override val context: String?,
        override val category: String?,
        override val lessonId: String?,
        override val drill: DrillItem?,
        /** Picking the tense is the question, so the screen must not name it. */
        val choosesTense: Boolean,
    ) : LessonQuestion {
        override val answerText: String get() = answer
    }

    data class Choice(
        override val key: String,
        override val sentence: String,
        /** Empty when the options are [cells]. */
        val options: List<String>,
        /** Options that are paradigm cells, for "who, and when?"; the screen names them. */
        val cells: List<Cell>,
        val answerIndex: Int,
        override val translation: String?,
        override val explanation: String?,
        override val context: String?,
        override val category: String?,
        override val lessonId: String?,
        override val drill: DrillItem?,
    ) : LessonQuestion {
        override val answerText: String? get() = options.getOrNull(answerIndex)
    }
}

/** The whole sentence with its blank filled, as it is shown on reveal and read aloud. */
fun LessonQuestion.filled(): String? {
    val text = sentence ?: return null
    if (!text.contains(ClozeItem.BLANK)) return text
    return answerText?.let { text.replace(ClozeItem.BLANK, it) }
}

/** [filled] without the "(yo)" that tells the learner who a sentence is about. */
fun LessonQuestion.spoken(): String? = filled()?.let(::withoutHint)

internal fun withoutHint(sentence: String): String = sentence.replace(HINT, "").trim()

private val HINT = Regex("\\s*\\([^)]*\\)")

object LessonQuestions {

    /** The questions [segment] asks, in order. Empty for a segment that asks none. */
    fun of(segment: LessonSegment, spec: ConjugationSpec?): List<LessonQuestion> = when (segment) {
        is ConjDrillSegment -> spec?.let { fromDrill(segment, it) }.orEmpty()
        is ClozeSegment -> segment.items.mapIndexed { i, it -> choice(it, segment.category, "cloze:$i") }
        is PiSegment -> segment.items.mapIndexed { i, it -> choice(it, segment.category, "pi:$i") }
        is TypedSegment -> segment.items.mapIndexedNotNull { i, it -> typed(it, segment.category, "typed:$i") }
        is DidacticSegment, is ReviewSegment, is WrapUpSegment -> emptyList()
    }

    private fun choice(item: LessonChoiceItem, category: String?, at: String) = LessonQuestion.Choice(
        key = "$at:${item.sentence}",
        sentence = item.sentence,
        options = item.options,
        cells = emptyList(),
        answerIndex = item.answerIndex,
        translation = item.translation,
        explanation = item.explanation,
        context = item.context,
        category = category,
        lessonId = item.lessonId,
        drill = null,
    )

    private fun typed(item: LessonTypedItem, category: String?, at: String): LessonQuestion? {
        val cell = Cell.fromSlug(item.cell) ?: return null
        return LessonQuestion.Typed(
            key = "$at:${item.sentence}",
            sentence = item.sentence,
            answer = item.answer,
            infinitive = item.infinitive,
            cell = cell,
            translation = item.translation,
            explanation = item.explanation,
            context = item.context,
            category = category.takeIf { item.choosesTense },
            lessonId = item.lessonId,
            // Choosing the tense is a different skill from building the form, and a wrong tense says
            // nothing about whether the learner can spell it.
            drill = if (item.choosesTense) null else DrillItem.Produce(item.infinitive, cell),
            choosesTense = item.choosesTense,
        )
    }

    /**
     * Conjugation cards as questions the app can grade. A card that asks for a form is typed. A card
     * that shows a form and asks who and when becomes a choice between cells.
     */
    private fun fromDrill(segment: ConjDrillSegment, spec: ConjugationSpec): List<LessonQuestion> {
        val items = DrillItemCodec.decodeAll(segment.items, spec)
        val tenses = items.mapTo(linkedSetOf()) { it.target.tense }
        val persons = items.mapTo(linkedSetOf()) { it.target.person }
        return items.mapNotNull { item ->
            val form = item.conjugate(spec) ?: return@mapNotNull null
            val note = FormNote.of(spec, item.infinitive, item.target)
            if (item.direction == DrillDirection.DECODE) {
                val cells = readingOptions(item, form.form, spec, tenses, persons)
                if (cells.size < 2) return@mapNotNull null
                LessonQuestion.Choice(
                    key = item.itemKey,
                    sentence = form.form,
                    options = emptyList(),
                    cells = cells,
                    answerIndex = cells.indexOf(item.target),
                    translation = null,
                    explanation = note,
                    context = null,
                    category = null,
                    lessonId = null,
                    drill = item,
                )
            } else {
                LessonQuestion.Typed(
                    key = item.itemKey,
                    sentence = null,
                    answer = form.form,
                    infinitive = item.infinitive,
                    cell = item.target,
                    translation = null,
                    explanation = note,
                    context = null,
                    category = null,
                    lessonId = null,
                    drill = item,
                    choosesTense = false,
                )
            }
        }
    }

    /**
     * The cells offered for "who, and when?". Wrong options come from the same verb, first the ones a
     * learner would really confuse: same person in another tense, then the same tense in another
     * person. A cell spelled like the form on screen is left out, because it would be right as well.
     */
    internal fun readingOptions(
        item: DrillItem,
        shown: String,
        spec: ConjugationSpec,
        tenses: Set<Tense>,
        persons: Set<Person>,
    ): List<Cell> {
        val verb = spec.lexicon.byInfinitive(item.infinitive) ?: return emptyList()
        val random = Random(item.itemKey.hashCode())
        val asked = if (persons.size > 1) persons else spec.persons.take(OPTIONS - 1).toSet() + persons
        val wrong = (tenses + Tense.PRESENT)
            .filter { it in spec.tenses }
            .flatMap { tense -> asked.map { Cell(tense, it) } }
            .filter { it != item.target }
            .filter { cell -> spec.engine.conjugate(verb, cell.tense, cell.person)?.form.let { it != null && it != shown } }
            .shuffled(random)
            .sortedBy {
                when {
                    it.person == item.target.person -> 0
                    it.tense == item.target.tense -> 1
                    else -> 2
                }
            }
            .take(OPTIONS - 1)
        return (wrong + item.target).shuffled(random)
    }

    private const val OPTIONS = 4
}
