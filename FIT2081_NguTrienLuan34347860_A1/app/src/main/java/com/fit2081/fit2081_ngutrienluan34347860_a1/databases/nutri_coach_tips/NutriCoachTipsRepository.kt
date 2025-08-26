package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips

import android.content.Context
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AppDatabase

class NutriCoachTipsRepository {
    var nutriCoachTipsDAO: NutriCoachTipsDAO

    constructor(context: Context) {
        nutriCoachTipsDAO = AppDatabase.getDatabase(context).nutriCoachTipsDAO()
    }

    suspend fun insertTip(tips: NutriCoachTips) {
        nutriCoachTipsDAO.insertTip(tips)
    }

    suspend fun getTips(formID: String): List<NutriCoachTips> {
        return nutriCoachTipsDAO.getTips(formID)
    }
}