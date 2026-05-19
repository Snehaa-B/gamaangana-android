package com.gamaangana.repository

import com.gamaangana.models.Booking
import com.gamaangana.models.CreateBookingRequest
import com.gamaangana.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class BookingRepository {

    private val api = RetrofitClient.api
    private val auth = FirebaseAuth.getInstance()

    private suspend fun getToken(): String {
        val token = auth.currentUser?.getIdToken(false)?.await()?.token
            ?: throw Exception("Not authenticated. Please log in.")
        return "Bearer $token"
    }

    suspend fun getBookings(): Result<List<Booking>> {
        return try {
            val token = getToken()
            val response = api.getBookings(token)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(Exception(response.body()?.message ?: "Failed to load bookings"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createBooking(
        hallId: Int,
        purpose: String,
        bookingDate: String
    ): Result<Booking> {
        return try {
            val token = getToken()
            val response = api.createBooking(
                token,
                CreateBookingRequest(hallId, purpose, bookingDate)
            )
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                val msg = response.body()?.message
                    ?: if (response.code() == 409) "Hall is already booked for this date"
                    else "Booking failed"
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
