package com.lasya.contextmonitor

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SymptomsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_symptoms)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Read the two values sent by MeasureActivity
        val heartRate = intent.getIntExtra(MeasureActivity.EXTRA_HEART_RATE, 0)
        val respRate = intent.getIntExtra(MeasureActivity.EXTRA_RESP_RATE, 0)

        // TEMPORARY check - should remove after testing
        Toast.makeText(this, "Received HR=$heartRate bpm, RR=$respRate breaths/min", Toast.LENGTH_LONG).show()
    }
}