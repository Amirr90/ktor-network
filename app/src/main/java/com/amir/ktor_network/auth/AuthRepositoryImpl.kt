package com.amir.ktor_network.auth

import com.amir.ktor_netwrok.NetworkResult


class AuthRepositoryImpl(
    private val api: AuthApiService = AuthApiService() // you could inject later
) : AuthRepository {

    override suspend fun login(email: String, password: String): NetworkResult<LoginResponse> {
        return api.login(email, password)
    }
}
