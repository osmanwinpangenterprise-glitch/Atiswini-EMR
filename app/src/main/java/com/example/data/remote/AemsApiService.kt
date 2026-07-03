package com.example.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class AemsRequest(
    val action: String, // create, read, update, delete, sync
    val table: String, // products, customers, suppliers, sales, purchases, expenses, users, settings
    val id: String = "",
    val data: Map<String, String> = emptyMap()
)

data class AemsResponse(
    val status: String, // success, error
    val message: String? = null,
    val remoteId: String? = null,
    val data: List<Map<String, String>>? = null
)

interface AemsApiService {
    @POST("macros/s/AKfycbyDyS26uddOpF2arwH9Sz53aN8hl5_VAGvqHtR77SVlr03PrYnlqUPq-ba9VsV1OEzL/exec")
    suspend fun executeAction(@Body request: AemsRequest): Response<AemsResponse>

    companion object {
        private const val BASE_URL = "https://script.google.com/"

        fun create(): AemsApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()

            return retrofit.create(AemsApiService::class.java)
        }
    }
}
