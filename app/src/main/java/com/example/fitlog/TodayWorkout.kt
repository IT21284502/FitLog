package com.example.fitlog

data class TodayWorkout(
    val name: String,
    val type: String,
    val sets: Int,
    val reps: Int,
    val weight: Double,
    val distance: Double,
    val timeSec: Int,
    var isCompleted: Boolean = false
) {
    fun getWorkoutDetails(): String {
        return buildString {
            if (sets > 0 && reps > 0) {
                append("$sets Sets • $reps Reps")
            }
            if (weight > 0) {
                if (isNotEmpty()) append(" • ")
                append("${weight}kg")
            }
            if (distance > 0) {
                if (isNotEmpty()) append(" • ")
                append("${distance}km")
            }
            if (timeSec > 0) {
                if (isNotEmpty()) append(" • ")
                append("${timeSec}s")
            }
        }
    }
}
