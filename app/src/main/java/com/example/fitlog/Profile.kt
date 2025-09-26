package com.example.fitlog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.widget.ArrayAdapter
import com.example.fitlog.data.AppDatabase
import com.example.fitlog.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Profile : Fragment() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        db = DatabaseManager.getDatabase(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val weightEt: EditText = view.findViewById(R.id.editTextNumber2)
        val heightEt: EditText = view.findViewById(R.id.editTextNumber3)
        val ageEt: EditText = view.findViewById(R.id.editTextNumber4)
        val genderRadioGroup: RadioGroup = view.findViewById(R.id.radioGroupGender)
        val maleRb: RadioButton = view.findViewById(R.id.radioButton)
        val femaleRb: RadioButton = view.findViewById(R.id.radioButton2)
        val goalSpinner: Spinner = view.findViewById(R.id.spinner2)
        val activitySpinner: Spinner = view.findViewById(R.id.spinner3)
        val targetWeightEt: EditText = view.findViewById(R.id.editTextNumber5)

        val bmiLabel: TextView = view.findViewById(R.id.textView35)
        val bmiValue: TextView = view.findViewById(R.id.tvBmiValue)
        val bmiStatus: TextView = view.findViewById(R.id.tvBmiStatus)

        val caloriesVal: TextView = view.findViewById(R.id.textView46)
        val proteinVal: TextView = view.findViewById(R.id.textView47)
        val fatVal: TextView = view.findViewById(R.id.textView48)
        val carbsVal: TextView = view.findViewById(R.id.textView49)
        val waterVal: TextView = view.findViewById(R.id.textView50)

        val saveBtn: Button = view.findViewById(R.id.button8)

        // Set adapters for goal and activity spinners
        goalSpinner.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.goals, android.R.layout.simple_spinner_dropdown_item
        )
        activitySpinner.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.activity_levels, android.R.layout.simple_spinner_dropdown_item
        )

        // Load existing profile
        viewLifecycleOwner.lifecycleScope.launch {
            val profile = withContext(Dispatchers.IO) { db.profileDao().get() }
            profile?.let { p ->
                weightEt.setText(p.weightKg?.toString() ?: "")
                heightEt.setText(p.heightCm?.toString() ?: "")
                ageEt.setText(p.ageYears?.toString() ?: "")
                targetWeightEt.setText(p.targetWeightKg?.toString() ?: "")
                when (p.gender) {
                    "Male" -> maleRb.isChecked = true
                    "Female" -> femaleRb.isChecked = true
                }
                // Preselect spinners based on saved values
                p.goal?.let { goal ->
                    (0 until goalSpinner.count).firstOrNull { goalSpinner.getItemAtPosition(it) == goal }?.let { goalSpinner.setSelection(it) }
                }
                // For activity, we store as text in this simplified version
                // If needed, store an enum/int for better mapping
                // Not stored previously; leave default if null
                updateCalculatedFields(view)
            }
        }

        saveBtn.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                val gender = if (maleRb.isChecked) "Male" else if (femaleRb.isChecked) "Female" else null
                val profile = UserProfile(
                    id = 0,
                    gender = gender,
                    weightKg = weightEt.text.toString().toFloatOrNull(),
                    heightCm = heightEt.text.toString().toFloatOrNull(),
                    ageYears = ageEt.text.toString().toIntOrNull(),
                    goal = goalSpinner.selectedItem?.toString(),
                    targetWeightKg = targetWeightEt.text.toString().toFloatOrNull()
                )
                withContext(Dispatchers.IO) { db.profileDao().upsert(profile) }
                updateCalculatedFields(view)
            }
        }
    }

    private fun updateCalculatedFields(view: View) {
        val weightEt: EditText = view.findViewById(R.id.editTextNumber2)
        val heightEt: EditText = view.findViewById(R.id.editTextNumber3)
        val ageEt: EditText = view.findViewById(R.id.editTextNumber4)
        val genderRadioGroup: RadioGroup = view.findViewById(R.id.radioGroupGender)
        val maleRb: RadioButton = view.findViewById(R.id.radioButton)
        val femaleRb: RadioButton = view.findViewById(R.id.radioButton2)

        val bmiValue: TextView = view.findViewById(R.id.tvBmiValue)
        val bmiStatus: TextView = view.findViewById(R.id.tvBmiStatus)

        val caloriesVal: TextView = view.findViewById(R.id.textView46)
        val proteinVal: TextView = view.findViewById(R.id.textView47)
        val carbsVal: TextView = view.findViewById(R.id.textView49)
        val fatVal: TextView = view.findViewById(R.id.textView48)
        val waterVal: TextView = view.findViewById(R.id.textView50)

        val goalSpinner: Spinner = view.findViewById(R.id.spinner2)
        val activitySpinner: Spinner = view.findViewById(R.id.spinner3)

        val weight = weightEt.text.toString().toFloatOrNull()
        val heightCm = heightEt.text.toString().toFloatOrNull()
        val age = ageEt.text.toString().toIntOrNull()
        val heightM = heightCm?.div(100f)

        if (weight != null && heightM != null && heightM > 0f) {
            val bmi = weight / (heightM * heightM)
            bmiValue.text = String.format("%.1f", bmi)
            bmiStatus.text = when {
                bmi < 18.5 -> "(Under Weight)"
                bmi < 25.0 -> "(Normal)"
                bmi < 30.0 -> "(Overweight)"
                else -> "(Obese)"
            }
        } else {
            bmiValue.text = "--"
            bmiStatus.text = ""
        }

        // Mifflin-St Jeor BMR + activity factor from spinner, with goal adjustment
        if (weight != null && heightCm != null && age != null) {
            val bmr = if (maleRb.isChecked) {
                10f * weight + 6.25f * heightCm - 5f * age + 5f
            } else {
                10f * weight + 6.25f * heightCm - 5f * age - 161f
            }
            val activityFactor = when (activitySpinner.selectedItem?.toString()) {
                "Sedentary" -> 1.2f
                "Lightly active" -> 1.375f
                "Moderately active" -> 1.55f
                "Very active" -> 1.725f
                "Extremely active" -> 1.9f
                else -> 1.55f
            }
            var tdee = bmr * activityFactor

            when (goalSpinner.selectedItem?.toString()) {
                "Weight loss" -> tdee -= 300f
                "Weight gain" -> tdee += 300f
                else -> {}
            }
            caloriesVal.text = String.format("%.0f Kcal", tdee)

            // Macro splits (Protein 1.6 g/kg, Fat 25% calories, rest Carbs)
            val proteinG = weight * 1.6f
            val fatCalories = tdee * 0.25f
            val fatG = fatCalories / 9f
            val carbsG = (tdee - (proteinG * 4 + fatG * 9)) / 4f
            proteinVal.text = String.format("%.0fg", proteinG)
            carbsVal.text = String.format("%.0fg", carbsG)
            fatVal.text = String.format("%.0fg", fatG)
            waterVal.text = "2l"
        } else {
            caloriesVal.text = "--"
            proteinVal.text = "--"
            carbsVal.text = "--"
            fatVal.text = "--"
        }
    }
}