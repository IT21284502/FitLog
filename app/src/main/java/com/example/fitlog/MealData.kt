package com.example.fitlog

import java.io.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class MealEntry(
    val id: String = "",
    val foodName: String,
    val quantity: Double, // in grams
    val calories: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
) : Serializable
