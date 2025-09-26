package com.example.fitlog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.DialogFragment
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Spinner
import android.widget.ArrayAdapter
import androidx.appcompat.widget.SearchView
import androidx.core.widget.doAfterTextChanged
import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

private data class FoodItem(val fdcId: Int, val description: String)
private data class PortionOption(val measureName: String, val gramWeight: Double)
private data class FoodNutrient(val nutrientId: Int, val amountPer100g: Double)
private data class NutrientMeta(val name: String, val unitName: String)

class FoodInputDialogFragment : DialogFragment() {

    interface OnMealUpdatedListener {
        fun onMealUpdated()
    }

    companion object {
        private const val ARG_MEAL_ENTRY = "meal_entry"
        
        fun newInstance(): FoodInputDialogFragment {
            return FoodInputDialogFragment()
        }
        
        fun newInstanceForEdit(mealEntry: MealEntry): FoodInputDialogFragment {
            return FoodInputDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_MEAL_ENTRY, mealEntry)
                }
            }
        }
    }

    private var isEditMode = false
    private var mealToEdit: MealEntry? = null
    private var onMealUpdatedListener: OnMealUpdatedListener? = null
    
    // Method to set the listener directly
    fun setOnMealUpdatedListener(listener: OnMealUpdatedListener?) {
        onMealUpdatedListener = listener
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Check if we're in edit mode
        mealToEdit = arguments?.getSerializable(ARG_MEAL_ENTRY) as? MealEntry
        isEditMode = mealToEdit != null
        
        return inflater.inflate(R.layout.food_input, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val searchView: SearchView = view.findViewById(R.id.searchView_food)
        val resultsContainer: LinearLayout = view.findViewById(R.id.linearLayout_output)
        val qtyInput: EditText = view.findViewById(R.id.editText_serving_value)
        val unitSpinner: Spinner = view.findViewById(R.id.spinner_serving_unit)
        val caloriesText: TextView = view.findViewById(R.id.textView_nutrition_val_1)
        val proteinText: TextView = view.findViewById(R.id.textView_nutrition_val_2)
        val fatText: TextView = view.findViewById(R.id.textView_nutrition_val_3)
        val carbsText: TextView = view.findViewById(R.id.textView_nutrition_val_4)
        val saveButton: Button = view.findViewById(R.id.button_save)
        
        // Update button text for edit mode
        if (isEditMode) {
            saveButton.text = "Update"
        }

        var selectedFoodId: Int? = null
        var currentNutrients: Map<Int, FoodNutrient> = emptyMap()

        fun parseCsvLine(line: String): List<String> {
            val result = ArrayList<String>()
            var sb = StringBuilder()
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                val c = line[i]
                if (c == '"') {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        sb.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                } else if (c == ',' && !inQuotes) {
                    result.add(sb.toString())
                    sb = StringBuilder()
                } else {
                    sb.append(c)
                }
                i++
            }
            result.add(sb.toString())
            return result
        }

        fun readLines(context: Context, resId: Int): List<List<String>> {
            val lines = ArrayList<List<String>>()
            try {
                context.resources.openRawResource(resId).use { input ->
                    BufferedReader(InputStreamReader(input)).use { reader ->
                        var line: String? = reader.readLine() // Skip header
                        line = reader.readLine()
                        while (line != null) {
                            if (line.isNotEmpty()) {
                                lines.add(parseCsvLine(line))
                            }
                            line = reader.readLine()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return lines
        }

        fun loadFoods(context: Context, max: Int = 5000): List<FoodItem> {
            val items = ArrayList<FoodItem>()
            val lines = readLines(context, R.raw.food)
            android.util.Log.d("FoodDialog", "Loaded ${lines.size} food lines from CSV")
            for (row in lines) {
                val id = row.getOrNull(0)?.toIntOrNull() ?: continue
                val desc = row.getOrNull(2) ?: continue
                items.add(FoodItem(id, desc))
                if (items.size >= max) break
            }
            android.util.Log.d("FoodDialog", "Created ${items.size} food items")
            return items
        }

        fun loadMeasureUnits(context: Context): Map<Int, String> {
            val map = HashMap<Int, String>()
            val lines = readLines(context, R.raw.measure_unit)
            for (row in lines) {
                val id = row.getOrNull(0)?.toIntOrNull() ?: continue
                val name = row.getOrNull(1) ?: continue
                map[id] = name
            }
            return map
        }

        // Simplified - no need for portions, just use grams

        fun loadNutrientMeta(context: Context): Map<Int, NutrientMeta> {
            val map = HashMap<Int, NutrientMeta>()
            val lines = readLines(context, R.raw.nutrient)
            for (row in lines) {
                val id = row.getOrNull(0)?.toIntOrNull() ?: continue
                val name = row.getOrNull(1) ?: continue
                val unitName = row.getOrNull(5) ?: "g"
                map[id] = NutrientMeta(name, unitName)
            }
            return map
        }

        fun loadFoodNutrients(context: Context, fdcId: Int): Map<Int, FoodNutrient> {
            val map = HashMap<Int, FoodNutrient>()
            val lines = readLines(context, R.raw.food_nutrient)
            android.util.Log.d("FoodDialog", "Searching for nutrients for food ID: $fdcId")
            for (row in lines) {
                val rowFdc = row.getOrNull(1)?.toIntOrNull() ?: continue
                if (rowFdc != fdcId) continue
                val nutrientId = row.getOrNull(2)?.toIntOrNull() ?: continue
                val amount = row.getOrNull(3)?.toDoubleOrNull() ?: continue
                map[nutrientId] = FoodNutrient(nutrientId, amount)
                android.util.Log.d("FoodDialog", "Found nutrient $nutrientId: $amount")
            }
            android.util.Log.d("FoodDialog", "Total nutrients found: ${map.size}")
            return map
        }

        val allFoods by lazy { loadFoods(requireContext()) }

        // Simplified - always use grams directly

        fun updateNutritionDisplay() {
            val qty = qtyInput.text?.toString()?.toDoubleOrNull() ?: 0.0
            val grams = qty // Direct grams input

            // Use nutrient_nbr instead of id
            val energyId = 208  // Energy (KCAL)
            val proteinId = 203 // Protein (G)
            val fatId = 204     // Total lipid (fat) (G)
            val carbsId = 205   // Carbohydrate, by difference (G)

            fun calc(nutrientId: Int): Double {
                val fn = currentNutrients[nutrientId] ?: return 0.0
                return fn.amountPer100g * grams / 100.0
            }

            val calories = calc(energyId).toInt()
            val protein = calc(proteinId)
            val fat = calc(fatId)
            val carbs = calc(carbsId)

            // Debug: Log nutrition calculations
            android.util.Log.d("FoodDialog", "Qty: ${grams}g")
            android.util.Log.d("FoodDialog", "Calories: $calories, Protein: $protein, Fat: $fat, Carbs: $carbs")

            // Force UI update
            caloriesText.text = "${calories}Kcal"
            proteinText.text = "${"%.1f".format(protein)}g"
            fatText.text = "${"%.1f".format(fat)}g"
            carbsText.text = "${"%.1f".format(carbs)}g"
            
            // Make sure the nutrition section is visible
            caloriesText.visibility = View.VISIBLE
            proteinText.visibility = View.VISIBLE
            fatText.visibility = View.VISIBLE
            carbsText.visibility = View.VISIBLE
            
            android.util.Log.d("FoodDialog", "Updated UI - Calories: ${caloriesText.text}, Protein: ${proteinText.text}")
        }

        // Pre-fill fields if in edit mode
        if (isEditMode && mealToEdit != null) {
            val meal = mealToEdit!!
            searchView.setQuery(meal.foodName, false)
            qtyInput.setText(meal.quantity.toInt().toString())
            
            // Find the food in our list and simulate selection
            val foodItem = allFoods.find { it.description.equals(meal.foodName, true) }
            if (foodItem != null) {
                selectedFoodId = foodItem.fdcId
                currentNutrients = loadFoodNutrients(requireContext(), foodItem.fdcId)
                
                // Set unit spinner to grams
                val options = listOf("g")
                unitSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, options)
                
                updateNutritionDisplay()
            }
        }

        fun showResults(results: List<FoodItem>) {
            resultsContainer.removeAllViews()
            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            results.take(25).forEach { item ->
                val tv = TextView(requireContext())
                tv.text = item.description
                tv.setPadding(16, 16, 16, 16)
                tv.layoutParams = lp
                tv.setOnClickListener {
                    selectedFoodId = item.fdcId
                    currentNutrients = loadFoodNutrients(requireContext(), item.fdcId)

                    // Debug: Log loaded data
                    android.util.Log.d("FoodDialog", "Selected food: ${item.description} (ID: ${item.fdcId})")
                    android.util.Log.d("FoodDialog", "Loaded ${currentNutrients.size} nutrients")

                    // Set unit spinner to only show grams
                    val options = listOf("g")
                    unitSpinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, options)

                    // Set default quantity to 100g
                    qtyInput.setText("100")
                    updateNutritionDisplay()
                }
                resultsContainer.addView(tv)
            }
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val q = query?.trim()?.lowercase().orEmpty()
                android.util.Log.d("FoodDialog", "Search submitted: '$q'")
                if (q.isNotEmpty()) {
                    val matched = allFoods.filter { it.description.lowercase().contains(q) }
                    android.util.Log.d("FoodDialog", "Found ${matched.size} matches")
                    showResults(matched)
                }
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                val q = newText?.trim()?.lowercase().orEmpty()
                if (q.length >= 2) {
                    val matched = allFoods.asSequence().filter { it.description.lowercase().contains(q) }.take(50).toList()
                    android.util.Log.d("FoodDialog", "Search changed: '$q' - Found ${matched.size} matches")
                    showResults(matched)
                } else {
                    resultsContainer.removeAllViews()
                }
                return true
            }
        })

        qtyInput.doAfterTextChanged { updateNutritionDisplay() }
        unitSpinner.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, position: Int, id: Long) {
                updateNutritionDisplay()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })

        view.findViewById<Button>(R.id.button_cancel)?.setOnClickListener {
            dismissAllowingStateLoss()
        }
        view.findViewById<Button>(R.id.button_save)?.setOnClickListener {
            // Save the meal if a food is selected
            if (selectedFoodId != null && currentNutrients.isNotEmpty()) {
                val qty = qtyInput.text?.toString()?.toDoubleOrNull() ?: 0.0
                if (qty > 0) {
                    val grams = qty
                    
                    // Use nutrient_nbr instead of id
                    val energyId = 208  // Energy (KCAL)
                    val proteinId = 203 // Protein (G)
                    val fatId = 204     // Total lipid (fat) (G)
                    val carbsId = 205   // Carbohydrate, by difference (G)
                    
                    fun calc(nutrientId: Int): Double {
                        val fn = currentNutrients[nutrientId] ?: return 0.0
                        return fn.amountPer100g * grams / 100.0
                    }
                    
                    val calories = calc(energyId)
                    val protein = calc(proteinId)
                    val fat = calc(fatId)
                    val carbs = calc(carbsId)
                    
                    // Get the food name from the selected food
                    val foodName = allFoods.find { it.fdcId == selectedFoodId }?.description ?: "Unknown Food"
                    
                    val mealManager = MealDataManager(requireContext())
                    
                    try {
                        if (isEditMode && mealToEdit != null) {
                            // Edit mode: use synchronous update for immediate UI refresh
                            mealManager.updateMealSync(
                                oldMealId = mealToEdit!!.id,
                                foodName = foodName,
                                quantity = grams,
                                calories = calories,
                                protein = protein,
                                fat = fat,
                                carbs = carbs,
                                date = mealToEdit!!.date
                            )
                            android.util.Log.d("FoodDialog", "Updated meal: $foodName - ${grams}g, ${calories.toInt()} cal")
                        } else {
                            // Add mode: create new meal
                            val today = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                            mealManager.addMeal(
                                foodName = foodName,
                                quantity = grams,
                                calories = calories,
                                protein = protein,
                                fat = fat,
                                carbs = carbs,
                                date = today
                            )
                            android.util.Log.d("FoodDialog", "Added meal: $foodName - ${grams}g, ${calories.toInt()} cal")
                        }
                        
                        // Notify parent activity that meal was updated
                        onMealUpdatedListener?.onMealUpdated()
                        
                        // Only dismiss dialog after successful save
                        dismissAllowingStateLoss()
                    } catch (e: Exception) {
                        android.util.Log.e("FoodDialog", "Error saving meal", e)
                        // Still dismiss dialog even if there's an error
                        dismissAllowingStateLoss()
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.5f)
        }
    }
}


