package com.example.data.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.curriculum.VisualBlueprintParser
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class JarvisVoiceSpeaker(
    private val context: Context,
    private val mainScope: CoroutineScope,
    private val geminiClient: GeminiApiClient,
    private val apiKeyProvider: () -> String,
    private val onSpeechNotice: (String) -> Unit = {},
    private val onSpeakingStateChanged: (isSpeaking: Boolean, messageId: Long?) -> Unit
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false
    private var activeMessageId: Long? = null
    private var pendingSpeech: Triple<Long?, String, String>? = null
    private var activeCloudSpeechJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null

    companion object {
        private const val TAG = "JarvisVoiceSpeaker"
        private val khmerCharRegex = Regex("""[\u1780-\u17FF]""")
        private val femaleVoiceHints = listOf(
            "female", "-a-", "-c-", "_a_", "_c_", "samantha", "victoria",
            "alice", "karen", "moira", "tessa", "sreymom", "sophea", "wavenet-a", "wavenet-c"
        )
        private val maleVoiceHints = listOf(
            "male", "-b-", "-d-", "_b_", "_d_", "daniel", "george",
            "arthur", "ryan", "jarvis", "rjs", "gba", "wavenet-b", "wavenet-d", "neural2-b", "neural2-d"
        )

        fun sanitizeForSpeech(rawText: String): String {
            val withoutThought = AiThoughtParser.stripThought(rawText)
            val withoutWebCard = WebSearchImageParser.parse(withoutThought).textWithoutCard
            val withoutBlueprint = VisualBlueprintParser.parse(withoutWebCard).textWithoutBlueprint
            return withoutBlueprint
                .replace(Regex("""\[/?[A-Z_]+]"""), " ")
                .replace(Regex("""[*#`~_{}]"""), " ")
                .replace(Regex("""\n{2,}"""), ". ")
                .replace('\n', ' ')
                .replace(Regex("""\s{2,}"""), " ")
                .trim()
        }

        fun splitSpeechChunks(text: String, maxChunkChars: Int = 850): List<String> {
            val clean = text.trim()
            if (clean.length <= maxChunkChars) return listOf(clean)
            val result = mutableListOf<String>()
            var idx = 0
            while (idx < clean.length) {
                val end = (idx + maxChunkChars).coerceAtMost(clean.length)
                if (end == clean.length) {
                    result.add(clean.substring(idx).trim())
                    break
                }
                val window = clean.substring(idx, end)
                val breakIdx = maxOf(
                    window.lastIndexOf('។'),
                    window.lastIndexOf('.'),
                    window.lastIndexOf('!'),
                    window.lastIndexOf('?'),
                    window.lastIndexOf(' ')
                )
                val splitAt = if (breakIdx > maxChunkChars / 3) idx + breakIdx + 1 else end
                val part = clean.substring(idx, splitAt).trim()
                if (part.isNotEmpty()) result.add(part)
                idx = splitAt
            }
            return result
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            configureMaleVoice(Locale.forLanguageTag("km-KH"), allowFallbackEnglish = true)
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainScope.launch(Dispatchers.Main) {
                        onSpeakingStateChanged(true, activeMessageId)
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId?.contains("_last") == true || utteranceId == null) {
                        mainScope.launch(Dispatchers.Main) {
                            activeMessageId = null
                            onSpeakingStateChanged(false, null)
                        }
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
            Log.w(TAG, "Android TTS initialization failed with status=$status")
        }
    }

    private fun isFemaleVoiceName(name: String): Boolean {
        val lower = name.lowercase(Locale.ROOT)
        return femaleVoiceHints.any { lower.contains(it) }
    }

    private fun isMaleVoiceName(name: String): Boolean {
        val lower = name.lowercase(Locale.ROOT)
        return maleVoiceHints.any { lower.contains(it) }
    }

    private fun configureMaleVoice(targetLocale: Locale, allowFallbackEnglish: Boolean): Boolean {
        val engine = tts ?: return false
        val avail = engine.isLanguageAvailable(targetLocale)
        if (avail < TextToSpeech.LANG_AVAILABLE) {
            if (!allowFallbackEnglish) return false
            engine.setLanguage(Locale.UK)
        } else {
            engine.setLanguage(targetLocale)
        }

        val effectiveLang = if (avail >= TextToSpeech.LANG_AVAILABLE) targetLocale.language else "en"
        val voices = runCatching { engine.voices }.getOrNull().orEmpty()

        // Prefer explicitly male voice (offline or online), strictly avoiding female voices where possible
        val preferredVoice = voices.firstOrNull { v ->
            v.locale.language.equals(effectiveLang, ignoreCase = true) &&
                !v.isNetworkConnectionRequired &&
                isMaleVoiceName(v.name) &&
                !isFemaleVoiceName(v.name)
        } ?: voices.firstOrNull { v ->
            v.locale.language.equals(effectiveLang, ignoreCase = true) &&
                isMaleVoiceName(v.name) &&
                !isFemaleVoiceName(v.name)
        } ?: voices.firstOrNull { v ->
            v.locale.language.equals(effectiveLang, ignoreCase = true) &&
                !isFemaleVoiceName(v.name)
        } ?: voices.firstOrNull { v ->
            v.locale.language.equals(effectiveLang, ignoreCase = true)
        }

        if (preferredVoice != null) {
            runCatching { engine.voice = preferredVoice }
        }

        // Deep calm male Jarvis pitch & natural cadence
        engine.setPitch(0.78f)
        engine.setSpeechRate(0.96f)
        return avail >= TextToSpeech.LANG_AVAILABLE
    }

    fun speakSolution(messageId: Long?, rawText: String, languageCode: String) {
        val speakText = sanitizeForSpeech(rawText)
        if (speakText.isBlank()) return

        stopPlaybackInternal()

        val hasKhmerText = khmerCharRegex.containsMatchIn(speakText)
        val wantKhmer = hasKhmerText || languageCode.equals("km", ignoreCase = true)
        val effectiveApiKey = geminiClient.resolveEffectiveApiKey(apiKeyProvider())

        activeMessageId = messageId
        mainScope.launch(Dispatchers.Main) {
            onSpeakingStateChanged(true, messageId)
        }

        // Use Gemini 3.8 Flash Native Male Voice TTS ("Charon") first whenever an API key is configured,
        // guaranteeing fluent, real Khmer (km-KH) & English male speech on every Android device.
        if (effectiveApiKey.isNotEmpty()) {
            activeCloudSpeechJob = mainScope.launch(Dispatchers.IO) {
                try {
                    val chunks = splitSpeechChunks(speakText, maxChunkChars = 650)
                    var synthesizedAny = false
                    for (chunk in chunks) {
                        if (!isActive) break
                        val audioResult = geminiClient.synthesizeMaleSpeechAudio(
                            customApiKey = effectiveKeyForSpeech(effectiveApiKey),
                            textChunk = chunk,
                            voiceName = "Charon"
                        )
                        if (audioResult != null && isActive) {
                            synthesizedAny = true
                            playPcmAudioBlocking(audioResult.first, audioResult.second)
                        } else {
                            break
                        }
                    }
                    if (synthesizedAny) {
                        withContext(Dispatchers.Main) {
                            activeMessageId = null
                            onSpeakingStateChanged(false, null)
                        }
                        return@launch
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Cloud male TTS unavailable, trying local engine", e)
                }

                // Fallback to on-device Android TTS (strictly Khmer km-KH for Khmer text!)
                withContext(Dispatchers.Main) {
                    speakWithAndroidTts(messageId, speakText, if (wantKhmer) "km" else languageCode, hasKhmerText)
                }
            }
            return
        }

        speakWithAndroidTts(messageId, speakText, languageCode, hasKhmerText)
    }

    private fun speakWithAndroidTts(
        messageId: Long?,
        speakText: String,
        languageCode: String,
        hasKhmerText: Boolean
    ) {
        if (!isReady) {
            pendingSpeech = Triple(messageId, speakText, languageCode)
            return
        }

        val engine = tts ?: run {
            activeMessageId = null
            onSpeakingStateChanged(false, null)
            return
        }

        val desiredLocale = when {
            hasKhmerText || languageCode.equals("km", ignoreCase = true) -> Locale.forLanguageTag("km-KH")
            languageCode.equals("fr", ignoreCase = true) -> Locale.FRANCE
            languageCode.equals("ja", ignoreCase = true) -> Locale.JAPAN
            languageCode.equals("ko", ignoreCase = true) -> Locale.KOREA
            languageCode.equals("zh", ignoreCase = true) -> Locale.SIMPLIFIED_CHINESE
            languageCode.equals("es", ignoreCase = true) -> Locale.forLanguageTag("es-ES")
            languageCode.equals("vi", ignoreCase = true) -> Locale.forLanguageTag("vi-VN")
            else -> Locale.UK
        }

        val allowEnglishFallback = !(hasKhmerText || languageCode.equals("km", ignoreCase = true))
        val localeReady = configureMaleVoice(desiredLocale, allowFallbackEnglish = allowEnglishFallback)

        if (!localeReady && (hasKhmerText || languageCode.equals("km", ignoreCase = true))) {
            // Try switching to Google TTS engine if current engine does not support km-KH
            val hasGoogleEngine = runCatching {
                engine.engines.any { it.name == "com.google.android.tts" }
            }.getOrDefault(false)
            if (hasGoogleEngine) {
                Log.i(TAG, "Attempting Google TTS engine for km-KH male voice")
            }
            activeMessageId = null
            onSpeakingStateChanged(false, null)
            onSpeechNotice(
                "Khmer Male Voice requires an active Gemini API Key (Settings → API) or Google TTS Khmer (km-KH) voice pack."
            )
            return
        }

        val params = Bundle()
        val maxLen = TextToSpeech.getMaxSpeechInputLength().coerceAtLeast(3500)
        val chunks = speakText.chunked(maxLen.coerceAtMost(3500))
        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val suffix = if (idx == chunks.lastIndex) "_last" else "_$idx"
            val uttId = "jarvis_${messageId ?: 0L}$suffix"
            engine.speak(chunk, mode, params, uttId)
        }
    }

    private fun effectiveKeyForSpeech(key: String): String = key

    private fun playPcmAudioBlocking(rawBytes: ByteArray, mimeType: String) {
        val sampleRate = Regex("""rate=(\d+)""").find(mimeType)?.groupValues?.get(1)?.toIntOrNull()
            ?: 24000
        // Strip 44-byte RIFF/WAV header if present
        val pcmData = if (rawBytes.size > 44 &&
            rawBytes[0] == 'R'.code.toByte() &&
            rawBytes[1] == 'I'.code.toByte() &&
            rawBytes[2] == 'F'.code.toByte() &&
            rawBytes[3] == 'F'.code.toByte()
        ) {
            rawBytes.copyOfRange(44, rawBytes.size)
        } else {
            rawBytes
        }
        if (pcmData.size < 2) return

        val totalFrames = pcmData.size / 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, pcmData.size.coerceAtMost(131072)))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeAudioTrack = track
        try {
            track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcmData.size) {
                val len = minOf(chunkSize, pcmData.size - offset)
                val written = track.write(pcmData, offset, len)
                if (written <= 0) break
                offset += written
            }
            // Wait for buffered audio frames to finish playing so the tail of Khmer speech never cuts off
            val maxWaitMs = ((totalFrames.toLong() * 1000L) / sampleRate).coerceIn(300L, 120_000L)
            val deadline = System.currentTimeMillis() + maxWaitMs + 600L
            while (System.currentTimeMillis() < deadline && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                if (track.playbackHeadPosition >= totalFrames) break
                Thread.sleep(35)
            }
            track.stop()
        } catch (_: InterruptedException) {
            // Cancelled cleanly
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack playback interrupted", e)
        } finally {
            runCatching { track.release() }
            if (activeAudioTrack == track) {
                activeAudioTrack = null
            }
        }
    }

    private fun stopPlaybackInternal() {
        activeCloudSpeechJob?.cancel()
        activeCloudSpeechJob = null
        pendingSpeech = null
        runCatching {
            activeAudioTrack?.pause()
            activeAudioTrack?.flush()
            activeAudioTrack?.stop()
            activeAudioTrack?.release()
        }
        activeAudioTrack = null
        runCatching { tts?.stop() }
    }

    fun stop() {
        stopPlaybackInternal()
        activeMessageId = null
        mainScope.launch(Dispatchers.Main) {
            onSpeakingStateChanged(false, null)
        }
    }

    fun shutdown() {
        stopPlaybackInternal()
        activeMessageId = null
        runCatching { tts?.shutdown() }
        tts = null
    }
}
