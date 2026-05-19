package com.gamaangana.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemHallBinding
import com.gamaangana.models.Hall

class HallAdapter(
    private val onBookClick: (Hall) -> Unit
) : ListAdapter<Hall, HallAdapter.HallViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HallViewHolder {
        val binding = ItemHallBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HallViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HallViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HallViewHolder(
        private val binding: ItemHallBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(hall: Hall) {
            binding.tvHallName.text = hall.name
            binding.tvHallLocation.text = hall.location
            binding.tvCapacity.text = "Capacity: ${hall.capacity}"
            binding.btnBook.setOnClickListener { onBookClick(hall) }
            binding.btnViewSchedule.setOnClickListener { onBookClick(hall) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Hall>() {
            override fun areItemsTheSame(oldItem: Hall, newItem: Hall) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Hall, newItem: Hall) =
                oldItem == newItem
        }
    }
}
