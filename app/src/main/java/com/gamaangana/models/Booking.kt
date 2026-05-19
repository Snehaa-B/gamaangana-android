package com.gamaangana.models

data class Booking(
    val id: Int,
    val userId: Int,
    val hallId: Int,
    val purpose: String,
    val bookingDate: String,
    val status: String,         // PENDING | APPROVED | REJECTED
    val hall: Hall? = null,
    val user: User? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class CreateBookingRequest(
    val hallId: Int,
    val purpose: String,
    val bookingDate: String     // ISO 8601 format: "2025-08-15T00:00:00.000Z"
)

data class UpdateStatusRequest(
    val status: String,
    val eventTitle: String? = null,
    val eventDescription: String? = null
)
