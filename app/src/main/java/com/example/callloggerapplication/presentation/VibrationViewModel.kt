package com.example.callloggerapplication.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.callloggerapplication.model.VibrationConfig
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.text.forEachIndexed

class VibrationViewModel : ViewModel() {

    private val config = VibrationConfig()
    private val _vibrationInput = MutableStateFlow("500")
    val vibrationInput: StateFlow<String> = _vibrationInput

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _vibrateEvent = MutableSharedFlow<LongArray>();
    val vibrateEvent: MutableSharedFlow<LongArray> = _vibrateEvent

    fun updateInput(newInput: String) {
        _vibrationInput.value = newInput
    }

    fun onVibrateClicked() {
        val inputStr = _vibrationInput.value.trim()
//        val inputMs = inputStr.toLongOrNull()
//        if (inputMs != null && inputMs in config.MIN_VIBRATION_MS..config.MAX_VIBRATION_MS) {
//            _errorMessage.value = null
//            viewModelScope.launch {
//                // Pattern: [Delay 0, Duration ms]
//                _vibrateEvent.emit(longArrayOf(0, inputMs))
//            }
//        } else {
        if (inputStr.isBlank()) {
            _errorMessage.value = "Please enter text or a duration."
            return
        }

        _errorMessage.value = null
        val pattern = toMorsePattern(inputStr)
        viewModelScope.launch {
            _vibrateEvent.emit(pattern)
        }
//    }
    }

    private fun toMorsePattern(text: String): LongArray {
        val DOT = 300L
        val DASH = 900L
        val GAP = 300L
        val LETTER_GAP = 900L
        val WORD_GAP = 2000L

        val pattern = mutableListOf<Long>(0L) // Start with 0 delay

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

    companion object {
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
    }
}