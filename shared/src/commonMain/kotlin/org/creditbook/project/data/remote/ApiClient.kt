package org.creditbook.project.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.plugin
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.creditbook.project.data.auth.TokenStorage
import org.creditbook.project.data.remote.dto.ApiErrorData
import org.creditbook.project.data.remote.dto.ApiErrorResponse
import org.creditbook.project.data.remote.dto.ApiException
import org.creditbook.project.data.remote.dto.ApiResponse
import org.creditbook.project.data.remote.dto.LexikJwtErrorDto
import org.creditbook.project.data.remote.dto.LoginResponse
import org.creditbook.project.data.remote.dto.RefreshTokenCommand

expect fun httpClientEngine(): HttpClientEngineFactory<*>

private val CODES_REQUIRING_LOGOUT = setOf(
    "INVALID_TOKEN", "TOKEN_MISSING", "REFRESH_TOKEN_NOT_FOUND", "INVALID_REFRESH_TOKEN"
)

fun createHttpClient(
    baseUrl: String,
    tokenStorage: TokenStorage,
    onUnauthorized: suspend () -> Unit
): HttpClient {

    val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    // Client dédié au refresh, séparé du client principal pour éviter toute
    // récursion si l'appel de refresh échouait lui-même avec un code géré ci-dessous.
    val refreshClient = HttpClient(httpClientEngine()) {
        defaultRequest { url(baseUrl) }
        install(ContentNegotiation) { json(json) }
        expectSuccess = false
    }

    suspend fun parseError(response: HttpResponse): ApiErrorData? {
        val raw = try {
            response.bodyAsText()
        } catch (e: Exception) {
            return null
        }

        val appError = try {
            json.decodeFromString<ApiErrorResponse>(raw).error
        } catch (e: Exception) {
            null
        }

        return appError ?: try {
            val jwtError = json.decodeFromString<LexikJwtErrorDto>(raw)
            ApiErrorData(code = JsonPrimitive(jwtError.code), message = jwtError.message)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun tryRefreshToken(): Boolean {
        val refreshToken = tokenStorage.getRefreshToken() ?: return false
        println("-----------")
        return try {
            val response = refreshClient.post("/api/token/refresh") {
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenCommand(refreshToken))
            }
            if (response.status.isSuccess()) {
                val data = response.body<ApiResponse<LoginResponse>>().data
                tokenStorage.saveTokens(data.token, data.refreshToken, data.expiresIn)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun throwApiException(error: ApiErrorData?, status: HttpStatusCode): Nothing {
        throw ApiException(
            code = error?.codeAsString ?: status.value.toString(),
            message = error?.message ?: "Une erreur est survenue",
            details = error?.details ?: emptyList()
        )
    }

    val client = HttpClient(httpClientEngine()) {
        defaultRequest { url(baseUrl) }

        install(ContentNegotiation) { json(json) }

        install(HttpTimeout) {
            requestTimeoutMillis = 15_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 15_000
        }

        // TODO DELETE LOG
        // install(Logging) { level = LogLevel.ALL }

        // Géré manuellement dans l'intercepteur ci-dessous, pour pouvoir
        // inspecter le code d'erreur avant de décider (retry vs déconnexion).
        expectSuccess = false
    }

    client.plugin(HttpSend).intercept { request ->
        suspend fun attachToken() {
            request.headers.remove(HttpHeaders.Authorization)
            tokenStorage.getToken()
                ?.let { request.headers.append(HttpHeaders.Authorization, "Bearer $it") }
        }

        attachToken()

        val call = try {
            execute(request)
        } catch (e: HttpRequestTimeoutException) {
            throw ApiException(
                code = "TIMEOUT",
                message = "La connexion a expiré, vérifiez votre réseau",
                details = emptyList()
            )
        } catch (e: ConnectTimeoutException) {
            throw ApiException(
                code = "TIMEOUT",
                message = "Impossible de joindre le serveur",
                details = emptyList()
            )
        } catch (e: SocketTimeoutException) {
            throw ApiException(
                code = "TIMEOUT",
                message = "La connexion a expiré, vérifiez votre réseau",
                details = emptyList()
            )
        }

        if (!call.response.status.isSuccess()) {
            val error = parseError(call.response)

            when (error?.codeAsString) {
                "TOKEN_EXPIRED" -> {
                    if (tryRefreshToken()) {
                        attachToken()
                        val retriedCall = try {
                            execute(request)
                        } catch (e: HttpRequestTimeoutException) {
                            throw ApiException(
                                code = "TIMEOUT",
                                message = "La connexion a expiré, vérifiez votre réseau",
                                details = emptyList()
                            )
                        }
                        if (!retriedCall.response.status.isSuccess()) {
                            throwApiException(
                                parseError(retriedCall.response),
                                retriedCall.response.status
                            )
                        }
                        return@intercept retriedCall
                    } else {
                        onUnauthorized()
                        throwApiException(error, call.response.status)
                    }
                }

                in CODES_REQUIRING_LOGOUT -> {
                    onUnauthorized()
                    throwApiException(error, call.response.status)
                }

                else -> {
                    throwApiException(error, call.response.status)
                }
            }
        }

        call
    }

    return client
}