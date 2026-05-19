package com.gamaangana.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemAdminHallBinding
import com.gamaangana.models.Hall

class AdminHallAdapter(
    private var halls: List<Hall> = emptyList(),
    private val onHallClick: (Hall) -> Unit
) : RecyclerView.Adapter<AdminHallAdapter.ViewHolder>() {

    fun submitList(newHalls: List<Hall>) {
        halls = newHalls
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminHallBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(halls[position])
    }

    override fun getItemCount(): Int = halls.size

    inner class ViewHolder(private val binding: ItemAdminHallBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hall: Hall) {
            binding.tvHallName.text = hall.name
            binding.tvLocation.text = hall.location
            binding.tvCapacity.text = "Capacity: ${hall.capacity}"
            val count = hall.count?.booking ?: 0
            binding.tvBookings.text = if (count == 1) "1 active booking" else "$count active bookings"

            binding.root.setOnClickListener { onHallClick(hall) }
        }
    }
}
