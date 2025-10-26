package com.example.hicklogger.ui.detail

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hicklogger.R
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.ui.list.ObservationListActivity
import com.example.hicklogger.viewmodel.HikeViewModel

class HikeDetailActivity : AppCompatActivity() {

    private val viewModel: HikeViewModel by viewModels()
    private var currentHike: Hike? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hike_detail)

        val etName = findViewById<EditText>(R.id.etName)
        val etLocation = findViewById<EditText>(R.id.etLocation)
        val etLength = findViewById<EditText>(R.id.etLength)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val btnViewObservations = findViewById<Button>(R.id.btnViewObservations)

        val hikeId = intent.getLongExtra("HIKE_ID", -1)

        // Load hike details
        viewModel.allHikes.observe(this) { list ->
            currentHike = list.find { it.id == hikeId }
            currentHike?.let {
                etName.setText(it.name)
                etLocation.setText(it.location)
                etLength.setText(it.lengthKm.toString())
            }
        }

        btnUpdate.setOnClickListener {
            currentHike?.let {
                val updated = it.copy(
                    name = etName.text.toString(),
                    location = etLocation.text.toString(),
                    lengthKm = etLength.text.toString().toDoubleOrNull() ?: 0.0
                )
                viewModel.updateHike(updated)
                Toast.makeText(this, "Hike updated", Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete this hike?")
                .setPositiveButton("Yes") { _, _ ->
                    currentHike?.let { viewModel.deleteHike(it) }
                    Toast.makeText(this, "Hike deleted", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("No", null)
                .show()
        }



        btnViewObservations.setOnClickListener {
            currentHike?.let {
                val intent = Intent(this, ObservationListActivity::class.java)
                intent.putExtra("HIKE_ID", it.id)
                startActivity(intent)
            } ?: Toast.makeText(this, "No hike selected", Toast.LENGTH_SHORT).show()
        }

    }
}
