package com.example.callloggerapplication.utils


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import com.example.callloggerapplication.presentation.CallLogViewModel

class IncomingCallReceiver : BroadcastReceiver() {
    private val TAG = "IncomingCallReceiver"

    // The repository dependency must be passed somehow. In a real app, Hilt/DI would inject it.
    // For this demonstration, we'll use a simple application-level property access if available,
    // or a simplified dependency injection via the Application context.
    private fun getViewModel(context: Context): CallLogViewModel? {
        // This is a simplified, non-DI approach. In production, use Hilt or Koin.
        val app = context.applicationContext as? CallLoggerApplication ?: return null
        return app.callLogViewModel
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            Log.d(TAG, "Phone state changed: $state")

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                // Phone is ringing
                val phoneNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
                Log.d(TAG, "Incoming call detected from: $phoneNumber")

                if (!phoneNumber.isNullOrBlank()) {
                    val viewModel = getViewModel(context)
                    if (viewModel != null) {
                        // The core logic: log the call when the phone is ringing.
                        viewModel.logIncomingCall(phoneNumber)
                        Log.i(TAG, "Call logging triggered by RINGING state.")
                    } else {
                        Log.e(TAG, "CallLogViewModel not accessible. Check Application setup.")
                    }
                }
            }
        }
    }
}