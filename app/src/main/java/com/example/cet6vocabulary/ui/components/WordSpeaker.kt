package com.example.cet6vocabulary.ui.components

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.util.Locale

enum class WordSpeakerStatus {
    /** No engine has been requested yet; the first tap starts it. */
    IDLE,
    INITIALIZING,
    READY,
    /** The device has no installed English voice, so speaking cannot work. */
    UNAVAILABLE
}

/**
 * One TextToSpeech engine for the whole app. The engine is created on the first tap instead of at
 * startup, so learners who never use audio never pay for a bound TTS service.
 */
class WordSpeaker(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var pending: String? = null

    var status by mutableStateOf(WordSpeakerStatus.IDLE)
        private set

    /** Queues [word] for playback. Returns false only when no English voice is available. */
    fun speak(word: String): Boolean {
        val text = word.trim()
        if (text.isEmpty()) return true
        return when (status) {
            WordSpeakerStatus.READY -> {
                engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
                true
            }
            WordSpeakerStatus.UNAVAILABLE -> false
            WordSpeakerStatus.IDLE -> {
                pending = text
                initialize()
                true
            }
            WordSpeakerStatus.INITIALIZING -> {
                // Remember only the latest tap: the learner may hit another word while the
                // engine is still starting, and playing every queued word would be noise.
                pending = text
                true
            }
        }
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        pending = null
        status = WordSpeakerStatus.IDLE
    }

    private fun initialize() {
        status = WordSpeakerStatus.INITIALIZING
        // Some engines call the listener synchronously from the constructor, before the field
        // assignment below completes; posting keeps "engine" readable and also keeps state
        // mutation on the main thread.
        engine = TextToSpeech(appContext) { code -> mainHandler.post { onEngineInitialized(code) } }
    }

    private fun onEngineInitialized(code: Int) {
        val tts = engine
        if (code == TextToSpeech.SUCCESS && tts != null) {
            if (configureEnglishVoice(tts)) {
                // A slightly slower voice is easier to follow for pronunciation practice.
                tts.setSpeechRate(0.9f)
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) = Unit

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = reportSynthesisFailure()

                    override fun onError(utteranceId: String?, errorCode: Int) = reportSynthesisFailure()
                })
                status = WordSpeakerStatus.READY
                pending?.let { tts.speak(it, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID) }
            } else {
                status = WordSpeakerStatus.UNAVAILABLE
            }
        } else {
            status = WordSpeakerStatus.UNAVAILABLE
        }
        pending = null
    }

    /**
     * Engines disagree about what "English" means: some accept Locale.US in setLanguage, others
     * only expose named voices. Try an installed offline English voice first, then the locale
     * APIs, so eSpeak-style engines work alongside Google's.
     */
    private fun configureEnglishVoice(tts: TextToSpeech): Boolean {
        val englishVoices = tts.voices.orEmpty()
            .filter { it.locale.language.equals("en", ignoreCase = true) && !it.isNetworkConnectionRequired }
            .sortedByDescending { it.locale.country.equals("US", ignoreCase = true) }
        for (voice in englishVoices) {
            if (tts.setVoice(voice) == TextToSpeech.SUCCESS) return true
        }
        val american = tts.setLanguage(Locale.US)
        if (american != TextToSpeech.LANG_MISSING_DATA && american != TextToSpeech.LANG_NOT_SUPPORTED) {
            return true
        }
        val fallback = tts.setLanguage(Locale.ENGLISH)
        return fallback != TextToSpeech.LANG_MISSING_DATA && fallback != TextToSpeech.LANG_NOT_SUPPORTED
    }

    private companion object {
        const val UTTERANCE_ID = "cet6-word"
    }

    /**
     * Some devices report a working English voice but fail while synthesizing (missing voice
     * data, broken engine). Stay silent is the worst outcome, so the icon turns grey and this
     * one-off message explains why nothing was heard.
     */
    private fun reportSynthesisFailure() {
        mainHandler.post {
            if (engine == null) return@post
            status = WordSpeakerStatus.UNAVAILABLE
            Toast.makeText(appContext, "发音播放失败，请检查系统的文字转语音设置", Toast.LENGTH_LONG).show()
        }
    }
}

/** Provided once at the app root; null in previews, where the speaker button stays disabled. */
val LocalWordSpeaker = staticCompositionLocalOf<WordSpeaker?> { null }

@Composable
fun WordSpeakerButton(word: String, modifier: Modifier = Modifier) {
    val speaker = LocalWordSpeaker.current
    val context = LocalContext.current
    val unavailable = speaker?.status == WordSpeakerStatus.UNAVAILABLE
    IconButton(
        onClick = {
            if (speaker?.speak(word) == false) {
                Toast.makeText(context, "当前设备没有可用的英文语音", Toast.LENGTH_SHORT).show()
            }
        },
        enabled = speaker != null,
        modifier = modifier
    ) {
        Icon(
            imageVector = LucideWordIcons.Volume2,
            contentDescription = if (unavailable) "当前设备没有可用的英文语音" else "播放 $word 的发音",
            modifier = Modifier.size(22.dp),
            tint = if (unavailable) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
    }
}
