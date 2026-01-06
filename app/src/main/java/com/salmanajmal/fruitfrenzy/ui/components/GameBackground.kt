package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.salmanajmal.fruitfrenzy.models.BackgroundType
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameBackground(
    backgroundType: BackgroundType,
    modifier: Modifier = Modifier
) {
    when (backgroundType) {
        BackgroundType.ORCHARD -> OrchardBackground(modifier)
        BackgroundType.STORM -> StormBackground(modifier)
        BackgroundType.SUNSET -> SunsetBackground(modifier)
        BackgroundType.NIGHT -> NightBackground(modifier)
    }
}

@Composable
private fun OrchardBackground(modifier: Modifier) {
    // Animated sun position
    val sunOffset by rememberInfiniteTransition(label = "sun").animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunOffset"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF87CEEB), // Sky blue
                        Color(0xFFB0E0E6), // Powder blue
                        Color(0xFF90EE90)  // Light green grass hint
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Sun
            drawCircle(
                color = Color(0xFFFFF176),
                radius = 60f,
                center = Offset(size.width * 0.8f, 80f + sunOffset)
            )
            
            // Sun glow
            drawCircle(
                color = Color(0xFFFFF176).copy(alpha = 0.3f),
                radius = 90f,
                center = Offset(size.width * 0.8f, 80f + sunOffset)
            )
            
            // Simple tree silhouettes
            val treePositions = listOf(0.1f, 0.3f, 0.6f, 0.85f)
            treePositions.forEach { xRatio ->
                val treeX = size.width * xRatio
                val treeY = size.height * 0.7f
                
                // Tree trunk
                drawRect(
                    color = Color(0xFF5D4037),
                    topLeft = Offset(treeX - 8f, treeY),
                    size = androidx.compose.ui.geometry.Size(16f, 80f)
                )
                
                // Tree foliage (circles)
                drawCircle(
                    color = Color(0xFF4CAF50),
                    radius = 40f,
                    center = Offset(treeX, treeY - 20f)
                )
                drawCircle(
                    color = Color(0xFF388E3C),
                    radius = 30f,
                    center = Offset(treeX - 20f, treeY)
                )
                drawCircle(
                    color = Color(0xFF66BB6A),
                    radius = 30f,
                    center = Offset(treeX + 20f, treeY)
                )
            }
            
            // Ground
            drawRect(
                color = Color(0xFF8BC34A),
                topLeft = Offset(0f, size.height * 0.85f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.15f)
            )
        }
    }
}

@Composable
private fun StormBackground(modifier: Modifier) {
    // Cloud movement
    val cloudOffset by rememberInfiniteTransition(label = "clouds").animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cloudOffset"
    )
    
    // Lightning flash
    val lightning by rememberInfiniteTransition(label = "lightning").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 5000
                0f at 0
                0f at 2000
                1f at 2050
                0f at 2100
                0.5f at 2150
                0f at 2200
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "flash"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF37474F).copy(alpha = 1f - lightning * 0.3f),
                        Color(0xFF546E7A),
                        Color(0xFF78909C)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Dark clouds
            val cloudPositions = listOf(
                Offset(size.width * 0.2f + cloudOffset, 100f),
                Offset(size.width * 0.5f + cloudOffset * 0.7f, 60f),
                Offset(size.width * 0.8f + cloudOffset * 0.5f, 120f)
            )
            
            cloudPositions.forEach { pos ->
                // Cloud shape (overlapping circles)
                drawCircle(color = Color(0xFF455A64), radius = 60f, center = pos)
                drawCircle(color = Color(0xFF455A64), radius = 50f, center = pos + Offset(-40f, 10f))
                drawCircle(color = Color(0xFF455A64), radius = 50f, center = pos + Offset(40f, 10f))
                drawCircle(color = Color(0xFF455A64), radius = 40f, center = pos + Offset(0f, 20f))
            }
            
            // Lightning flash overlay
            if (lightning > 0) {
                drawRect(
                    color = Color.White.copy(alpha = lightning * 0.2f),
                    topLeft = Offset.Zero,
                    size = size
                )
            }
        }
    }
}

@Composable
private fun SunsetBackground(modifier: Modifier) {
    // Animated gradient shift
    val colorShift by rememberInfiniteTransition(label = "sunset").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shift"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A237E).copy(alpha = 0.3f + colorShift * 0.2f), // Deep blue
                        Color(0xFFFF5722), // Deep orange
                        Color(0xFFFF9800), // Orange
                        Color(0xFFFFEB3B).copy(alpha = 0.8f)  // Yellow
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Setting sun
            val sunY = size.height * 0.6f + colorShift * 20f
            
            drawCircle(
                color = Color(0xFFFF5722),
                radius = 80f,
                center = Offset(size.width * 0.5f, sunY)
            )
            
            // Sun glow
            drawCircle(
                color = Color(0xFFFF9800).copy(alpha = 0.4f),
                radius = 120f,
                center = Offset(size.width * 0.5f, sunY)
            )
            
            // Silhouette hills
            drawOval(
                color = Color(0xFF212121),
                topLeft = Offset(-100f, size.height * 0.75f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.6f, 200f)
            )
            drawOval(
                color = Color(0xFF212121),
                topLeft = Offset(size.width * 0.4f, size.height * 0.78f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.7f, 180f)
            )
        }
    }
}

@Composable
private fun NightBackground(modifier: Modifier) {
    // Stars twinkling
    val starPhase by rememberInfiniteTransition(label = "stars").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle"
    )
    
    // Generate random stars once
    val stars = remember {
        (0 until 50).map {
            Triple(
                Random.nextFloat(), // x
                Random.nextFloat() * 0.7f, // y (upper portion)
                Random.nextFloat() // phase offset
            )
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1B2A), // Very dark blue
                        Color(0xFF1B263B),
                        Color(0xFF415A77)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Moon
            drawCircle(
                color = Color(0xFFF5F5DC),
                radius = 40f,
                center = Offset(size.width * 0.15f, 100f)
            )
            
            // Moon glow
            drawCircle(
                color = Color(0xFFF5F5DC).copy(alpha = 0.2f),
                radius = 70f,
                center = Offset(size.width * 0.15f, 100f)
            )
            
            // Stars
            stars.forEach { (x, y, phaseOffset) ->
                val twinkle = sin((starPhase + phaseOffset) * 2 * Math.PI).toFloat()
                val alpha = 0.5f + twinkle * 0.5f
                val radius = 1.5f + twinkle
                
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(x * size.width, y * size.height)
                )
            }
            
            // Shooting star occasionally
            if (starPhase > 0.8f) {
                val shootProgress = (starPhase - 0.8f) / 0.2f
                val startX = size.width * 0.7f
                val startY = size.height * 0.1f
                val endX = size.width * 0.3f
                val endY = size.height * 0.4f
                
                val currentX = startX + (endX - startX) * shootProgress
                val currentY = startY + (endY - startY) * shootProgress
                
                drawLine(
                    color = Color.White.copy(alpha = 1f - shootProgress),
                    start = Offset(currentX, currentY),
                    end = Offset(currentX + 30f, currentY - 15f),
                    strokeWidth = 2f
                )
            }
        }
    }
}
