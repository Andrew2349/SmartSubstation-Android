package com.example.smartsubstation.auth

import android.content.Context

class TokenStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "auth_preferences",
        Context.MODE_PRIVATE
    )

    // Збереження токена та часу його завершення.
    fun saveToken(token: String, expiresAt: Long) {
        preferences.edit()
            .putString("auth_token", token)
            .putLong("token_expires_at", expiresAt)
            .apply()
    }

    // Отримання токена.
    fun getToken(): String? {
        return preferences.getString("auth_token", null)
    }

    // Перевірка терміну дії токена.
    fun isTokenValid(): Boolean {
        val token = getToken()
        val expiresAt = preferences.getLong("token_expires_at", 0L)

        return !token.isNullOrBlank() &&
                System.currentTimeMillis() < expiresAt
    }

    // Видалення токена.
    fun clearToken() {
        preferences.edit()
            .remove("auth_token")
            .remove("token_expires_at")
            .apply()
    }
}