package com.example.exam.data.network

import com.example.exam.data.dto.CalorieLogAddRequest
import com.example.exam.data.dto.CalorieLogDetails
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("logs")
    suspend fun getLogs(): List<CalorieLogDetails>

    @GET("log/{id}")
    suspend fun getLogById(@Path("id") id: Int): CalorieLogDetails

    @POST("log")
    suspend fun addLog(@Body request: CalorieLogAddRequest): CalorieLogDetails

    @DELETE("log/{id}")
    suspend fun deleteLog(@Path("id") id: Int)
}
