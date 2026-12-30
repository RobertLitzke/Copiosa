package com.copiosa.ui.course

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.copiosa.R
import com.copiosa.ui.quiz.QuizClipPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Reads a lesson's sentences aloud with the on-device voice, one at a time. A clip is rendered the
 * first time it is asked for, which takes a moment, so the button shows that it is working.
 */
@Stable
internal class LessonVoice(
    private val scope: CoroutineScope,
    private val clip: suspend (String) -> String?,
) {
    private val player = QuizClipPlayer()
    private var job: Job? = null

    /** The sentence being rendered or played. */
    var current by mutableStateOf<String?>(null)
        private set
    var rendering by mutableStateOf(false)
        private set

    fun play(text: String) {
        stop()
        current = text
        rendering = true
        job = scope.launch {
            // Authored examples carry `**bold**` around the word being taught.
            val path = clip(text.replace("*", ""))
            rendering = false
            if (path == null) current = null else player.play(path) { current = null }
        }
    }

    fun stop() {
        job?.cancel()
        player.release()
        current = null
        rendering = false
    }
}

/** The voice for this screen, or null when none is installed, in which case no buttons are shown. */
@Composable
internal fun rememberLessonVoice(available: Boolean, clip: suspend (String) -> String?): LessonVoice? {
    val scope = rememberCoroutineScope()
    val latest by rememberUpdatedState(clip)
    val voice = remember { LessonVoice(scope) { latest(it) } }
    DisposableEffect(voice) { onDispose { voice.stop() } }
    return voice.takeIf { available }
}

@Composable
internal fun SpeakButton(text: String, voice: LessonVoice, modifier: Modifier = Modifier) {
    val active = voice.current == text
    IconButton(onClick = { if (active) voice.stop() else voice.play(text) }, modifier = modifier) {
        if (active && voice.rendering) {
            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            Icon(
                Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.lesson_speak),
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
