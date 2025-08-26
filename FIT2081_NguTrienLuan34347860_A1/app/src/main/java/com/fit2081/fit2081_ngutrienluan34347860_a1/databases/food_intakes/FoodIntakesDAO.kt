package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface FoodIntakesDAO {
    @Insert
    suspend fun insertAnswers(foodIntakes: FoodIntakes)

    @Query("SELECT * FROM foodintakes WHERE formID = :formID")
    suspend fun getAnswers(formID: String): FoodIntakes?

    @Update
    suspend fun updateAnswer(foodIntakes: FoodIntakes)
}