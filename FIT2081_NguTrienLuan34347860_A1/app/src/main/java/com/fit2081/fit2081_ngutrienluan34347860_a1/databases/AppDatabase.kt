package com.fit2081.fit2081_ngutrienluan34347860_a1.databases

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.Patient
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientDAO
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakes
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakesDAO
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTips
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTipsDAO

@Database(
    entities = [Patient::class, FoodIntakes::class, NutriCoachTips::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDAO(): PatientDAO
    abstract fun foodIntakesDAO(): FoodIntakesDAO
    abstract fun nutriCoachTipsDAO(): NutriCoachTipsDAO

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).build().also { Instance = it }
            }
        }
    }
}