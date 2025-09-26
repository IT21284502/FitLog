package com.example.fitlog

import android.os.Bundle
import android.text.InputFilter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.WindowManager
import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fitlog.data.AppDatabase
import com.example.fitlog.data.WaterIntake
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WaterIntakeDialogFragment : DialogFragment() {

    private var consumedMl: Int = 0
    private var targetMl: Int = 2000
    private var originalConsumedMl: Int = 0 // Track original value from database
    private lateinit var db: AppDatabase
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    
    // Callback interface for notifying parent when water intake is updated
    interface OnWaterIntakeUpdatedListener {
        fun onWaterIntakeUpdated()
    }
    
    private var onWaterIntakeUpdatedListener: OnWaterIntakeUpdatedListener? = null
    
    // Method to set the listener directly
    fun setOnWaterIntakeUpdatedListener(listener: OnWaterIntakeUpdatedListener?) {
        onWaterIntakeUpdatedListener = listener
    }

    private fun todayKey(): String {
        val date = LocalDate.now()
        return date.format(dateFormatter)
    }

    private suspend fun loadConsumed() {
        consumedMl = withContext(Dispatchers.IO) {
            db.waterIntakeDao().getTotalByDate(todayKey())
        }
        originalConsumedMl = consumedMl // Store original value
    }

    private suspend fun saveWaterIntake(amountMl: Int) {
        withContext(Dispatchers.IO) {
            val waterIntake = WaterIntake(
                date = todayKey(),
                amountMl = amountMl
            )
            db.waterIntakeDao().insert(waterIntake)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = DatabaseManager.getDatabase(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.water_intake, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val consumedText: TextView = view.findViewById(R.id.textView4)
        val targetText: TextView = view.findViewById(R.id.textView9)
        val manualInput: EditText = view.findViewById(R.id.editTextNumber)

        // Enable manual entry
        manualInput.isEnabled = true
        manualInput.hint = "Add Manually (ml)"
        manualInput.filters = arrayOf(InputFilter.LengthFilter(6))

        fun clamp(value: Int): Int {
            return value.coerceIn(0, 50000)
        }

        fun updateTexts() {
            consumedText.text = "${consumedMl} ml"
            targetText.text = "${targetMl} ml"
        }

        fun adjust(delta: Int) {
            consumedMl = clamp(consumedMl + delta)
            updateTexts()
        }

        // Load initial data
        lifecycleScope.launch {
            loadConsumed()
            updateTexts()
        }

        // Minus buttons correspond to -250, -500, -1000
        view.findViewById<TextView>(R.id.button6).setOnClickListener { adjust(-250) }
        view.findViewById<TextView>(R.id.button10).setOnClickListener { adjust(-500) }
        view.findViewById<TextView>(R.id.button12).setOnClickListener { adjust(-1000) }

        // Plus buttons correspond to +250, +500, +1000
        view.findViewById<TextView>(R.id.button5).setOnClickListener { adjust(250) }
        view.findViewById<TextView>(R.id.button9).setOnClickListener { adjust(500) }
        view.findViewById<TextView>(R.id.button11).setOnClickListener { adjust(1000) }

        // Bottom buttons
        view.findViewById<Button>(R.id.button13).setOnClickListener {
            val text = manualInput.text?.toString()?.trim()
            if (!text.isNullOrEmpty()) {
                val value = text.toIntOrNull()
                if (value != null && value > 0) {
                    consumedMl = clamp(consumedMl + value)
                    manualInput.text?.clear()
                    updateTexts()
                }
            }
            
            // Calculate the difference between current and original value
            val difference = consumedMl - originalConsumedMl
            
            // Save the difference to database and close dialog
            if (difference != 0) {
                lifecycleScope.launch {
                    saveWaterIntake(difference)
                    // Notify parent that water intake was updated
                    onWaterIntakeUpdatedListener?.onWaterIntakeUpdated()
                    dismissAllowingStateLoss()
                }
            } else {
                dismissAllowingStateLoss()
            }
        }
        
        view.findViewById<Button>(R.id.button14).setOnClickListener { 
            // Cancel - ignore all changes and close dialog
            dismissAllowingStateLoss() 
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


