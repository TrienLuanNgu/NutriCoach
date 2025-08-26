package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.Patient

@Entity(
    tableName = "foodintakes",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["patientID"],
            childColumns = ["formID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("formID")]
)
data class FoodIntakes (
    @PrimaryKey val formID: String,
    val persona: String,
    val timeBiggestMeal: String,
    val timeSleep: String,
    val timeWakeUp: String,
    val foodCategories: List<String>

    )
