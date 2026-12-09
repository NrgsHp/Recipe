package com.example.savora

import android.content.Context
import com.example.savora.data.MealRepository
import com.example.savora.data.local.AppDatabase
import com.example.savora.data.prefs.SettingsStore
import com.example.savora.data.remote.MealApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val api: MealApi = Retrofit.Builder()
        .baseUrl("https://www.themealdb.com/api/json/v1/1/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MealApi::class.java)

    private val database = AppDatabase.create(context)

    val settings = SettingsStore(context)
    val repository = MealRepository(api, database.favoriteDao())
}
