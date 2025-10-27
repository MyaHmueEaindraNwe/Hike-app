package com.example.hicklogger

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.hicklogger.ui.add.AddHikeActivity
import com.example.hicklogger.ui.list.HikeListActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnAddHike = findViewById<Button>(R.id.btnAddHike)
        val btnViewHikes = findViewById<Button>(R.id.btnViewHikes)
        val btnSearchHike = findViewById<Button>(R.id.btnSearchHike)

        btnAddHike.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            startActivity(intent)
        }

        btnViewHikes.setOnClickListener {
            val intent = Intent(this, HikeListActivity::class.java)
            startActivity(intent)
        }


        btnSearchHike.setOnClickListener {
            val intent = Intent(this, com.example.hicklogger.ui.list.SearchHikeActivity::class.java)
            startActivity(intent)
        }
    }
}
