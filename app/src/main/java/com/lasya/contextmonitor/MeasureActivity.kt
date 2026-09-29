package com.lasya.contextmonitor

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MeasureActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HEART_RATE = "heart_rate"
        const val EXTRA_RESP_RATE = "respiratory_rate"
        const val MEASURE_SECONDS = 45
    }
    //here we update the views from several functions
    private lateinit var tvRespRate: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvHeartRate: TextView
    private lateinit var btnHeartVideo: Button
    private lateinit var btnRespSensor: Button

    //null means not measured yet
    // the measured result is sent to activity 2 later
    private var respiratoryRate: Int? = null
    private var heartRate: Int? = null

    private lateinit var sensorManager: SensorManager
    private var accelListener: SensorEventListener? = null
    private val accelX = mutableListOf<Float>()
    private val accelY = mutableListOf<Float>()
    private val accelZ = mutableListOf<Float>()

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

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        //connect kotlin variables to the views in activity_measure.xml
        tvRespRate = findViewById(R.id.tvRespRate)
        tvHeartRate = findViewById(R.id.tvHeartRate)
        tvStatus = findViewById(R.id.tvStatus)
        btnHeartVideo = findViewById(R.id.btnHeartVideo)
        val btnRespCsv = findViewById<Button>(R.id.btnRespCsv)
        btnRespSensor = findViewById(R.id.btnRespSensor)
        val btnNext = findViewById<Button>(R.id.btnNext)


        //use sample csv data button
        btnRespCsv.setOnClickListener {
            measureRespiratoryRateFromCsv()
        }

        btnHeartVideo.setOnClickListener {
            pickVideo.launch(arrayOf("video/*"))
        }

        btnRespSensor.setOnClickListener {
            measureRespiratoryRateWithSensor()
        }
        btnNext.setOnClickListener {
            goToSymptoms()
        }

    }

    private fun measureHeartRateFromVideo(uri: Uri) {
        btnHeartVideo.isEnabled = false
        tvHeartRate.text = "Heart rate -- bpm"
        tvStatus.text = "Status: Processing video... this can take 3-4 minutes"

        lifecycleScope.launch {
            try {
                val rate = heartRateCalculator(uri, contentResolver)
                if (rate >0) {
                    heartRate = rate
                    tvHeartRate.text = "Heart rate: $rate bpm"
                    tvStatus.text = "Status: Heart rate measured"
                } else {
                    tvStatus.text = "Status: could not detect a heart rate from this video. Try another video."
                }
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

    private fun measureRespiratoryRateWithSensor() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null){
            tvStatus.text = "status: This device has no accelerometer"
            return
        }
        accelX.clear()
        accelY.clear()
        accelZ.clear()

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                accelX.add(event.values[0])
                accelY.add(event.values[1])
                accelZ.add(event.values[2])

            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

            }
        }
        accelListener = listener
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)

        btnRespSensor.isEnabled = false
        tvRespRate.text = "Respiartory rate: -- breaths/min"

        // 45 seconds countdown part recording on screen

        lifecycleScope.launch {
            for(secondsLeft in MEASURE_SECONDS downTo 1) {
                tvStatus.text = "Status: Recording BREATHING... $secondsLeft s left (${accelX.size} samples)"
                delay(1000)
            }

            sensorManager.unregisterListener(listener)
            accelListener = null

            val rate = respiratoryRateCalculator(accelX, accelY,accelZ)
            respiratoryRate = rate
            tvRespRate.text = "Respiratory rate: $rate breaths/min"
            tvStatus.text = "Status: Measured from ${accelX.size} accelerometer samples"
            btnRespSensor.isEnabled = true
        }
    }

    private fun goToSymptoms() {
        if (heartRate == null || respiratoryRate == null) {
            Toast.makeText(
                this,
                "Please measure heart rate and respiratory rate first",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val intent = Intent(this, SymptomsActivity::class.java)
        intent.putExtra(EXTRA_HEART_RATE, heartRate)
        intent.putExtra(EXTRA_RESP_RATE, respiratoryRate)
        startActivity(intent)
    }

    override fun onDestroy() {
        accelListener?.let { sensorManager.unregisterListener(it) }
        super.onDestroy()
    }
}