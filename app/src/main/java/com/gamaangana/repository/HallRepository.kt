package com.gamaangana.repository

import com.gamaangana.models.Hall
import com.gamaangana.network.RetrofitClient

// HallRepository is the single source of truth for hall data.
// ViewModels call this; they never call RetrofitClient directly.

class HallRepository {

    private val api = RetrofitClient.api

    suspend fun getAllHalls(): Result<List<Hall>> {
        return try {
            val response = api.getAllHalls()
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Failed to load halls"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHallById(id: Int): Result<Hall> {
        return try {
            val response = api.getHallById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Hall not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
