package com.example.futbolito

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay

data class Wall(val left: Float, val top: Float, val right: Float, val bottom: Float)

@Composable
fun GameScreen(accelX: Float, accelY: Float) {

    var ballX by remember { mutableStateOf(500f) }
    var ballY by remember { mutableStateOf(900f) }
    var velocityX by remember { mutableStateOf(0f) }
    var velocityY by remember { mutableStateOf(0f) }

    var scoreTop by remember { mutableStateOf(0) }
    var scoreBottom by remember { mutableStateOf(0) }

    val radius = 25f

    Box(modifier = Modifier.fillMaxSize()) {

        // 🔥 MARCADOR
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp)
                .zIndex(1f)
                .background(Color.Black.copy(alpha = 0.7f))
                .padding(10.dp)
        ) {
            Text("↑ $scoreTop", color = Color.Green)
            Text("↓ $scoreBottom", color = Color.Cyan)
        }

        // 🔥 MOVIMIENTO
        LaunchedEffect(accelX, accelY) {
            while (true) {
                velocityX += -accelX * 0.7f
                velocityY += accelY * 0.7f

                velocityX *= 0.98f
                velocityY *= 0.98f

                velocityX = velocityX.coerceIn(-18f, 18f)
                velocityY = velocityY.coerceIn(-18f, 18f)

                delay(16)
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {

            val width = size.width
            val height = size.height

            // 🥅 SOLO HUECO CENTRAL (porterías)
            val goalTop = Rect(width / 2 - 80, 0f, width / 2 + 80, 60f)
            val goalBottom = Rect(width / 2 - 80, height - 60f, width / 2 + 80, height)

            val walls = listOf(

                // 🔥 BORDE SUPERIOR COMPLETO con hueco
                Wall(0f, 0f, width/2 - 80, 40f),
                Wall(width/2 + 80, 0f, width, 40f),

                // 🔥 BORDE INFERIOR COMPLETO con hueco
                Wall(0f, height - 40f, width/2 - 80, height),
                Wall(width/2 + 80, height - 40f, width, height),

                // 🔥 BORDES LATERALES
                Wall(0f, 0f, 40f, height),
                Wall(width - 40f, 0f, width, height),

                // 🔥 PAREDES PORTERÍA (tipo túnel)
                Wall(width/2 - 80, 0f, width/2 - 60, 120f),
                Wall(width/2 + 60, 0f, width/2 + 80, 120f),

                Wall(width/2 - 80, height - 120f, width/2 - 60, height),
                Wall(width/2 + 60, height - 120f, width/2 + 80, height),

                // 🔥 LABERINTO
                Wall(100f, 200f, width - 100f, 220f),
                Wall(100f, height - 220f, width - 100f, height - 200f),

                Wall(width/2 - 10, height/2 - 200, width/2 + 10, height/2 + 200),
                Wall(width/2 - 200, height/2 - 10, width/2 + 200, height/2 + 10),

                Wall(200f, 400f, 220f, 700f),
                Wall(width - 220f, 400f, width - 200f, 700f),

                // Cruz central
                Wall(width/2 - 10, height/2 - 250, width/2 + 10, height/2 + 250),
                Wall(width/2 - 250, height/2 - 10, width/2 + 250, height/2 + 10),

                // Zona superior
                Wall(100f, 300f, width - 100f, 320f),
                Wall(200f, 400f, 220f, 650f),
                Wall(width - 220f, 400f, width - 200f, 650f),

                // Obstáculos extra
                Wall(300f, 500f, 500f, 520f),
                Wall(width - 500f, 500f, width - 300f, 520f),

                // Zona media
                Wall(100f, height/2 - 350, 300f, height/2 - 330),
                Wall(width - 300f, height/2 - 350, width - 100f, height/2 - 330),

                Wall(150f, height/2 + 50, 350f, height/2 + 70),
                Wall(width - 350f, height/2 + 50, width - 150f, height/2 + 70),

                Wall(250f, height/2 + 150, 270f, height/2 + 350),
                Wall(width - 270f, height/2 + 150, width - 250f, height/2 + 350),

                // Zona inferior
                Wall(200f, height - 650f, 220f, height - 400f),
                Wall(width - 220f, height - 650f, width - 200f, height - 400f),

                Wall(300f, height - 500f, 500f, height - 480f),
                Wall(width - 500f, height - 500f, width - 300f, height - 480f),

                // Extras
                Wall(150f, height/2 + 250, width - 150f, height/2 + 270),
                Wall(150f, height/2 - 270, width - 150f, height/2 - 250),

                Wall(width/2 - 100, height/2 + 300, width/2 + 100, height/2 + 320),
                Wall(width/2 - 100, height/2 - 320, width/2 + 100, height/2 - 300)


                )

            // 🔥 MOVIMIENTO + COLISIÓN REAL

            // eje X
            ballX += velocityX
            for (w in walls) {
                if (ballX + radius > w.left &&
                    ballX - radius < w.right &&
                    ballY + radius > w.top &&
                    ballY - radius < w.bottom
                ) {
                    if (velocityX > 0) ballX = w.left - radius
                    else ballX = w.right + radius
                    velocityX *= -0.7f
                }
            }

            // eje Y
            ballY += velocityY
            for (w in walls) {
                if (ballX + radius > w.left &&
                    ballX - radius < w.right &&
                    ballY + radius > w.top &&
                    ballY - radius < w.bottom
                ) {
                    if (velocityY > 0) ballY = w.top - radius
                    else ballY = w.bottom + radius
                    velocityY *= -0.7f
                }
            }

            // ⚽ GOLES
            if (goalTop.contains(Offset(ballX, ballY))) {
                scoreBottom++
                ballX = width / 2
                ballY = height / 2
                velocityX = 0f
                velocityY = 0f
            }

            if (goalBottom.contains(Offset(ballX, ballY))) {
                scoreTop++
                ballX = width / 2
                ballY = height / 2
                velocityX = 0f
                velocityY = 0f
            }

            // 🎨 DIBUJO
            drawRect(Color(0xFF2E7D32))

            drawRect(Color.Red, goalTop.topLeft, goalTop.size)
            drawRect(Color.Blue, goalBottom.topLeft, goalBottom.size)

            walls.forEach {
                drawRect(
                    Color.LightGray,
                    Offset(it.left, it.top),
                    androidx.compose.ui.geometry.Size(it.right - it.left, it.bottom - it.top)
                )
            }

            drawCircle(Color.White, radius, Offset(ballX, ballY))
        }
    }
}