package com.example.habitly.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.habitly.R
import com.example.habitly.utils.PreferencesHelper
import com.example.habitly.utils.MoodPreferences
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private lateinit var tvHabitStatus: TextView
    private lateinit var tvHabitPercentage: TextView
    private lateinit var habitPieChart: PieChart

    private lateinit var tvMoodSummary: TextView
    private lateinit var moodLineChart: LineChart

    private lateinit var tvHydrationAmount: TextView
    private lateinit var tvHydrationGoal: TextView
    private lateinit var hydrationProgressBar: ProgressBar

    private lateinit var prefsHelper: PreferencesHelper
    private lateinit var moodPreferences: MoodPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Initialize preferences
        prefsHelper = PreferencesHelper(requireContext())
        moodPreferences = MoodPreferences(requireContext())

        // Habits
        tvHabitStatus = view.findViewById(R.id.tvHabitStatus)
        tvHabitPercentage = view.findViewById(R.id.tvHabitPercentage)
        habitPieChart = view.findViewById(R.id.habitPieChart)

        // Mood
        tvMoodSummary = view.findViewById(R.id.tvMoodSummary)
        moodLineChart = view.findViewById(R.id.moodLineChart)

        // Hydration
        tvHydrationAmount = view.findViewById(R.id.tvHydrationAmount)
        tvHydrationGoal = view.findViewById(R.id.tvHydrationGoal)
        hydrationProgressBar = view.findViewById(R.id.hydrationProgressBar)

        setupHabitPieChart()
        setupMoodLineChart()
        setupHydrationProgress()

        return view
    }

    override fun onResume() {
        super.onResume()
        // Refresh all charts when fragment becomes visible
        setupHabitPieChart()
        setupMoodLineChart()
        setupHydrationProgress()
    }

 // habit chart
    private fun setupHabitPieChart() {
        val todayString = getCurrentDateString()
        val allHabits = prefsHelper.loadHabits()

        // Filter habits for today (recurring or specific date)
        val todayHabits = allHabits.filter { habit ->
            habit.isRecurring || habit.specificDate == todayString
        }

        val totalHabits = todayHabits.size
        val completedHabits = todayHabits.count { habit ->
            habit.completedDates.contains(todayString)
        }

        // Handle case when there are no habits
        if (totalHabits == 0) {
            tvHabitStatus.text = "No habits for today"
            tvHabitPercentage.text = "0%"
            habitPieChart.clear()
            habitPieChart.invalidate()
            return
        }

        val percentage = (completedHabits.toFloat() / totalHabits.toFloat()) * 100

        tvHabitStatus.text = "$completedHabits of $totalHabits habits completed"
        tvHabitPercentage.text = "${percentage.toInt()}%"

        val entries = ArrayList<PieEntry>()
        entries.add(PieEntry(completedHabits.toFloat(), "Completed"))
        entries.add(PieEntry((totalHabits - completedHabits).toFloat(), "Remaining"))

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = listOf(Color.parseColor("#F06292"), Color.parseColor("#F5F5F5"))
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 14f

        val data = PieData(dataSet)

        habitPieChart.data = data
        habitPieChart.setUsePercentValues(false)
        habitPieChart.isDrawHoleEnabled = true
        habitPieChart.setHoleColor(Color.TRANSPARENT)
        habitPieChart.setDrawEntryLabels(false)
        habitPieChart.legend.isEnabled = false

        val desc = Description()
        desc.text = ""
        habitPieChart.description = desc

        habitPieChart.invalidate()
    }

    //mood chart
    private fun setupMoodLineChart() {
        val last7Days = getLast7Days()
        val moodData = mutableListOf<String?>()

        // Get mood for each of the last 7 days
        for (date in last7Days) {
            val mood = moodPreferences.getMood(date)
            moodData.add(mood)
        }

        // Check if there's any mood data
        val hasData = moodData.any { it != null }

        if (!hasData) {
            tvMoodSummary.text = "No mood entries in the last 7 days"
            moodLineChart.clear()
            moodLineChart.invalidate()
            return
        }

        tvMoodSummary.text = "Last 7 days mood trend"

        val entries = ArrayList<Entry>()
        for (i in moodData.indices) {
            val moodValue = getMoodValueFromString(moodData[i])
            if (moodValue > 0f) { // Only add entries where mood exists
                entries.add(Entry(i.toFloat(), moodValue))
            }
        }

        // If no valid entries, show empty chart
        if (entries.isEmpty()) {
            tvMoodSummary.text = "No mood entries in the last 7 days"
            moodLineChart.clear()
            moodLineChart.invalidate()
            return
        }

        val dataSet = LineDataSet(entries, "Mood Trend")
        dataSet.color = Color.parseColor("#EC407A")
        dataSet.valueTextColor = Color.DKGRAY
        dataSet.lineWidth = 2f
        dataSet.circleRadius = 4f
        dataSet.setCircleColor(Color.parseColor("#F06292"))
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.setDrawValues(false) // Hide values on points for cleaner look

        val lineData = LineData(dataSet)

        moodLineChart.data = lineData
        moodLineChart.legend.isEnabled = false
        moodLineChart.axisLeft.axisMinimum = 0f
        moodLineChart.axisLeft.axisMaximum = 10f  // Changed from 5 to 10 for 9 mood types
        moodLineChart.axisRight.isEnabled = false
        moodLineChart.xAxis.isEnabled = false

        val desc = Description()
        desc.text = ""
        moodLineChart.description = desc

        moodLineChart.invalidate()
    }

    private fun getMoodValueFromString(moodString: String?): Float {
        return when (moodString) {
            "UPSET" -> 1f
            "TERRIBLE" -> 2f
            "BAD" -> 3f
            "ANXIOUS" -> 4f
            "MEH" -> 5f
            "OKAY" -> 6f
            "LOVED" -> 7f
            "GREAT" -> 8f
            "AWESOME" -> 9f
            else -> 0f  // No mood recorded
        }
    }

   //hydration amount
    private fun setupHydrationProgress() {
        val hydrationPrefs = requireContext().getSharedPreferences("hydration_prefs", 0)
        val todayString = getCurrentDateString()

        // Get today's hydration amount (default 0)
        val current = hydrationPrefs.getInt("hydration_$todayString", 0)

        // Get hydration goal (default 2000ml)
        val goal = hydrationPrefs.getInt("hydration_goal", 2000)

        val progress = if (goal > 0) {
            ((current.toFloat() / goal.toFloat()) * 100).coerceAtMost(100f)
        } else {
            0f
        }

        tvHydrationAmount.text = "${current}ml"
        tvHydrationGoal.text = "Goal: ${goal}ml"
        hydrationProgressBar.progress = progress.toInt()
    }

   //helper for this
    private fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getLast7Days(): List<Date> {
        val days = mutableListOf<Date>()
        val calendar = Calendar.getInstance()

        // Start from 6 days ago to today (7 days total)
        for (i in 6 downTo 0) {
            val date = Calendar.getInstance()
            date.add(Calendar.DAY_OF_MONTH, -i)
            days.add(date.time)
        }

        return days
    }
}