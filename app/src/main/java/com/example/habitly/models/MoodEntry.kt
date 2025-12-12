package com.example.habitly.models

import java.util.Date

data class MoodEntry(
    val date: Date,
    val mood: MoodType
)