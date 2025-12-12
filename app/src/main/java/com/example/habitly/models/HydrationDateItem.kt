package com.example.habitly.models

data class HydrationDateItem(
    val dayOfWeek: String,
    val dayOfMonth: Int,
    val month: String,
    val fullDate: String,
    var isSelected: Boolean = false,
    val isToday: Boolean = false
)