package com.example.habitly.models

import com.example.habitly.R

enum class MoodType(val displayName: String, val gifResId: Int, val color: String) {
    UPSET("Upset", R.drawable.upset, "#FF8A80"),
    TERRIBLE("Terrible", R.drawable.terrible, "#F48FB1"),
    BAD("Bad", R.drawable.bad, "#90CAF9"),
    ANXIOUS("Anxious", R.drawable.anxious, "#A5D6A7"),
    MEH("Meh", R.drawable.meh, "#B0BEC5"),
    OKAY("Okay", R.drawable.okay, "#FFF59D"),
    LOVED("Loved", R.drawable.loved, "#CE93D8"),  // Changed from 'download' to 'loved'
    GREAT("Great", R.drawable.great, "#FFD54F"),
    AWESOME("Awesome", R.drawable.awesome, "#FFAB91")
}