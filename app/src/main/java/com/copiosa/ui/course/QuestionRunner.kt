package com.copiosa.ui.course

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.copiosa.R
import com.copiosa.data.conjugation.conjugate
import com.copiosa.domain.conjugation.Cell
import com.copiosa.domain.conjugation.ConjugationSpec
import com.copiosa.domain.course.AnswerCheck
import com.copiosa.domain.course.CheckedAnswer
import com.copiosa.domain.course.LessonQuestion
import com.copiosa.domain.course.spoken
import com.copiosa.ui.components.inlineMarkup
import com.copiosa.ui.conjugation.DrillPrompt
import com.copiosa.ui.conjugation.DrillReveal
import com.copiosa.ui.conjugation.label
import com.copiosa.ui.routines.activities.OptionRow
import com.copiosa.ui.routines.activities.splitOnBlank
import com.copiosa.ui.theme.SourceSerif

/** What the learner did with the question on screen, once they have done it. */
private data class Answered(
    /** The option picked, for a choice. */
    val picked: Int? = null,
    val typed: String? = null,
    val check: CheckedAnswer,
)

/**
 * Asks a list of questions one after another and checks every answer.
 *
 * With [repeatMisses] a question that is missed goes to the back of the line, at most
 * [MAX_REPEATS] times. [onLeave] adds a way out for rounds that are optional.
 */
@Composable
internal fun QuestionRunner(
    questions: List<LessonQuestion>,
    spec: ConjugationSpec?,
    voice: LessonVoice?,
    kicker: String?,
    onAnswer: (LessonQuestion, QuestionResult) -> Unit,
    onComplete: () -> Unit,
    repeatMisses: Boolean = false,
    onLeave: (() -> Unit)? = null,
) {
    var queue by remember(questions) { mutableStateOf(questions) }
    var at by remember(questions) { mutableIntStateOf(0) }
    val question = queue.getOrNull(at) ?: return

    var answered by remember(questions, at) { mutableStateOf<Answered?>(null) }
    val shownAt = remember(questions, at) { System.currentTimeMillis() }

    // Cell options have no text of their own, so what was picked is named here, where the interface
    // language is known.
    val cellLabels = (question as? LessonQuestion.Choice)?.cells?.map { it.label(spec) }.orEmpty()

    fun answer(given: Answered, startedAt: Long) {
        if (answered != null) return
        answered = given
        val option = given.picked?.let { i ->
            cellLabels.getOrNull(i) ?: (question as? LessonQuestion.Choice)?.options?.getOrNull(i)
        }
        onAnswer(
            question,
            QuestionResult(
                correct = given.check.correct,
                accentOnly = given.check.verdict == CheckedAnswer.Verdict.ACCENT_SLIP,
                given = option ?: given.typed,
                latencyMs = startedAt - shownAt,
            ),
        )
        val seen = queue.count { it.key == question.key }
        if (repeatMisses && !given.check.correct && seen <= MAX_REPEATS) queue = queue + question
    }

    fun next() {
        // Cleared on the way out, so that a double tap cannot skip the next question.
        if (answered == null) return
        voice?.stop()
        if (at + 1 >= queue.size) {
            onComplete()
        } else {
            answered = null
            at++
        }
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                kicker.orEmpty(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
            )
            Text(
                stringResource(R.string.question_position, at + 1, queue.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            onLeave?.let {
                TextButton(onClick = it) { Text(stringResource(R.string.lesson_leave_round)) }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(remember(questions, at) { ScrollState(0) }),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            question.context?.let { StorySoFar(it) }
            when (question) {
                is LessonQuestion.Typed -> TypedQuestion(
                    question = question,
                    position = at,
                    spec = spec,
                    answered = answered,
                    onCheck = { text, startedAt ->
                        val check = AnswerCheck.check(text, question.answer, question.infinitive, spec)
                        answer(Answered(typed = text.trim(), check = check), startedAt)
                    },
                    onShow = {
                        answer(
                            Answered(check = CheckedAnswer(CheckedAnswer.Verdict.WRONG)),
                            System.currentTimeMillis(),
                        )
                    },
                )

                is LessonQuestion.Choice -> ChoiceQuestion(
                    question = question,
                    labels = cellLabels.ifEmpty { question.options },
                    answered = answered,
                    onPick = { index ->
                        val verdict = if (index == question.answerIndex) {
                            CheckedAnswer.Verdict.RIGHT
                        } else {
                            CheckedAnswer.Verdict.WRONG
                        }
                        answer(Answered(picked = index, check = CheckedAnswer(verdict)), System.currentTimeMillis())
                    },
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        answered?.let { ResultPanel(question, it, cellLabels, spec, voice, onContinue = ::next) }
    }
}

/** What the learner has read of a story up to here. */
@Composable
private fun StorySoFar(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = SourceSerif),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Instruction(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun TypedQuestion(
    question: LessonQuestion.Typed,
    position: Int,
    spec: ConjugationSpec?,
    answered: Answered?,
    onCheck: (String, Long) -> Unit,
    onShow: () -> Unit,
) {
    var typed by remember(question.key, position) { mutableStateOf(TextFieldValue("")) }
    // Speed is measured to the first letter. Typing is slower than thinking, and how fast someone
    // types on a phone says nothing about how well they know the verb.
    var startedAt by remember(question.key, position) { mutableStateOf<Long?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(question.key, position) { runCatching { focus.requestFocus() } }

    fun change(value: TextFieldValue) {
        if (answered != null) return
        if (startedAt == null && value.text.isNotBlank()) startedAt = System.currentTimeMillis()
        typed = value
    }

    fun check() {
        if (typed.text.isNotBlank()) onCheck(typed.text, startedAt ?: System.currentTimeMillis())
    }

    val drill = question.drill
    val form = remember(question.key, spec) { if (spec != null) drill?.conjugate(spec) else null }
    if (question.sentence == null) {
        if (drill != null && form != null && spec != null) DrillPrompt(drill, form, revealed = false, spec)
    } else {
        Instruction(
            stringResource(if (question.choosesTense) R.string.lesson_choose_tense else R.string.lesson_type_verb),
        )
        AnsweredSentence(
            question,
            given = answered?.typed?.takeIf { !answered.check.correct },
            revealed = answered != null,
            style = MaterialTheme.typography.headlineSmall,
        )
        VerbCue(question, spec)
        question.translation?.let { Translation(it) }
    }

    OutlinedTextField(
        value = typed,
        onValueChange = ::change,
        enabled = answered == null,
        singleLine = true,
        label = { Text(stringResource(R.string.cloze_type_label)) },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { check() }),
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
    )

    if (answered == null) {
        // The accents matter to the answer, so they must not cost a long press each.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            ACCENT_KEYS.forEach { letter ->
                AccentKey(letter, Modifier.weight(1f)) {
                    val at = typed.selection
                    val text = typed.text.replaceRange(at.min, at.max, letter)
                    change(TextFieldValue(text, TextRange(at.min + letter.length)))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = ::check, enabled = typed.text.isNotBlank()) {
                Text(stringResource(R.string.cloze_type_check))
            }
            TextButton(onClick = onShow) { Text(stringResource(R.string.lesson_show_answer)) }
        }
    } else if (question.sentence == null && drill != null && form != null && spec != null) {
        DrillReveal(drill, form, spec)
    }
}

@Composable
private fun AccentKey(letter: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(letter, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
    }
}

/** Which verb, and in which tense unless choosing the tense is the question. */
@Composable
private fun VerbCue(question: LessonQuestion.Typed, spec: ConjugationSpec?) {
    val gloss = spec?.lexicon?.byInfinitive(question.infinitive)?.gloss?.takeIf { it.isNotBlank() }
    val tense = question.cell.tense.label()
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(question.infinitive) }
            if (gloss != null) append(" ($gloss)")
            if (!question.choosesTense) append(" · $tense")
        },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun Translation(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SourceSerif, fontStyle = FontStyle.Italic),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ChoiceQuestion(
    question: LessonQuestion.Choice,
    labels: List<String>,
    answered: Answered?,
    onPick: (Int) -> Unit,
) {
    val hasBlank = remember(question.sentence) { splitOnBlank(question.sentence) != null }
    Instruction(stringResource(if (hasBlank) R.string.lesson_choose else R.string.lesson_read))
    AnsweredSentence(
        question,
        given = answered?.picked?.takeIf { it != question.answerIndex }?.let(labels::getOrNull),
        revealed = answered != null,
        style = MaterialTheme.typography.headlineSmall,
    )
    // A translation up front would answer a question about who acted or which word fits, so for a
    // choice it waits for the reveal.
    if (answered != null) question.translation?.let { Translation(it) }
    Column(Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))) {
        labels.forEachIndexed { index, label ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            OptionRow(
                letter = 'A' + index,
                option = label,
                isAnswer = index == question.answerIndex,
                isPick = answered?.picked == index,
                revealed = answered != null,
                onClick = { onPick(index) },
            )
        }
    }
}

/**
 * The question's sentence. Before the answer the blank is a rule; afterwards it holds the right word,
 * preceded by what the learner gave when that was wrong.
 */
@Composable
internal fun AnsweredSentence(question: LessonQuestion, given: String?, revealed: Boolean, style: TextStyle) {
    val sentence = question.sentence ?: return
    val scheme = MaterialTheme.colorScheme
    val split = remember(sentence) { splitOnBlank(sentence) }
    Text(
        buildAnnotatedString {
            if (split == null) {
                append(sentence)
                return@buildAnnotatedString
            }
            append(split.first)
            val answer = question.answerText
            if (!revealed || answer == null) {
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline, color = scheme.primary)) {
                    append("\u00A0\u00A0\u00A0\u00A0\u00A0\u00A0\u00A0\u00A0")
                }
            } else {
                if (given != null) {
                    withStyle(
                        SpanStyle(
                            fontStyle = FontStyle.Italic,
                            textDecoration = TextDecoration.LineThrough,
                            color = scheme.onSurfaceVariant.copy(alpha = 0.6f),
                        ),
                    ) { append(given) }
                    append(" ")
                }
                withStyle(
                    SpanStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold, color = scheme.primary),
                ) { append(answer) }
            }
            append(split.second)
        },
        style = style.copy(fontFamily = SourceSerif, lineHeight = style.fontSize * 1.5f),
    )
}

/** Names a question that has no sentence: "tener · yo · preterite -> tuve". */
@Composable
internal fun QuestionLabel(question: LessonQuestion, spec: ConjugationSpec?) {
    val drill = question.drill ?: return
    val cell = drill.target.label(spec)
    val text = when {
        question is LessonQuestion.Choice && question.cells.isNotEmpty() -> cell
        question.sentence == null -> "${drill.infinitive} · $cell -> ${question.answerText.orEmpty()}"
        else -> return
    }
    Text(text, style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun Cell.label(spec: ConjugationSpec?): String =
    "${spec?.let { person.label(it) } ?: person.slug} · ${tense.label()}"

/** Whether it was right, why, and a way to hear the sentence. */
@Composable
private fun ResultPanel(
    question: LessonQuestion,
    answered: Answered,
    cellLabels: List<String>,
    spec: ConjugationSpec?,
    voice: LessonVoice?,
    onContinue: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val check = answered.check
    val answer = question.answerText
        ?: (question as? LessonQuestion.Choice)?.let { cellLabels.getOrNull(it.answerIndex) }.orEmpty()
    Column(Modifier.fillMaxWidth().background(scheme.surface)) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(if (check.correct) scheme.primary else scheme.tertiary))
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (check.verdict) {
                        CheckedAnswer.Verdict.RIGHT -> stringResource(R.string.question_right)
                        CheckedAnswer.Verdict.ACCENT_SLIP -> stringResource(R.string.cloze_type_accents, answer)
                        CheckedAnswer.Verdict.WRONG -> stringResource(R.string.cloze_type_wrong, answer)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                val sentence = question.spoken()
                if (voice != null && sentence != null) SpeakButton(sentence, voice)
            }
            val other = check.otherCell
            when {
                other != null && answered.typed != null -> Note(
                    stringResource(
                        R.string.lesson_other_form,
                        answered.typed.lowercase(),
                        spec?.let { other.person.label(it) } ?: other.person.slug,
                        other.tense.label(),
                    ),
                )

                check.regularised -> Note(stringResource(R.string.lesson_regularised))
            }
            question.explanation?.takeIf { it.isNotBlank() }?.let { Note(it) }
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(stringResource(R.string.routine_continue), fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        inlineMarkup(text),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A missed question comes back at most this many times in a review round. */
private const val MAX_REPEATS = 2

private val ACCENT_KEYS = listOf("á", "é", "í", "ó", "ú", "ü", "ñ")
