package com.gamaangana.ui.maintenance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemMaintenanceBinding
import com.gamaangana.models.MaintenanceItem

class MaintenanceAdapter(
    private val onContribute: (MaintenanceItem, Int) -> Unit
) : ListAdapter<MaintenanceItem, MaintenanceAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMaintenanceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemMaintenanceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MaintenanceItem) {
            binding.tvItemName.text = item.itemName
            binding.tvFundProgress.text =
                "\u20B9${item.collectedFunds} / \u20B9${item.requiredFunds}"
            binding.progressBarItem.progress = item.progressPercent
            binding.tvPercent.text = "${item.progressPercent}%"

            if (item.isCompleted) {
                binding.tvStatus.text = "Completed"
                binding.btnContribute.isEnabled = false
            } else {
                binding.tvStatus.text = ""
                binding.btnContribute.isEnabled = true
            }

            binding.btnContribute.setOnClickListener {
                // Contribute a fixed amount of 100 per tap for demo
                // In a real app, show a dialog to let user enter amount
                onContribute(item, 100)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MaintenanceItem>() {
            override fun areItemsTheSame(oldItem: MaintenanceItem, newItem: MaintenanceItem) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: MaintenanceItem, newItem: MaintenanceItem) =
                oldItem == newItem
        }
    }
}
