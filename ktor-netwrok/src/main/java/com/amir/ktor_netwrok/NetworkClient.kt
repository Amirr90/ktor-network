package com.amir.ktor_netwrok


import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Thin wrapper so feature modules never touch HttpClient directly.
 */
class NetworkClient(
    val client: HttpClient
) {
    suspend inline fun <reified Req : Any, reified Res : Any> post(
        url: String,
        body: Req
    ): NetworkResult<Res> = safeApiCall {
        client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    suspend inline fun <reified Res : Any> get(url: String): NetworkResult<Res> = safeApiCall {
        client.get(url)
    }
}
