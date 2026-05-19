package com.gamaangana.ui.hall

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gamaangana.databinding.ItemTimeSlotBinding
import com.gamaangana.models.TimeSlot

class TimeSlotAdapter(
    private val onSelect: (TimeSlot) -> Unit
) : ListAdapter<TimeSlot, TimeSlotAdapter.VH>(Diff) {

    var selectedLabel: String? = null
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTimeSlotBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val b: ItemTimeSlotBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(slot: TimeSlot) {
            b.tvSlot.text = slot.label
            val free = slot.status == "FREE"
            b.tvStatus.text = if (free) "FREE" else "BOOKED"
            b.tvStatus.setTextColor(
                b.root.context.getColor(
                    if (free) com.gamaangana.R.color.color_success
                    else com.gamaangana.R.color.color_text_secondary
                )
            )
            val selected = slot.label == selectedLabel
            b.root.setCardBackgroundColor(
                Color.parseColor(if (selected) "#D8F3DC" else "#FFFFFF")
            )
            b.root.setOnClickListener { if (free) onSelect(slot) }
        }
    }

    object Diff : DiffUtil.ItemCallback<TimeSlot>() {
        override fun areItemsTheSame(a: TimeSlot, b: TimeSlot) = a.label == b.label
        override fun areContentsTheSame(a: TimeSlot, b: TimeSlot) = a == b
    }
}
