package com.lasya.contextmonitor

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

// Activity 0: home screen - record new health data or delete all stored data
class MainActivity : AppCompatActivity() {

    private lateinit var tvRecordCount: TextView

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
        tvRecordCount = findViewById(R.id.tvRecordCount)

        btnRecord.setOnClickListener {
            startActivity(Intent(this, MeasureActivity::class.java))
        }

        // Ask for confirmation before erasing data, since it cannot be undone
        // used resource: https://developer.android.com/develop/ui/views/components/dialogs
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete all data?")
                .setMessage("This will permanently erase all recorded health data.")
                .setPositiveButton("Delete") { _, _ -> deleteAllData() }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    // Runs every time this screen comes back to the front ( after UPLOAD SYMPTOMS)
    override fun onResume() {
        super.onResume()
        refreshRecordCount()
    }

    // Erases every row in the local database in the background and shows how many were removed.
    private fun deleteAllData() {
        lifecycleScope.launch {
            val deleted = AppDatabase.getInstance(applicationContext).healthDao().deleteAll()
            Toast.makeText(this@MainActivity, "Deleted $deleted record(s)", Toast.LENGTH_SHORT).show()
            refreshRecordCount()
        }
    }

    // Shows how many rows are currently stored in the local database
    private fun refreshRecordCount() {
        lifecycleScope.launch {
            val count = AppDatabase.getInstance(applicationContext).healthDao().count()
            tvRecordCount.text = "Records stored: $count"
        }
    }
}