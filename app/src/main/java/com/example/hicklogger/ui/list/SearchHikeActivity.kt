package com.example.hicklogger.ui.list

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.hicklogger.R
import com.example.hicklogger.data.entity.Hike
import com.example.hicklogger.ui.adapters.HikeAdapter
import com.example.hicklogger.ui.detail.HikeDetailActivity
import com.example.hicklogger.viewmodel.HikeViewModel

class SearchHikeActivity : AppCompatActivity() {

    private val viewModel: HikeViewModel by viewModels()
    private lateinit var adapter: HikeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_hike)

        val etName = findViewById<EditText>(R.id.etSearchName)
        val etLocation = findViewById<EditText>(R.id.etSearchLocation)
        val etMinLength = findViewById<EditText>(R.id.etSearchMinLength)
        val etMaxLength = findViewById<EditText>(R.id.etSearchMaxLength)
        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerSearchResults)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = HikeAdapter(
            onItemClick = { hike -> openDetail(hike) },
            onDelete = { }
        )
        recyclerView.adapter = adapter

        // 🔍 Real-time name search
        etName.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString()
                if (query.isNotEmpty()) {
                    viewModel.searchByNamePrefix(query).observe(this@SearchHikeActivity) { results ->
                        adapter.submitList(results)
                    }
                } else {
                    adapter.submitList(emptyList())
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        // 🧭 Advanced search
        btnSearch.setOnClickListener {
            val name = etName.text.toString().ifBlank { null }
            val location = etLocation.text.toString().ifBlank { null }
            val min = etMinLength.text.toString().toDoubleOrNull()
            val max = etMaxLength.text.toString().toDoubleOrNull()

            viewModel.advancedSearch(name, location, min, max, null, null)
                .observe(this) { results: List<Hike> ->
                    adapter.submitList(results)
                    Toast.makeText(this, "${results.size} results found", Toast.LENGTH_SHORT).show()
                }
        }

        // 🔄 Reset
        btnReset.setOnClickListener {
            etName.text.clear()
            etLocation.text.clear()
            etMinLength.text.clear()
            etMaxLength.text.clear()
            adapter.submitList(emptyList())
        }
    }

    private fun openDetail(hike: Hike) {
        val intent = android.content.Intent(this, HikeDetailActivity::class.java)
        intent.putExtra("HIKE_ID", hike.id)
        startActivity(intent)
    }
}
