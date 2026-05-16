package com.example.locationspoofer

import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var joystickView: JoystickView
    private lateinit var statusText: TextView
    private lateinit var locationText: TextView

    private var currentLat = 37.7749
    private var currentLng = -122.4194

    private val handler = Handler(Looper.getMainLooper())
    private val tickMs = 200L

    private val walkRunnable = object : Runnable {
        override fun run() {
            val (x, y) = joystickView.currentVector()
            val step = 0.00002
            currentLat += y * step
            currentLng += x * step
            locationText.text = "Mock: %.6f, %.6f".format(currentLat, currentLng)
            pushMockLocation(currentLat, currentLng)
            handler.postDelayed(this, tickMs)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        joystickView = findViewById(R.id.joystick)
        statusText = findViewById(R.id.statusText)
        locationText = findViewById(R.id.locationText)

        statusText.text = "Set this app as mock location provider in Developer Options."
        locationText.text = "Mock: %.6f, %.6f".format(currentLat, currentLng)
    }

    override fun onResume() {
        super.onResume()
        handler.post(walkRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(walkRunnable)
    }

    private fun pushMockLocation(lat: Double, lng: Double) {
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        val location = Location(LocationManager.GPS_PROVIDER).apply {
            latitude = lat
            longitude = lng
            accuracy = 1f
            time = System.currentTimeMillis()
            elapsedRealtimeNanos = System.nanoTime()
        }

        try {
            lm.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)
        } catch (_: Exception) {
        }

        try {
            lm.setTestProviderLocation(LocationManager.GPS_PROVIDER, location)
        } catch (e: SecurityException) {
            statusText.text = "Enable mock location for this app in developer settings."
        } catch (_: IllegalArgumentException) {
            try {
                lm.addTestProvider(
                    LocationManager.GPS_PROVIDER,
                    false,
                    false,
                    false,
                    false,
                    true,
                    true,
                    true,
                    0,
                    5
                )
                lm.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)
                lm.setTestProviderLocation(LocationManager.GPS_PROVIDER, location)
            } catch (inner: Exception) {
                statusText.text = "Could not set test provider: ${inner.message}"
            }
        }
    }
}
