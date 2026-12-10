package com.currencyexchange.mobile.data

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonDataException
import com.squareup.moshi.JsonEncodingException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Invalid(val error: ApiError) : ApiResult<Nothing>
    data object DuplicateEmail : ApiResult<Nothing>
    data object ConnectionUnavailable : ApiResult<Nothing>
    data object Uncertain : ApiResult<Nothing>
    data object ServerError : ApiResult<Nothing>
    data object UnexpectedResponse : ApiResult<Nothing>
}

class CurrencyRepository(
    private val api: CurrencyApi,
    private val errorAdapter: JsonAdapter<ApiError>,
) {
    suspend fun rates(): ApiResult<List<ExchangeRate>> = request(200, write = false, api::rates)

    suspend fun register(form: RegisterRequest): ApiResult<RegisterResponse> =
        request(201, write = true) { api.register(form) }

    private suspend fun <T> request(
        expectedStatus: Int,
        write: Boolean,
        call: suspend () -> Response<T>,
    ): ApiResult<T> {
        val response = try {
            call()
        } catch (_: JsonDataException) {
            return invalidResponse(write)
        } catch (_: JsonEncodingException) {
            return invalidResponse(write)
        } catch (error: IOException) {
            return when {
                !write || error is ConnectException || error is NoRouteToHostException ||
                    error is UnknownHostException || error is SSLHandshakeException ||
                    error is SSLPeerUnverifiedException -> ApiResult.ConnectionUnavailable
                else -> ApiResult.Uncertain
            }
        }

        val status = response.code()
        if (status == expectedStatus) {
            return response.body()?.let { ApiResult.Success(it) } ?: invalidResponse(write)
        }

        return response.errorBody().use { body ->
            when {
                write && status == 400 -> {
                    val error = try {
                        body?.source()?.let { errorAdapter.fromJson(it) }
                    } catch (_: IOException) {
                        null
                    } catch (_: JsonDataException) {
                        null
                    }
                    ApiResult.Invalid(error ?: ApiError())
                }
                write && status == 409 -> ApiResult.DuplicateEmail
                status in 500..599 -> ApiResult.ServerError
                else -> invalidResponse(write)
            }
        }
    }

    private fun invalidResponse(write: Boolean): ApiResult<Nothing> =
        if (write) ApiResult.Uncertain else ApiResult.UnexpectedResponse
}
