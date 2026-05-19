package com.gamaangana.models

data class Event(
    val id: Int,
    val bookingId: Int,
    val hallId: Int,
    val title: String,
    val description: String,
    val event: String,          // eventDate in ISO format from backend
    val hall: Hall? = null,
    val createdAt: String,
    val updatedAt: String
)
