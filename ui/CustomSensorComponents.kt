package com.example.pw20.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Базовий користувацький компонент: бульбашковий індикатор нахилу шафи автоматики.
 */
@Composable
fun TiltBubbleIndicator(accelX: Float, accelY: Float, modifier: Modifier = Modifier) {
    val animX by animateFloatAsState(targetValue = accelX.coerceIn(-9.8f, 9.8f), label = "tiltX")
    val animY by animateFloatAsState(targetValue = accelY.coerceIn(-9.8f, 9.8f), label = "tiltY")

    Box(
        modifier = modifier
            .size(180.dp)
            .clip(CircleShape)
            .background(Color(0xFFECEFF1))
            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawLine(Color.Gray.copy(alpha = 0.4f), Offset(0f, center.y), Offset(size.width, center.y), 1.5f)
            drawLine(Color.Gray.copy(alpha = 0.4f), Offset(center.x, 0f), Offset(center.x, size.height), 1.5f)

            val maxShift = size.minDimension * 0.36f
            val dotX = center.x - (animX / 9.8f) * maxShift
            val dotY = center.y + (animY / 9.8f) * maxShift
            drawCircle(
                color = Color(0xFFD84315),
                radius = 16.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }
    }
}

/**
 * Середній користувацький компонент: плавна анімована кругова шкала прискорення/нахилу.
 */
@Composable
fun AnimatedRadialTiltGauge(totalAccel: Float, accentColor: Color) {
    val tiltIntensity = ((totalAccel - 9.81f).let { kotlin.math.abs(it) } + 1.5f).coerceIn(0f, 15f)
    val animatedSweep by animateFloatAsState(
        targetValue = (tiltIntensity / 15f) * 240f,
        label = "radialSweep"
    )

    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx()
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(stroke / 2f, stroke / 2f)

            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = 150f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(String.format("%.2f", totalAccel), style = MaterialTheme.typography.headlineSmall)
            Text("м/с²", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Просунутий користувацький компонент: векторний компас, що одночасно
 * відображає вектор нахилу (акселерометр) та дугу обертання (гіроскоп)
 * із підтримкою налаштування кольору, масштабу та сітки.
 */
@Composable
fun DualSensorVectorCompass(
    accelX: Float,
    accelY: Float,
    angularSpeed: Float,
    accentColor: Color,
    scaleFactor: Float,
    showGrid: Boolean
) {
    val animAx by animateFloatAsState(targetValue = accelX, label = "vecX")
    val animAy by animateFloatAsState(targetValue = accelY, label = "vecY")
    val animGyro by animateFloatAsState(targetValue = angularSpeed.coerceIn(0f, 6f), label = "vecGyro")

    val baseSize = (210f * scaleFactor).dp

    Box(modifier = Modifier.size(baseSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.42f

            if (showGrid) {
                drawCircle(Color.LightGray.copy(alpha = 0.5f), radius = radius, center = center, style = Stroke(2f))
                drawCircle(Color.LightGray.copy(alpha = 0.35f), radius = radius * 0.5f, center = center, style = Stroke(1.5f))
                drawLine(Color.LightGray.copy(alpha = 0.4f), Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.5f)
                drawLine(Color.LightGray.copy(alpha = 0.4f), Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.5f)
            }

            // Зовнішня дуга гіроскопа (кутова швидкість)
            val gyroSweep = (animGyro / 6f) * 360f
            drawArc(
                color = Color(0xFFD84315),
                startAngle = -90f,
                sweepAngle = gyroSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )

            // Вектор нахилу акселерометра
            val normMag = (sqrt(animAx * animAx + animAy * animAy) / 9.8f).coerceIn(0.1f, 1f)
            val angle = atan2(animAy.toDouble(), (-animAx).toDouble())
            val tip = Offset(
                x = center.x + (cos(angle) * radius * 0.85f * normMag).toFloat(),
                y = center.y + (sin(angle) * radius * 0.85f * normMag).toFloat()
            )
            drawLine(color = accentColor, start = center, end = tip, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color = accentColor, radius = 7.dp.toPx(), center = tip)
            drawCircle(color = Color.DarkGray, radius = 5.dp.toPx(), center = center)
        }
    }
}