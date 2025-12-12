package com.example.habitly.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habitly.R
import com.example.habitly.adapters.DateAdapter
import com.example.habitly.adapters.HabitAdapter
import com.example.habitly.dialogs.AddEditHabitDialog
import com.example.habitly.models.DayModel
import com.example.habitly.models.Habit
import com.example.habitly.utils.PreferencesHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class ToDoFragment : Fragment() {

    private lateinit var rvHabits: RecyclerView
    private lateinit var rvDates: RecyclerView
    private lateinit var btnAddHabit: FloatingActionButton
    private lateinit var adapter: HabitAdapter
    private lateinit var dateAdapter: DateAdapter
    private lateinit var prefsHelper: PreferencesHelper

    private val habitList = mutableListOf<Habit>()
    private val dateList = mutableListOf<DayModel>()
    private var selectedDate: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_to_do, container, false)

        prefsHelper = PreferencesHelper(requireContext())

        rvHabits = view.findViewById(R.id.rvHabits)
        rvDates = view.findViewById(R.id.rvDates)
        btnAddHabit = view.findViewById(R.id.btnAddHabit)

        // Set current date as selected
        selectedDate = getCurrentDateString()

        setupDateRecycler()
        loadHabits()
        setupHabitRecycler()

        btnAddHabit.setOnClickListener { showAddHabitDialog() }

        return view
    }

    private fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun setupDateRecycler() {
        // Fixed: Calendar.DAY_OF_WEEK - Sunday=1, Monday=2, ..., Saturday=7
        val daysOfWeek = listOf("S", "M", "T", "W", "T", "F", "S")
        val todayString = getCurrentDateString()

        dateList.clear()
        // Generate 30 days in the past and 60 days in the future (total 91 days)
        for (i in -30..60) {
            val date = Calendar.getInstance()
            date.add(Calendar.DAY_OF_MONTH, i)
            val dayIndex = date.get(Calendar.DAY_OF_WEEK) - 1 // Convert to 0-based index
            val dayLetter = daysOfWeek[dayIndex]
            val dayNum = date.get(Calendar.DAY_OF_MONTH)
            val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date.time)
            dateList.add(DayModel(dayLetter, dayNum, dateString == todayString, dateString))
        }

        dateAdapter = DateAdapter(dateList) { selectedDay ->
            selectedDate = selectedDay.dateString
            updateDateHeader(selectedDay.dateString)
            adapter.updateSelectedDate(selectedDate)
        }

        val layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvDates.layoutManager = layoutManager
        rvDates.adapter = dateAdapter

        // Scroll to today's position (index 30)
        rvDates.post {
            layoutManager.scrollToPositionWithOffset(30, 0)
        }

        // Update header for today
        updateDateHeader(selectedDate)
    }

    private fun updateDateHeader(dateString: String) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = sdf.parse(dateString)
        val displayFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        view?.findViewById<android.widget.TextView>(R.id.tvDateHeader)?.text =
            displayFormat.format(date ?: Date())
    }

    private fun loadHabits() {
        habitList.clear()
        habitList.addAll(prefsHelper.loadHabits())
    }

    private fun setupHabitRecycler() {
        adapter = HabitAdapter(
            habitList = habitList,
            selectedDate = selectedDate,
            onHabitChecked = { habit ->
                prefsHelper.updateHabit(habit)
            },
            onHabitEdit = { habit ->
                showEditHabitDialog(habit)
            },
            onHabitDelete = { habit ->
                deleteHabit(habit)
            }
        )
        rvHabits.layoutManager = LinearLayoutManager(requireContext())
        rvHabits.adapter = adapter
    }

    private fun showAddHabitDialog() {
        AddEditHabitDialog(
            context = requireContext(),
            currentDate = selectedDate,
            onHabitSaved = { name, emoji, color, isRecurring ->
                val newHabit = Habit(
                    name = name,
                    emoji = emoji,
                    color = color,
                    isRecurring = isRecurring,
                    createdDate = selectedDate,
                    specificDate = if (!isRecurring) selectedDate else null
                )
                habitList.add(newHabit)
                prefsHelper.saveHabits(habitList)
                adapter.notifyDataSetChanged()
            }
        ).show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        AddEditHabitDialog(
            context = requireContext(),
            currentDate = selectedDate,
            existingHabit = habit,
            onHabitSaved = { name, emoji, color, isRecurring ->
                val index = habitList.indexOfFirst { it.id == habit.id }
                if (index != -1) {
                    val updatedHabit = habit.copy(
                        name = name,
                        emoji = emoji,
                        color = color,
                        isRecurring = isRecurring,
                        specificDate = if (!isRecurring) habit.specificDate else null
                    )
                    habitList[index] = updatedHabit
                    prefsHelper.saveHabits(habitList)
                    adapter.notifyDataSetChanged()
                }
            }
        ).show()
    }

    private fun deleteHabit(habit: Habit) {
        val index = habitList.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habitList.removeAt(index)
            prefsHelper.saveHabits(habitList)
            adapter.notifyDataSetChanged()
        }
    }
}