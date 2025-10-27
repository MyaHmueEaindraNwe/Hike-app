package com.example.hicklogger.ui.add

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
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
    private var selectedWeather: String? = null

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hike)

        // --- Toolbar setup ---
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add Hike"
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // --- ViewModel ---
        viewModel = ViewModelProvider(this)[HikeViewModel::class.java]

        // --- Views ---
        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etLocation = findViewById<TextInputEditText>(R.id.etLocation)
        val tvDate = findViewById<TextView>(R.id.tvDate)
        val switchParking = findViewById<Switch>(R.id.switchParking)
        val etLength = findViewById<TextInputEditText>(R.id.etLength)
        val spinnerDifficulty = findViewById<Spinner>(R.id.spinnerDifficulty)
        val etDescription = findViewById<TextInputEditText>(R.id.etDescription)
        val rgWeather = findViewById<RadioGroup>(R.id.rgWeather)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        // --- Spinner setup ---
        val difficultyOptions = listOf("Easy", "Moderate", "Hard", "Very Hard")
        spinnerDifficulty.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            difficultyOptions
        )

        // --- Default date ---
        tvDate.text = DateFormat.getDateInstance().format(Date(selectedDateMillis))

        // --- Date Picker ---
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

        // --- Weather selection ---
        rgWeather.setOnCheckedChangeListener { _, checkedId ->
            selectedWeather = when (checkedId) {
                R.id.rbSunny -> "Sunny"
                R.id.rbCloudy -> "Cloudy"
                R.id.rbRainy -> "Rainy"
                else -> null
            }
        }

        // --- Submit ---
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
                customField1 = selectedWeather, // ✅ store weather as customField1 for now
                customField2 = null
            )

            val dateText = DateFormat.getDateInstance().format(Date(hike.dateMillis))
            val weatherText = selectedWeather ?: "Not specified"
            val inflater = layoutInflater
            val dialogView = inflater.inflate(R.layout.dialog_confirm_hike, null)




            val detailsMessage = """
    Hike: ${hike.name} - ${hike.location}
    Date: $dateText
    Difficulty: ${hike.difficulty}
    Length: ${hike.lengthKm} km
    Parking: ${if (hike.parkingAvailable) "Yes" else "No"}
    Weather: $weatherText
""".trimIndent()


            val detailsTextView = dialogView.findViewById<TextView>(R.id.tv_dialog_details)
            detailsTextView.text = detailsMessage


            AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Save") { _, _ ->
                    viewModel.insertHike(hike) { id ->
                        runOnUiThread {
                            Toast.makeText(this, "Hike saved (id=$id)", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
                .setNegativeButton("Edit", null)
                .show()
        }
    }
}
