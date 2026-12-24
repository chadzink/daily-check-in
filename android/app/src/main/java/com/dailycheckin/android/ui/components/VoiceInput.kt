package com.dailycheckin.android.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.SkyElectric
import com.dailycheckin.android.ui.theme.SkyLight
import java.util.Locale

const val VOICE_UNAVAILABLE_MESSAGE = "Voice input isn't available on this device."

enum class VoiceAppendMode {
    SPACE,
    NEWLINE
}

/**
 * Merges a dictated transcript into [existing] text according to [mode].
 * Blank or whitespace-only dictated text leaves [existing] unchanged.
 */
fun mergeDictatedText(
    existing: String,
    dictated: String,
    mode: VoiceAppendMode
): String {
    val cleanDictated = dictated.trim()
    if (cleanDictated.isEmpty()) return existing
    if (existing.isBlank()) return cleanDictated
    val separator = when (mode) {
        VoiceAppendMode.SPACE -> " "
        VoiceAppendMode.NEWLINE -> "\n"
    }
    return "${existing.trimEnd()}$separator$cleanDictated"
}

/**
 * Extracts the highest-confidence non-blank transcript from speech recognizer results.
 */
fun extractFirstTranscript(results: List<String>?): String? {
    return results?.firstOrNull()?.trim()?.takeIf { it.isNotEmpty() }
}

/**
 * Builds the system [RecognizerIntent.ACTION_RECOGNIZE_SPEECH] intent.
 * Uses Android's built-in speech recognition UI — requires no RECORD_AUDIO permission.
 */
fun buildSpeechRecognizerIntent(prompt: String): Intent {
    return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
    }
}

fun showVoiceUnavailableToast(context: Context) {
    Toast.makeText(context, VOICE_UNAVAILABLE_MESSAGE, Toast.LENGTH_SHORT).show()
}

/**
 * Remembers a launcher lambda that opens the native OS speech-to-text dialog.
 * Canceling the dialog or returning blank text invokes neither callback.
 */
@Composable
fun rememberVoiceInputLauncher(
    prompt: String,
    onResult: (String) -> Unit,
    onUnavailable: (() -> Unit)? = null
): () -> Unit {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    val currentOnUnavailable by rememberUpdatedState(onUnavailable)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val matches = activityResult.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val transcript = extractFirstTranscript(matches)
            if (transcript != null) {
                currentOnResult(transcript)
            }
        }
    }

    return {
        val intent = buildSpeechRecognizerIntent(prompt)
        val canResolve = intent.resolveActivity(context.packageManager) != null
        if (!canResolve) {
            currentOnUnavailable?.invoke() ?: showVoiceUnavailableToast(context)
        } else {
            try {
                launcher.launch(intent)
            } catch (_: ActivityNotFoundException) {
                currentOnUnavailable?.invoke() ?: showVoiceUnavailableToast(context)
            }
        }
    }
}

/**
 * Stitch-synced microphone icon button (`48dp x 48dp`, `12dp` shape, `SkyLight` resting tint).
 */
@Composable
fun VoiceMicIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp)),
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = SkyLight,
            disabledContentColor = MutedSlate.copy(alpha = 0.45f),
            containerColor = SkyElectric.copy(alpha = 0.0f),
            disabledContainerColor = SkyElectric.copy(alpha = 0.0f)
        )
    ) {
        Icon(
            imageVector = Icons.Rounded.Mic,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}
