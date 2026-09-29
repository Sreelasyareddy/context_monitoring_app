package com.lasya.contextmonitor

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RatingBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class SymptomsActivity : AppCompatActivity() {

    // Values are received from the MeasureActivity
    private var heartRate = 0
    private var respRate = 0

    // The 10 symptom names from strings.xml and their ratings all start at no star
    private lateinit var symptomNames: Array<String>
    private val ratings = IntArray(10)
    private var selectedIndex = 0

    private lateinit var ratingBar: RatingBar
    private lateinit var tvSummary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_symptoms)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Vital signs sent from Activity 1
        heartRate = intent.getIntExtra(MeasureActivity.EXTRA_HEART_RATE, 0)
        respRate = intent.getIntExtra(MeasureActivity.EXTRA_RESP_RATE, 0)
        val tvVitals = findViewById<TextView>(R.id.tvVitals)
        tvVitals.text = "Heart rate: $heartRate bpm   |   Respiratory rate: $respRate breaths/min"

        // 2. Connect views
        symptomNames = resources.getStringArray(R.array.symptoms_array)
        val spinner = findViewById<Spinner>(R.id.spinnerSymptoms)
        ratingBar = findViewById(R.id.ratingBar)
        tvSummary = findViewById(R.id.tvSummary)
        val btnUpload = findViewById<Button>(R.id.btnUpload)

        // 3. Fill the drop-down with the 10 symptoms
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, symptomNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // 4. Symptom chosen remember it and show its saved rating
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedIndex = position
                ratingBar.rating = ratings[position].toFloat()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // 5. Stars selected save the rating for the selected symptom
        ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                ratings[selectedIndex] = rating.toInt()
                updateSummary()
            }
        }

        // 6. upload your symptoms and save to the database
        btnUpload.setOnClickListener {
            btnUpload.isEnabled = false
            uploadSymptoms()
        }

        updateSummary()
    }

    // Shows every symptom with its current rating being unrated .
    private fun updateSummary() {
        val lines = symptomNames.indices.joinToString("\n") { i ->
            "${symptomNames[i]}: ${ratings[i]}"
        }
        tvSummary.text = "Your ratings:\n$lines"
    }

    // Saves one row (HR + RR + 10 symptoms) to the room database, then returns to activity 0.
    private fun uploadSymptoms() {
        val record = HealthRecord(
            heartRate = heartRate,
            respiratoryRate = respRate,
            nausea = ratings[0],
            headache = ratings[1],
            diarrhea = ratings[2],
            soreThroat = ratings[3],
            fever = ratings[4],
            muscleAche = ratings[5],
            lossOfSmellOrTaste = ratings[6],
            cough = ratings[7],
            shortnessOfBreath = ratings[8],
            feelingTired = ratings[9],
        )

        lifecycleScope.launch {
            val newId = AppDatabase.getInstance(applicationContext).healthDao().insert(record)

            Toast.makeText(
                this@SymptomsActivity,
                "Saved record #$newId to the database",
                Toast.LENGTH_LONG
            ).show()

            // Back to activity 0, now remove Activity 1 and 2 from the back stack
            val intent = Intent(this@SymptomsActivity, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }
    }
}