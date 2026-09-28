package com.lasya.contextmonitor

import android.health.connect.datatypes.HeartRateRecord
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MeasureActivity : AppCompatActivity() {

    //here we update the views from several functions
    private lateinit var tvRespRate: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvHeartRate: TextView
    private lateinit var btnHeartVideo: Button

    //null means not measured yet
    // the measured result is sent to activity 2 later
    private var respiratoryRate: Int? = null
    private var heartRate: Int? = null


    //
    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()){ uri ->
        if (uri != null){
            measureHeartRateFromVideo(uri)
        } else {
            tvStatus.text = "Status: No video selected"
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_measure)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //connect kotlin variables to the views in activity_measure.xml
        tvRespRate = findViewById(R.id.tvRespRate)
        tvHeartRate = findViewById(R.id.tvHeartRate)
        tvStatus = findViewById(R.id.tvStatus)
        btnHeartVideo = findViewById(R.id.btnHeartVideo)
        val btnRespCsv = findViewById<Button>(R.id.btnRespCsv)

        //use sample csv data button
        btnRespCsv.setOnClickListener {
            measureRespiratoryRateFromCsv()
        }

        btnHeartVideo.setOnClickListener {
            pickVideo.launch(arrayOf("video/*"))
        }

    }

    private fun measureHeartRateFromVideo(uri: Uri) {
        btnHeartVideo.isEnabled = false
        tvHeartRate.text = "Heart rate -- bpm"
        tvStatus.text = "Status: Processing video... this can take 3-4 minutes"

        lifecycleScope.launch {
            try {
                val rate = heartRateCalculator(uri, contentResolver)
                heartRate = rate
                tvHeartRate.text = "Heart rate: $rate bpm"
                tvStatus.text = "Status: Heart rate measured"
            } catch (e: Exception) {
                tvStatus.text = "Status: Could not process video - ${e.message}"
            } finally {
                btnHeartVideo.isEnabled = true
            }
        }
    }

    private fun readCsv(fileName: String): MutableList<Float>{
        val text = assets.open(fileName).bufferedReader().use { it.readText()}
        return text
            .split(",","\n","\r")
            .mapNotNull{it.trim().toFloatOrNull()}
            .toMutableList()

    }

    private fun measureRespiratoryRateFromCsv(){
        try {
            tvStatus.text = "Status: Reading CSV files........"

            val x = readCsv("CSVBreatheX.csv")
            val y = readCsv("CSVBreatheY.csv")
            val z = readCsv("CSVBreatheZ.csv")

            val rate = respiratoryRateCalculator(x,y,z)

            respiratoryRate = rate

            tvRespRate.text = "Respiratory rate: $rate breaths/min"
            tvStatus.text = "Status: Computed from sample CSV (${x.size} samples)"
        } catch (e: Exception){
            tvStatus.text = "Status: Could not read CSV files - ${e.message}"
        }

    }
}