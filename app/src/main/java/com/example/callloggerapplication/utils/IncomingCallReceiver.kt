package com.example.callloggerapplication.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log
import com.example.callloggerapplication.model.CallRecord
import com.example.callloggerapplication.service.VibrationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class IncomingCallReceiver : BroadcastReceiver() {
    private val TAG = "IncomingCallReceiver"

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        
        // Handle outgoing call
        if (action == Intent.ACTION_NEW_OUTGOING_CALL) {
            val phoneNumber = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
            Log.d(TAG, "Outgoing call detected to: $phoneNumber")
            
            if (!phoneNumber.isNullOrBlank()) {
                 // Start service for outgoing call (no vibration needed initially, just background processing if required)
                 try {
                     // We start the service to ensure we can run background logic safely
                     // For outgoing calls, we might not want to vibrate, passing false
                     VibrationService.start(context, phoneNumber, shouldVibrate = false)
                 } catch (e: Exception) {
                     Log.e(TAG, "Failed to start service for outgoing call", e)
                 }
                 
                 logCall(context, phoneNumber)
            }
            return
        }

        // Handle incoming call states
        if (action == TelephonyManager.ACTION_PHONE_STATE_CHANGED) {
            val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
            Log.d(TAG, "Phone state changed: $state")

            if (state == TelephonyManager.EXTRA_STATE_RINGING) {
                // Phone is ringing
                val phoneNumber = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)
                Log.d(TAG, "Incoming call detected from: $phoneNumber")

                if (!phoneNumber.isNullOrBlank()) {
                    val pendingResult = goAsync()
                    val app = context.applicationContext as CallLoggerApplication
                    val repository = app.callLogRepository
                    
                    try {
                        // Attempt to start service with vibration
                         VibrationService.start(context, phoneNumber, shouldVibrate = true)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to start VibrationService. Attempting fallback.", e)
                        // Fallback: Immediate vibration in coroutine if service fails
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val identifier = repository.resolveContactName(phoneNumber)
                                val nameToVibrate = identifier.take(3)
                                val pattern = VibrationUtils.toMorsePattern(nameToVibrate)
                                VibrationUtils.vibrate(context, pattern)
                            } catch (fallbackEx: Exception) {
                                Log.e(TAG, "Fallback vibration also failed.", fallbackEx)
                            }
                        }
                    }

                    // Logging logic
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            // 1. Resolve contact name
                            val identifier = repository.resolveContactName(phoneNumber)
                            
                            // 2. Add to log
                            val newRecord = CallRecord(identifier)
                            repository.addRecord(newRecord)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error in background logging", e)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            } else if (state == TelephonyManager.EXTRA_STATE_OFFHOOK) {
                // Call answered (or outgoing call became active)
                Log.d(TAG, "Phone state OFFHOOK. Stopping vibration.")
                // Stop vibration but keep service running if needed, or stop entirely?
                // Requirement says: "app must only “wake up” or start its background service when the phone rings or a call becomes active"
                // Usually offhook means active call. We should stop vibration.
                VibrationService.stopVibrationOnly(context)
                
            } else if (state == TelephonyManager.EXTRA_STATE_IDLE) {
                // Call ended
                Log.d(TAG, "Phone state IDLE. Stopping service.")
                VibrationService.stop(context)
            }
        }
    }
    
    private fun logCall(context: Context, phoneNumber: String) {
        val pendingResult = goAsync()
        val app = context.applicationContext as CallLoggerApplication
        val repository = app.callLogRepository
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 1. Resolve contact name
                val identifier = repository.resolveContactName(phoneNumber)
                
                // 2. Add to log
                val newRecord = CallRecord(identifier)
                repository.addRecord(newRecord)
            } catch (e: Exception) {
                Log.e(TAG, "Error in background logging for outgoing call", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}