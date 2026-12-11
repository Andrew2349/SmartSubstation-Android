package com.example.smartsubstation.network

import retrofit2.http.GET
import retrofit2.http.Path

// Інтерфейс для взаємодії з REST API.
interface SubstationApiService {

    // Отримання списку записів із сервера.
    @GET("posts")
    suspend fun getPosts(): List<ApiPost>

    // Отримання одного запису за ідентифікатором.
    @GET("posts/{id}")
    suspend fun getPostById(
        @Path("id") id: Int
    ): ApiPost
}