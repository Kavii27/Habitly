package com.example.habitly.utils

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.*

class MoodPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mood_prefs", Context.MODE_PRIVATE)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun saveMood(date: Date, mood: String) {
        val dateKey = dateFormat.format(date)
        prefs.edit().putString(dateKey, mood).apply()
    }

    fun getMood(date: Date): String? {
        val dateKey = dateFormat.format(date)
        return prefs.getString(dateKey, null)
    }

    fun deleteMood(date: Date) {
        val dateKey = dateFormat.format(date)
        prefs.edit().remove(dateKey).apply()
    }

    fun getAllMoods(): Map<String, String> {
        return prefs.all.mapValues { it.value.toString() }
    }
}