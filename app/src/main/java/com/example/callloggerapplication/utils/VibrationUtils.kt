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

        val cleanText = text.uppercase().filter { it.isLetterOrDigit() || it.isWhitespace() }

        cleanText.forEach { char ->
            if (char.isWhitespace()) {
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
                            pattern.add(GAP)
                        }
                    }
                    pattern.add(LETTER_GAP)
                }
            }
        }
        return pattern.toLongArray()
    }

    fun vibrate(context: Context, pattern: LongArray) {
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
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        }
    }
}