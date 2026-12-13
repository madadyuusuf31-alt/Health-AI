package com.healthai.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : Activity(), SensorEventListener {
    private lateinit var prefs: android.content.SharedPreferences
    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private lateinit var stepsValue: TextView
    private lateinit var stepsStatus: TextView
    private lateinit var waterValue: TextView
    private lateinit var sleepValue: TextView
    private lateinit var exerciseValue: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = getSharedPreferences("health_ai_local", Context.MODE_PRIVATE)
        stepsValue = findViewById(R.id.stepsValue)
        stepsStatus = findViewById(R.id.stepsStatus)
        waterValue = findViewById(R.id.waterValue)
        sleepValue = findViewById(R.id.sleepValue)
        exerciseValue = findViewById(R.id.exerciseValue)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        findViewById<Button>(R.id.addWater).setOnClickListener {
            val n = prefs.getInt("water", 0) + 1
            prefs.edit().putInt("water", n).apply()
            refreshManual()
        }
        findViewById<Button>(R.id.addSleep).setOnClickListener {
            askNumber("Saacadaha hurdada", "sleep") { refreshManual() }
        }
        findViewById<Button>(R.id.addExercise).setOnClickListener {
            askNumber("Daqiiqadaha jimicsiga", "exercise") { refreshManual() }
        }
        refreshManual()
        updateSteps(prefs.getInt("steps_today", 0))
        requestActivityPermission()
    }

    private fun requestActivityPermission() {
        if (Build.VERSION.SDK_INT >= 29 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 44)
        } else startStepSensor()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 44 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startStepSensor()
        else stepsStatus.text = "Oggolaanshaha Activity Recognition lama siin."
    }

    private fun startStepSensor() {
        val sensor = stepSensor
        if (sensor == null) {
            stepsStatus.text = "Telefoonku ma hayo Step Counter sensor. Waxaad u baahan kartaa gelin gacanta ah."
            return
        }
        sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        stepsStatus.text = "Tirinta tallaabooyinka sensor-ka telefoonka."
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
        val totalSinceBoot = event.values[0].toInt()
        val savedBase = prefs.getInt("sensor_base", -1)
        if (savedBase == -1 || totalSinceBoot < savedBase) {
            prefs.edit().putInt("sensor_base", totalSinceBoot).apply()
        }
        val base = prefs.getInt("sensor_base", totalSinceBoot)
        val steps = (totalSinceBoot - base).coerceAtLeast(0)
        prefs.edit().putInt("steps_today", steps).apply()
        updateSteps(steps)
    }

    private fun updateSteps(steps: Int) {
        stepsValue.text = "%,d".format(steps)
    }

    private fun refreshManual() {
        waterValue.text = "Biyo: ${prefs.getInt("water", 0)} koob"
        sleepValue.text = "Hurdo: ${prefs.getString("sleep", "lama gelin")} saacadood"
        exerciseValue.text = "Jimicsi: ${prefs.getInt("exercise", 0)} daqiiqo"
    }

    private fun askNumber(title: String, key: String, done: () -> Unit) {
        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        android.app.AlertDialog.Builder(this).setTitle(title).setView(input)
            .setPositiveButton("Kaydi") { _, _ ->
                val value = input.text.toString().toFloatOrNull()
                if (value == null || value < 0 || value > 24 * 60) {
                    Toast.makeText(this, "Fadlan geli tiro sax ah.", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putString(key, value.toString()).apply()
                    done()
                }
            }.setNegativeButton("Jooji", null).show()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onPause() { super.onPause(); sensorManager.unregisterListener(this) }
    override fun onResume() { super.onResume(); if (Build.VERSION.SDK_INT < 29 || ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) startStepSensor() }
}
