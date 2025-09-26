package com.example.fitlog.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 0,
    @ColumnInfo(name = "gender") val gender: String?,
    @ColumnInfo(name = "weight_kg") val weightKg: Float?,
    @ColumnInfo(name = "height_cm") val heightCm: Float?,
    @ColumnInfo(name = "age_years") val ageYears: Int?,
    @ColumnInfo(name = "goal") val goal: String?,
    @ColumnInfo(name = "target_weight_kg") val targetWeightKg: Float?
)

@Entity(tableName = "water_intake")
data class WaterIntake(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "amount_ml") val amountMl: Int,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_entry")
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "food_name") val foodName: String,
    @ColumnInfo(name = "quantity") val quantity: Double,
    @ColumnInfo(name = "calories") val calories: Double,
    @ColumnInfo(name = "protein") val protein: Double,
    @ColumnInfo(name = "fat") val fat: Double,
    @ColumnInfo(name = "carbs") val carbs: Double,
    @ColumnInfo(name = "date") val date: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_plan")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "reps") val reps: Int,
    @ColumnInfo(name = "sets") val sets: Int,
    @ColumnInfo(name = "time_sec") val timeSec: Int,
    @ColumnInfo(name = "distance") val distance: Double,
    @ColumnInfo(name = "weight") val weight: Double,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean = false,
    @ColumnInfo(name = "day_of_week") val dayOfWeek: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "rest_days")
data class RestDayEntity(
    @PrimaryKey @ColumnInfo(name = "day_of_week") val dayOfWeek: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 0")
    suspend fun get(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfile)
}

@Dao
interface WaterIntakeDao {
    @Query("SELECT * FROM water_intake WHERE date = :date")
    suspend fun getByDate(date: String): List<WaterIntake>
    
    @Query("SELECT COALESCE(SUM(amount_ml), 0) FROM water_intake WHERE date = :date")
    suspend fun getTotalByDate(date: String): Int
    
    @Insert
    suspend fun insert(waterIntake: WaterIntake)
    
    @Query("DELETE FROM water_intake WHERE date = :date")
    suspend fun deleteByDate(date: String)
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_entry WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getByDate(date: String): List<MealEntryEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meal: MealEntryEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(meals: List<MealEntryEntity>)
    
    @Query("DELETE FROM meal_entry WHERE id = :mealId")
    suspend fun deleteById(mealId: Long)
    
    @Query("DELETE FROM meal_entry WHERE date = :date")
    suspend fun deleteByDate(date: String)
    
    @Query("DELETE FROM meal_entry")
    suspend fun deleteAll()
    
    @Query("SELECT COALESCE(SUM(calories), 0) FROM meal_entry WHERE date = :date")
    suspend fun getTotalCaloriesByDate(date: String): Double
    
    @Query("SELECT COALESCE(SUM(protein), 0) FROM meal_entry WHERE date = :date")
    suspend fun getTotalProteinByDate(date: String): Double
    
    @Query("SELECT COALESCE(SUM(fat), 0) FROM meal_entry WHERE date = :date")
    suspend fun getTotalFatByDate(date: String): Double
    
    @Query("SELECT COALESCE(SUM(carbs), 0) FROM meal_entry WHERE date = :date")
    suspend fun getTotalCarbsByDate(date: String): Double
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_plan WHERE day_of_week = :dayOfWeek ORDER BY timestamp ASC")
    suspend fun getByDay(dayOfWeek: String): List<WorkoutEntity>
    
    @Query("SELECT * FROM workout_plan ORDER BY day_of_week ASC, timestamp ASC")
    suspend fun getAll(): List<WorkoutEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(workouts: List<WorkoutEntity>)
    
    @Query("UPDATE workout_plan SET is_completed = :isCompleted WHERE id = :workoutId")
    suspend fun updateCompletionStatus(workoutId: Long, isCompleted: Boolean)
    
    @Query("UPDATE workout_plan SET is_completed = :isCompleted WHERE name = :workoutName AND day_of_week = :dayOfWeek")
    suspend fun updateCompletionStatusByName(workoutName: String, dayOfWeek: String, isCompleted: Boolean)
    
    @Query("DELETE FROM workout_plan WHERE id = :workoutId")
    suspend fun deleteById(workoutId: Long)
    
    @Query("DELETE FROM workout_plan WHERE day_of_week = :dayOfWeek")
    suspend fun deleteByDay(dayOfWeek: String)
    
    @Query("DELETE FROM workout_plan")
    suspend fun deleteAll()
}

@Dao
interface RestDayDao {
    @Query("SELECT * FROM rest_days")
    suspend fun getAll(): List<RestDayEntity>
    
    @Query("SELECT day_of_week FROM rest_days")
    suspend fun getAllDayNames(): List<String>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(restDay: RestDayEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(restDays: List<RestDayEntity>)
    
    @Query("DELETE FROM rest_days WHERE day_of_week = :dayOfWeek")
    suspend fun deleteByDay(dayOfWeek: String)
    
    @Query("DELETE FROM rest_days")
    suspend fun deleteAll()
}

@Database(entities = [UserProfile::class, WaterIntake::class, MealEntryEntity::class, WorkoutEntity::class, RestDayEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): UserProfileDao
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun mealDao(): MealDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun restDayDao(): RestDayDao
}


