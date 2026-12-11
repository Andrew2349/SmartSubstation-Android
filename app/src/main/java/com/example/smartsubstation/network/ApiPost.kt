package com.example.smartsubstation.network

import com.google.gson.annotations.SerializedName

// Модель даних, які надходять із REST API у форматі JSON.
data class ApiPost(
    @SerializedName("userId")
    val userId: Int,

    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String
)