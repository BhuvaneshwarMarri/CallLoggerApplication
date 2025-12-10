package com.example.callloggerapplication.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.callloggerapplication.R
import com.example.callloggerapplication.utils.CallLoggerApplication
import com.example.callloggerapplication.utils.VibrationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class VibrationService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            ACTION_STOP_SERVICE -> {
                stopVibrationAndSelf()
                return START_NOT_STICKY
            }
            ACTION_STOP_VIBRATION_ONLY -> {
                VibrationUtils.stopVibration(this)
                return START_NOT_STICKY
            }
        }

        startForegroundServiceNotification()

        val phoneNumber = intent?.getStringExtra(EXTRA_PHONE_NUMBER)
        val shouldVibrate = intent?.getBooleanExtra(EXTRA_SHOULD_VIBRATE, true) ?: true
        
        if (phoneNumber != null && shouldVibrate) {
            handleVibration(phoneNumber)
        }

        return START_NOT_STICKY
    }

    private fun startForegroundServiceNotification() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Call Logger")
            .setContentText("Call active - Service running")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                 startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE)
            } else {
                 startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE)
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun handleVibration(phoneNumber: String) {
        serviceScope.launch(Dispatchers.IO) {
            try {
                val app = application as CallLoggerApplication
                val repository = app.callLogRepository
                
                // Resolve contact name
                val identifier = repository.resolveContactName(phoneNumber)
                
                // Generate pattern
                val nameToVibrate = identifier.take(3)
                val pattern = VibrationUtils.toMorsePattern(nameToVibrate)
                
                // Vibrate
                VibrationUtils.vibrate(this@VibrationService, pattern)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error in vibration service", e)
            }
        }
    }

    private fun stopVibrationAndSelf() {
        VibrationUtils.stopVibration(this)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Call Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
        VibrationUtils.stopVibration(this)
    }

    companion object {
        const val TAG = "VibrationService"
        const val CHANNEL_ID = "vibration_service_channel"
        const val NOTIFICATION_ID = 101
        
        const val EXTRA_PHONE_NUMBER = "extra_phone_number"
        const val EXTRA_SHOULD_VIBRATE = "extra_should_vibrate"
        const val ACTION_STOP_SERVICE = "action_stop_service"
        const val ACTION_STOP_VIBRATION_ONLY = "action_stop_vibration_only"

        // Modified to throw exception instead of handling fallback internally
        // This allows the Receiver to handle fallback within its goAsync context.
        fun start(context: Context, phoneNumber: String, shouldVibrate: Boolean = true) {
            val intent = Intent(context, VibrationService::class.java).apply {
                putExtra(EXTRA_PHONE_NUMBER, phoneNumber)
                putExtra(EXTRA_SHOULD_VIBRATE, shouldVibrate)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopVibrationOnly(context: Context) {
            try {
                 val intent = Intent(context, VibrationService::class.java).apply {
                    action = ACTION_STOP_VIBRATION_ONLY
                }
                context.startService(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send stop vibration command", e)
            }
        }

        fun stop(context: Context) {
            try {
                val intent = Intent(context, VibrationService::class.java).apply {
                    action = ACTION_STOP_SERVICE
                }
                context.startService(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start service to stop vibration. Stopping directly.", e)
                VibrationUtils.stopVibration(context)
            }
        }
    }
}