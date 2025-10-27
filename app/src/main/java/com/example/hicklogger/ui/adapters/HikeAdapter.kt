package com.example.hicklogger.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.hicklogger.R
import com.example.hicklogger.data.entity.Hike
import java.text.DateFormat
import java.util.*

class HikeAdapter(
    private val onItemClick: (Hike) -> Unit,  // 🔹 For viewing/editing details
    private val onDelete: (Hike) -> Unit       // 🔹 For deleting hike
) : RecyclerView.Adapter<HikeAdapter.VH>() {

    private val items = mutableListOf<Hike>()

    // 🔹 Update the list of hikes
    @SuppressLint("NotifyDataSetChanged")
    fun submitList(list: List<Hike>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hike, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val hike = items[position]
        holder.bind(hike)

        // 🔹 Click item to open detail or edit
        holder.itemView.setOnClickListener {
            onItemClick(hike)
        }

        // 🔹 Delete button click
        holder.btnDelete.setOnClickListener {
            onDelete(hike)
        }
    }

    override fun getItemCount(): Int = items.size

    // 🔹 ViewHolder for each hike
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvLocation: TextView = itemView.findViewById(R.id.tvLocation)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvDifficulty: TextView = itemView.findViewById(R.id.tvDifficulty)
        private val tvLength: TextView = itemView.findViewById(R.id.tvLength)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)

        @SuppressLint("SetTextI18n")
        fun bind(hike: Hike) {
            tvName.text = hike.name
            tvLocation.text = "Location: ${hike.location}"
            tvDate.text = "Date: ${DateFormat.getDateInstance().format(Date(hike.dateMillis))}"
            tvDifficulty.text = "Difficulty: ${hike.difficulty}"
            tvLength.text = "Length: ${hike.lengthKm} km"
        }
    }
}
