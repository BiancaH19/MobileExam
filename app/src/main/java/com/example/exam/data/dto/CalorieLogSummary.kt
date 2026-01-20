package com.example.exam.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CalorieLogSummary(
    val id: Int,
    val date: String,
    val type: String,
    val category: String,
    val amount: Double
)
