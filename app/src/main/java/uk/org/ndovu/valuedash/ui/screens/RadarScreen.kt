package uk.org.ndovu.valuedash.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarScreen(
    radiusKm: Double,
    onScanComplete: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarTransition")

    // Expanding concentric circles animation
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseProgress"
    )

    // Sweeping radar beam line angle
    val sweepAngleDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SweepAngle"
    )

    // Automatically complete scan after simulated network ping & routing calculation
    LaunchedEffect(Unit) {
        delay(2500)
        onScanComplete()
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Pinging Regional Ledger",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
            color = primaryColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Scanning ${radiusKm.toInt()}km radius for OVH crowdsourced pricing...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2)
                val maxRadius = size.width / 2

                // Fixed concentric background rings
                val rings = listOf(0.25f, 0.5f, 0.75f, 1f)
                for (fraction in rings) {
                    drawCircle(
                        color = primaryColor.copy(alpha = 0.2f),
                        radius = maxRadius * fraction,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Crosshairs
                drawLine(
                    color = primaryColor.copy(alpha = 0.25f),
                    start = Offset(center.x, 0f),
                    end = Offset(center.x, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = primaryColor.copy(alpha = 0.25f),
                    start = Offset(0f, center.y),
                    end = Offset(size.width, center.y),
                    strokeWidth = 1.5.dp.toPx()
                )

                // Expanding pulsed ring
                val currentPulseRadius = maxRadius * pulseProgress
                val pulseAlpha = (1f - pulseProgress).coerceIn(0f, 1f)
                drawCircle(
                    color = secondaryColor.copy(alpha = pulseAlpha * 0.8f),
                    radius = currentPulseRadius,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Sweeping radar beam line
                val angleRad = Math.toRadians(sweepAngleDegrees.toDouble())
                val beamEnd = Offset(
                    x = (center.x + maxRadius * cos(angleRad)).toFloat(),
                    y = (center.y + maxRadius * sin(angleRad)).toFloat()
                )
                drawLine(
                    color = secondaryColor,
                    start = center,
                    end = beamEnd,
                    strokeWidth = 3.dp.toPx()
                )

                // Center radar ping dot
                drawCircle(
                    color = primaryColor,
                    radius = 6.dp.toPx(),
                    center = center
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Synthesizing True Cost & Hustler Splits...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
