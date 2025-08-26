package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PatientViewModel(private val context: Context) : ViewModel() {

    private val patientRepository: PatientRepository = PatientRepository(context)
    val allPatients: StateFlow<List<Patient>> = patientRepository
        .getAllPatients().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _patient = MutableStateFlow<Patient?>(null)
    val patient: StateFlow<Patient?> = _patient

    fun insertPatient(patient: Patient) = viewModelScope.launch {
        patientRepository.insertPatient(patient)
    }

    fun getPatientById(patientId: String) = viewModelScope.launch {

        val patient = patientRepository.getPatientById(patientId)
        _patient.value = patient
    }

    fun getAllPatient() = viewModelScope.launch {
        patientRepository.getAllPatients()
    }

    /**
     * Load patient data from CSV on first launch only.
     */
    fun loadPatientsFromCsvOnce(fileName: String) = viewModelScope.launch {
        val sharedPref = context.getSharedPreferences("init", Context.MODE_PRIVATE)
        val alreadyLoaded = sharedPref.getBoolean("data_loaded", false)

        if (!alreadyLoaded) {
            try {
                val inputStream = context.assets.open(fileName)
                val reader = inputStream.bufferedReader()
                val lines = reader.readLines()

                if (lines.isNotEmpty()) {
                    val header = lines.first().split(",")

                    val maleKeys = listOf(
                        "HEIFAtotalscoreMale", "DiscretionaryHEIFAscoreMale", "VegetablesHEIFAscoreMale",
                        "FruitHEIFAscoreMale", "GrainsandcerealsHEIFAscoreMale", "WholegrainsHEIFAscoreMale",
                        "MeatandalternativesHEIFAscoreMale", "DairyandalternativesHEIFAscoreMale",
                        "SodiumHEIFAscoreMale", "AlcoholHEIFAscoreMale", "WaterHEIFAscoreMale",
                        "SugarHEIFAscoreMale", "SaturatedFatHEIFAscoreMale", "UnsaturatedFatHEIFAscoreMale"
                    )

                    val femaleKeys = listOf(
                        "HEIFAtotalscoreFemale", "DiscretionaryHEIFAscoreFemale", "VegetablesHEIFAscoreFemale",
                        "FruitHEIFAscoreFemale", "GrainsandcerealsHEIFAscoreFemale", "WholegrainsHEIFAscoreFemale",
                        "MeatandalternativesHEIFAscoreFemale", "DairyandalternativesHEIFAscoreFemale",
                        "SodiumHEIFAscoreFemale", "AlcoholHEIFAscoreFemale", "WaterHEIFAscoreFemale",
                        "SugarHEIFAscoreFemale", "SaturatedFatHEIFAscoreFemale", "UnsaturatedFatHEIFAscoreFemale"
                    )

                    val dataLines = lines.drop(1) // Skip header

                    for (line in dataLines) {
                        val tokens = line.split(",")

                        try {
                            val row = header.zip(tokens).toMap()
                            val phone = row["PhoneNumber"] ?: continue
                            val userId = row["User_ID"] ?: continue
                            val sex = row["Sex"] ?: continue

                            val keysToUse = if (sex == "Male") maleKeys else femaleKeys

                            val scoreList = keysToUse.mapNotNull { key ->
                                row[key]?.takeIf { it.isNotBlank() }
                            }

                            val patient = Patient(
                                patientID = userId,
                                patientPhoneNo = phone,
                                patientName = "",
                                patientSex = sex,
                                patientScore = scoreList,
                                patientPassword = ""
                            )

                            insertPatient(patient)

                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    sharedPref.edit().putBoolean("data_loaded", true).apply()
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun isFruitScorePerfect(userId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val patient = patientRepository.getPatientById(userId) // This must be a suspend function
            val fruitScore = patient?.patientScore?.getOrNull(3)?.toDoubleOrNull()
            if (fruitScore != null) {
                onResult(fruitScore >= 10)
            }
        }
    }

    fun checkUserCredentials(userId: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {

            val user = patientRepository.getUserByCredentials(userId, password)
            val isValid = user != null && user.patientPassword.isNotBlank() && user.patientPassword == password
            onResult(isValid)
        }
    }

    fun updatePassword(userId: String, newPassword: String) = viewModelScope.launch {
        patientRepository.updatePassword(userId, newPassword)
    }



    fun validateAndRegister(
        userId: String,
        phoneNo: String,
        password: String,
        name: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val patient = patientRepository.getPatientById(userId)
                if (patient != null && patient.patientPhoneNo == phoneNo && patient.patientPassword.isBlank()) {
                    val updatedPatient = patient.copy(
                        patientPassword = password,
                        patientName = name
                    )
                    patientRepository.insertPatient(updatedPatient) // Reinsert updated patient
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    class PatientViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PatientViewModel(context) as T
    }
}