package com.amir.ktor_network.auth

import com.amir.ktor_netwrok.NetworkResult


interface AuthRepository {
    suspend fun login(email: String, password: String): NetworkResult<LoginResponse>
}
