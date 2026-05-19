package com.gamaangana.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemAdminBookingBinding
import com.gamaangana.models.Booking
import java.text.SimpleDateFormat
import java.util.Locale

class AdminBookingAdapter(
    private var bookings: List<Booking>,
    private val onApproveClick: (Booking) -> Unit,
    private val onRejectClick: (Booking) -> Unit
) : RecyclerView.Adapter<AdminBookingAdapter.ViewHolder>() {

    fun submitList(newBookings: List<Booking>) {
        bookings = newBookings
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val booking = bookings[position]
        holder.bind(booking)
    }

    override fun getItemCount(): Int = bookings.size

    inner class ViewHolder(private val binding: ItemAdminBookingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            // Safely parse name from purpose string or fallback. 
            // In a real app we'd get the user name from the booking.user relation.
            binding.tvHallName.text = booking.hall?.name ?: "Hall #${booking.hallId}"
            binding.tvUserName.text = com.gamaangana.util.BookingDisplayUtil.displayUserName(booking)
            binding.tvBookingDate.text =
                "Date: ${com.gamaangana.util.BookingDisplayUtil.formatBookingDate(booking.bookingDate)}"
            val slot = com.gamaangana.util.BookingDisplayUtil.parseTimeSlot(booking.purpose)
            val purpose = com.gamaangana.util.BookingDisplayUtil.parsePurposeWithoutSlot(booking.purpose)
            binding.tvBookingPurpose.text = "Time: $slot • $purpose"

            binding.btnApprove.setOnClickListener { onApproveClick(booking) }
            binding.btnReject.setOnClickListener { onRejectClick(booking) }
        }
    }
}
