package com.gamaangana.repository

import com.gamaangana.models.AddFundsRequest
import com.gamaangana.models.MaintenanceItem
import com.gamaangana.models.MaintenanceListResponse
import com.gamaangana.models.MaintenanceStats
import com.gamaangana.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class MaintenanceRepository {

    private val api = RetrofitClient.api
    private val auth = FirebaseAuth.getInstance()

    private suspend fun getToken(): String {
        return "Bearer " + (auth.currentUser?.getIdToken(false)?.await()?.token
            ?: throw Exception("Not authenticated"))
    }

    suspend fun getItems(): Result<MaintenanceListResponse> {
        return try {
            val response = api.getMaintenanceItems()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to load maintenance items"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFunds(itemId: Int, amount: Int): Result<MaintenanceItem> {
        return try {
            val token = getToken()
            val response = api.addFunds(token, itemId, AddFundsRequest(amount))
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception(response.body()?.message ?: "Failed to add funds"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
