package com.example.habitly.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.models.Habit

class HabitAdapter(
    private val habitList: MutableList<Habit>,
    private var selectedDate: String,
    private val onHabitChecked: (Habit) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emoji: TextView = view.findViewById(R.id.tvEmoji)
        val name: TextView = view.findViewById(R.id.tvHabitName)
        val checkBox: CheckBox = view.findViewById(R.id.cbDone)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    // Only show habits that should be visible on the selected date
    override fun getItemCount(): Int = getVisibleHabits().size

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val visibleHabits = getVisibleHabits()
        val habit = visibleHabits[position]

        holder.emoji.text = habit.emoji
        holder.name.text = habit.name
        holder.checkBox.isChecked = habit.isCompletedOn(selectedDate)
        holder.itemView.background?.setTint(habit.color)

        // Checkbox listener
        holder.checkBox.setOnCheckedChangeListener(null) // Clear previous listener
        holder.checkBox.setOnCheckedChangeListener { _, _ ->
            habit.toggleCompletion(selectedDate)
            onHabitChecked(habit)
        }

        // Edit button
        holder.btnEdit.setOnClickListener {
            onHabitEdit(habit)
        }

        // Delete button
        holder.btnDelete.setOnClickListener {
            onHabitDelete(habit)
        }
    }

    private fun getVisibleHabits(): List<Habit> {
        return habitList.filter { it.isVisibleOn(selectedDate) }
    }

    fun updateSelectedDate(newDate: String) {
        selectedDate = newDate
        notifyDataSetChanged()
    }
}