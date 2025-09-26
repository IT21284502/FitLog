package com.example.fitlog

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Dashboard : Fragment(), WaterIntakeDialogFragment.OnWaterIntakeUpdatedListener, FoodInputDialogFragment.OnMealUpdatedListener {
    
    private lateinit var dateTextView: TextView
    private lateinit var currentWeightTextView: TextView
    private lateinit var targetWeightTextView: TextView
    private lateinit var workoutStatusTextView: TextView
    private lateinit var startWorkoutButton: TextView
    private lateinit var waterButton: Button
    private lateinit var mealButton: Button
    
    // Water intake views
    private lateinit var waterProgressBar: ProgressBar
    private lateinit var waterStatusTextView: TextView
    
    // Nutrition views
    private lateinit var caloriesProgressBar: ProgressBar
    private lateinit var caloriesStatusTextView: TextView
    private lateinit var proteinProgressBar: ProgressBar
    private lateinit var proteinStatusTextView: TextView
    private lateinit var carbsProgressBar: ProgressBar
    private lateinit var carbsStatusTextView: TextView
    private lateinit var fatProgressBar: ProgressBar
    private lateinit var fatStatusTextView: TextView
    
    // View today's meals link
    private lateinit var viewTodaysMealsTextView: TextView
    
    private lateinit var mealDataManager: MealDataManager
    private lateinit var workoutDataManager: WorkoutDataManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize data managers
        mealDataManager = MealDataManager(requireContext())
        workoutDataManager = WorkoutDataManager(requireContext())
        
        // Initialize views
        initializeViews(view)
        
        // Set up button click listeners
        setupButtonListeners()
        
        // Load and display current data
        loadDashboardData()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when fragment becomes visible
        loadDashboardData()
    }
    
    private fun initializeViews(view: View) {
        // Date and weight views
        dateTextView = view.findViewById(R.id.textView5)
        currentWeightTextView = view.findViewById(R.id.textView10)
        targetWeightTextView = view.findViewById(R.id.textView6)
        
        // Workout views
        workoutStatusTextView = view.findViewById(R.id.textView11)
        startWorkoutButton = view.findViewById(R.id.button)
        
        // Action buttons
        waterButton = view.findViewById(R.id.button2)
        mealButton = view.findViewById(R.id.button3)
        
        // Water intake views
        waterProgressBar = view.findViewById(R.id.progressBar)
        waterStatusTextView = view.findViewById(R.id.textView16)
        
        // Nutrition views
        caloriesProgressBar = view.findViewById(R.id.progressBa4)
        caloriesStatusTextView = view.findViewById(R.id.textView1654)
        proteinProgressBar = view.findViewById(R.id.progressBaver)
        proteinStatusTextView = view.findViewById(R.id.textView18756)
        carbsProgressBar = view.findViewById(R.id.progressBa2r)
        carbsStatusTextView = view.findViewById(R.id.textView1986)
        fatProgressBar = view.findViewById(R.id.progressBa65r)
        fatStatusTextView = view.findViewById(R.id.textView136)
        
        // View today's meals link
        viewTodaysMealsTextView = view.findViewById(R.id.textView14)
    }
    
    private fun setupButtonListeners() {
        waterButton.setOnClickListener {
            val waterDialog = WaterIntakeDialogFragment()
            waterDialog.setOnWaterIntakeUpdatedListener(this)
            waterDialog.show(childFragmentManager, "WaterIntakeDialog")
        }
        
        mealButton.setOnClickListener {
            val mealDialog = FoodInputDialogFragment()
            mealDialog.setOnMealUpdatedListener(this)
            mealDialog.show(childFragmentManager, "FoodInputDialog")
        }
        
        startWorkoutButton.setOnClickListener {
            // Navigate to workout tab
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.binding.bottomNavigationView2.selectedItemId = R.id.nav_workout
            }
        }
        
        // Set up click listener for "View Todays Meals" text
        viewTodaysMealsTextView.setOnClickListener {
            // Navigate to Insights tab
            (activity as? MainActivity)?.let { mainActivity ->
                mainActivity.binding.bottomNavigationView2.selectedItemId = R.id.nav_insights
            }
        }
    }
    
    private fun loadDashboardData() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // Update date
                updateDate()
                
                // Update weight information
                updateWeightInfo()
                
                // Update workout status
                updateWorkoutStatus()
                
                // Update water intake
                updateWaterIntake()
                
                // Update nutrition data
                updateNutritionData()
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun updateDate() {
        val today = LocalDate.now()
        val dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        val formattedDate = "${today.dayOfMonth}${getOrdinalSuffix(today.dayOfMonth)} ${today.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())} ${today.year}"
        dateTextView.text = formattedDate
    }
    
    private fun getOrdinalSuffix(day: Int): String {
        return when {
            day in 11..13 -> "th"
            day % 10 == 1 -> "st"
            day % 10 == 2 -> "nd"
            day % 10 == 3 -> "rd"
            else -> "th"
        }
    }
    
    private suspend fun updateWeightInfo() {
        withContext(Dispatchers.IO) {
            try {
                val db = DatabaseManager.getDatabase(requireContext())
                val profile = db.profileDao().get()
                
                withContext(Dispatchers.Main) {
                    currentWeightTextView.text = "${profile?.weightKg?.toInt() ?: 0} Kg"
                    targetWeightTextView.text = "${profile?.targetWeightKg?.toInt() ?: 70} Kg"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    currentWeightTextView.text = "0 Kg"
                    targetWeightTextView.text = "70 Kg"
                }
            }
        }
    }
    
    private suspend fun updateWorkoutStatus() {
        withContext(Dispatchers.IO) {
            try {
                val todayWorkouts = workoutDataManager.getTodaysWorkouts()
                val hasWorkouts = todayWorkouts.isNotEmpty()
                val isRestDay = todayWorkouts.any { it.name == "Rest Day" }
                val completedCount = todayWorkouts.count { it.isCompleted }
                
                withContext(Dispatchers.Main) {
                    if (isRestDay) {
                        workoutStatusTextView.text = "Today is a rest day - take time to recover!"
                        startWorkoutButton.visibility = View.GONE
                    } else if (hasWorkouts) {
                        workoutStatusTextView.text = "You have ${todayWorkouts.size} workout${if (todayWorkouts.size > 1) "s" else ""} today ($completedCount completed)"
                        startWorkoutButton.visibility = View.VISIBLE
                    } else {
                        workoutStatusTextView.text = "No workouts scheduled for today"
                        startWorkoutButton.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    workoutStatusTextView.text = "No workouts scheduled for today"
                    startWorkoutButton.visibility = View.GONE
                }
            }
        }
    }
    
    private suspend fun updateWaterIntake() {
        withContext(Dispatchers.IO) {
            try {
                val db = DatabaseManager.getDatabase(requireContext())
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val consumedMl = db.waterIntakeDao().getTotalByDate(today)
                val targetMl = 2500 // Default target
                val remainingMl = maxOf(0, targetMl - consumedMl)
                val progress = if (targetMl > 0) (consumedMl * 100 / targetMl) else 0
                
                withContext(Dispatchers.Main) {
                    waterProgressBar.progress = progress
                    waterStatusTextView.text = "Target ${targetMl/1000.0}L    Consumed ${consumedMl/1000.0}L    ${remainingMl/1000.0}L left"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    waterProgressBar.progress = 0
                    waterStatusTextView.text = "Target 2.5L    Consumed 0L    2.5L left"
                }
            }
        }
    }
    
    private suspend fun updateNutritionData() {
        withContext(Dispatchers.IO) {
            try {
                val nutrition = mealDataManager.getTodaysNutrition()
                
                // Default targets
                val targets = mapOf(
                    "calories" to 2500.0,
                    "protein" to 60.0,
                    "carbs" to 200.0,
                    "fat" to 60.0
                )
                
                withContext(Dispatchers.Main) {
                    // Update calories
                    val caloriesConsumed = nutrition["calories"] ?: 0.0
                    val caloriesTarget = targets["calories"] ?: 2500.0
                    val caloriesProgress = if (caloriesTarget > 0) (caloriesConsumed * 100 / caloriesTarget).toInt() else 0
                    caloriesProgressBar.progress = caloriesProgress
                    caloriesStatusTextView.text = "Target ${caloriesTarget.toInt()} Cal   Consumed ${caloriesConsumed.toInt()} Cal   ${(caloriesTarget - caloriesConsumed).toInt()} Cal left"
                    
                    // Update protein
                    val proteinConsumed = nutrition["protein"] ?: 0.0
                    val proteinTarget = targets["protein"] ?: 60.0
                    val proteinProgress = if (proteinTarget > 0) (proteinConsumed * 100 / proteinTarget).toInt() else 0
                    proteinProgressBar.progress = proteinProgress
                    proteinStatusTextView.text = "Target ${proteinTarget.toInt()}g   Consumed ${proteinConsumed.toInt()}g   ${(proteinTarget - proteinConsumed).toInt()}g left"
                    
                    // Update carbs
                    val carbsConsumed = nutrition["carbs"] ?: 0.0
                    val carbsTarget = targets["carbs"] ?: 200.0
                    val carbsProgress = if (carbsTarget > 0) (carbsConsumed * 100 / carbsTarget).toInt() else 0
                    carbsProgressBar.progress = carbsProgress
                    carbsStatusTextView.text = "Target ${carbsTarget.toInt()}g   Consumed ${carbsConsumed.toInt()}g   ${(carbsTarget - carbsConsumed).toInt()}g left"
                    
                    // Update fat
                    val fatConsumed = nutrition["fat"] ?: 0.0
                    val fatTarget = targets["fat"] ?: 60.0
                    val fatProgress = if (fatTarget > 0) (fatConsumed * 100 / fatTarget).toInt() else 0
                    fatProgressBar.progress = fatProgress
                    fatStatusTextView.text = "Target ${fatTarget.toInt()}g   Consumed ${fatConsumed.toInt()}g   ${(fatTarget - fatConsumed).toInt()}g left"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    // Set default values on error
                    caloriesProgressBar.progress = 0
                    caloriesStatusTextView.text = "Target 2500 Cal   Consumed 0 Cal   2500 Cal left"
                    proteinProgressBar.progress = 0
                    proteinStatusTextView.text = "Target 60g   Consumed 0g   60g left"
                    carbsProgressBar.progress = 0
                    carbsStatusTextView.text = "Target 200g   Consumed 0g   200g left"
                    fatProgressBar.progress = 0
                    fatStatusTextView.text = "Target 60g   Consumed 0g   60g left"
                }
            }
        }
    }
    
    // Callback methods for when data is updated
    override fun onWaterIntakeUpdated() {
        // Refresh water intake data when water is updated
        CoroutineScope(Dispatchers.Main).launch {
            updateWaterIntake()
        }
    }
    
    override fun onMealUpdated() {
        // Refresh nutrition data when meals are updated
        CoroutineScope(Dispatchers.Main).launch {
            updateNutritionData()
        }
    }
}