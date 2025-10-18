package com.amir.ktor_network.auth

import com.amir.ktor_netwrok.NetworkResult


class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): NetworkResult<LoginResponse> {
        return repository.login(email, password)
    }
}
