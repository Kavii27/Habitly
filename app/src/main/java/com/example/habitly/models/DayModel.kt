package com.example.habitly.models

data class DayModel(
    val dayLetter: String,
    val dayNumber: Int,
    var isSelected: Boolean = false,
    val dateString: String = "" // Format: yyyy-MM-dd
)