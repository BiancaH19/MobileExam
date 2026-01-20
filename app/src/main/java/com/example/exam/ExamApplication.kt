package com.example.exam

import android.app.Application
import com.example.exam.data.Repository
import com.example.exam.data.network.ApiService
import com.example.exam.data.network.WebSocketManager
import com.example.exam.room.RoomDB
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

class ExamApplication : Application() {

    private val database: RoomDB by lazy { RoomDB.getDatabase(this) }

    val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.HEADERS)

        OkHttpClient.Builder()
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .client(okHttpClient)
            .baseUrl("http://10.0.2.2:2621/")
            .addConverterFactory(Json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val apiService: ApiService by lazy { retrofit.create(ApiService::class.java) }

    val repository: Repository by lazy {
        Repository(apiService, database.logDao())
    }

    val webSocketManager: WebSocketManager by lazy { WebSocketManager(okHttpClient) }
}
