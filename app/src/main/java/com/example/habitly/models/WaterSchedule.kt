package com.example.habitly.models

data class WaterSchedule(
    val id: Long = System.currentTimeMillis(),
    val time: String, // Format: "HH:mm"
    val amount: Int, // in ml
    val hour: Int,
    val minute: Int
)