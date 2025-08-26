package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.Patient


@Entity(tableName = "nutricoachtips",
    foreignKeys = [
        ForeignKey(
            entity = Patient::class,
            parentColumns = ["patientID"],
            childColumns = ["formID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("formID")])
data class NutriCoachTips (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val formID: String,
    val tip: String,

)