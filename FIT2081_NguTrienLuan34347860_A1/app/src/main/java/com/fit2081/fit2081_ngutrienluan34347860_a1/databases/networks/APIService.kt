package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.networks

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface APIService {

    @GET("api/fruit/{name}")
    suspend fun getInfo(@retrofit2.http.Path("name") fruitName: String): Response<ResponseModel>

    companion object {
        var BASE_URL = "https://www.fruityvice.com/"

        fun create(): APIService {
            val retrofit = Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build()
            return retrofit.create(APIService::class.java)
        }
    }
}