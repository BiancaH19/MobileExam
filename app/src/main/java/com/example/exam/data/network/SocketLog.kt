package com.example.exam.data.network

import kotlinx.serialization.Serializable

@Serializable
data class SocketLog(
    val date: String,
    val amount: Double,
    val type: String,
    val category: String,
    val description: String
)
