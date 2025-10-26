package com.example.hikingobservation.ui.observation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hicklogger.data.entity.Observation
import com.example.hicklogger.databinding.ItemObservationBinding


class ObservationAdapter(
    private val onEdit: (Observation) -> Unit,
    private val onDelete: (Observation) -> Unit
) : ListAdapter<Observation, ObservationAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<Observation>() {
        override fun areItemsTheSame(oldItem: Observation, newItem: Observation) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Observation, newItem: Observation) = oldItem == newItem
    }

    inner class VH(private val binding: ItemObservationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Observation) {
            binding.tvObservation.text = item.observation
            binding.tvTime.text = item.time
            binding.tvComments.text = item.comments

            binding.btnEdit.setOnClickListener { onEdit(item) }
            binding.btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemObservationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }
}
