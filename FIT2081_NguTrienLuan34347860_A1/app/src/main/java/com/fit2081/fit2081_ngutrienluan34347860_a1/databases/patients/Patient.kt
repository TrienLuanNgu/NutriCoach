package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "patients")
data class Patient (
    @PrimaryKey val patientID:String,
    val patientPhoneNo: String,
    val patientName: String,
    val patientSex: String,
    val patientScore: List<String>,
    val patientPassword: String,
)