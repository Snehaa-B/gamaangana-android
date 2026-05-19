package com.gamaangana.models

import com.google.gson.annotations.SerializedName

data class Hall(
    val id: Int,
    val name: String,
    val location: String,
    val capacity: Int = 0,
    @SerializedName("_count") val count: HallCount? = null,
    val booking: List<Booking>? = null,
    val events: List<Event>? = null
)

data class HallCount(
    val booking: Int = 0
)

data class CreateHallRequest(
    val name: String,
    val location: String,
    val capacity: Int
)

data class AdminStats(
    val pendingCount: Int,
    val hallCount: Int
)

data class AvailabilityResponse(
    val date: String,
    val slots: List<TimeSlot>,
    val bookings: List<Booking>? = null
)

data class TimeSlot(
    val startTime: String,
    val endTime: String,
    val label: String,
    val status: String
)

data class AdminLoginRequest(
    val email: String,
    val password: String
)

data class AdminLoginResponse(
    val token: String,
    val role: String,
    val name: String,
    val email: String
)
