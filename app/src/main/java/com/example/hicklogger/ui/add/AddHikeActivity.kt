package com.example.hicklogger.ui.add

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.hicklogger.R
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.viewmodel.HikeViewModel
import com.google.android.material.textfield.TextInputEditText
import java.text.DateFormat
import java.util.*

class AddHikeActivity : AppCompatActivity() {

    private lateinit var viewModel: HikeViewModel
    private var selectedDateMillis: Long = System.currentTimeMillis()

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hike)

        // Initialize ViewModel
        viewModel = ViewModelProvider(this)[HikeViewModel::class.java]

        // Find views
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val tvDate = findViewById<TextView>(R.id.tvDate)
        val switchParking = findViewById<Switch>(R.id.switchParking)
        val etLength = findViewById<TextInputEditText>(R.id.etLength)
        val spinnerDifficulty = findViewById<Spinner>(R.id.spinnerDifficulty)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        val etCustom1 = findViewById<TextInputEditText>(R.id.etCustom1)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        // Set up difficulty spinner
        val difficultyOptions = listOf("Easy", "Moderate", "Hard", "Very Hard")
        spinnerDifficulty.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            difficultyOptions
        )

        // Default date display
        tvDate.text = DateFormat.getDateInstance().format(Date(selectedDateMillis))

        // Date picker dialog
        tvDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    val chosen = Calendar.getInstance().apply { set(year, month, day, 0, 0, 0) }
                    selectedDateMillis = chosen.timeInMillis
                    tvDate.text = DateFormat.getDateInstance().format(chosen.time)
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Handle submission
        btnSubmit.setOnClickListener {
            var isValid = true

            if (etName.text.isNullOrBlank()) {
                etName.error = "Required"
                isValid = false
            }
            if (etLocation.text.isNullOrBlank()) {
                etLocation.error = "Required"
                isValid = false
            }
            if (etLength.text.isNullOrBlank()) {
                etLength.error = "Required"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            val hike = Hike(
                name = etName.text.toString().trim(),
                location = etLocation.text.toString().trim(),
                dateMillis = selectedDateMillis,
                parkingAvailable = switchParking.isChecked,
                lengthKm = etLength.text.toString().toDoubleOrNull() ?: 0.0,
                difficulty = spinnerDifficulty.selectedItem.toString(),
                description = etDescription.text?.toString()?.takeIf { it.isNotBlank() },
                customField1 = etCustom1.text?.toString()?.takeIf { it.isNotBlank() },
                customField2 = null
            )

            // Confirmation dialog
            val dateText = DateFormat.getDateInstance().format(Date(hike.dateMillis))
            AlertDialog.Builder(this)
                .setTitle("Confirm Hike")
                .setMessage(
                    """
                    Save this hike?

                    ${hike.name} - ${hike.location}
                    Date: $dateText
                    Difficulty: ${hike.difficulty}
                    Length: ${hike.lengthKm} km
                    Parking: ${if (hike.parkingAvailable) "Yes" else "No"}
                    """.trimIndent()
                )
                .setPositiveButton("Save") { _, _ ->
                    viewModel.insertHike(hike) { id ->
                        runOnUiThread {
                            Toast.makeText(this, "Saved (id=$id)", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
                .setNegativeButton("Edit", null)
                .show()
        }
    }
}
