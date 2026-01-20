package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CalorieLogAddRequest(
    val date: String,
    val amount: Double,
    val type: String,
    val category: String,
    val description: String
)
