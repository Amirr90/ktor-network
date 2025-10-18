package com.amir.ktor_netwrok


import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.http.HttpMethod
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.Interceptor

object HttpClientFactory {

    fun create(
        authHeaderProvider: (() -> String?)? = null,
        enableLogging: Boolean = true,
        enableRetry: Boolean = false,     // 👈 turn retries on/off globally
        maxRetriesCount: Int = 3,         // 👈 retry count
        retryDelayMillis: Long = 1000L    // 👈 delay between retries
    ): HttpClient = HttpClient(OkHttp) {

        engine {
            config {
                authHeaderProvider?.let { provider ->
                    addInterceptor(
                        Interceptor { chain ->
                            val builder = chain.request().newBuilder()
                            provider()?.let { token ->
                                builder.addHeader("Authorization", token)
                            }
                            chain.proceed(builder.build())
                        }
                    )
                }
            }
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = false
                }
            )
        }

        if (enableLogging) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.INFO
            }
        }

        if (enableRetry) {
            install(HttpRequestRetry) {
                // ✅ use the local parameter directly
                maxRetries = maxRetriesCount

                retryIf { request, response ->
                    val status = response.status.value
                    val isServerError = status in 500..599
                    val isSafeMethod = request.method in listOf(HttpMethod.Get, HttpMethod.Head)
                    isServerError && isSafeMethod  // retry only safe + 5xx
                }

                delayMillis { retry ->
                    // exponential backoff
                    retryDelayMillis * retry
                }

                modifyRequest { request ->
                    println("🔁 [Retrying]  for ${request.url}")
                }
            }
        }
    }
}


