package com.gamaangana.ui.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemHallBookingBinding
import com.gamaangana.models.Booking
import com.gamaangana.util.BookingDisplayUtil

class AdminHallBookingAdapter(
    private var bookings: List<Booking> = emptyList()
) : RecyclerView.Adapter<AdminHallBookingAdapter.ViewHolder>() {

    fun submitList(newBookings: List<Booking>) {
        bookings = newBookings
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHallBookingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(bookings[position])
    }

    override fun getItemCount(): Int = bookings.size

    inner class ViewHolder(private val binding: ItemHallBookingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) {
            binding.tvUserName.text = BookingDisplayUtil.displayUserName(booking)
            binding.tvUserEmail.text = BookingDisplayUtil.displayUserEmail(booking)
            binding.tvDate.text = "Date: ${BookingDisplayUtil.formatBookingDate(booking.bookingDate)}"
            binding.tvTimeSlot.text = "Time: ${BookingDisplayUtil.parseTimeSlot(booking.purpose)}"
            binding.tvPurpose.text = BookingDisplayUtil.parsePurposeWithoutSlot(booking.purpose)
            binding.tvStatus.text = booking.status

            val statusColor = when (booking.status) {
                "APPROVED" -> Color.parseColor("#2E7D32")
                "REJECTED" -> Color.parseColor("#C62828")
                else -> Color.parseColor("#B37700")
            }
            binding.tvStatus.setTextColor(statusColor)
        }
    }
}
