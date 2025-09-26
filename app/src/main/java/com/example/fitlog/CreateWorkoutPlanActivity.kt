package com.example.fitlog

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CreateWorkoutPlanActivity : AppCompatActivity() {
    
    private lateinit var spinnerDay: Spinner
    private lateinit var btnAddWorkout: Button
    private lateinit var btnBack: Button
    private lateinit var rvWorkouts: RecyclerView
    private lateinit var workoutAdapter: WorkoutAdapter
    private lateinit var cbRestDay: CheckBox
    
    // Store workouts by day
    private val workoutsByDay = mutableMapOf<String, MutableList<WorkoutData>>()
    private val restDays = mutableSetOf<String>() // Track which days are rest days
    private val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private lateinit var dataManager: WorkoutDataManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.create_workout_plan)
        
        // Initialize views
        spinnerDay = findViewById(R.id.spinnerDay)
        btnAddWorkout = findViewById(R.id.btnAddWorkout)
        btnBack = findViewById(R.id.btnBack)
        rvWorkouts = findViewById(R.id.rvWorkouts)
        cbRestDay = findViewById(R.id.cbRestDay)
        
        // Initialize data manager
        dataManager = WorkoutDataManager(this)
        
        // Load saved data
        loadSavedData()
        
        // Set up RecyclerView
        setupRecyclerView()
        
        // Set up day spinner with 7 options (Mon-Sun)
        setupDaySpinner()
        
        // Set up button click listeners
        setupClickListeners()
        
        // Update static week schedule
        updateStaticWeekSchedule()
    }
    
    private fun loadSavedData() {
        // Load workouts
        val savedWorkouts = dataManager.loadWorkouts()
        days.forEach { day ->
            workoutsByDay[day] = (savedWorkouts[day]?.toMutableList() ?: mutableListOf())
        }
        
        // Load rest days
        restDays.clear()
        restDays.addAll(dataManager.loadRestDays())
    }
    
    private fun saveData() {
        // Convert to immutable map for saving
        val workoutsToSave = workoutsByDay.mapValues { it.value.toList() }
        dataManager.saveWorkouts(workoutsToSave)
        dataManager.saveRestDays(restDays)
    }
    
    private fun setupRecyclerView() {
        workoutAdapter = WorkoutAdapter(
            mutableListOf(),
            false,
            onEdit = { position, workout -> onEditWorkout(position, workout) },
            onDelete = { position, workout -> onDeleteWorkout(position, workout) }
        )
        rvWorkouts.layoutManager = LinearLayoutManager(this)
        rvWorkouts.adapter = workoutAdapter
    }
    
    private fun setupDaySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, days)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDay.adapter = adapter
        
        // Listen for day selection changes
        spinnerDay.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedDay = days[position]
                updateWorkoutsForDay(selectedDay)
                updateRestDayCheckbox(selectedDay)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }
    
    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            finish() // Go back to previous activity
        }
        
        btnAddWorkout.setOnClickListener {
            showAddWorkoutDialog()
        }
        
        cbRestDay.setOnCheckedChangeListener { _, isChecked ->
            val selectedDay = days[spinnerDay.selectedItemPosition]
            if (isChecked) {
                // Mark as rest day and clear existing workouts
                restDays.add(selectedDay)
                workoutsByDay[selectedDay]?.clear()
                saveData() // Save changes
                updateWorkoutsForDay(selectedDay)
                updateStaticWeekSchedule()
                btnAddWorkout.isEnabled = false
                btnAddWorkout.alpha = 0.5f
            } else {
                // Remove from rest days
                restDays.remove(selectedDay)
                saveData() // Save changes
                btnAddWorkout.isEnabled = true
                btnAddWorkout.alpha = 1.0f
            }
        }
    }
    
    private fun showAddWorkoutDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.workout_add, null)
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        // Get references to dialog views
        val etWorkoutName = dialogView.findViewById<EditText>(R.id.etWorkoutName)
        val btnWorkoutType = dialogView.findViewById<Button>(R.id.btnWorkoutType)
        val etReps = dialogView.findViewById<EditText>(R.id.etReps)
        val etSets = dialogView.findViewById<EditText>(R.id.etSets)
        val etTimeSec = dialogView.findViewById<EditText>(R.id.etTimeSec)
        val etDistance = dialogView.findViewById<EditText>(R.id.etDistance)
        val etWeight = dialogView.findViewById<EditText>(R.id.etWeight)
        val btnAdd = dialogView.findViewById<Button>(R.id.btnAdd)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
        
        // Set up workout type selection
        var selectedWorkoutType = "Reps Based"
        btnWorkoutType.setOnClickListener {
            val workoutTypes = arrayOf("Reps Based", "Time Based")
            AlertDialog.Builder(this)
                .setTitle("Select Workout Type")
                .setItems(workoutTypes) { _, which ->
                    selectedWorkoutType = workoutTypes[which]
                    btnWorkoutType.text = "$selectedWorkoutType  ▶"
                }
                .show()
        }
        
        // Set up button click listeners
        btnAdd.setOnClickListener {
            val workoutName = etWorkoutName.text.toString().trim()
            
            if (workoutName.isEmpty()) {
                Toast.makeText(this, "Please enter a workout name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            // Collect workout data
            val workoutData = WorkoutData(
                name = workoutName,
                type = selectedWorkoutType,
                reps = etReps.text.toString().toIntOrNull() ?: 0,
                sets = etSets.text.toString().toIntOrNull() ?: 0,
                timeSec = etTimeSec.text.toString().toIntOrNull() ?: 0,
                distance = etDistance.text.toString().toDoubleOrNull() ?: 0.0,
                weight = etWeight.text.toString().toDoubleOrNull() ?: 0.0
            )
            
            // Save the workout data
            val selectedDay = days[spinnerDay.selectedItemPosition]
            workoutsByDay[selectedDay]?.add(workoutData)
            
            // Save to persistent storage
            saveData()
            
            // Update the RecyclerView for the current day
            updateWorkoutsForDay(selectedDay)
            
            // Update static week schedule
            updateStaticWeekSchedule()
            
            Toast.makeText(this, "Workout added: $workoutName", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun updateWorkoutsForDay(day: String) {
        val workouts = workoutsByDay[day] ?: emptyList()
        val isRestDay = restDays.contains(day)
        workoutAdapter = WorkoutAdapter(
            workouts.toMutableList(),
            isRestDay,
            onEdit = { position, workout -> onEditWorkout(position, workout) },
            onDelete = { position, workout -> onDeleteWorkout(position, workout) }
        )
        rvWorkouts.adapter = workoutAdapter
    }

    private fun onDeleteWorkout(position: Int, workout: WorkoutData) {
        AlertDialog.Builder(this)
            .setTitle("Delete the Exercise")
            .setMessage("Are you sure you want to delete this exercise?")
            .setPositiveButton("Delete") { dialog, _ ->
                val selectedDay = days[spinnerDay.selectedItemPosition]
                workoutsByDay[selectedDay]?.removeAt(position)
                saveData()
                updateWorkoutsForDay(selectedDay)
                updateStaticWeekSchedule()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun onEditWorkout(position: Int, workout: WorkoutData) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.workout_add, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val etWorkoutName = dialogView.findViewById<EditText>(R.id.etWorkoutName)
        val btnWorkoutType = dialogView.findViewById<Button>(R.id.btnWorkoutType)
        val etReps = dialogView.findViewById<EditText>(R.id.etReps)
        val etSets = dialogView.findViewById<EditText>(R.id.etSets)
        val etTimeSec = dialogView.findViewById<EditText>(R.id.etTimeSec)
        val etDistance = dialogView.findViewById<EditText>(R.id.etDistance)
        val etWeight = dialogView.findViewById<EditText>(R.id.etWeight)
        val btnAdd = dialogView.findViewById<Button>(R.id.btnAdd)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)

        // Prefill
        etWorkoutName.setText(workout.name)
        var selectedWorkoutType = workout.type
        btnWorkoutType.text = "$selectedWorkoutType  ▶"
        if (workout.reps > 0) etReps.setText(workout.reps.toString())
        if (workout.sets > 0) etSets.setText(workout.sets.toString())
        if (workout.timeSec > 0) etTimeSec.setText(workout.timeSec.toString())
        if (workout.distance > 0) etDistance.setText(workout.distance.toString())
        if (workout.weight > 0) etWeight.setText(workout.weight.toString())

        btnWorkoutType.setOnClickListener {
            val types = arrayOf("Reps Based", "Time Based")
            AlertDialog.Builder(this)
                .setTitle("Select Workout Type")
                .setItems(types) { _, which ->
                    selectedWorkoutType = types[which]
                    btnWorkoutType.text = "$selectedWorkoutType  ▶"
                }
                .show()
        }

        btnAdd.text = "Save"
        btnAdd.setOnClickListener {
            val updated = WorkoutData(
                name = etWorkoutName.text.toString().trim(),
                type = selectedWorkoutType,
                reps = etReps.text.toString().toIntOrNull() ?: 0,
                sets = etSets.text.toString().toIntOrNull() ?: 0,
                timeSec = etTimeSec.text.toString().toIntOrNull() ?: 0,
                distance = etDistance.text.toString().toDoubleOrNull() ?: 0.0,
                weight = etWeight.text.toString().toDoubleOrNull() ?: 0.0,
                isCompleted = workout.isCompleted
            )
            val selectedDay = days[spinnerDay.selectedItemPosition]
            workoutsByDay[selectedDay]?.set(position, updated)
            saveData()
            updateWorkoutsForDay(selectedDay)
            updateStaticWeekSchedule()
            dialog.dismiss()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
    
    private fun updateRestDayCheckbox(day: String) {
        cbRestDay.isChecked = restDays.contains(day)
        btnAddWorkout.isEnabled = !restDays.contains(day)
        btnAddWorkout.alpha = if (restDays.contains(day)) 0.5f else 1.0f
    }
    
    private fun updateStaticWeekSchedule() {
        // Update each day's static text with actual workouts
        val dayTextViews = mapOf(
            "Monday" to findViewById<TextView>(R.id.tvMondayWorkouts),
            "Tuesday" to findViewById<TextView>(R.id.tvTuesdayWorkouts),
            "Wednesday" to findViewById<TextView>(R.id.tvWednesdayWorkouts),
            "Thursday" to findViewById<TextView>(R.id.tvThursdayWorkouts),
            "Friday" to findViewById<TextView>(R.id.tvFridayWorkouts),
            "Saturday" to findViewById<TextView>(R.id.tvSaturdayWorkouts),
            "Sunday" to findViewById<TextView>(R.id.tvSundayWorkouts)
        )
        
        days.forEach { day ->
            val workouts = workoutsByDay[day] ?: emptyList()
            val textView = dayTextViews[day]
            
            if (restDays.contains(day)) {
                textView?.text = "Rest Day"
            } else if (workouts.isEmpty()) {
                textView?.text = "No workouts planned"
            } else {
                // Format workouts as a list (one per line)
                val workoutText = workouts.joinToString("\n") { workout ->
                    buildString {
                        append("• ${workout.name}")
                        if (workout.sets > 0 && workout.reps > 0) {
                            append(" (${workout.sets} sets × ${workout.reps} reps)")
                        }
                        if (workout.weight > 0) {
                            append(" - ${workout.weight}kg")
                        }
                        if (workout.distance > 0) {
                            append(" - ${workout.distance}km")
                        }
                        if (workout.timeSec > 0) {
                            append(" - ${workout.timeSec}s")
                        }
                    }
                }
                textView?.text = workoutText
            }
        }
    }
    
    // Data class to hold workout information
    data class WorkoutData(
        val name: String,
        val type: String,
        val reps: Int,
        val sets: Int,
        val timeSec: Int,
        val distance: Double,
        val weight: Double,
        val isCompleted: Boolean = false
    )
}