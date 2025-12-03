package com.example.callloggerapplication.utils

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import com.example.callloggerapplication.presentation.CallLogViewModel
import com.example.callloggerapplication.repository.CallLogRepository
class CallLoggerApplication : Application() {
    // Initialize the repository as a singleton for the app's lifetime
    val callLogRepository by lazy {
        CallLogRepository(applicationContext)
    }

    // Initialize the ViewModel (used by the BroadcastReceiver)
    val callLogViewModel by lazy {
        // We need a context to create the view model.
        val factory = CallLogViewModel.Factory(this, callLogRepository)
        // Use the custom factory to create the ViewModel instance
        factory.create(CallLogViewModel::class.java)
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("App", "CallLoggerApplication initialized.")
    }
}