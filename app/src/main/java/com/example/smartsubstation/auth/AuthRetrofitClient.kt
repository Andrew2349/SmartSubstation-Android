package com.example.smartsubstation.network

import android.content.Context
import com.example.smartsubstation.auth.AuthInterceptor
import com.example.smartsubstation.auth.TokenStorage
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AuthRetrofitClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    private lateinit var retrofitApi: SubstationApiService

    fun initialize(context: Context) {
        val tokenStorage = TokenStorage(context.applicationContext)

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStorage))
            .build()

        retrofitApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SubstationApiService::class.java)
    }

    val api: SubstationApiService
        get() = retrofitApi
}