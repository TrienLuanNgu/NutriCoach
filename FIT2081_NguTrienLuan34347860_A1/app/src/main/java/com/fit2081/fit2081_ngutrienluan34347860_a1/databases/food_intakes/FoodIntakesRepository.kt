package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes

import android.content.Context
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AppDatabase

class FoodIntakesRepository {
    var foodIntakesDAO: FoodIntakesDAO

    constructor(context: Context) {
        foodIntakesDAO = AppDatabase.getDatabase(context).foodIntakesDAO()
    }

    suspend fun insertAnswers(answers: FoodIntakes) {
        foodIntakesDAO.insertAnswers(answers)
    }

    suspend fun getAnswers(formID: String): FoodIntakes? {
        return foodIntakesDAO.getAnswers(formID)
    }

    suspend fun updateAnswer(answers: FoodIntakes) {
        foodIntakesDAO.updateAnswer(answers)
    }
}