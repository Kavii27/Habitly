package com.example.habitly.adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.habitly.R
import com.example.habitly.models.MoodType
import com.example.habitly.utils.MoodPreferences
import java.text.SimpleDateFormat
import java.util.*

class MoodCalendarAdapter(
    private val dates: List<Date?>,
    private val moodPreferences: MoodPreferences,
    private val onDateClick: (Date) -> Unit
) : RecyclerView.Adapter<MoodCalendarAdapter.CalendarViewHolder>() {

    private val dateFormat = SimpleDateFormat("d", Locale.getDefault())
    private val today = Calendar.getInstance()

    init {
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
    }

    inner class CalendarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val dayText: TextView = view.findViewById(R.id.dayText)
        val moodImage: ImageView = view.findViewById(R.id.moodImage)
        val container: LinearLayout = view.findViewById(R.id.dayContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val date = dates[position]

        if (date == null) {
            holder.dayText.text = ""
            holder.moodImage.visibility = View.GONE
            holder.container.isClickable = false
            return
        }

        holder.dayText.text = dateFormat.format(date)

        val mood = moodPreferences.getMood(date)

        if (mood != null) {
            holder.moodImage.visibility = View.VISIBLE
            val moodType = MoodType.valueOf(mood)

            // Create circular background for mood emoji
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.OVAL
            drawable.setColor(Color.parseColor(moodType.color))
            holder.moodImage.background = drawable

            // Load image from drawable (works for both GIF and static images)
            Glide.with(holder.itemView.context)
                .load(moodType.gifResId)
                .into(holder.moodImage)
        } else {
            holder.moodImage.visibility = View.GONE
            holder.moodImage.background = null
        }

        // Check if this is today
        val dateCal = Calendar.getInstance()
        dateCal.time = date
        dateCal.set(Calendar.HOUR_OF_DAY, 0)
        dateCal.set(Calendar.MINUTE, 0)
        dateCal.set(Calendar.SECOND, 0)
        dateCal.set(Calendar.MILLISECOND, 0)

        val isToday = dateCal.timeInMillis == today.timeInMillis

        // Style the date text based on whether it's today
        if (isToday) {
            holder.dayText.setTextColor(Color.parseColor("#EC407A"))
            holder.dayText.textSize = 18f
            holder.dayText.paint.isFakeBoldText = true
        } else {
            holder.dayText.setTextColor(Color.parseColor("#666666"))
            holder.dayText.textSize = 16f
            holder.dayText.paint.isFakeBoldText = false
        }

        // Check if future date
        val isFuture = dateCal.after(today)
        holder.container.alpha = if (isFuture) 0.3f else 1.0f

        holder.container.setOnClickListener {
            if (!isFuture) {
                onDateClick(date)
            }
        }
    }

    override fun getItemCount() = dates.size
}