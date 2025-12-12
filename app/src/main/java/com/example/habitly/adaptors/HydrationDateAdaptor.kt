package com.example.habitly.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.models.HydrationDateItem
import java.text.SimpleDateFormat
import java.util.*

class HydrationDateAdapter(
    private val dates: List<HydrationDateItem>,
    private val onDateClick: (HydrationDateItem, Int) -> Unit
) : RecyclerView.Adapter<HydrationDateAdapter.HydrationDateViewHolder>() {

    private var selectedPosition = -1
    private val todayString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    init {
        // Find today's position in the list by comparing fullDate with today's date
        selectedPosition = dates.indexOfFirst { it.fullDate == todayString }

        // Mark today as selected
        if (selectedPosition >= 0) {
            dates[selectedPosition].isSelected = true
        }
    }

    fun setSelectedPosition(position: Int) {
        if (position < 0 || position >= dates.size) return

        val oldPosition = selectedPosition

        // Update isSelected flags
        if (oldPosition >= 0 && oldPosition < dates.size) {
            dates[oldPosition].isSelected = false
        }

        selectedPosition = position
        dates[selectedPosition].isSelected = true

        notifyItemChanged(oldPosition)
        notifyItemChanged(selectedPosition)
    }

    inner class HydrationDateViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dateCard: CardView = view.findViewById(R.id.hydrationDateCard)
        val dayOfWeek: TextView = view.findViewById(R.id.hydrationDayOfWeek)
        val dayOfMonth: TextView = view.findViewById(R.id.hydrationDayOfMonth)
        val month: TextView = view.findViewById(R.id.hydrationMonth)

        fun bind(date: HydrationDateItem, position: Int) {
            dayOfWeek.text = date.dayOfWeek
            dayOfMonth.text = date.dayOfMonth.toString()
            month.text = date.month

            // Check if this is today's date
            val isToday = date.fullDate == todayString

            // Check if this is the selected date
            val isSelected = position == selectedPosition

            when {
                isSelected -> {
                    // Selected date - Darker pink background
                    dateCard.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.colorSecondary)
                    )
                    dateCard.cardElevation = 8f
                }
                isToday -> {
                    // Today (not selected) - Light pink background
                    dateCard.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.colorPrimary)
                    )
                    dateCard.cardElevation = 4f
                }
                else -> {
                    // Other dates - White background
                    dateCard.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.colorSurface)
                    )
                    dateCard.cardElevation = 2f
                }
            }

            // Text always stays dark for visibility
            dayOfWeek.setTextColor(
                ContextCompat.getColor(itemView.context, R.color.colorOnSurface)
            )
            dayOfMonth.setTextColor(
                ContextCompat.getColor(itemView.context, R.color.colorOnSurface)
            )
            month.setTextColor(
                ContextCompat.getColor(itemView.context, R.color.colorOnSurface)
            )

            dateCard.setOnClickListener {
                val oldPosition = selectedPosition
                selectedPosition = position

                // Update isSelected flags
                if (oldPosition >= 0 && oldPosition < dates.size) {
                    dates[oldPosition].isSelected = false
                }
                date.isSelected = true

                notifyItemChanged(oldPosition)
                notifyItemChanged(selectedPosition)
                onDateClick(date, position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HydrationDateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hydration_date, parent, false)
        return HydrationDateViewHolder(view)
    }

    override fun onBindViewHolder(holder: HydrationDateViewHolder, position: Int) {
        holder.bind(dates[position], position)
    }

    override fun getItemCount() = dates.size
}