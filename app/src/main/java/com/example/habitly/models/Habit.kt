package com.example.habitly.models

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val emoji: String,
    val color: Int,
    val isRecurring: Boolean = true, // true = appears every day, false = specific date only
    val createdDate: String, // The date this habit created
    val specificDate: String? = null, // Only used if isRecurring = false
    val completedDates: MutableSet<String> = mutableSetOf() // Tracks which dates it's completed
) {
    fun isCompletedOn(date: String): Boolean {
        return completedDates.contains(date)
    }

    fun toggleCompletion(date: String) {
        if (completedDates.contains(date)) {
            completedDates.remove(date)
        } else {
            completedDates.add(date)
        }
    }

    // Check if habit should appear on this date
    fun isVisibleOn(date: String): Boolean {
        return if (isRecurring) {
            // Recurring habits appear from creation date onwards
            date >= createdDate
        } else {
            // Date-specific habits only appear on their specific date
            date == (specificDate ?: createdDate)
        }
    }
}