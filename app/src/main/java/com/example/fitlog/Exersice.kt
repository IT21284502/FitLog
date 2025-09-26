package com.example.fitlog

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [Exersice.newInstance] factory method to
 * create an instance of this fragment.
 */
class Exersice : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    
    private lateinit var rvTodayWorkouts: RecyclerView
    private lateinit var tvTodayWorkout: TextView
    private lateinit var todayWorkoutAdapter: TodayWorkoutAdapter
    private val todayWorkouts = mutableListOf<TodayWorkout>()
    private lateinit var dataManager: WorkoutDataManager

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
        val view = inflater.inflate(R.layout.fragment_exersice, container, false)
        
        // Initialize views
        rvTodayWorkouts = view.findViewById(R.id.rvTodayWorkouts)
        tvTodayWorkout = view.findViewById(R.id.textView53)
        
        // Initialize data manager
        dataManager = WorkoutDataManager(requireContext())
        
        // Set up RecyclerView
        setupRecyclerView()
        
        // Set up the "My Workout Plan" button click listener
        val myWorkoutPlanButton = view.findViewById<Button>(R.id.button4)
        myWorkoutPlanButton.setOnClickListener {
            val intent = Intent(requireContext(), CreateWorkoutPlanActivity::class.java)
            startActivity(intent)
        }
        
        // Load today's workouts
        loadTodaysWorkouts()
        
        return view
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh workouts when returning from CreateWorkoutPlanActivity
        loadTodaysWorkouts()
    }
    
    private fun setupRecyclerView() {
        todayWorkoutAdapter = TodayWorkoutAdapter(todayWorkouts) { workout, isChecked ->
            // Only update completion status for actual workouts, not rest days
            if (workout.name != "Rest Day") {
                val calendar = Calendar.getInstance()
                val dayName = getDayName(calendar.get(Calendar.DAY_OF_WEEK))
                dataManager.updateWorkoutCompletion(workout.name, dayName, isChecked)
            }
        }
        rvTodayWorkouts.layoutManager = LinearLayoutManager(requireContext())
        rvTodayWorkouts.adapter = todayWorkoutAdapter
    }
    
    private fun loadTodaysWorkouts() {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayName = getDayName(dayOfWeek)
        
        // Update the "Today's Workout" text
        tvTodayWorkout.text = "Today's Workout ($dayName)"
        
        // Load actual workouts from data manager
        val actualWorkouts = dataManager.getTodaysWorkouts()
        todayWorkouts.clear()
        todayWorkouts.addAll(actualWorkouts)
        todayWorkoutAdapter.notifyDataSetChanged()
    }
    
    private fun getDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            Calendar.SUNDAY -> "Sunday"
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> "Unknown"
        }
    }
    

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment Exersice.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            Exersice().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}