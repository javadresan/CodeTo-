package com.example.core

import android.media.AudioManager
import android.media.ToneGenerator

object SoundEffects {
    private var enabled: Boolean = true

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun playSuccess() {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_ACK, 120)
    }

    fun playAchievement() {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_BEEP2, 180)
    }

    fun playError() {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_NACK, 140)
    }

    fun playClick() {
        if (!enabled) return
        playTone(ToneGenerator.TONE_PROP_BEEP, 45)
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 40)
            tg.startTone(toneType, durationMs)
            // Release asynchronously on a short daemon thread to avoid blocking UI
            Thread {
                try {
                    Thread.sleep((durationMs + 40).toLong())
                } catch (_: InterruptedException) {
                } finally {
                    try {
                        tg.release()
                    } catch (_: Throwable) {
                    }
                }
            }.start()
        } catch (_: Throwable) {
            // Safe no-op in headless/test environments
        }
    }
}
