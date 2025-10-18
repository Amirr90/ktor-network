package com.amir.ktor_netwrok


sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Failure(val error: NetworkError) : NetworkResult<Nothing>()
}

sealed class NetworkError {
    data class Http(val code: Int, val message: String?) : NetworkError()
    data class Exception(val throwable: Throwable) : NetworkError()
}
