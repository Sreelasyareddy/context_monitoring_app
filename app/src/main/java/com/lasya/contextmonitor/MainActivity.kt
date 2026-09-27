package com.lasya.contextmonitor

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog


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

        // getting the two buttons defined{record, delete} in activity_main.xml

        val btnRecord = findViewById<Button>(R.id.btnRecord)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        // assigning the record health data button to proceed to  activity 1 screen to (measure activity)

        btnRecord.setOnClickListener {
            val intent = Intent(this, MeasureActivity::class.java)
            startActivity(intent)
        }
        //after step 2 delete all the recorded data but ask for the confirmation before the deletion
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete all Data")
                .setMessage("This will permanently erase all recorded health data.")
                .setPositiveButton("Delete") { _,_ ->
                    Toast.makeText(this@MainActivity, "All data deleted", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel",null)
                .show()
        }
    }
}