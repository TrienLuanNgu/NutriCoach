package com.fit2081.fit2081_ngutrienluan34347860_a1.databases

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

object AuthManager {
    val _userId: MutableState<String?> = mutableStateOf(null)

    fun login(userId: String, context: Context) {
        _userId.value = userId

        val sharedPref = context.getSharedPreferences("user_info", Context.MODE_PRIVATE)
        sharedPref.edit()
            .putString("USER_ID", userId)
            .putBoolean("LOGGED_IN", true)
            .apply()
    }

    fun logout(context: Context) {
        _userId.value = null

        val sharedPref = context.getSharedPreferences("user_info", Context.MODE_PRIVATE)
        sharedPref.edit()
            .clear()
            .apply()
    }

    fun getUserId(): String? {
        return _userId.value
    }
}