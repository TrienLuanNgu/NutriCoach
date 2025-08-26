package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.networks

data class ResponseModel(
    val name: String = "",
    val id: Int = 0,
    val family: String = "",
    val order: String = "",
    val genus: String = "",
    val nutritions: Nutritions = Nutritions()
)

data class Nutritions(
    val calories: Float = 0f,
    val fat: Float = 0f,
    val sugar: Float = 0f,
    val carbohydrates: Float = 0f,
    val protein: Float = 0f
)