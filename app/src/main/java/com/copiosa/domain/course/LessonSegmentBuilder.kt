package com.copiosa.domain.course

import com.copiosa.domain.conjugation.DrillItem
import com.copiosa.domain.conjugation.DrillItemCodec
import kotlin.random.Random

/**
 * Assembles a sitting's segments from the authored catalog. Pure but for the [DrillSelector] handed
 * in, so the ordering rules, the warm-up and the checkup's sampling are all testable without a
 * database (`CourseSessionBuilderTest`).
 *
 * Practice comes from two places. Forms come off the conjugation lexicon through the selector.
 * Sentences are written by hand in each lesson. A lesson that trains a **choice** (one with a
 * [LessonScope.contrastCategory]) warms up, checks up and repeats on its own sentences only, because
 * a card that names the tense cannot ask which tense to use.
 */
fun interface DrillSelector {
    suspend fun select(scope: LessonScope, itemCount: Int, irregularEmphasis: Double): List<DrillItem>
}

object LessonSegmentBuilder {

    const val WARM_UP_ITEMS = 5

    /**
     * How far back a warm-up reaches. Three lessons back is a day or two of study, which is where
     * forgetting starts to matter, and it keeps the warm-up related to the sitting it opens.
     * Checkups sweep the whole course.
     */
    const val WARM_UP_LESSON_WINDOW = 3

    /**
     * Leans hard regular: a warm-up should repeat what was taught. Anything above ~0.3 actively
     * *favours* irregular cells (see `ConjugationDrillSelector.IRREGULAR_BOOST`).
     */
    const val WARM_UP_EMPHASIS = 0.15
    const val PRACTICE_EMPHASIS = 0.6

    const val MICRO_LESSON_ITEMS = 10

    /** Three to five minutes: long enough to be evidence, short enough to get done. */
    const val CHECKUP_ITEMS = 16

    /**
     * The opening warm-up: a few cards drawn from the lessons just before this one, most recent
     * first. [priorLessons] is what the learner has actually **been taught**: the caller filters
     * out lessons that were skipped, because the hub locks nothing and a learner who jumps ahead must
     * not be "reminded" of endings they have never met.
     *
     * Each recent lesson is selected from **separately, through its own scope**. Merging scopes loses
     * the pairings that make a gradual course gradual: "-ar verbs, every person" and "-er verbs, yo
     * and tú" blend into "-ar and -er verbs, every person", which would allow *comimos* three lessons
     * before it is taught.
     */
    suspend fun warmUpItems(
        priorLessons: List<LessonDefinition>,
        selector: DrillSelector,
    ): List<DrillItem> {
        val items = mutableListOf<DrillItem>()
        val seen = mutableSetOf<String>()
        for ((lesson, want) in shares(priorLessons.filter { it.scope.isMorphological })) {
            for (item in selector.select(lesson.scope, want, WARM_UP_EMPHASIS)) {
                if (seen.add(item.itemKey)) items += item
            }
            if (items.size >= WARM_UP_ITEMS) break
        }
        return items.take(WARM_UP_ITEMS)
    }

    /**
     * The same warm-up for a lesson that trains a choice: sentences the earlier lessons wrote,
     * freshest lesson first, sampled per lesson for the reason [warmUpItems] gives.
     */
    fun warmUpAuthored(priorLessons: List<LessonDefinition>, random: Random): List<BankItem> {
        val items = mutableListOf<BankItem>()
        val seen = mutableSetOf<String>()
        for ((lesson, want) in shares(priorLessons.filter { it.bank.isNotEmpty() })) {
            for (item in lesson.bank.shuffled(random).take(want)) {
                if (seen.add(item.sentence)) items += BankItem(lesson.id, item)
            }
            if (items.size >= WARM_UP_ITEMS) break
        }
        return items.take(WARM_UP_ITEMS)
    }

    /**
     * The [WARM_UP_LESSON_WINDOW] most recent lessons, newest first, each paired with its even share
     * of [WARM_UP_ITEMS] rounded up, so the freshest lesson gets the odd card.
     */
    private fun shares(priorLessons: List<LessonDefinition>): List<Pair<LessonDefinition, Int>> {
        val recent = priorLessons.takeLast(WARM_UP_LESSON_WINDOW).asReversed()
        var scopesLeft = recent.size
        var allotted = 0
        return recent.map { lesson ->
            val want = (WARM_UP_ITEMS - allotted + scopesLeft - 1) / scopesLeft
            scopesLeft--
            allotted += want
            lesson to want
        }
    }

    /**
     * A full lesson: warm-up from [priorLessons], the authored beats in order, then whatever was
     * missed, and a wrap-up last. Nothing here needs a network: the optional [AuthoredSegment.LlmSlot]
     * extras are left out and fetched from the wrap-up if the learner wants them.
     */
    suspend fun buildLesson(
        lesson: LessonDefinition,
        /** Earlier lessons the learner has completed; see [warmUpItems]. */
        priorLessons: List<LessonDefinition>,
        language: String,
        selector: DrillSelector,
        random: Random = Random.Default,
    ): List<LessonSegment> = buildList {
        if (lesson.trainsChoice) {
            addAll(bankSegments(warmUpAuthored(priorLessons, random), lesson.scope, warmUp = true))
        } else {
            val items = warmUpItems(priorLessons, selector)
            if (items.isNotEmpty()) add(drillSegment(items, language, warmUp = true))
        }

        for (segment in lesson.segments) {
            when (segment) {
                is AuthoredSegment.Didactic -> add(segment.materialize())

                is AuthoredSegment.EngineDrill -> {
                    val scope = segment.scopeOverride ?: lesson.scope
                    val items = selector.select(scope, segment.itemCount, segment.irregularEmphasis)
                    if (items.isNotEmpty()) add(drillSegment(items, language))
                }

                is AuthoredSegment.ChoiceDrill ->
                    add(Stored.choices(segment.items, lesson.id, lesson.scope.contrastCategory))

                is AuthoredSegment.TypedDrill ->
                    add(Stored.typed(segment.items, lesson.id, lesson.scope.contrastCategory))

                is AuthoredSegment.ReadingDrill ->
                    add(PiSegment(segment.items.map { Stored.choice(it, lesson.id) }))

                is AuthoredSegment.LlmSlot -> Unit
            }
        }
        addEnding()
    }

    /**
     * The retention check: questions across everything the course taught, with no teaching.
     *
     * A tense course splits it between bare forms, which the selector aims at the weakest cells, and
     * its own sentences. A course about a choice uses sentences only.
     */
    suspend fun buildCheckup(
        course: CourseDefinition,
        language: String,
        selector: DrillSelector,
        random: Random = Random.Default,
    ): List<LessonSegment> = buildList {
        val scope = course.cumulativeScope() ?: return@buildList
        val choice = scope.contrastCategory != null
        val cards = if (choice || !scope.isMorphological) {
            emptyList()
        } else {
            selector.select(scope, CHECKUP_ITEMS / 2, PRACTICE_EMPHASIS)
        }
        if (cards.isNotEmpty()) add(drillSegment(cards, language))
        addAll(bankSegments(sweep(course.lessons, CHECKUP_ITEMS - cards.size, random), scope))
        addEnding()
    }

    /** The remedial sitting: the lesson's teaching again and a short round of practice. */
    suspend fun buildMicroLesson(
        lesson: LessonDefinition,
        language: String,
        selector: DrillSelector,
        random: Random = Random.Default,
    ): List<LessonSegment> = buildList {
        lesson.segments.filterIsInstance<AuthoredSegment.Didactic>().forEach { add(it.materialize()) }
        val cards = if (lesson.trainsChoice || !lesson.scope.isMorphological) {
            emptyList()
        } else {
            val want = if (lesson.bank.isEmpty()) MICRO_LESSON_ITEMS else MICRO_LESSON_ITEMS / 2
            selector.select(lesson.scope, want, PRACTICE_EMPHASIS)
        }
        if (cards.isNotEmpty()) add(drillSegment(cards, language))
        val sentences = lesson.bank.shuffled(random).take(MICRO_LESSON_ITEMS - cards.size)
        addAll(bankSegments(sentences.map { BankItem(lesson.id, it) }, lesson.scope))
        addEnding()
    }

    /**
     * [want] items spread evenly across [lessons]' banks, in course order. With more lessons than
     * places, which lessons are sampled is drawn at random, so every part of a long course gets
     * checked sooner or later.
     */
    internal fun sweep(lessons: List<LessonDefinition>, want: Int, random: Random): List<BankItem> {
        val stocked = lessons.withIndex().filter { it.value.bank.isNotEmpty() }
        val sampled = if (stocked.size > want) {
            stocked.shuffled(random).take(want).sortedBy { it.index }
        } else {
            stocked
        }
        val items = mutableListOf<BankItem>()
        sampled.forEachIndexed { i, (_, lesson) ->
            val left = sampled.size - i
            val share = (want - items.size + left - 1) / left
            items += lesson.bank.shuffled(random).take(share).map { BankItem(lesson.id, it) }
        }
        return items
    }

    /** True when a built sitting has something to do beyond its closing screens. */
    fun isPlayable(segments: List<LessonSegment>): Boolean =
        segments.any { it !is WrapUpSegment && it !is ReviewSegment }

    private fun MutableList<LessonSegment>.addEnding() {
        add(ReviewSegment)
        add(WrapUpSegment())
    }

    private fun drillSegment(items: List<DrillItem>, language: String, warmUp: Boolean = false) =
        ConjDrillSegment(items.map(DrillItemCodec::encode), language, warmUp)

    /** Sampled items as segments: the choices first, then the typed ones, which are harder. */
    private fun bankSegments(
        items: List<BankItem>,
        scope: LessonScope,
        warmUp: Boolean = false,
    ): List<LessonSegment> = buildList {
        val choices = items.mapNotNull { (id, item) ->
            (item as? AuthoredChoiceItem)?.let { Stored.choice(it, id) }
        }
        if (choices.isNotEmpty()) add(ClozeSegment(choices, scope.contrastCategory, warmUp))
        val typed = items.mapNotNull { (id, item) ->
            (item as? AuthoredTypedItem)?.let { Stored.typed(it, id) }
        }
        if (typed.isNotEmpty()) add(TypedSegment(typed, scope.contrastCategory, warmUp))
    }
}

/** An authored item together with the lesson it was written for. */
data class BankItem(val lessonId: String, val item: AuthoredItem) {
    val sentence: String get() = item.sentence
}

/** Authored items in the shape a plan stores. */
private object Stored {
    fun choices(items: List<AuthoredChoiceItem>, lessonId: String, category: String?) =
        ClozeSegment(items.map { choice(it, lessonId) }, category)

    fun typed(items: List<AuthoredTypedItem>, lessonId: String, category: String?) =
        TypedSegment(items.map { typed(it, lessonId) }, category)

    fun choice(item: AuthoredChoiceItem, lessonId: String) = LessonChoiceItem(
        sentence = item.sentence,
        options = item.options,
        answerIndex = item.answerIndex,
        explanation = item.explanation,
        translation = item.translation,
        context = item.context,
        lessonId = lessonId,
    )

    fun typed(item: AuthoredTypedItem, lessonId: String) = LessonTypedItem(
        sentence = item.sentence,
        answer = item.answer,
        infinitive = item.infinitive,
        cell = item.cell.slug,
        explanation = item.explanation,
        translation = item.translation,
        choosesTense = item.choosesTense,
        context = item.context,
        lessonId = lessonId,
    )
}
