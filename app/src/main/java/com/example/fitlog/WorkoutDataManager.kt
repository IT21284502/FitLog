package com.example.fitlog

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fitlog.data.AppDatabase
import com.example.fitlog.data.RestDayEntity
import com.example.fitlog.data.WorkoutEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.util.concurrent.Executors

class WorkoutDataManager(private val context: Context) {
    
    private val db: AppDatabase by lazy {
        DatabaseManager.getDatabase(context)
    }
    
    private val executor = Executors.newSingleThreadExecutor()
    
    
    fun saveWorkouts(workoutsByDay: Map<String, List<CreateWorkoutPlanActivity.WorkoutData>>) {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    // Clear existing workouts
                    db.workoutDao().deleteAll()
                    
                    // Insert new workouts
                    workoutsByDay.forEach { (day, workouts) ->
                        val workoutEntities = workouts.map { workout ->
                            WorkoutEntity(
                                name = workout.name,
                                type = workout.type,
                                reps = workout.reps,
                                sets = workout.sets,
                                timeSec = workout.timeSec,
                                distance = workout.distance,
                                weight = workout.weight,
                                isCompleted = workout.isCompleted,
                                dayOfWeek = day
                            )
                        }
                        db.workoutDao().insertAll(workoutEntities)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun loadWorkouts(): Map<String, List<CreateWorkoutPlanActivity.WorkoutData>> {
        return try {
            runBlocking(Dispatchers.IO) {
                val workoutEntities = db.workoutDao().getAll()
                workoutEntities.groupBy { it.dayOfWeek }.mapValues { (_, entities) ->
                    entities.map { entity ->
                        CreateWorkoutPlanActivity.WorkoutData(
                            name = entity.name,
                            type = entity.type,
                            reps = entity.reps,
                            sets = entity.sets,
                            timeSec = entity.timeSec,
                            distance = entity.distance,
                            weight = entity.weight,
                            isCompleted = entity.isCompleted
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }
    
    fun saveRestDays(restDays: Set<String>) {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    // Clear existing rest days
                    db.restDayDao().deleteAll()
                    
                    // Insert new rest days
                    val restDayEntities = restDays.map { day ->
                        RestDayEntity(dayOfWeek = day)
                    }
                    db.restDayDao().insertAll(restDayEntities)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun loadRestDays(): Set<String> {
        return try {
            runBlocking(Dispatchers.IO) {
                db.restDayDao().getAllDayNames().toSet()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptySet()
        }
    }
    
    fun getTodaysWorkouts(): List<TodayWorkout> {
        val calendar = java.util.Calendar.getInstance()
        val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
        val dayName = getDayName(dayOfWeek)
        
        return try {
            runBlocking(Dispatchers.IO) {
                val workouts = db.workoutDao().getByDay(dayName)
                val restDays = db.restDayDao().getAllDayNames().toSet()
                
                if (restDays.contains(dayName)) {
                    listOf(TodayWorkout("Rest Day", "Rest", 0, 0, 0.0, 0.0, 0))
                } else {
                    workouts.map { workout ->
                        TodayWorkout(
                            name = workout.name,
                            type = workout.type,
                            sets = workout.sets,
                            reps = workout.reps,
                            weight = workout.weight,
                            distance = workout.distance,
                            timeSec = workout.timeSec,
                            isCompleted = workout.isCompleted
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    fun updateWorkoutCompletion(workoutName: String, dayOfWeek: String, isCompleted: Boolean) {
        executor.execute {
            try {
                runBlocking(Dispatchers.IO) {
                    db.workoutDao().updateCompletionStatusByName(workoutName, dayOfWeek, isCompleted)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun getDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            java.util.Calendar.SUNDAY -> "Sunday"
            java.util.Calendar.MONDAY -> "Monday"
            java.util.Calendar.TUESDAY -> "Tuesday"
            java.util.Calendar.WEDNESDAY -> "Wednesday"
            java.util.Calendar.THURSDAY -> "Thursday"
            java.util.Calendar.FRIDAY -> "Friday"
            java.util.Calendar.SATURDAY -> "Saturday"
            else -> "Unknown"
        }
    }
}
