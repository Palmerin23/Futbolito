package com.example.futbolito

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun FutbolitoGameScreen() {
    val context = LocalContext.current

    val sensorValues = remember { mutableStateListOf(0f, 0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    // Guardamos X e Y para el movimiento
                    sensorValues[0] = it.values[0]
                    sensorValues[1] = it.values[1]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    var scoreTop by remember { mutableStateOf(0) }
    var scoreBottom by remember { mutableStateOf(0) }
    var ballPosition by remember { mutableStateOf(Offset(0f, 0f)) }
    var velocity by remember { mutableStateOf(Offset(0f, 0f)) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    val ballRadius = 35f

    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                if (canvasSize != Size.Zero) {
                    if (ballPosition == Offset(0f, 0f)) {
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                    }

                    val newVx = (velocity.x - sensorValues[0] * 0.6f) * 0.98f
                    val newVy = (velocity.y + sensorValues[1] * 0.6f) * 0.98f

                    var nX = ballPosition.x + newVx
                    var nY = ballPosition.y + newVy

                    val gW = canvasSize.width * 0.3f
                    val gRange = ((canvasSize.width - gW) / 2)..((canvasSize.width + gW) / 2)

                    // ¿Gol arriba?
                    if (nY - ballRadius <= 0 && nX in gRange) {
                        scoreTop++
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                        velocity = Offset(0f, 0f)
                        return@withFrameNanos
                    }
                    // ¿Gol abajo?
                    if (nY + ballRadius >= canvasSize.height && nX in gRange) {
                        scoreBottom++
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                        velocity = Offset(0f, 0f)
                        return@withFrameNanos
                    }

                    // Rebotes en paredes
                    var fVx = newVx
                    var fVy = newVy

                    if (nX - ballRadius < 0 || nX + ballRadius > canvasSize.width) {
                        fVx = -newVx * 0.7f
                        nX = if (nX - ballRadius < 0) ballRadius else canvasSize.width - ballRadius
                    }
                    if (nY - ballRadius < 0 || nY + ballRadius > canvasSize.height) {
                        fVy = -newVy * 0.7f
                        nY = if (nY - ballRadius < 0) ballRadius else canvasSize.height - ballRadius
                    }

                    velocity = Offset(fVx, fVy)
                    ballPosition = Offset(nX, nY)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1B5E20))) {
        // Marcador
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visitante: $scoreTop", color = Color.White, fontWeight = FontWeight.Bold)
            Button(onClick = {
                scoreTop = 0; scoreBottom = 0
                ballPosition = Offset(canvasSize.width/2, canvasSize.height/2)
                velocity = Offset(0f, 0f)
            }) {
                Text("Reiniciar")
            }
            Text("Local: $scoreBottom", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // Cancha
        Box(modifier = Modifier.fillMaxSize().weight(1f).padding(8.dp).clip(RoundedCornerShape(12.dp))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                canvasSize = size
                drawRect(color = Color(0xFF2E7D32))

                val strokeW = 4f
                drawLine(Color.White, Offset(0f, size.height/2), Offset(size.width, size.height/2), strokeW)
                drawCircle(Color.White, 100f, center, style = Stroke(strokeW))

                val goalWidth = size.width * 0.3f
                drawRect(Color.LightGray, Offset((size.width - goalWidth)/2, 0f), Size(goalWidth, 20f))
                drawRect(Color.LightGray, Offset((size.width - goalWidth)/2, size.height - 20f), Size(goalWidth, 20f))


                drawCircle(color = Color.White, radius = ballRadius, center = ballPosition)
            }
        }
    }
}