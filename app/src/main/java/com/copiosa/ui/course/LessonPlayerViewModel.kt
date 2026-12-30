package com.copiosa.ui.course

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.copiosa.data.conjugation.ConjugationDrillRepository
import com.copiosa.data.conjugation.conjugate
import com.copiosa.data.course.CourseRepository
import com.copiosa.data.course.CourseSessionManager
import com.copiosa.data.listening.SentenceClipStore
import com.copiosa.data.local.CourseSessionEntity
import com.copiosa.data.routine.RoutineAdaptation
import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.conjugation.DrillDirection
import com.copiosa.domain.conjugation.DrillGrade
import com.copiosa.domain.course.CheckupAnswer
import com.copiosa.domain.course.CourseCatalog
import com.copiosa.domain.course.CourseDefinition
import com.copiosa.domain.course.CourseSessionStatus
import com.copiosa.domain.course.LessonPlan
import com.copiosa.domain.course.LessonPlanCodec
import com.copiosa.domain.course.LessonQuestion
import com.copiosa.domain.course.LessonQuestions
import com.copiosa.domain.course.filled
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException
import javax.inject.Inject

/** What the lesson player renders: one of preparing / failed / playing / finished. */
data class LessonPlayerUi(
    val loading: Boolean = true,
    /** The session row exists but its plan is still being built. */
    val preparing: Boolean = false,
    val failed: Boolean = false,
    val plan: LessonPlan? = null,
    val spec: ConjugationSpec? = null,
    val index: Int = 0,
    val courseTitle: String = "",
    val lessonTitle: String = "",
    /**
     * The authored course this sitting came from, so the teaching screens can ask it what a learner
     * arriving here already knows — a paradigm table draws taught, being-taught and not-yet-taught
     * cells differently, and only the catalog can say which is which.
     */
    val course: CourseDefinition? = null,
    /** Where this lesson sits in its course, 1-based. Zero for a checkup, which spans the course. */
    val lessonNumber: Int = 0,
    val lessonCount: Int = 0,
    /** The course part this lesson belongs to; blank when the course declares no parts. */
    val partTitle: String = "",
    /** Finish has been pressed; the sitting is being, or has been, recorded. */
    val finished: Boolean = false,
    /** The finished sitting is saved, and [graduated] is settled one way or the other. */
    val recorded: Boolean = false,
    /** Graded answers this sitting, warm-up excluded — the lesson's own accuracy. */
    val correct: Int = 0,
    val total: Int = 0,
    /** Set when finishing this sitting graduated the whole course. */
    val graduated: Boolean = false,
    /** What was missed this sitting, in the order it came up, for the review step and the wrap-up. */
    val missed: List<MissedQuestion> = emptyList(),
    /** The wrap-up may offer the two things that need the model. */
    val aiAvailable: Boolean = false,
    val feedback: AiRequest<String> = AiRequest.Idle,
    val extra: AiRequest<List<LessonQuestion>> = AiRequest.Idle,
    /** Whether the on-device voice is installed, so sentences can be played. */
    val canSpeak: Boolean = false,
)

/** A question that has to come back, with what the learner gave for it. */
data class MissedQuestion(
    val question: LessonQuestion,
    /** What was typed or picked; null when the learner asked to see the answer. */
    val given: String?,
    /** Only the accent was wrong, so it was scored as right. */
    val accentOnly: Boolean = false,
)

/** What the learner did with one question. */
data class QuestionResult(
    val correct: Boolean,
    val accentOnly: Boolean,
    val given: String?,
    val latencyMs: Long,
)

/** Something asked of the model from the wrap-up. */
sealed interface AiRequest<out T> {
    data object Idle : AiRequest<Nothing>
    data object Loading : AiRequest<Nothing>
    data object Failed : AiRequest<Nothing>
    data class Ready<T>(val value: T) : AiRequest<T>
}

@HiltViewModel
class LessonPlayerViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val courseRepo: CourseRepository,
    private val sessionManager: CourseSessionManager,
    private val drillRepo: ConjugationDrillRepository,
    private val adaptation: RoutineAdaptation,
    private val clips: SentenceClipStore,
) : ViewModel() {

    private val sessionId: Long = savedStateHandle.get<Long>("sessionId") ?: 0L

    private val index = MutableStateFlow(0)
    private val outcome = MutableStateFlow(SessionOutcome())
    private var session: CourseSessionEntity? = null
    private var indexRestored = false

    private data class SessionOutcome(
        val correct: Int = 0,
        val total: Int = 0,
        val finished: Boolean = false,
        val recorded: Boolean = false,
        val graduated: Boolean = false,
        val missed: List<MissedQuestion> = emptyList(),
        val aiAvailable: Boolean = false,
        val feedback: AiRequest<String> = AiRequest.Idle,
        val extra: AiRequest<List<LessonQuestion>> = AiRequest.Idle,
    )

    /** Every graded answer, for a checkup's per-lesson attribution. */
    private val checkupAnswers = mutableListOf<CheckupAnswer>()

    /** Segment and question key of everything scored so far. */
    private val scored = mutableSetOf<Pair<Int, String>>()

    private val canSpeak = clips.voiceReady()

    init {
        viewModelScope.launch {
            val available = sessionManager.aiAvailable()
            outcome.update { it.copy(aiAvailable = available) }
        }
    }

    val state: StateFlow<LessonPlayerUi> = combine(
        courseRepo.observeSession(sessionId),
        index,
        outcome,
    ) { row, i, outcome ->
        session = row
        when {
            row == null -> LessonPlayerUi(loading = false, failed = true)
            row.status == CourseSessionStatus.FAILED.name -> LessonPlayerUi(loading = false, failed = true)
            row.planJson == null -> LessonPlayerUi(loading = false, preparing = true)
            else -> {
                val plan = LessonPlanCodec.decode(row.planJson)
                if (plan == null) {
                    LessonPlayerUi(loading = false, failed = true)
                } else {
                    // The resume point is restored once, from the row; after that the local index
                    // leads and the row follows (each advance persists it).
                    if (!indexRestored) {
                        indexRestored = true
                        index.value = row.currentIndex.coerceIn(0, plan.segments.lastIndex)
                    }
                    val course = CourseCatalog.course(plan.targetLanguage, plan.courseId)
                    LessonPlayerUi(
                        loading = false,
                        plan = plan,
                        spec = drillRepo.specFor(plan.targetLanguage),
                        index = index.value.coerceIn(0, plan.segments.lastIndex),
                        courseTitle = course?.title.orEmpty(),
                        lessonTitle = plan.lessonId?.let { course?.lesson(it)?.title }.orEmpty(),
                        course = course,
                        lessonNumber = plan.lessonId
                            ?.let { id -> course?.lessons?.indexOfFirst { it.id == id } }
                            ?.let { if (it >= 0) it + 1 else 0 } ?: 0,
                        lessonCount = course?.lessons?.size ?: 0,
                        partTitle = plan.lessonId?.let { course?.partOf(it)?.title }.orEmpty(),
                        finished = outcome.finished,
                        recorded = outcome.recorded,
                        correct = outcome.correct,
                        total = outcome.total,
                        graduated = outcome.graduated,
                        missed = outcome.missed,
                        aiAvailable = outcome.aiAvailable,
                        feedback = outcome.feedback,
                        extra = outcome.extra,
                        canSpeak = canSpeak,
                    )
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LessonPlayerUi())

    /**
     * Discards this sitting and returns the id of its replacement, for the caller to navigate to.
     * Zero when there is nothing to restart. The replacement is a *rebuild*, so a lesson taken again
     * asks different questions — and a sitting whose build failed gets a second chance.
     */
    suspend fun restart(): Long = sessionManager.restart(sessionId)

    /**
     * Leaves segment [from]. Naming it makes a double tap harmless: the second one asks to leave a
     * segment that is no longer on screen, and would otherwise skip the one that is.
     */
    fun advance(from: Int) {
        val plan = state.value.plan ?: return
        if (from != index.value) return
        val next = (index.value + 1).coerceAtMost(plan.segments.lastIndex)
        if (next == index.value) return
        index.value = next
        viewModelScope.launch { courseRepo.setCurrentIndex(sessionId, next) }
    }

    /** The clip for one sentence, or null when it cannot be spoken. */
    suspend fun clip(text: String): String? {
        val lang = session?.targetLanguage ?: return null
        return try {
            // A sentence always gets the same voice, and different sentences get different ones.
            clips.clipFor(text.hashCode().toLong() and 0xffff, text, lang).absolutePath
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    /**
     * One answered question. A question is scored the first time it is asked and not again when it
     * comes back in the review step.
     *
     * [warmUp] answers come from earlier lessons, so they stay out of this lesson's score; grading
     * this sitting on how well the last one was remembered would point at the wrong lesson. They still
     * come back if missed, and they still count as evidence about the form or the choice itself.
     */
    fun onAnswer(question: LessonQuestion, result: QuestionResult, warmUp: Boolean) {
        val lang = session?.targetLanguage ?: return
        // Turning the phone rebuilds the round from its first question.
        if (!scored.add(index.value to question.key)) return
        outcome.update {
            it.copy(
                correct = it.correct + if (result.correct && !warmUp) 1 else 0,
                total = it.total + if (warmUp) 0 else 1,
                missed = if (result.correct && !result.accentOnly) it.missed
                else it.missed + MissedQuestion(question, result.given, result.accentOnly),
            )
        }
        val drill = question.drill
        if (!warmUp) {
            checkupAnswers += CheckupAnswer(
                infinitive = drill?.infinitive,
                cell = drill?.target,
                correct = result.correct,
                direction = drill?.direction ?: DrillDirection.PRODUCE,
                lessonId = question.lessonId,
            )
        }
        viewModelScope.launch {
            val form = drill?.let { item -> drillRepo.specFor(lang)?.let(item::conjugate) }
            if (drill != null && form != null) {
                val grade = if (result.correct) DrillGrade.GOT_IT else DrillGrade.MISSED
                drillRepo.record(lang, drill, form, grade, result.latencyMs)
            }
            recordChoice(question, result, lang)
        }
    }

    /** An answer in the optional extra round: evidence about the choice, but not part of the score. */
    fun onExtraAnswer(question: LessonQuestion, result: QuestionResult) {
        val lang = session?.targetLanguage ?: return
        viewModelScope.launch { recordChoice(question, result, lang) }
    }

    private suspend fun recordChoice(question: LessonQuestion, result: QuestionResult, lang: String) {
        val category = question.category ?: return
        adaptation.recordStandalone(
            bucketKey = category,
            targetLanguage = lang,
            correct = result.correct,
            latencyMs = result.latencyMs,
        )
    }

    /** Asks the model what the mistakes have in common. */
    fun explainMistakes() {
        val plan = state.value.plan ?: return
        val lessonId = plan.lessonId ?: return
        val missed = outcome.value.missed
        if (missed.isEmpty() || outcome.value.feedback is AiRequest.Loading) return
        outcome.update { it.copy(feedback = AiRequest.Loading) }
        viewModelScope.launch {
            val note = sessionManager.feedbackFor(plan.courseId, lessonId, missed.map(::describe))
            outcome.update { it.copy(feedback = note?.let { AiRequest.Ready(it) } ?: AiRequest.Failed) }
        }
    }

    /** Asks the model for more sentences like this lesson's. */
    fun loadExtra() {
        val plan = state.value.plan ?: return
        val lessonId = plan.lessonId ?: return
        if (outcome.value.extra is AiRequest.Loading) return
        outcome.update { it.copy(extra = AiRequest.Loading) }
        viewModelScope.launch {
            val spec = drillRepo.specFor(plan.targetLanguage)
            val questions = sessionManager.extraPractice(plan.courseId, lessonId)
                .flatMap { LessonQuestions.of(it, spec) }
            outcome.update {
                it.copy(extra = if (questions.isEmpty()) AiRequest.Failed else AiRequest.Ready(questions))
            }
        }
    }

    /** The extra round is over; the wrap-up may offer another. */
    fun closeExtra() = outcome.update { it.copy(extra = AiRequest.Idle) }

    private fun describe(missed: MissedQuestion): String {
        val question = missed.question
        val drill = question.drill
        return buildString {
            append(question.filled() ?: drill?.let { "${it.infinitive}, ${it.target.person.slug}, ${it.target.tense.slug}" })
            question.answerText?.let { append(" (right answer: $it") }
            missed.given?.let { append(if (question.answerText != null) "; learner gave: $it" else " (learner gave: $it") }
            if (question.answerText != null || missed.given != null) append(")")
        }
    }

    /** Finishes the sitting (idempotent) and applies what it means to the course's standing. */
    fun finish() {
        val row = session ?: return
        if (outcome.value.finished) return
        val snapshot = outcome.updateAndGet { it.copy(finished = true) }
        viewModelScope.launch {
            val accuracy = if (snapshot.total > 0) snapshot.correct.toDouble() / snapshot.total else null
            val graduated = courseRepo.completeSession(row, accuracy, checkupAnswers.toList())
            outcome.update { it.copy(recorded = true, graduated = graduated) }
        }
    }
}
