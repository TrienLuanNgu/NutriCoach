package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


@Dao
interface PatientDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatient(patient: Patient)

    @Query("SELECT * FROM patients WHERE patientID = :userID LIMIT 1")
    suspend fun getPatientById(userID: String): Patient?

    @Query("SELECT * FROM patients")
    fun getAllPatients(): Flow<List<Patient>>

    @Query("SELECT * FROM patients WHERE patientID = :id AND patientPassword = :password")
    suspend fun getUserByCredentials(id: String, password: String): Patient?

    @Query("UPDATE patients SET patientPassword = :newPassword WHERE patientID = :id")
    suspend fun updatePassword(id: String, newPassword: String)


}