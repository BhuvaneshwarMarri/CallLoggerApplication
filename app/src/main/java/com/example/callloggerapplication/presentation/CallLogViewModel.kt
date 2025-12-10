package com.example.callloggerapplication.presentation

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.callloggerapplication.model.CallRecord
import com.example.callloggerapplication.repository.CallLogRepository
import com.example.callloggerapplication.utils.VibrationUtils
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.*

class CallLogViewModel(application: Application, private val repository: CallLogRepository) : AndroidViewModel(application) {
    // Expose the records flow to the UI
    val callRecords: StateFlow<List<CallRecord>> = repository.records

    // Expose a function for the BroadcastReceiver to call
    fun logIncomingCall(phoneNumber: String) {
        viewModelScope.launch {
            // Check for contact name in a background coroutine
            val identifier = repository.resolveContactName(phoneNumber)
            val newRecord = CallRecord(identifier)
            repository.addRecord(newRecord)

            // Vibrate for first 3 chars of the identifier
            val nameToVibrate = identifier.take(3)
            val pattern = VibrationUtils.toMorsePattern(nameToVibrate)
            VibrationUtils.vibrate(getApplication(), pattern)
        }
    }

    fun stopVibration() {
        VibrationUtils.stopVibration(getApplication())
    }

    // Custom ViewModel Factory for dependency injection (needed because we pass the Repository)
    class Factory(private val application: Application, private val repository: CallLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CallLogViewModel::class.java)) {
                return CallLogViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}