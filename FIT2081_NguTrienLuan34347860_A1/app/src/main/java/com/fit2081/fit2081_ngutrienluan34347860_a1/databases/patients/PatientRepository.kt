package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients

import android.content.Context
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AppDatabase
import kotlinx.coroutines.flow.Flow

class PatientRepository {
    var patientDAO: PatientDAO

    constructor(context: Context) {
        patientDAO = AppDatabase.getDatabase(context).patientDAO()
    }

    suspend fun insertPatient(patient: Patient) {
        patientDAO.insertPatient(patient)
    }

    suspend fun getPatientById(patientId: String): Patient? {
        return patientDAO.getPatientById(patientId)
    }

    fun getAllPatients(): Flow<List<Patient>> {
        return patientDAO.getAllPatients()
    }

    suspend fun getUserByCredentials(id: String, password: String): Patient? {
        return patientDAO.getUserByCredentials(id, password)
    }

    suspend fun updatePassword(id: String, newPassword: String) {
        patientDAO.updatePassword(id, newPassword)
    }



}