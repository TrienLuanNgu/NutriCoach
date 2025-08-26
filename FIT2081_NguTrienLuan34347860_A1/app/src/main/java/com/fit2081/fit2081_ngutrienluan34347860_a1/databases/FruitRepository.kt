package com.fit2081.fit2081_ngutrienluan34347860_a1.databases

import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.networks.APIService
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.networks.ResponseModel

class FruitRepository() {
    private val apiService = APIService.create()

    suspend fun getInfo(base: String): ResponseModel? {
        return apiService.getInfo(base).body()
    }
}