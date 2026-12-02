package com.example.reviewly.utils

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.View
import android.widget.ImageView
import com.google.android.material.bottomnavigation.BottomNavigationView

class LightSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.applicationContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    var onThemeChanged: ((isDarkMode: Boolean) -> Unit)? = null

    fun startListening() {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
            val lux = event.values[0]
            val isDark = lux < 50f
            onThemeChanged?.invoke(isDark)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No requerido
    }

    companion object {
        fun aplicarTemaVista(
            rootView: View,
            backgroundView: ImageView?,
            bottomNav: BottomNavigationView?,
            isDarkMode: Boolean
        ) {
            if (isDarkMode) {
                // Modo Oscuro Optimizado (< 50 lux)
                rootView.setBackgroundColor(Color.parseColor("#0D0714"))
                backgroundView?.setColorFilter(Color.parseColor("#99000000"))

                bottomNav?.let { nav ->
                    val drawable = GradientDrawable().apply {
                        setColor(Color.parseColor("#EE1A0E2B"))
                        cornerRadius = 50f
                        setStroke(2, Color.parseColor("#33FFFFFF"))
                    }
                    nav.background = drawable
                }
            } else {
                // Modo Luminoso Vibrante (>= 50 lux)
                rootView.setBackgroundColor(Color.parseColor("#7D004E"))
                backgroundView?.clearColorFilter()

                bottomNav?.let { nav ->
                    val drawable = GradientDrawable().apply {
                        setColor(Color.parseColor("#DD7D004E"))
                        cornerRadius = 50f
                        setStroke(2, Color.parseColor("#66FFFFFF"))
                    }
                    nav.background = drawable
                }
            }
        }
    }
}
