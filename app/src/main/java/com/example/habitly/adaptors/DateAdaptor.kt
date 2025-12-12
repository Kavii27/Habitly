package com.example.habitly.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.models.DayModel

class DateAdapter(
    private val days: MutableList<DayModel>,
    private val onDateSelected: (DayModel) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    inner class DateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dayLetter: TextView = view.findViewById(R.id.tvDayLetter)
        val dayNumber: TextView = view.findViewById(R.id.tvDayNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_date, parent, false)
        return DateViewHolder(view)
    }

    override fun getItemCount(): Int = days.size

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        val day = days[position]
        holder.dayLetter.text = day.dayLetter
        holder.dayNumber.text = day.dayNumber.toString()

        val bg = if (day.isSelected) R.drawable.bg_date_selected else R.drawable.bg_date_normal
        holder.dayNumber.background = ContextCompat.getDrawable(holder.itemView.context, bg)

        holder.itemView.setOnClickListener {
            days.forEach { it.isSelected = false }
            day.isSelected = true
            notifyDataSetChanged()
            onDateSelected(day)
        }
    }
}
