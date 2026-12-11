package com.example.smartsubstation.auth

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Передаємо токен лише тоді, коли він дійсний.
        val token = if (tokenStorage.isTokenValid()) {
            tokenStorage.getToken()
        } else {
            null
        }

        val newRequest = originalRequest.newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()

        return chain.proceed(newRequest)
    }
}