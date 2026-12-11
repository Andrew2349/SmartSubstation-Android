package com.example.smartsubstation.auth

import android.content.Context
import java.util.UUID

class AuthManager(context: Context) {

    private val tokenStorage = TokenStorage(context)

    // Створення тестового токена після успішної авторизації.
    fun login(username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) {
            return false
        }

        val token = "mock_jwt_${UUID.randomUUID()}"
        val expiresAt = System.currentTimeMillis() + 60 * 60 * 1000

        tokenStorage.saveToken(token, expiresAt)

        return true
    }

    // Перевірка авторизації користувача.
    fun isAuthenticated(): Boolean {
        return tokenStorage.isTokenValid()
    }

    // Завершення сеансу.
    fun logout() {
        tokenStorage.clearToken()
    }
}