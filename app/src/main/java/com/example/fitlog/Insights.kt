package com.example.fitlog

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [Insights.newInstance] factory method to
 * create an instance of this fragment.
 */
class Insights : Fragment(), FoodInputDialogFragment.OnMealUpdatedListener {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    
    // Views for displaying meal data
    private lateinit var mealsContainer: LinearLayout
    private lateinit var emptyStateText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_insights, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize views
        mealsContainer = view.findViewById(R.id.linearLayout_meals)
        emptyStateText = view.findViewById(R.id.textView_empty_state)
        
        // Load today's meals
        loadTodaysMeals()
    }
    
    private fun loadTodaysMeals() {
        // Clear existing meals
        mealsContainer.removeAllViews()
        
        // Load meals from MealDataManager
        val mealManager = MealDataManager(requireContext())
        try {
            android.util.Log.d("Insights", "Starting to load today's meals")
            val todaysMeals = mealManager.getTodaysMeals()
            android.util.Log.d("Insights", "Loaded ${todaysMeals.size} meals")
            
            if (todaysMeals.isEmpty()) {
                android.util.Log.d("Insights", "No meals found, showing empty state")
                showEmptyState()
            } else {
                android.util.Log.d("Insights", "Meals found, hiding empty state and adding meal items")
                hideEmptyState()
                todaysMeals.forEach { meal ->
                    android.util.Log.d("Insights", "Adding meal item: ${meal.foodName}")
                    addMealItem(meal)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("Insights", "Error loading meals", e)
            showEmptyState()
        }
    }
    
    private fun addMealItem(meal: MealEntry) {
        val mealView = layoutInflater.inflate(R.layout.item_meal, mealsContainer, false)
        
        // Set meal data
        mealView.findViewById<TextView>(R.id.textView_food_name).text = meal.foodName
        mealView.findViewById<TextView>(R.id.textView_quantity).text = "${meal.quantity.toInt()}g"
        mealView.findViewById<TextView>(R.id.textView_calories).text = "${meal.calories.toInt()}Kcal"
        mealView.findViewById<TextView>(R.id.textView_protein).text = "${meal.protein.toInt()}g"
        mealView.findViewById<TextView>(R.id.textView_fat).text = "${meal.fat.toInt()}g"
        mealView.findViewById<TextView>(R.id.textView_carbs).text = "${meal.carbs.toInt()}g"
        
        // Set up delete button
        mealView.findViewById<Button>(R.id.button_delete).setOnClickListener {
            deleteMeal(meal, mealView)
        }
        
        // Set up edit button
        mealView.findViewById<Button>(R.id.button_edit).setOnClickListener {
            editMeal(meal)
        }
        
        mealsContainer.addView(mealView)
    }
    
    private fun deleteMeal(meal: MealEntry, mealView: View) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Meal")
            .setMessage("Are you sure you want to delete '${meal.foodName}'?")
            .setPositiveButton("Delete") { dialog, _ ->
                // Remove from data source
                val mealManager = MealDataManager(requireContext())
                mealManager.deleteMeal(meal.id, meal.date)
                
                // Remove from UI
                mealsContainer.removeView(mealView)
                
                // Show empty state if no meals left
                if (mealsContainer.childCount == 0) {
                    showEmptyState()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
    
    private fun editMeal(meal: MealEntry) {
        // Open the FoodInputDialogFragment with pre-filled data for editing
        val dialog = FoodInputDialogFragment.newInstanceForEdit(meal)
        dialog.setOnMealUpdatedListener(this) // Set this fragment as the listener
        dialog.show(parentFragmentManager, "EditMealDialog")
    }
    
    // Implementation of OnMealUpdatedListener
    override fun onMealUpdated() {
        // Refresh the meal list when a meal is updated
        loadTodaysMeals()
    }
    
    private fun showEmptyState() {
        emptyStateText.visibility = View.VISIBLE
        view?.findViewById<View>(R.id.scrollView_meals)?.visibility = View.GONE
    }
    
    private fun hideEmptyState() {
        emptyStateText.visibility = View.GONE
        view?.findViewById<View>(R.id.scrollView_meals)?.visibility = View.VISIBLE
    }
    
    // Override onResume to refresh data when returning from food dialog
    override fun onResume() {
        super.onResume()
        // Add a small delay to ensure the database operation is complete
        mealsContainer.post {
            loadTodaysMeals()
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment Insights.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            Insights().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}