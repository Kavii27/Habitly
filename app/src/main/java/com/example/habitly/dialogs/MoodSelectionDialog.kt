package com.example.habitly.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.habitly.R
import com.example.habitly.models.MoodType
import com.example.habitly.utils.MoodPreferences
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class MoodSelectionDialog(
    context: Context,
    private val date: Date,
    private val moodPreferences: MoodPreferences,
    private val onMoodSelected: (String) -> Unit
) : Dialog(context) {

    private lateinit var moodRecyclerView: RecyclerView
    private lateinit var dateText: TextView
    private lateinit var deleteBtn: MaterialButton
    private var selectedMood: MoodType? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(R.layout.dialog_mood_selection)

        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        initViews()
        setupMoodGrid()
        loadExistingMood()
    }

    private fun initViews() {
        moodRecyclerView = findViewById(R.id.moodRecyclerView)
        dateText = findViewById(R.id.dateText)
        deleteBtn = findViewById(R.id.deleteBtn)

        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        dateText.text = "How are you feeling on ${dateFormat.format(date)}?"

        val saveBtn: MaterialButton = findViewById(R.id.saveBtn)
        val cancelBtn: MaterialButton = findViewById(R.id.cancelBtn)

        saveBtn.setOnClickListener {
            selectedMood?.let { mood ->
                moodPreferences.saveMood(date, mood.name)
                onMoodSelected(mood.name)
                dismiss()
            }
        }

        cancelBtn.setOnClickListener {
            dismiss()
        }

        deleteBtn.setOnClickListener {
            moodPreferences.deleteMood(date)
            onMoodSelected("")
            dismiss()
        }
    }

    private fun setupMoodGrid() {
        val moods = MoodType.values().toList()
        val adapter = MoodGridAdapter(moods) { mood ->
            selectedMood = mood
        }

        moodRecyclerView.layoutManager = GridLayoutManager(context, 3)
        moodRecyclerView.adapter = adapter
    }

    private fun loadExistingMood() {
        val existingMood = moodPreferences.getMood(date)
        if (existingMood != null) {
            selectedMood = MoodType.valueOf(existingMood)
            deleteBtn.visibility = MaterialButton.VISIBLE
        } else {
            deleteBtn.visibility = MaterialButton.GONE
        }
    }

    inner class MoodGridAdapter(
        private val moods: List<MoodType>,
        private val onMoodClick: (MoodType) -> Unit
    ) : RecyclerView.Adapter<MoodGridAdapter.MoodViewHolder>() {

        private var selectedPosition = moods.indexOfFirst { it == selectedMood }

        inner class MoodViewHolder(val view: android.view.View) : RecyclerView.ViewHolder(view) {
            val moodImage: ImageView = view.findViewById(R.id.moodImage)
            val moodName: TextView = view.findViewById(R.id.moodName)
            val card: com.google.android.material.card.MaterialCardView = view.findViewById(R.id.moodCard)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_mood_option, parent, false)
            return MoodViewHolder(view)
        }

        override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
            val mood = moods[position]

            holder.moodName.text = mood.displayName

            Glide.with(context)
                .load(mood.gifResId)  // Changed from gifUrl to gifResId
                .into(holder.moodImage)

            // Highlight selected mood
            if (position == selectedPosition) {
                holder.card.strokeWidth = 8
                holder.card.strokeColor = Color.parseColor("#EC407A")
            } else {
                holder.card.strokeWidth = 2
                holder.card.strokeColor = Color.parseColor("#E0E0E0")
            }

            holder.card.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = holder.adapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedPosition)
                onMoodClick(mood)
            }
        }

        override fun getItemCount() = moods.size
    }
}