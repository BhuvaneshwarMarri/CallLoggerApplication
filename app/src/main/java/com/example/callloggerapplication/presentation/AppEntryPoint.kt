package com.example.callloggerapplication.presentation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.example.callloggerapplication.utils.CallLoggerApplication

@Composable
fun AppEntryPoint() {
    val context = LocalContext.current.applicationContext
    val app = context as CallLoggerApplication
    val viewModel: CallLogViewModel = remember {
        ViewModelProvider.AndroidViewModelFactory.getInstance(app).create(CallLogViewModel::class.java)
    }
    CallLogScreen(viewModel = viewModel)
}