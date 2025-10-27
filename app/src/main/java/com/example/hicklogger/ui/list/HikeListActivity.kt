package com.example.hicklogger.ui.list

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hicklogger.R
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.ui.adapters.HikeAdapter
import com.example.hicklogger.ui.detail.HikeDetailActivity
import com.example.hicklogger.viewmodel.HikeViewModel

class HikeListActivity : AppCompatActivity() {

    private val viewModel: HikeViewModel by viewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HikeAdapter
    private lateinit var btnReset: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hike_list)

        recyclerView = findViewById(R.id.recyclerHikes)
        btnReset = findViewById(R.id.btnResetDatabase)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // ✅ Set up adapter with correct callbacks
        adapter = HikeAdapter(
            onItemClick = { hike -> openHikeDetail(hike) },
            onDelete = { hike ->
                viewModel.deleteHike(hike) // ✅ Delete single hike
                Toast.makeText(this, "Deleted: ${hike.name}", Toast.LENGTH_SHORT).show()
            }
        )

        recyclerView.adapter = adapter

        // Observe all hikes
        viewModel.allHikes.observe(this) { hikes ->
            adapter.submitList(hikes)
        }

        // ✅ Reset database (delete all hikes)
        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Database")
                .setMessage("Are you sure you want to delete all hikes?")
                .setPositiveButton("Yes") { _, _ ->
                    viewModel.deleteAllHikes()// ✅ or deleteAllHikes()
                    Toast.makeText(this, "All hikes deleted", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("No", null)
                .show()
        }
    }

    private fun openHikeDetail(hike: Hike) {
        val intent = Intent(this, HikeDetailActivity::class.java)
        intent.putExtra("HIKE_ID", hike.id)
        startActivity(intent)
    }
}
