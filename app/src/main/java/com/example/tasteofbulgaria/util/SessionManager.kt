package com.example.tasteofbulgaria.util

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("taste_of_bulgaria_prefs", Context.MODE_PRIVATE)

    fun saveUserRole(role: String) {
        prefs.edit().putString("user_role", role).apply()
    }

    fun getUserRole(): String {
        return prefs.getString("user_role", "USER") ?: "USER"
    }

    fun saveUsername(username: String) {
        prefs.edit().putString("username", username).apply()
    }

    fun getUsername(): String {
        return prefs.getString("username", "Гост") ?: "Гост"
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}