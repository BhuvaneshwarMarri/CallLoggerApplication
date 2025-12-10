package com.example.callloggerapplication.utils

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object VibrationUtils {
    private val MORSE_CODE = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..",
        '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
        '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----."
    )

    fun toMorsePattern(text: String): LongArray {
        val DOT = 300L
        val DASH = 900L
        val GAP = 300L
        val LETTER_GAP = 900L
        val WORD_GAP = 2000L

        val pattern = mutableListOf<Long>()
        // The pattern for vibrate(long[]) or createWaveform(long[]) must start with a delay.
        // 0 means start immediately.
        pattern.add(0L)

        val cleanText = text.uppercase().filter { it.isLetterOrDigit() || it.isWhitespace() }

        cleanText.forEach { char ->
            if (char.isWhitespace()) {
                // If the previous char was a letter, it ended with LETTER_GAP.
                // We want to replace that LETTER_GAP with WORD_GAP.
                // pattern.size > 1 ensures we have at least 0L and one sound/gap pair
                if (pattern.size > 1) {
                    val last = pattern.removeAt(pattern.lastIndex)
                    pattern.add(last + (WORD_GAP - LETTER_GAP))
                }
            } else {
                val code = MORSE_CODE[char]
                if (code != null) {
                    code.forEachIndexed { index, sign ->
                        pattern.add(if (sign == '.') DOT else DASH) // ON
                        if (index < code.length - 1) {
                            pattern.add(GAP) // OFF
                        }
                    }
                    pattern.add(LETTER_GAP) // OFF
                }
            }
        }

        // If no valid characters were processed, we only have the initial delay.
        if (pattern.size <= 1) {
            return longArrayOf()
        }

        return pattern.toLongArray()
    }

    fun vibrate(context: Context, pattern: LongArray) {
        if (pattern.isEmpty()) return

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // -1 means no repeat
                try {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } catch (e: IllegalArgumentException) {
                    e.printStackTrace()
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }

    fun stopVibration(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (vibrator.hasVibrator()) {
            vibrator.cancel()
        }
    }
}