package com.example.habitly.dialogs

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import com.example.habitly.R
import com.example.habitly.models.Habit

class AddEditHabitDialog(
    private val context: Context,
    private val currentDate: String,
    private val existingHabit: Habit? = null,
    private val onHabitSaved: (name: String, emoji: String, color: Int, isRecurring: Boolean) -> Unit
) {

    private val colors = listOf(
        Color.parseColor("#F8BBD0"), // Pink
        Color.parseColor("#FF6F61"), // Coral
        Color.parseColor("#A8E6CF"), // Mint
        Color.parseColor("#D1C4E9"), // Lavender
        Color.parseColor("#B3E5FC"), // Sky Blue
        Color.parseColor("#FFE082"), // Yellow
        Color.parseColor("#FFCCBC"), // Peach
        Color.parseColor("#C5E1A5")  // Light Green
    )

    fun show() {
        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_add_habit, null)

        val etName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etEmoji = dialogView.findViewById<EditText>(R.id.etEmoji)
        val rgHabitType = dialogView.findViewById<RadioGroup>(R.id.rgHabitType)
        val rbRecurring = dialogView.findViewById<RadioButton>(R.id.rbRecurring)
        val rbSpecific = dialogView.findViewById<RadioButton>(R.id.rbSpecific)
        val rgColors = dialogView.findViewById<RadioGroup>(R.id.rgColors)

        // Pre-fill if editing
        existingHabit?.let {
            etName.setText(it.name)
            etEmoji.setText(it.emoji)
            if (it.isRecurring) {
                rbRecurring.isChecked = true
            } else {
                rbSpecific.isChecked = true
            }
        }

        // Add color circles
        colors.forEachIndexed { index, color ->
            val radioButton = RadioButton(context).apply {
                id = View.generateViewId()
                layoutParams = LinearLayout.LayoutParams(100, 100).apply {
                    setMargins(16, 16, 16, 16)
                }
                buttonDrawable = null
                background = createCircleDrawable(color, false)

                setOnClickListener {
                    updateColorSelection(rgColors, this, color)
                }
            }

            rgColors.addView(radioButton)

            // Select first color or existing color by default
            if ((existingHabit == null && index == 0) ||
                (existingHabit?.color == color)) {
                radioButton.isChecked = true
                radioButton.background = createCircleDrawable(color, true)
            }
        }

        val title = if (existingHabit == null) "Add New Habit" else "Edit Habit"

        AlertDialog.Builder(context)
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton("Save") { dialog, _ ->
                val name = etName.text.toString()
                val emoji = etEmoji.text.toString().ifEmpty { "🌟" }
                val isRecurring = rbRecurring.isChecked
                val selectedColorId = rgColors.checkedRadioButtonId
                val selectedColor = if (selectedColorId != -1) {
                    val index = (0 until rgColors.childCount)
                        .indexOfFirst { rgColors.getChildAt(it).id == selectedColorId }
                    colors.getOrNull(index) ?: colors[0]
                } else {
                    colors[0]
                }

                if (name.isNotEmpty()) {
                    onHabitSaved(name, emoji, selectedColor, isRecurring)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateColorSelection(radioGroup: RadioGroup, selectedButton: RadioButton, color: Int) {
        // Reset all buttons
        for (i in 0 until radioGroup.childCount) {
            val rb = radioGroup.getChildAt(i) as RadioButton
            val rbColor = colors.getOrNull(i) ?: colors[0]
            rb.background = createCircleDrawable(rbColor, false)
        }

        // Highlight selected
        selectedButton.background = createCircleDrawable(color, true)
    }

    private fun createCircleDrawable(color: Int, isSelected: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            if (isSelected) {
                setStroke(8, Color.parseColor("#333333"))
            }
        }
    }
}