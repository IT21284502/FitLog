package com.example.fitlog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TodayWorkoutAdapter(
    private val workouts: MutableList<TodayWorkout>,
    private val onWorkoutChecked: (TodayWorkout, Boolean) -> Unit
) : RecyclerView.Adapter<TodayWorkoutAdapter.TodayWorkoutViewHolder>() {

    class TodayWorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWorkoutName: TextView = itemView.findViewById(R.id.tvWorkoutName)
        val tvWorkoutDetail: TextView = itemView.findViewById(R.id.tvWorkoutDetail)
        val cbDone: CheckBox = itemView.findViewById(R.id.cbDone)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodayWorkoutViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_workout_check, parent, false)
        return TodayWorkoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: TodayWorkoutViewHolder, position: Int) {
        val workout = workouts[position]
        
        holder.tvWorkoutName.text = workout.name
        holder.tvWorkoutDetail.text = workout.getWorkoutDetails()
        
        // Show checkbox only for actual workouts, hide for rest days
        val isRestDay = workout.name == "Rest Day"
        holder.cbDone.visibility = if (isRestDay) View.GONE else View.VISIBLE
        
        if (!isRestDay) {
            holder.cbDone.setOnCheckedChangeListener(null)
            holder.cbDone.isChecked = workout.isCompleted
            
            holder.cbDone.setOnCheckedChangeListener { _, isChecked ->
                workout.isCompleted = isChecked
                onWorkoutChecked(workout, isChecked)
            }
        }
    }

    override fun getItemCount(): Int = workouts.size

    fun updateWorkouts(newWorkouts: List<TodayWorkout>) {
        workouts.clear()
        workouts.addAll(newWorkouts)
        notifyDataSetChanged()
    }
}
