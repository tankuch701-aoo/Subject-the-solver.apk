package com.example.data.ai

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.curriculum.VisualBlueprintParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class JarvisVoiceSpeaker(
    context: Context,
    private val mainScope: CoroutineScope,
    private val onSpeakingStateChanged: (isSpeaking: Boolean, messageId: Long?) -> Unit
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false
    private var activeMessageId: Long? = null
    private var pendingSpeech: Triple<Long?, String, String>? = null

    companion object {
        private const val TAG = "JarvisVoiceSpeaker"
        private val khmerCharRegex = Regex("""[\u1780-\u17FF]""")

        fun sanitizeForSpeech(rawText: String): String {
            val withoutWebCard = WebSearchImageParser.parse(rawText).textWithoutCard
            val withoutBlueprint = VisualBlueprintParser.parse(withoutWebCard).textWithoutBlueprint
            return withoutBlueprint
                .replace(Regex("""\[/?[A-Z_]+]"""), " ")
                .replace(Regex("""[*#`~_{}]"""), " ")
                .replace(Regex("""\n{2,}"""), ". ")
                .replace('\n', ' ')
                .replace(Regex("""\s{2,}"""), " ")
                .trim()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            configureJarvisVoice(Locale.UK)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainScope.launch(Dispatchers.Main) {
                        onSpeakingStateChanged(true, activeMessageId)
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainScope.launch(Dispatchers.Main) {
                        activeMessageId = null
                        onSpeakingStateChanged(false, null)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainScope.launch(Dispatchers.Main) {
                        activeMessageId = null
                        onSpeakingStateChanged(false, null)
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainScope.launch(Dispatchers.Main) {
                        activeMessageId = null
                        onSpeakingStateChanged(false, null)
                    }
                }
            })

            pendingSpeech?.let { (id, text, lang) ->
                pendingSpeech = null
                speakSolution(id, text, lang)
            }
        } else {
            Log.w(TAG, "TTS engine initialization failed with status=$status")
        }
    }

    private fun configureJarvisVoice(targetLocale: Locale) {
        val engine = tts ?: return
        val langResult = engine.setLanguage(targetLocale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.UK)
        }

        // Select calm, authoritative British/deep Jarvis-like voice if available
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()
        val preferredVoice = voices.firstOrNull { v ->
            !v.isNetworkConnectionRequired &&
                v.locale.language == targetLocale.language &&
                (v.name.contains("gb", ignoreCase = true) ||
                    v.name.contains("male", ignoreCase = true) ||
                    v.name.contains("daniel", ignoreCase = true) ||
                    v.name.contains("george", ignoreCase = true) ||
                    v.name.contains("jarvis", ignoreCase = true) ||
                    v.name.contains("rjs", ignoreCase = true) ||
                    v.name.contains("gba", ignoreCase = true))
        } ?: voices.firstOrNull { v ->
            v.locale.language == targetLocale.language && v.locale.country == targetLocale.country
        }
        if (preferredVoice != null) {
            runCatching { engine.voice = preferredVoice }
        }

        // Calibrated Jarvis cadence: calm, composed lower pitch + clear crisp diction
        engine.setPitch(0.86f)
        engine.setSpeechRate(1.02f)
    }

    fun speakSolution(messageId: Long?, rawText: String, languageCode: String) {
        val speakText = sanitizeForSpeech(rawText)
        if (speakText.isBlank()) return

        if (!isReady) {
            pendingSpeech = Triple(messageId, rawText, languageCode)
            return
        }

        val engine = tts ?: return
        val hasKhmerText = khmerCharRegex.containsMatchIn(speakText)
        val desiredLocale = when {
            hasKhmerText -> Locale.forLanguageTag("km-KH")
            languageCode.equals("fr", ignoreCase = true) -> Locale.FRANCE
            languageCode.equals("ja", ignoreCase = true) -> Locale.JAPAN
            languageCode.equals("ko", ignoreCase = true) -> Locale.KOREA
            languageCode.equals("zh", ignoreCase = true) -> Locale.SIMPLIFIED_CHINESE
            languageCode.equals("es", ignoreCase = true) -> Locale.forLanguageTag("es-ES")
            languageCode.equals("vi", ignoreCase = true) -> Locale.forLanguageTag("vi-VN")
            else -> Locale.UK
        }

        val avail = engine.isLanguageAvailable(desiredLocale)
        if (avail >= TextToSpeech.LANG_AVAILABLE) {
            configureJarvisVoice(desiredLocale)
        } else {
            configureJarvisVoice(Locale.UK)
        }

        activeMessageId = messageId
        mainScope.launch(Dispatchers.Main) {
            onSpeakingStateChanged(true, messageId)
        }

        val params = Bundle()
        val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(3500)
        val chunks = speakText.chunked(maxLen.coerceAtMost(3500))
        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val uttId = "jarvis_${messageId ?: 0L}_$idx"
            engine.speak(chunk, mode, params, uttId)
        }
    }

    fun stop() {
        pendingSpeech = null
        activeMessageId = null
        runCatching { tts?.stop() }
        mainScope.launch(Dispatchers.Main) {
            onSpeakingStateChanged(false, null)
        }
    }

    fun shutdown() {
        pendingSpeech = null
        activeMessageId = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
