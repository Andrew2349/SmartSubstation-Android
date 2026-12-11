package com.example.smartsubstation.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Налаштування Retrofit для підключення до REST API.
object RetrofitClient {

    private const val BASE_URL =
        "https://jsonplaceholder.typicode.com/"

    val api: SubstationApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SubstationApiService::class.java)
    }
}