package com.example.ia6_4

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private var gyro: Sensor? = null
    private var gyroX = mutableStateOf(0f)
    private var gyroY = mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GyroBallGame(gyroX.value, gyroY.value)
                }
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            gyroX.value = it.values[0]
            gyroY.value = it.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onResume() {
        super.onResume()
        gyro?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }
}

@Composable
fun GyroBallGame(tiltX: Float, tiltY: Float) {

    var ballX by remember { mutableStateOf(300f) }
    var ballY by remember { mutableStateOf(600f) }
    val speed = 12f
    ballX -= tiltY * speed
    ballY += tiltX * speed

    Canvas(modifier = Modifier.fillMaxSize()) {

        val ballRadius = 40f

        val path = Path()
        val segments = 40
        for (i in 0..segments) {
            val theta = 2f * PI.toFloat() * (i / segments.toFloat())
            val x = ballX + ballRadius * cos(theta)
            val y = ballY + ballRadius * sin(theta)

            if (i == 0) path.moveTo(x, y)
            else path.lineTo(x, y)
        }
        drawPath(path, color = Color.Red)


        val wall1 = Path().apply {
            moveTo(200f, 200f)
            lineTo(600f, 200f)
            lineTo(600f, 260f)
            lineTo(200f, 260f)
            close()
        }
        drawPath(wall1, color = Color.DarkGray)

        if (ballX in 200f..600f && ballY in 200f..260f) {
            ballX = 300f
            ballY = 600f
        }


        val wall2 = Path().apply {
            moveTo(100f, 300f)
            lineTo(160f, 300f)
            lineTo(160f, 800f)
            lineTo(100f, 800f)
            close()
        }
        drawPath(wall2, color = Color.DarkGray)

        if (ballX in 100f..160f && ballY in 300f..800f) {
            ballX = 300f
            ballY = 600f
        }


        val wall3 = Path().apply {
            moveTo(700f, 400f)
            lineTo(900f, 400f)
            lineTo(900f, 450f)
            lineTo(750f, 450f)
            lineTo(750f, 900f)
            lineTo(700f, 900f)
            close()
        }
        drawPath(wall3, color = Color.DarkGray)

        if (
            (ballX in 700f..900f && ballY in 400f..450f) ||
            (ballX in 700f..750f && ballY in 450f..900f)
        ) {
            ballX = 300f
            ballY = 600f
        }


        val block = Path().apply {
            moveTo(350f, 900f)
            lineTo(450f, 900f)
            lineTo(450f, 1000f)
            lineTo(350f, 1000f)
            close()
        }
        drawPath(block, color = Color.DarkGray)

        if (ballX in 350f..450f && ballY in 900f..1000f) {
            ballX = 300f
            ballY = 600f
        }
    }
}
