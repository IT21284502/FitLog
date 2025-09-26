package com.example.fitlog

import android.content.Context
import androidx.room.Room
import com.example.fitlog.data.AppDatabase
import com.example.fitlog.data.MealEntryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors

class MealDataManager(private val context: Context) {
    
    private val db: AppDatabase by lazy {
        DatabaseManager.getDatabase(context)
    }
    
    private val executor = Executors.newSingleThreadExecutor()
    
    fun addMeal(foodName: String, quantity: Double, calories: Double, protein: Double, fat: Double, carbs: Double, date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    android.util.Log.d("MealDataManager", "Adding meal: $foodName (Date: $date)")
                    val mealEntity = MealEntryEntity(
                        foodName = foodName,
                        quantity = quantity,
                        calories = calories,
                        protein = protein,
                        fat = fat,
                        carbs = carbs,
                        date = date
                    )
                    db.mealDao().insert(mealEntity)
                    android.util.Log.d("MealDataManager", "Successfully added meal to database")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun getTodaysMeals(): List<MealEntry> {
        return try {
            runBlocking(Dispatchers.IO) {
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val entities = db.mealDao().getByDate(today)
                android.util.Log.d("MealDataManager", "Loading meals for date: $today")
                android.util.Log.d("MealDataManager", "Found ${entities.size} meals in database")
                entities.forEach { entity ->
                    android.util.Log.d("MealDataManager", "Meal: ${entity.foodName} (ID: ${entity.id})")
                }
                entities.map { entity ->
                    MealEntry(
                        id = entity.id.toString(),
                        foodName = entity.foodName,
                        quantity = entity.quantity,
                        calories = entity.calories,
                        protein = entity.protein,
                        fat = entity.fat,
                        carbs = entity.carbs,
                        date = entity.date
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    fun deleteMeal(mealId: String, date: String) {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    android.util.Log.d("MealDataManager", "Deleting meal with ID: $mealId")
                    db.mealDao().deleteById(mealId.toLong())
                    android.util.Log.d("MealDataManager", "Successfully deleted meal from database")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun clearTodaysMeals() {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                    android.util.Log.d("MealDataManager", "Clearing all meals for date: $today")
                    db.mealDao().deleteByDate(today)
                    android.util.Log.d("MealDataManager", "Successfully cleared all meals for today")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun clearAllMeals() {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    android.util.Log.d("MealDataManager", "Clearing ALL meals from database")
                    db.mealDao().deleteAll()
                    android.util.Log.d("MealDataManager", "Successfully cleared all meals")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun getTodaysNutrition(): Map<String, Double> {
        return try {
            runBlocking(Dispatchers.IO) {
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                mapOf(
                    "calories" to db.mealDao().getTotalCaloriesByDate(today),
                    "protein" to db.mealDao().getTotalProteinByDate(today),
                    "fat" to db.mealDao().getTotalFatByDate(today),
                    "carbs" to db.mealDao().getTotalCarbsByDate(today)
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }
    
    // Synchronous version for immediate UI updates
    fun updateMealSync(oldMealId: String, foodName: String, quantity: Double, calories: Double, protein: Double, fat: Double, carbs: Double, date: String) {
        try {
            runBlocking(Dispatchers.IO) {
                // Delete old meal
                db.mealDao().deleteById(oldMealId.toLong())
                
                // Add new meal
                val mealEntity = MealEntryEntity(
                    foodName = foodName,
                    quantity = quantity,
                    calories = calories,
                    protein = protein,
                    fat = fat,
                    carbs = carbs,
                    date = date
                )
                db.mealDao().insert(mealEntity)
                android.util.Log.d("MealDataManager", "Synchronously updated meal: $foodName")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
