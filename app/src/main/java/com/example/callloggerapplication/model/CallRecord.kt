package com.example.callloggerapplication.model

data class CallRecord(
    val callerIdentifier: String, // Contact Name or Phone Number
    val timestamp: Long = System.currentTimeMillis()
)
