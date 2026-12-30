package com.copiosa.domain.course

import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.Person
import com.copiosa.domain.conjugation.Tense

/**
 * The authored skeleton of a lesson — what the course author wrote, before a session is built from
 * it. Not serialized: the catalog is code, and a session stores the materialized [LessonSegment]s
 * instead, so this hierarchy is free to change shape without a frozen-name discipline.
 */
sealed interface AuthoredSegment {

    /** A teaching beat: prose, live paradigm tables, and worked examples, in reading order. */
    data class Didactic(
        val title: String? = null,
        val blocks: List<DidacticBlock>,
    ) : AuthoredSegment

    /**
     * A practice beat built offline from the lexicon, narrowed to the lesson's scope (or
     * [scopeOverride] when one beat drills tighter than the lesson — a strong-preterites lesson
     * closing on just the j-stems).
     */
    data class EngineDrill(
        val itemCount: Int,
        val irregularEmphasis: Double = 0.6,
        val scopeOverride: LessonScope? = null,
    ) : AuthoredSegment

    /**
     * Extra practice the model can write, offered on the wrap-up screen and fetched only when the
     * learner asks for it. [brief] says what to generate. A slot is never part of the sitting itself:
     * everything a lesson needs is authored or generated on the device.
     */
    data class LlmSlot(
        val itemCount: Int,
        val brief: String,
    ) : AuthoredSegment

    /**
     * Multiple-choice sentences, written beside the teaching they follow. [story] marks a bank whose
     * items are one text read in order, so nothing else may sample from it.
     */
    data class ChoiceDrill(
        val items: List<AuthoredChoiceItem>,
        val story: Boolean = false,
    ) : AuthoredSegment

    /** Sentences finished by typing one verb form. [story] as on [ChoiceDrill]. */
    data class TypedDrill(
        val items: List<AuthoredTypedItem>,
        val story: Boolean = false,
    ) : AuthoredSegment

    /**
     * Whole sentences with a question about what they mean: who acted, or when. No blank. This is how
     * a lesson asks the learner to read an ending before asking them to write one.
     */
    data class ReadingDrill(val items: List<AuthoredChoiceItem>) : AuthoredSegment
}

/** One hand-written practice item, whatever the learner does with it. */
sealed interface AuthoredItem {
    /** The sentence, with one [com.copiosa.domain.routine.ClozeItem.BLANK] unless it is a reading item. */
    val sentence: String

    /** The whole sentence in the learner's language. */
    val translation: String

    /** The one-line reason shown once an answer is in. */
    val explanation: String

    /** The story so far, for an item that is one line of a longer text. */
    val context: String?
}

/**
 * One multiple-choice item. [options] are the candidate answers in the order the learner sees them.
 */
data class AuthoredChoiceItem(
    override val sentence: String,
    val options: List<String>,
    val answerIndex: Int,
    override val explanation: String,
    override val translation: String,
    override val context: String? = null,
) : AuthoredItem {
    val answer: String get() = options[answerIndex]
}

/**
 * One typed item: the learner sees the sentence, the [infinitive] and the [translation], and types
 * [answer].
 *
 * [cell] is the paradigm cell the answer fills. When the lexicon carries the verb the answer is taken
 * from the engine, so it cannot be misspelled; a verb outside it (*llover*) names its form outright.
 * [choosesTense] marks an item where picking the tense is the question, so the screen must not give
 * it away and the answer counts toward the contrast rather than toward the form.
 */
data class AuthoredTypedItem(
    override val sentence: String,
    val answer: String,
    val infinitive: String,
    val cell: Cell,
    override val explanation: String,
    override val translation: String,
    val choosesTense: Boolean = false,
    override val context: String? = null,
) : AuthoredItem

/** One block inside a [AuthoredSegment.Didactic], in reading order. */
sealed interface DidacticBlock {

    /** Authored explanation. Plain text with `**bold**` emphasis, split into paragraphs on blank lines. */
    data class Prose(val text: String) : DidacticBlock

    /**
     * A paradigm table rendered live from the spec at play time — never authored, so it can't
     * disagree with what a drill grades. [persons] narrows the rows (a third-person-raise lesson
     * shows just él/ellos); null shows the language's full paradigm.
     */
    data class TableRef(
        val tense: Tense,
        val verbs: List<String>,
        val persons: List<Person>? = null,
    ) : DidacticBlock

    /** Worked examples, each verifiable against the engine. */
    data class Examples(val items: List<AuthoredExample>) : DidacticBlock
}

/**
 * One authored example sentence. When [cell] is set, [sentence] must contain the engine's form for
 * `(infinitive, cell)` verbatim — `CourseCatalogTest` replays every one, which is what lets prose be
 * authored freely while the morphology in it stays machine-checked. A contrast example comparing two
 * whole sentences leaves [cell] null and is taken on faith.
 */
data class AuthoredExample(
    val infinitive: String,
    val cell: Cell?,
    val sentence: String,
    val gloss: String,
    val note: String? = null,
)
