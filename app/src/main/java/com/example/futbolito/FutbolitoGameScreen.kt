package com.example.futbolito

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun FutbolitoGameScreen() {
    // Variables de estado
    var scoreTop by remember { mutableStateOf(0) }
    var scoreBottom by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {

        // --- CABECERA ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Visitante: $scoreTop", fontWeight = FontWeight.Bold)
            Button(onClick = {
                scoreTop = 0
                scoreBottom = 0
            }) {
                Text("Reiniciar")
            }
            Text("Local: $scoreBottom", fontWeight = FontWeight.Bold)
        }

        // --- CANCHA ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(8.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val center = Offset(canvasWidth / 2, canvasHeight / 2)


                drawRect(color = Color(0xFF2E7D32))


                val strokeWidth = 5f
                drawLine(
                    color = Color.White,
                    start = Offset(0f, canvasHeight / 2),
                    end = Offset(canvasWidth, canvasHeight / 2),
                    strokeWidth = strokeWidth
                )
                drawCircle(
                    color = Color.White,
                    radius = 100f,
                    center = center,
                    style = Stroke(width = strokeWidth)
                )

                val goalWidth = canvasWidth * 0.3f
                drawRect(
                    color = Color.DarkGray,
                    topLeft = Offset((canvasWidth - goalWidth) / 2, 0f),
                    size = Size(goalWidth, 20f)
                )
                drawRect(
                    color = Color.DarkGray,
                    topLeft = Offset((canvasWidth - goalWidth) / 2, canvasHeight - 20f),
                    size = Size(goalWidth, 20f)
                )


                drawCircle(
                    color = Color.White,
                    radius = 35f,
                    center = Offset(canvasWidth / 2, canvasHeight / 2)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FutbolitoPreview() {
    FutbolitoGameScreen()
}