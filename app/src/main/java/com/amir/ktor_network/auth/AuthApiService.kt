package com.amir.ktor_network.auth

import com.amir.ktor_netwrok.HttpClientFactory
import com.amir.ktor_netwrok.NetworkClient
import com.amir.ktor_netwrok.NetworkConfig
import com.amir.ktor_netwrok.NetworkResult
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class LoginRequest(val username: String, val password: String)


@Serializable
data class LoginResponse(
    @SerialName("accessToken") val accessToken: String,

    @SerialName("refreshToken") val refreshToken: String,

    @SerialName("id") val id: Int,

    @SerialName("username") val username: String,

    @SerialName("email") val email: String,

    @SerialName("firstName") val firstName: String,

    @SerialName("lastName") val lastName: String,

    @SerialName("gender") val gender: String,

    @SerialName("image") val image: String
)


class AuthApiService {

    private val client = HttpClientFactory.create(enableRetry = true)
    private val networkClient = NetworkClient(client)

    suspend fun login(email: String, password: String): NetworkResult<LoginResponse> =
        networkClient.post(
            url = "${NetworkConfig.BASE_URL}auth/login", body = LoginRequest(
                username = email, password = password
            )
        )
}

