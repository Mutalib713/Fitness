package com.bloom.fitness.coach

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * A tiny wrapper over the device's offline Text-To-Speech engine so the coach
 * can call out exercises, countdowns and encouragement with no network at all.
 */
class VoiceCoach(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false
    var enabled: Boolean = true

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault().takeIf { it.language.isNotEmpty() } ?: Locale.ENGLISH
                tts?.setSpeechRate(0.98f)
                tts?.setPitch(1.06f)
                ready = true
            }
        }
    }

    fun say(text: String, flush: Boolean = false) {
        if (!enabled || !ready) return
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts?.speak(text, mode, null, text.hashCode().toString())
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
    }
}
