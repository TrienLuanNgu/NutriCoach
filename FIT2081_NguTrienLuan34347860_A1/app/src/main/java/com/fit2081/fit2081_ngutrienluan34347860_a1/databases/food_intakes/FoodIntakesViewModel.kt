package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class FoodIntakesViewModel(private val context:Context) : ViewModel() {
    private val foodIntakesRepository: FoodIntakesRepository = FoodIntakesRepository(context)

    private val _answers = mutableStateOf<FoodIntakes?>(null)
    val answers: State<FoodIntakes?> = _answers


    fun insertAnswers(answers: FoodIntakes) = viewModelScope.launch {
        foodIntakesRepository.insertAnswers(answers)
    }

    fun getAnswers(formID: String) = viewModelScope.launch {
        val res = foodIntakesRepository.getAnswers(formID)
        _answers.value = res
    }

    fun updateAnswers(answers: FoodIntakes) = viewModelScope.launch {
        foodIntakesRepository.updateAnswer(answers)
    }

    fun updateAnswers(answers: FoodIntakes, onComplete: (Boolean) -> Unit){
        viewModelScope.launch {
            try {
                val existing = foodIntakesRepository.foodIntakesDAO.getAnswers(answers.formID)
                if (existing != null) {
                    foodIntakesRepository.updateAnswer(answers)
                } else {
                    foodIntakesRepository.insertAnswers(answers)
                }
                onComplete(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(false)
            }
        }
    }

    fun loadAnswers(formId: String) {
        viewModelScope.launch {
            _answers.value = foodIntakesRepository.foodIntakesDAO.getAnswers(formId)
        }
    }

    class FoodIntakesViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FoodIntakesViewModel(context) as T
    }
}