package com.example.smartsubstation.datasource

import com.example.smartsubstation.database.EnergyParameter
import com.example.smartsubstation.network.RetrofitClient

// Віддалене джерело даних для роботи з REST API.
class RemoteEnergyParameterDataSource {

    // Отримання списку параметрів із сервера.
    suspend fun getParameters(): List<EnergyParameter> {
        val posts = RetrofitClient.api.getPosts()

        return posts.take(10).map { post ->
            EnergyParameter(
                voltage = when (post.id % 3) {
                    1 -> 110.0
                    2 -> 220.0
                    else -> 330.0
                },
                current = post.id * 5.0,
                status = "Сервер: ${post.title}"
            )
        }
    }

    // Отримання окремого запису за його ID.
    suspend fun getParameterById(id: Int): EnergyParameter {
        val post = RetrofitClient.api.getPostById(id)

        return EnergyParameter(
            voltage = when (post.id % 3) {
                1 -> 110.0
                2 -> 220.0
                else -> 330.0
            },
            current = post.id * 5.0,
            status = "Сервер: ${post.title}"
        )
    }
}