package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface NutriCoachTipsDAO {
    @Insert
    suspend fun insertTip(tips: NutriCoachTips)

    @Query("SELECT * FROM nutricoachtips WHERE formID = :formID")
    suspend fun getTips(formID: String): List<NutriCoachTips>

}