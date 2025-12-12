package com.example.habitly.fragments

import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.adapters.HydrationDateAdapter
import com.example.habitly.adapters.WaterScheduleAdapter
import com.example.habitly.models.HydrationDateItem
import com.example.habitly.models.WaterSchedule
import com.example.habitly.utils.WaterNotificationHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import java.text.SimpleDateFormat
import java.util.*

class HydrationFragment : Fragment() {

    private lateinit var dateRecyclerView: RecyclerView
    private lateinit var schedulesRecyclerView: RecyclerView
    private lateinit var waterIntakeText: TextView
    private lateinit var emptyStateText: TextView
    private lateinit var addScheduleFab: FloatingActionButton

    private lateinit var dateAdapter: HydrationDateAdapter
    private lateinit var scheduleAdapter: WaterScheduleAdapter
    private lateinit var notificationHelper: WaterNotificationHelper

    private val datesList = mutableListOf<HydrationDateItem>()
    private val schedulesList = mutableListOf<WaterSchedule>()

    private var currentDate = ""
    private val PREFS_NAME = "HydrationPrefs"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_hydration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        notificationHelper = WaterNotificationHelper(requireContext())
        setupDateRecyclerView()
        setupSchedulesRecyclerView()
        loadSchedules()
        updateWaterIntake()

        addScheduleFab.setOnClickListener {
            showAddScheduleDialog()
        }
    }

    private fun initViews(view: View) {
        dateRecyclerView = view.findViewById(R.id.dateRecyclerView)
        schedulesRecyclerView = view.findViewById(R.id.schedulesRecyclerView)
        waterIntakeText = view.findViewById(R.id.waterIntakeText)
        emptyStateText = view.findViewById(R.id.emptyStateText)
        addScheduleFab = view.findViewById(R.id.addScheduleFab)
    }

    private fun setupDateRecyclerView() {
        generateDates()

        dateAdapter = HydrationDateAdapter(datesList) { date, position ->
            currentDate = date.fullDate
            loadSchedules()
            updateWaterIntake()
        }

        dateRecyclerView.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = dateAdapter
            scrollToPosition(15) // Scroll to today (middle position of 30 dates)
        }
    }

    private fun generateDates() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())

        // Generate 30 days (15 before, today, 14 after) - Dynamic scrollable dates
        calendar.add(Calendar.DAY_OF_MONTH, -15)

        for (i in 0..29) {
            val date = calendar.time
            val isToday = i == 15

            datesList.add(
                HydrationDateItem(
                    dayOfWeek = dayFormat.format(date).uppercase(),
                    dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
                    month = monthFormat.format(date),
                    fullDate = dateFormat.format(date),
                    isSelected = isToday
                )
            )

            if (isToday) {
                currentDate = dateFormat.format(date)
            }

            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun setupSchedulesRecyclerView() {
        scheduleAdapter = WaterScheduleAdapter(schedulesList) { schedule ->
            showDeleteConfirmation(schedule)
        }

        schedulesRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = scheduleAdapter
        }
    }

    private fun showAddScheduleDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_schedule, null)
        val timePickerButton = dialogView.findViewById<Button>(R.id.timePickerButton)
        val amountInput = dialogView.findViewById<TextInputEditText>(R.id.amountInput)

        var selectedHour = 8
        var selectedMinute = 0

        timePickerButton.setOnClickListener {
            TimePickerDialog(
                requireContext(),
                { _, hour, minute ->
                    selectedHour = hour
                    selectedMinute = minute
                    timePickerButton.text = formatTime(hour, minute)
                },
                selectedHour,
                selectedMinute,
                false
            ).show()
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.cancelButton).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.saveButton).setOnClickListener {
            val amount = amountInput.text.toString().toIntOrNull()

            if (amount == null || amount <= 0) {
                Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val schedule = WaterSchedule(
                time = String.format("%02d:%02d", selectedHour, selectedMinute),
                amount = amount,
                hour = selectedHour,
                minute = selectedMinute
            )

            addSchedule(schedule)
            notificationHelper.scheduleNotification(schedule)
            dialog.dismiss()

            Toast.makeText(context, "Schedule added successfully!", Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun addSchedule(schedule: WaterSchedule) {
        scheduleAdapter.addSchedule(schedule)
        saveSchedules()
        updateEmptyState()
        updateWaterIntake()
    }

    private fun showDeleteConfirmation(schedule: WaterSchedule) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Schedule")
            .setMessage("Are you sure you want to delete this water reminder?")
            .setPositiveButton("Delete") { _, _ ->
                deleteSchedule(schedule)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteSchedule(schedule: WaterSchedule) {
        scheduleAdapter.removeSchedule(schedule)
        notificationHelper.cancelNotification(schedule.id)
        saveSchedules()
        updateEmptyState()
        updateWaterIntake()
        Toast.makeText(context, "Schedule deleted", Toast.LENGTH_SHORT).show()
    }

    private fun updateWaterIntake() {
        val totalAmount = schedulesList.sumOf { it.amount }
        waterIntakeText.text = "Drink ${totalAmount}ml"
    }

    private fun updateEmptyState() {
        if (schedulesList.isEmpty()) {
            emptyStateText.visibility = View.VISIBLE
            schedulesRecyclerView.visibility = View.GONE
        } else {
            emptyStateText.visibility = View.GONE
            schedulesRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun saveSchedules() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val schedulesJson = schedulesList.joinToString(";") { schedule ->
            "${schedule.id},${schedule.time},${schedule.amount},${schedule.hour},${schedule.minute}"
        }

        editor.putString("schedules_$currentDate", schedulesJson)
        editor.apply()
    }

    private fun loadSchedules() {
        val prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val schedulesJson = prefs.getString("schedules_$currentDate", "") ?: ""

        schedulesList.clear()

        if (schedulesJson.isNotEmpty()) {
            schedulesJson.split(";").forEach { scheduleStr ->
                val parts = scheduleStr.split(",")
                if (parts.size == 5) {
                    schedulesList.add(
                        WaterSchedule(
                            id = parts[0].toLong(),
                            time = parts[1],
                            amount = parts[2].toInt(),
                            hour = parts[3].toInt(),
                            minute = parts[4].toInt()
                        )
                    )
                }
            }
        }

        scheduleAdapter.notifyDataSetChanged()
        updateEmptyState()
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val period = if (hour >= 12) "PM" else "AM"
        val displayHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour
        return String.format("%02d:%02d %s", displayHour, minute, period)
    }
}