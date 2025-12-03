package com.example.callloggerapplication.repository

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log
import com.example.callloggerapplication.model.CallRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

import java.util.*

class CallLogRepository(private val context: Context) {
    private val TAG = "CallLogRepository"
    private val MAX_RECORDS = 10

    private val _records = MutableStateFlow(listOf<CallRecord>())
    val records: StateFlow<List<CallRecord>> = _records

    fun addRecord(record: CallRecord) {
        Log.d(TAG, "Adding new record: ${record.callerIdentifier}")
        _records.update { currentList ->
            val newList = listOf(record) + currentList
            newList.take(MAX_RECORDS)
        }
    }

    fun resolveContactName(phoneNumber: String): String {
        val resolver = context.contentResolver

        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        try {
            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        val name = cursor.getString(nameIndex)
                        Log.d(TAG, "Resolved $phoneNumber to contact name: $name")
                        return name
                    }
                }
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing READ_CONTACTS permission.", e)
            return phoneNumber
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving contact name.", e)
        }
        return phoneNumber
    }
}