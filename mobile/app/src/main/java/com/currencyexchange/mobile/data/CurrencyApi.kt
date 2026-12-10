package com.currencyexchange.mobile.data

import com.currencyexchange.mobile.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okio.BufferedSink
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

interface CurrencyApi {
    @GET("api/rates")
    suspend fun rates(): Response<List<ExchangeRate>>

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
}

object Network {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    val repository: CurrencyRepository by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .followRedirects(false)
            .addInterceptor { chain ->
                val request = chain.request()
                val body = request.body
                if (request.method == "POST" && body != null) {
                    // A follow-up response must never cause OkHttp to resend registration.
                    val oneShotBody = object : RequestBody() {
                        override fun contentType() = body.contentType()
                        override fun contentLength() = body.contentLength()
                        override fun writeTo(sink: BufferedSink) = body.writeTo(sink)
                        override fun isOneShot() = true
                    }
                    chain.proceed(request.newBuilder().post(oneShotBody).build())
                } else {
                    chain.proceed(request)
                }
            }
            .build()

        val api = Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CurrencyApi::class.java)
        CurrencyRepository(api, moshi.adapter(ApiError::class.java))
    }
}
