package com.gamaangana.util

import com.gamaangana.models.Booking
import java.text.SimpleDateFormat
import java.util.Locale

object BookingDisplayUtil {

    private val isoParser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
    private val dateDisplay = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())

    fun formatBookingDate(iso: String): String {
        return try {
            val parsed = isoParser.parse(iso) ?: return iso.substringBefore("T")
            dateDisplay.format(parsed)
        } catch (_: Exception) {
            iso.substringBefore("T")
        }
    }

    fun parseTimeSlot(purpose: String): String {
        val match = Regex("^\\[([^\\]]+)\\]").find(purpose.trim())
        return match?.groupValues?.get(1)?.trim() ?: "Time not specified"
    }

    fun parsePurposeWithoutSlot(purpose: String): String {
        return purpose
            .replace(Regex("^\\[[^\\]]+\\]\\s*"), "")
            .replace(Regex("\\s*\\(by [^)]+\\)\\s*$"), "")
            .trim()
            .ifEmpty { "—" }
    }

    fun displayUserName(booking: Booking): String {
        booking.user?.name?.let { if (it.isNotBlank()) return it }
        val match = Regex("\\(by ([^)]+)\\)").find(booking.purpose)
        return match?.groupValues?.get(1)?.trim() ?: "User #${booking.userId}"
    }

    fun displayUserEmail(booking: Booking): String =
        booking.user?.email ?: "—"
}
