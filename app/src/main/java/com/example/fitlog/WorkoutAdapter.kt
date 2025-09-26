package com.example.fitlog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class WorkoutAdapter(
    private val workouts: MutableList<CreateWorkoutPlanActivity.WorkoutData>,
    private val isRestDay: Boolean = false,
    private val onEdit: (position: Int, workout: CreateWorkoutPlanActivity.WorkoutData) -> Unit = { _, _ -> },
    private val onDelete: (position: Int, workout: CreateWorkoutPlanActivity.WorkoutData) -> Unit = { _, _ -> }
) : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>() {

    class WorkoutViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView? = itemView.findViewById(R.id.tvName)
        val tvDetails: TextView? = itemView.findViewById(R.id.tvDetails)
        val btnEdit: Button? = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button? = itemView.findViewById(R.id.btnDelete)
        // Fallback when showing rest day (no buttons/text ids)
        val tvFallback1: TextView? = itemView.findViewById(android.R.id.text1)
        val tvFallback2: TextView? = itemView.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val layout = if (isRestDay) android.R.layout.simple_list_item_2 else R.layout.item_plan_workout
        val view = LayoutInflater.from(parent.context).inflate(layout, parent, false)
        return WorkoutViewHolder(view)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        if (isRestDay) {
            holder.tvFallback1?.text = "Rest Day"
            holder.tvFallback2?.text = "No workouts scheduled for this day"
            return
        }

        val workout = workouts[position]
        holder.tvName?.text = workout.name
        holder.tvDetails?.text = buildString {
            append("Type: ${workout.type}")
            if (workout.sets > 0) append(" • ${workout.sets} sets")
            if (workout.reps > 0) append(" • ${workout.reps} reps")
            if (workout.weight > 0) append(" • ${workout.weight}kg")
            if (workout.distance > 0) append(" • ${workout.distance}km")
            if (workout.timeSec > 0) append(" • ${workout.timeSec}s")
        }

        holder.btnEdit?.setOnClickListener { onEdit(position, workout) }
        holder.btnDelete?.setOnClickListener { onDelete(position, workout) }
    }

    override fun getItemCount(): Int = if (isRestDay) 1 else workouts.size

    fun addWorkout(workout: CreateWorkoutPlanActivity.WorkoutData) {
        workouts.add(workout)
        notifyItemInserted(workouts.size - 1)
    }

    fun updateAt(position: Int, workout: CreateWorkoutPlanActivity.WorkoutData) {
        workouts[position] = workout
        notifyItemChanged(position)
    }

    fun removeAt(position: Int) {
        workouts.removeAt(position)
        notifyItemRemoved(position)
    }

    fun getWorkouts(): List<CreateWorkoutPlanActivity.WorkoutData> = workouts.toList()
}
