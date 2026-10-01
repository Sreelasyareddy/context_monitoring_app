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

// Activity 1: measures heart rate (video) and respiratory rate (accelerometer / sample CSVs)
class MeasureActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HEART_RATE = "heart_rate"
        const val EXTRA_RESP_RATE = "respiratory_rate"
        const val MEASURE_SECONDS = 45

        // true on the emulator (its virtual accelerometer cannot sense chest motion, so the
        // course-provided CSV data is used), set to false on a real phone to use live sensor data
        // Generative AI Used: Claude (Anthropic, September 2026) - helped with the syntax for the sensor listener and countdown (logic is my own)
        const val USE_SAMPLE_CSV = true
    }

    private lateinit var tvRespRate: TextView
    private lateinit var tvHeartRate: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnHeartVideo: Button
    private lateinit var btnRespSensor: Button

    // null = not measured yet; both values are passed to Activity 2
    private var respiratoryRate: Int? = null
    private var heartRate: Int? = null

    private lateinit var sensorManager: SensorManager
    private var accelListener: SensorEventListener? = null
    private val accelX = mutableListOf<Float>()
    private val accelY = mutableListOf<Float>()
    private val accelZ = mutableListOf<Float>()

    // System file picker for the heart-rate video (returns the video's Uri)
    // referred from: https://developer.android.com/training/basics/intents/result
    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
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

        tvRespRate = findViewById(R.id.tvRespRate)
        tvHeartRate = findViewById(R.id.tvHeartRate)
        tvStatus = findViewById(R.id.tvStatus)
        btnHeartVideo = findViewById(R.id.btnHeartVideo)
        btnRespSensor = findViewById(R.id.btnRespSensor)
        val btnNext = findViewById<Button>(R.id.btnNext)

        btnHeartVideo.setOnClickListener { pickVideo.launch(arrayOf("video/*")) }
        btnRespSensor.setOnClickListener { measureRespiratoryRate() }
        btnNext.setOnClickListener { goToSymptoms() }
    }

    // Runs the slow course heart-rate helper in a co-routine so the screen does not freeze
    // reference used: https://developer.android.com/training/data-storage/shared/documents-files
    private fun measureHeartRateFromVideo(uri: Uri) {
        btnHeartVideo.isEnabled = false
        tvHeartRate.text = "Heart rate: -- bpm"
        tvStatus.text = "Status: Processing video... this can take 3-4 minutes"

        lifecycleScope.launch {
            try {
                val rate = heartRateCalculator(uri, contentResolver)
                if (rate > 0) {
                    heartRate = rate
                    tvHeartRate.text = "Heart rate: $rate bpm"
                    tvStatus.text = "Status: Heart rate measured"
                } else {
                    tvStatus.text = "Status: Could not detect a heart rate from this video. Try another video."
                }
            } catch (e: Exception) {
                tvStatus.text = "Status: Could not process video - ${e.message}"
            } finally {
                btnHeartVideo.isEnabled = true
            }
        }
    }

    // Loads one course CSV file from the assets folder into a list of floats for the helper
    private fun readCsv(fileName: String): MutableList<Float> {
        val text = assets.open(fileName).bufferedReader().use { it.readText() }
        return text
            .split(",", "\n", "\r")
            .mapNotNull { it.trim().toFloatOrNull() }
            .toMutableList()
    }

    // Records the accelerometer for 45 s with an on-screen countdown, then computes the rate from live sensor data.
    // or from the sample CSVs in emulator mode (USE_SAMPLE_CSV)
    // reference used: https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview
    private fun measureRespiratoryRate() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null) {
            tvStatus.text = "Status: This device has no accelerometer"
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

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        accelListener = listener
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)

        btnRespSensor.isEnabled = false
        tvRespRate.text = "Respiratory rate: -- breaths/min"

        lifecycleScope.launch {
            for (secondsLeft in MEASURE_SECONDS downTo 1) {
                tvStatus.text = "Status: Recording breathing... $secondsLeft s left (${accelX.size} samples)"
                delay(1000)
            }
            sensorManager.unregisterListener(listener)
            accelListener = null

            val rate: Int
            if (USE_SAMPLE_CSV) {
                rate = respiratoryRateCalculator(
                    readCsv("CSVBreatheX.csv"), readCsv("CSVBreatheY.csv"), readCsv("CSVBreatheZ.csv")
                )
                tvStatus.text = "Status: Measured (45 s) using sample CSV data - emulator mode"
            } else {
                rate = respiratoryRateCalculator(accelX, accelY, accelZ)
                tvStatus.text = "Status: Measured from ${accelX.size} accelerometer samples"
            }
            respiratoryRate = rate
            tvRespRate.text = "Respiratory rate: $rate breaths/min"
            btnRespSensor.isEnabled = true
        }
    }

    // Opens Activity 2 with both vital signs and both should be measured first
    private fun goToSymptoms() {
        if (heartRate == null || respiratoryRate == null) {
            Toast.makeText(this, "Please measure heart rate and respiratory rate first", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(this, SymptomsActivity::class.java)
        intent.putExtra(EXTRA_HEART_RATE, heartRate)
        intent.putExtra(EXTRA_RESP_RATE, respiratoryRate)
        startActivity(intent)
    }

    // Stop the sensor if the user leaves mid-measurement (saves battery) in case of original device
    override fun onDestroy() {
        accelListener?.let { sensorManager.unregisterListener(it) }
        super.onDestroy()
    }
}