package com.example.hicklogger.ui.list

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.commit
import com.example.hicklogger.R
import com.example.hicklogger.ui.observation.ObservationListFragment

class ObservationListActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_observation_list)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Observations"

        val hikeId = intent.getLongExtra("HIKE_ID", -1L)

        if (savedInstanceState == null) {
            val fragment = ObservationListFragment().apply {
                arguments = Bundle().apply {
                    putLong("hikeId", hikeId)
                }
            }
            supportFragmentManager.commit {
                replace(R.id.fragment_container, fragment)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
