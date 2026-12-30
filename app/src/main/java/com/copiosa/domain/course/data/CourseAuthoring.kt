package com.copiosa.domain.course.data

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.conjugation.ConjugationSpecs
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense
import com.copiosa.domain.course.AuthoredChoiceItem
import com.copiosa.domain.course.AuthoredExample
import com.copiosa.domain.course.AuthoredItem
import com.copiosa.domain.course.AuthoredSegment
import com.copiosa.domain.course.AuthoredTypedItem
import com.copiosa.domain.course.CoursePart
import com.copiosa.domain.course.DidacticBlock
import com.copiosa.domain.course.FormNote
import com.copiosa.domain.course.LessonScope
import com.copiosa.domain.course.withoutHint
import com.copiosa.domain.routine.ClozeItem

// The vocabulary the course files are written in. They are content, and ceremony would bury it.

internal fun part(title: String, from: String) = CoursePart(title, from)

internal fun prose(text: String) = DidacticBlock.Prose(text.trimIndent())
internal fun table(tense: Tense, vararg verbs: String, persons: Set<Person>? = null) =
    DidacticBlock.TableRef(tense, verbs.toList(), persons?.toList())
internal fun examples(vararg items: AuthoredExample) = DidacticBlock.Examples(items.toList())
internal fun ex(infinitive: String, cell: Cell?, sentence: String, gloss: String, note: String? = null) =
    AuthoredExample(infinitive, cell, sentence, gloss, note)

internal fun teach(title: String? = null, vararg blocks: DidacticBlock) =
    AuthoredSegment.Didactic(title, blocks.toList())
internal fun drill(count: Int, emphasis: Double = 0.6, scope: LessonScope? = null) =
    AuthoredSegment.EngineDrill(count, emphasis, scope)

/** Extra sentences the model may write if the learner asks for more at the end. */
internal fun extra(count: Int, brief: String) =
    AuthoredSegment.LlmSlot(count, brief.trim().split(Regex("\\s+")).joinToString(" "))

internal fun pres(person: Person) = Cell(Tense.PRESENT, person)
internal fun pret(person: Person) = Cell(Tense.PRETERITE, person)
internal fun imp(person: Person) = Cell(Tense.IMPERFECT, person)

// --- typed sentences ---------------------------------------------------------

internal fun write(vararg items: AuthoredTypedItem) = AuthoredSegment.TypedDrill(items.toList())

/** A text told one line at a time, each with a verb to type. */
internal fun typedStory(vararg lines: AuthoredTypedItem) = AuthoredSegment.TypedDrill(
    lines.toList().withStorySoFar { line, before -> line.copy(context = before) },
    story = true,
)

/**
 * A sentence to finish with one form of [infinitive]. The form comes from the engine; [form] is only
 * for a verb the lexicon does not carry. Without a [why] the explanation is worked out from the
 * paradigm.
 */
internal fun w(
    sentence: String,
    infinitive: String,
    cell: Cell,
    translation: String,
    why: String? = null,
    form: String? = null,
): AuthoredTypedItem = typedItem(sentence, infinitive, cell, translation, why, form, choosesTense = false)

/** The same, except that the learner has to work out the tense as well, so a [why] is required. */
internal fun choose(
    sentence: String,
    infinitive: String,
    cell: Cell,
    translation: String,
    why: String,
    form: String? = null,
): AuthoredTypedItem = typedItem(sentence, infinitive, cell, translation, why, form, choosesTense = true)

private fun typedItem(
    sentence: String,
    infinitive: String,
    cell: Cell,
    translation: String,
    why: String?,
    form: String?,
    choosesTense: Boolean,
): AuthoredTypedItem {
    requireOneBlank(sentence)
    return AuthoredTypedItem(
        sentence = sentence,
        answer = form ?: formOf(infinitive, cell),
        infinitive = infinitive,
        cell = cell,
        explanation = why
            ?: requireNotNull(FormNote.of(SPANISH, infinitive, cell)) { "needs a reason: '$sentence'" },
        translation = translation,
        choosesTense = choosesTense,
    )
}

// --- choices -----------------------------------------------------------------

internal fun pick(vararg items: AuthoredChoiceItem) = AuthoredSegment.ChoiceDrill(items.toList())

/** A text told one line at a time, each with a choice to make. */
internal fun pickStory(vararg lines: AuthoredChoiceItem) = AuthoredSegment.ChoiceDrill(
    lines.toList().withStorySoFar { line, before -> line.copy(context = before) },
    story = true,
)

/**
 * Preterite or imperfect: the same verb and person in both tenses, preterite first. [forms] is only
 * for a verb the lexicon does not carry.
 */
internal fun which(
    sentence: String,
    infinitive: String,
    cell: Cell,
    translation: String,
    why: String,
    forms: Pair<String, String>? = null,
): AuthoredChoiceItem {
    requireOneBlank(sentence)
    val options = forms?.toList()
        ?: listOf(formOf(infinitive, pret(cell.person)), formOf(infinitive, imp(cell.person)))
    return AuthoredChoiceItem(
        sentence = sentence,
        options = options,
        answerIndex = if (cell.tense == Tense.PRETERITE) 0 else 1,
        explanation = why,
        translation = translation,
    )
}

/** Whole sentences and what they mean; nothing to fill in. */
internal fun reading(vararg items: AuthoredChoiceItem) = AuthoredSegment.ReadingDrill(items.toList())

/** One reading item: [right] is the correct reading, [wrong] the others. */
internal fun means(
    sentence: String,
    right: String,
    vararg wrong: String,
    translation: String,
    why: String,
): AuthoredChoiceItem {
    // An order that is fixed for a sentence but does not put the right answer in the same place.
    val options = (wrong.toList() + right).sortedBy { (it + sentence).hashCode() }
    return AuthoredChoiceItem(sentence, options, options.indexOf(right), why, translation)
}

// --- helpers -----------------------------------------------------------------

private val SPANISH: ConjugationSpec by lazy { requireNotNull(ConjugationSpecs.forTag("es")) }

private fun formOf(infinitive: String, cell: Cell): String {
    val verb = requireNotNull(SPANISH.lexicon.byInfinitive(infinitive)) { "'$infinitive' is not in the lexicon" }
    return requireNotNull(SPANISH.engine.conjugate(verb, cell.tense, cell.person)).form
}

internal fun requireOneBlank(sentence: String) =
    require(sentence.split(ClozeItem.BLANK).size == 2) { "exactly one blank per item: '$sentence'" }

/** Gives each line of a story the few lines before it, with their blanks filled. */
private fun <T : AuthoredItem> List<T>.withStorySoFar(attach: (T, String) -> T): List<T> {
    val told = map { withoutHint(it.sentence.replace(ClozeItem.BLANK, it.answerText())) }
    return mapIndexed { i, line ->
        if (i == 0) line else attach(line, told.subList(maxOf(0, i - STORY_LINES_SHOWN), i).joinToString(" "))
    }
}

private fun AuthoredItem.answerText(): String = when (this) {
    is AuthoredChoiceItem -> answer
    is AuthoredTypedItem -> answer
}

private const val STORY_LINES_SHOWN = 4
