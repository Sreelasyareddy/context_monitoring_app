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

// Activity 2: collects 10 symptom ratings (0-5) and save them with the vital signs
// Generative AI Used: Claude (Anthropic, September 2026) - helped with the syntax for linking the spinner and rating bar (logic is my own)
class SymptomsActivity : AppCompatActivity() {

    // Vital signs received from MeasureActivity
    private var heartRate = 0
    private var respRate = 0

    // The 10 symptom names (from strings.xml) and their ratings, unrated symptom stays 0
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

        // Vital signs are sent from Activity 1
        heartRate = intent.getIntExtra(MeasureActivity.EXTRA_HEART_RATE, 0)
        respRate = intent.getIntExtra(MeasureActivity.EXTRA_RESP_RATE, 0)
        val tvVitals = findViewById<TextView>(R.id.tvVitals)
        tvVitals.text = "Heart rate: $heartRate bpm   |   Respiratory rate: $respRate breaths/min"

        symptomNames = resources.getStringArray(R.array.symptoms_array)
        val spinner = findViewById<Spinner>(R.id.spinnerSymptoms)
        ratingBar = findViewById(R.id.ratingBar)
        tvSummary = findViewById(R.id.tvSummary)
        val btnUpload = findViewById<Button>(R.id.btnUpload)

        // Fill the drop-down with the 10 symptoms
        // reference from: https://developer.android.com/develop/ui/views/components/spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, symptomNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Keeps a separate 0-5 rating per symptom: switching symptoms shows that symptom's saved stars,
        // and only user taps fromUser side change a rating
        // used claude reference for spinner and rating part
        // reference from: https://developer.android.com/develop/ui/views/components/spinner
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedIndex = position
                ratingBar.rating = ratings[position].toFloat()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        ratingBar.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                ratings[selectedIndex] = rating.toInt()
                updateSummary()
            }
        }

        btnUpload.setOnClickListener {
            btnUpload.isEnabled = false   // prevents a double tap from saving two rows
            uploadSymptoms()
        }

        updateSummary()
    }

    // Shows every symptom with its current rating (unrated = 0)
    private fun updateSummary() {
        val lines = symptomNames.indices.joinToString("\n") { i ->
            "${symptomNames[i]}: ${ratings[i]}"
        }
        tvSummary.text = "Your ratings:\n$lines"
    }

    // Saves one row (heart rate + respiratory rate + 10 symptoms = 12 values) to the local  database in the background,
    // then return to Activity 0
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
            Toast.makeText(this@SymptomsActivity, "Saved record #$newId to the database", Toast.LENGTH_LONG).show()

            // Back to Activity 0, removing Activity 1 and 2 from the back stack
            val intent = Intent(this@SymptomsActivity, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }
    }
}