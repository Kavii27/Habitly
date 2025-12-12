package com.example.habitly.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.models.WaterSchedule

//displays schedules for the selected date
class WaterScheduleAdapter(
    private val schedules: MutableList<WaterSchedule>,
    private val onDeleteClick: (WaterSchedule) -> Unit
) : RecyclerView.Adapter<WaterScheduleAdapter.ScheduleViewHolder>() {

    inner class ScheduleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val scheduleTime: TextView = view.findViewById(R.id.scheduleTime)
        val scheduleAmount: TextView = view.findViewById(R.id.scheduleAmount)
        val deleteButton: ImageButton = view.findViewById(R.id.deleteButton)

        fun bind(schedule: WaterSchedule) {
            scheduleTime.text = formatTime(schedule.hour, schedule.minute)
            scheduleAmount.text = "${schedule.amount}ml"

            deleteButton.setOnClickListener {
                onDeleteClick(schedule)
            }
        }

        private fun formatTime(hour: Int, minute: Int): String {
            val period = if (hour >= 12) "PM" else "AM"
            val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
            return String.format("%02d:%02d %s", displayHour, minute, period)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_water_schedule, parent, false)
        return ScheduleViewHolder(view)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        holder.bind(schedules[position])
    }

    override fun getItemCount() = schedules.size

    fun removeSchedule(schedule: WaterSchedule) {
        val position = schedules.indexOf(schedule)
        if (position != -1) {
            schedules.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun addSchedule(schedule: WaterSchedule) {
        schedules.add(schedule)
        schedules.sortBy { it.hour * 60 + it.minute }
        notifyDataSetChanged()
    }
}