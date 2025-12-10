package com.example.callloggerapplication

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.callloggerapplication.presentation.CallLogScreen
import com.example.callloggerapplication.presentation.CallLogViewModel
import com.example.callloggerapplication.ui.theme.CallLoggerApplicationTheme
import com.example.callloggerapplication.utils.CallLoggerApplication

 @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
 class MainActivity : ComponentActivity() {
     // Create the ViewModel using the factory and the Application's repository instance
     private val app by lazy { application as CallLoggerApplication }
     private val viewModel: CallLogViewModel by viewModels {
         CallLogViewModel.Factory(app, app.callLogRepository)
     }

     override fun onCreate(savedInstanceState: Bundle?) {
         super.onCreate(savedInstanceState)

         // Request permissions on startup
         val permissions = mutableListOf(
             Manifest.permission.READ_PHONE_STATE,
             Manifest.permission.READ_CONTACTS,
             Manifest.permission.READ_CALL_LOG,
             Manifest.permission.VIBRATE,
             Manifest.permission.PROCESS_OUTGOING_CALLS
         )
         
         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
             permissions.add(Manifest.permission.POST_NOTIFICATIONS)
         }

         val missingPermissions = permissions.filter {
             ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
         }

         if (missingPermissions.isNotEmpty()) {
             ActivityCompat.requestPermissions(
                 this,
                 missingPermissions.toTypedArray(),
                 100
             )
         }

         setContent {
             CallLoggerApplicationTheme {
                 CallLogScreen(viewModel = viewModel)
             }
         }
     }
 }