package com.example.smartsubstation.auth

class SecureResource(
    private val tokenStorage: TokenStorage
) {

    // Імітація захищеного ресурсу підстанції.
    fun getSubstationData(): String {
        return if (tokenStorage.isTokenValid()) {
            "Доступ дозволено. Захищені дані підстанції отримано."
        } else {
            "Доступ заборонено. Потрібна авторизація."
        }
    }
}