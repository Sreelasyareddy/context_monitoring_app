package com.lasya.contextmonitor

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MeasureActivity : AppCompatActivity() {

    //here we update the views from several functions
    private lateinit var tvRespRate: TextView
    private lateinit var tvStatus: TextView

    //null means not measured yet
    // the measured result is sent to activity 2 later
    private var respiratoryRate: Int? = null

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
        tvStatus = findViewById(R.id.tvStatus)
        val btnRespCsv = findViewById<Button>(R.id.btnRespCsv)

        //use sample csv data button
        btnRespCsv.setOnClickListener {
            measureRespiratoryRateFromCsv()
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