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
    // Obtenemos el contexto de Android para acceder a los servicios del sistema (Sensores)
    val context = LocalContext.current


    //guardamos los valores de inclinación (X, Y) en una lista reactiva de Compose
    val sensorValues = remember { mutableStateListOf(0f, 0f) }

    // DisposableEffect se encarga de activar el sensor cuando la pantalla aparece
    // y desactivarlo cuando salimos de ella para no usar mucha pila
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    // variables de la inclinacion
                    sensorValues[0] = it.values[0]
                    sensorValues[1] = it.values[1]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // Registramos el listener con fps altos para qei se vea bien
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)

        // Al cerrar la pantalla, apagamos el sensor
        onDispose { sensorManager.unregisterListener(listener) }
    }

    var scoreTop by remember { mutableStateOf(0) }     //Marcador  superior
    var scoreBottom by remember { mutableStateOf(0) }  // Mrcador  inferior
    var ballPosition by remember { mutableStateOf(Offset(0f, 0f)) } // Coordenadas (X, Y) de la pelota
    var velocity by remember { mutableStateOf(Offset(0f, 0f)) }  // Velocidad actual de la pelota
    var canvasSize by remember { mutableStateOf(Size.Zero) } // Tamaño  cancha
    val ballRadius = 35f // Tamaño físico de la pelota

    LaunchedEffect(Unit) {
        while (true) {
            // withFrameNanos hace que se vea fluido con el moviminero de la pelota
            withFrameNanos {
                if (canvasSize != Size.Zero) {

                    // pone pelota al centro cuando empieza el juego
                    if (ballPosition == Offset(0f, 0f)) {
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                    }

                    /* Calculo de la fisica de la pelota
                       La nueva velocidad es: (Velocidad anterior - Inclinación del sensor) * Fricción.
                       Multiplicamos por 0.6f para que la pelota no sea demasiado rápida.
                       Multiplicamos por 0.98f para simular la fricción del pasto (se detiene sola).
                    */
                    val newVx = (velocity.x - sensorValues[0] * 0.6f) * 0.98f
                    val newVy = (velocity.y + sensorValues[1] * 0.6f) * 0.98f

                    // calcular la siguiente posicion sumando la velocidad de la pelotra
                    var nX = ballPosition.x + newVx
                    var nY = ballPosition.y + newVy

                    // las porteroas pcupan un 30% del ancho y estan en el centro
                    val gW = canvasSize.width * 0.3f
                    val gRange = ((canvasSize.width - gW) / 2)..((canvasSize.width + gW) / 2)

                    // si toca el borde de arriba y esta en el rango de la porteria es gool
                    if (nY - ballRadius <= 0 && nX in gRange) {
                        scoreTop++
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                        velocity = Offset(0f, 0f) // Reset de velocidad
                        return@withFrameNanos
                    }

                    // lo mismo pero con la de abajo
                    if (nY + ballRadius >= canvasSize.height && nX in gRange) {
                        scoreBottom++
                        ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                        velocity = Offset(0f, 0f) // Reset de velocidad
                        return@withFrameNanos
                    }

                    // rebotes en la paredes
                    var fVx = newVx
                    var fVy = newVy

                    // Choque con paredes laterales se invierte la velocidad para simular el rebote
                    if (nX - ballRadius < 0 || nX + ballRadius > canvasSize.width) {
                        fVx = -newVx * 0.7f // El 0.7f hace que pierda fuerza al chocar
                        nX = if (nX - ballRadius < 0) ballRadius else canvasSize.width - ballRadius
                    }

                    // lo mismo con las paredes del fondo
                    if (nY - ballRadius < 0 || nY + ballRadius > canvasSize.height) {
                        fVy = -newVy * 0.7f
                        nY = if (nY - ballRadius < 0) ballRadius else canvasSize.height - ballRadius
                    }

                    // Actualizamos los estados finales de este frame
                    velocity = Offset(fVx, fVy)
                    ballPosition = Offset(nX, nY)
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1B5E20))) {

        // Fila del Marcador y el Botón de Reset
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visitante: $scoreTop", color = Color.White, fontWeight = FontWeight.Bold)

            //boton de reiniciar, reinicia los marcadores y la velocidad ademas de poner la pelota en el centro
            Button(onClick = {
                scoreTop = 0
                scoreBottom = 0
                if (canvasSize.width > 0f) {
                    ballPosition = Offset(canvasSize.width / 2, canvasSize.height / 2)
                    velocity = Offset(0f, 0f) // Detenemos cualquier inercia previa
                }
            }) {
                Text("Reiniciar")
            }

            Text("Local: $scoreBottom", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // El Canvas es donde dibujamos la canchaa
        Box(modifier = Modifier.fillMaxSize().weight(1f).padding(8.dp).clip(RoundedCornerShape(12.dp))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                canvasSize = size // obtenemos el tamaño de la pantalla del telfono

                // Dibujamos el pasto
                drawRect(color = Color(0xFF2E7D32))

                val strokeW = 4f
                // Dibujamos la línea media de la cancha
                drawLine(Color.White, Offset(0f, size.height/2), Offset(size.width, size.height/2), strokeW)

                // Dibujamos el círculo central
                drawCircle(Color.White, 100f, center, style = Stroke(strokeW))

                // Dibujamos las porterias en el centro
                val goalWidth = size.width * 0.3f
                drawRect(Color.LightGray, Offset((size.width - goalWidth)/2, 0f), Size(goalWidth, 20f))
                drawRect(Color.LightGray, Offset((size.width - goalWidth)/2, size.height - 20f), Size(goalWidth, 20f))

                //dibujamos la pelota y su posicion camnia deacuerdo al  LaunchedEffect de arriba
                drawCircle(color = Color.White, radius = ballRadius, center = ballPosition)
            }
        }
    }
}