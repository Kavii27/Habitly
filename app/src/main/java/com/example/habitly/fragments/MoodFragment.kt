package com.example.habitly.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.adapters.MoodCalendarAdapter
import com.example.habitly.dialogs.MoodSelectionDialog
import com.example.habitly.models.MoodEntry
import com.example.habitly.utils.MoodPreferences
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.*

class MoodFragment : Fragment() {
    private lateinit var calendarRecyclerView: RecyclerView
    private lateinit var monthYearText: MaterialTextView
    private lateinit var prevMonthBtn: MaterialButton
    private lateinit var nextMonthBtn: MaterialButton
    private lateinit var addMoodBtn: MaterialButton
    private lateinit var moodAdapter: MoodCalendarAdapter
    private lateinit var moodPreferences: MoodPreferences

    private val calendar = Calendar.getInstance()
    private var selectedDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)

        initViews(view)
        moodPreferences = MoodPreferences(requireContext())
        setupCalendar()
        setupListeners()

        return view
    }

    private fun initViews(view: View) {
        calendarRecyclerView = view.findViewById(R.id.calendarRecyclerView)
        monthYearText = view.findViewById(R.id.monthYearText)
        prevMonthBtn = view.findViewById(R.id.prevMonthBtn)
        nextMonthBtn = view.findViewById(R.id.nextMonthBtn)
        addMoodBtn = view.findViewById(R.id.addMoodBtn)

        calendarRecyclerView.layoutManager = GridLayoutManager(requireContext(), 7)
    }

    private fun setupCalendar() {
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        monthYearText.text = monthFormat.format(calendar.time)

        val daysInMonth = getDaysInMonth()
        moodAdapter = MoodCalendarAdapter(
            daysInMonth,
            moodPreferences,
            onDateClick = { date ->
                if (!isFutureDate(date)) {
                    selectedDate = date
                    showMoodDialog(date)
                }
            }
        )
        calendarRecyclerView.adapter = moodAdapter

        updateAddButtonVisibility()
    }

    private fun setupListeners() {
        prevMonthBtn.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            setupCalendar()
        }

        nextMonthBtn.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            setupCalendar()
        }

        addMoodBtn.setOnClickListener {
            showMoodDialog(Date())
        }
    }

    private fun getDaysInMonth(): List<Date?> {
        val days = mutableListOf<Date?>()
        val tempCal = calendar.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)

        val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1

        // Add empty slots for days before month starts
        repeat(firstDayOfWeek) {
            days.add(null)
        }

        val maxDay = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..maxDay) {
            tempCal.set(Calendar.DAY_OF_MONTH, day)
            days.add(tempCal.time)
        }

        return days
    }

    private fun showMoodDialog(date: Date) {
        val dialog = MoodSelectionDialog(requireContext(), date, moodPreferences) { selectedMood ->
            moodAdapter.notifyDataSetChanged()
            updateAddButtonVisibility()
        }
        dialog.show()
    }

    private fun isFutureDate(date: Date): Boolean {
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)

        val checkCal = Calendar.getInstance()
        checkCal.time = date
        checkCal.set(Calendar.HOUR_OF_DAY, 0)
        checkCal.set(Calendar.MINUTE, 0)
        checkCal.set(Calendar.SECOND, 0)
        checkCal.set(Calendar.MILLISECOND, 0)

        return checkCal.after(today)
    }

    private fun updateAddButtonVisibility() {
        val today = Date()
        val hasTodayMood = moodPreferences.getMood(today) != null
        addMoodBtn.visibility = if (hasTodayMood) View.GONE else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        moodAdapter.notifyDataSetChanged()
        updateAddButtonVisibility()
    }
}