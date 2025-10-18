package com.amir.ktor_netwrok


import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.client.statement.request
import io.ktor.http.isSuccess
import io.ktor.utils.io.errors.IOException
import kotlinx.serialization.SerializationException

suspend inline fun <reified T> safeApiCall(
    tag: String = "Network",                 // 👈 your custom tag
    crossinline block: suspend () -> HttpResponse
): NetworkResult<T> {
    return try {
        val response = block()

        if (response.status.isSuccess()) {
            val body: T = response.body()
            println("✅ [$tag SUCCESS] ${response.request.url} | Status: ${response.status.value}")
            println("[$tag] Response Body: $body")
            NetworkResult.Success(data = body)
        } else {
            val errorBody = try {
                response.bodyAsText()
            } catch (_: Exception) {
                "<unable to read error body>"
            }

            println("❌ [$tag FAILURE] ${response.request.url} | HTTP ${response.status.value} ${response.status.description}")
            println("[$tag] Error Body: $errorBody")

            NetworkResult.Failure(
                error = NetworkError.Http(
                    code = response.status.value,
                    message = errorBody.ifBlank { response.status.description })
            )
        }
    } catch (e: RedirectResponseException) {
        logError(tag, "⚠️ [REDIRECT ERROR]", e.response, e)
        NetworkResult.Failure(
            error = NetworkError.Http(
                code = e.response.status.value, message = extractErrorBody(e.response)
            )
        )
    } catch (e: ClientRequestException) {
        logError(tag, "❌ [CLIENT ERROR]", e.response, e)
        NetworkResult.Failure(
            error = NetworkError.Http(
                code = e.response.status.value, message = extractErrorBody(e.response)
            )
        )
    } catch (e: ServerResponseException) {
        logError(tag, type = "🔥 [SERVER ERROR]", e.response, e)
        NetworkResult.Failure(
            error = NetworkError.Http(
                code = e.response.status.value, message = extractErrorBody(e.response)
            )
        )
    } catch (e: SerializationException) {
        println("📦 [$tag SERIALIZATION ERROR] ${e.localizedMessage}")
        NetworkResult.Failure(NetworkError.Exception(e))
    } catch (e: HttpRequestTimeoutException) {
        println("⏳ [$tag TIMEOUT ERROR] ${e.localizedMessage}")
        NetworkResult.Failure(NetworkError.Exception(e))
    } catch (e: IOException) {
        println("🌐 [$tag NETWORK ERROR] Check internet connection | ${e.localizedMessage}")
        NetworkResult.Failure(NetworkError.Exception(e))
    } catch (e: Exception) {
        println("💥 [$tag UNKNOWN ERROR] ${e.localizedMessage ?: "Unknown error"}")
        NetworkResult.Failure(NetworkError.Exception(e))
    }
}

/**
 * Helper: Log the error type, status, and response body safely.
 */
suspend fun logError(tag: String, type: String, response: HttpResponse?, e: Exception) {
    val responseText = extractErrorBody(response)
    val code = response?.status?.value ?: 0
    println("$type [$tag] HTTP $code | ${e.localizedMessage}")
    println("[$tag] Response: $responseText")
}

/**
 * Helper: Safely extract the body as text from a response.
 */
suspend fun extractErrorBody(response: HttpResponse?): String {
    return try {
        response?.bodyAsText()?.ifBlank { "<empty response>" } ?: "<no response>"
    } catch (ex: Exception) {
        "<failed to parse error body: ${ex.localizedMessage}>"
    }
}




