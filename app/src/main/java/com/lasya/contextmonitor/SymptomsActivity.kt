package com.lasya.contextmonitor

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

class SymptomsActivity : AppCompatActivity() {

    // Values received from MeasureActivity
    // values are received from the measure activity
    private var heartRate = 0
    private var respRate = 0

    // The 10 symptom names taken from strings.xml and their ratings start at No star to 5 star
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

        // 1.to read the vital signs sent from Activity 1 and show them
        heartRate = intent.getIntExtra(MeasureActivity.EXTRA_HEART_RATE, 0)
        respRate = intent.getIntExtra(MeasureActivity.EXTRA_RESP_RATE, 0)
        val tvVitals = findViewById<TextView>(R.id.tvVitals)
        tvVitals.text = "Heart rate: $heartRate bpm   |   Respiratory rate: $respRate breaths/min"

        // 2. connect  the views
        symptomNames = resources.getStringArray(R.array.symptoms_array)
        val spinner = findViewById<Spinner>(R.id.spinnerSymptoms)
        ratingBar = findViewById(R.id.ratingBar)
        tvSummary = findViewById(R.id.tvSummary)
        val btnUpload = findViewById<Button>(R.id.btnUpload)

        // 3. Fill the Spinner drop-down column with the 10 symptoms
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, symptomNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // 4. When a symptom is chosen remember which one, show its saved rating
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedIndex = position
                ratingBar.rating = ratings[position].toFloat()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        // 5. When the user taps the stars it saves the rating for the selected symptom
        ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                ratings[selectedIndex] = rating.toInt()
                updateSummary()
            }
        }

        // 6. Upload button
        btnUpload.setOnClickListener {
            Toast.makeText(this, "Ready to save: HR=$heartRate, RR=$respRate, symptoms=${ratings.joinToString()}", Toast.LENGTH_LONG).show()
        }

        updateSummary()
    }

    // Shows every symptom with its current rating is not given.
    private fun updateSummary() {
        val lines = symptomNames.indices.joinToString("\n") { i ->
            "${symptomNames[i]}: ${ratings[i]}"
        }
        tvSummary.text = "Your ratings:\n$lines"
    }
}