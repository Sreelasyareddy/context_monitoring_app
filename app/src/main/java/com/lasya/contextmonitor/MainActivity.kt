package com.lasya.contextmonitor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnRecord = findViewById<Button>(R.id.btnRecord)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        // Record health data - activity 1
        btnRecord.setOnClickListener {
            startActivity(Intent(this, MeasureActivity::class.java))
        }

        // Delete all recorded data - confirm and then erase every row in the database
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete all data?")
                .setMessage("This will permanently erase all recorded health data.")
                .setPositiveButton("Delete") { _, _ ->
                    deleteAllData()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    // Runs DELETE FROM health_records in the background and shows how many rows were removed.
    private fun deleteAllData() {
        lifecycleScope.launch {
            val deleted = AppDatabase.getInstance(applicationContext).healthDao().deleteAll()
            Toast.makeText(this@MainActivity, "Deleted $deleted record(s)", Toast.LENGTH_SHORT).show()
        }
    }
}