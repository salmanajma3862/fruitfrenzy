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
        BackgroundType.BEACH -> BeachBackground(modifier)
        BackgroundType.FOREST -> ForestBackground(modifier)
        BackgroundType.UNDERWATER -> UnderwaterBackground(modifier)
        BackgroundType.SPACE -> SpaceBackground(modifier)
        BackgroundType.CANDY -> CandyBackground(modifier)
        BackgroundType.VOLCANIC -> VolcanicBackground(modifier)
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

@Composable
private fun BeachBackground(modifier: Modifier) {
    // Animated wave movement
    val waveOffset by rememberInfiniteTransition(label = "waves").animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF87CEEB), // Light sky blue
                        Color(0xFF00BFFF), // Deep sky blue
                        Color(0xFF20B2AA)  // Light sea green
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Sun
            drawCircle(
                color = Color(0xFFFFD700),
                radius = 50f,
                center = Offset(size.width * 0.85f, 80f)
            )
            drawCircle(
                color = Color(0xFFFFD700).copy(alpha = 0.3f),
                radius = 80f,
                center = Offset(size.width * 0.85f, 80f)
            )
            
            // Palm tree
            val palmX = size.width * 0.15f
            val palmY = size.height * 0.65f
            drawRect(
                color = Color(0xFF8B4513),
                topLeft = Offset(palmX - 10f, palmY),
                size = androidx.compose.ui.geometry.Size(20f, 120f)
            )
            // Palm leaves
            for (i in 0 until 5) {
                val angle = i * 72f
                val leafX = palmX + sin(Math.toRadians(angle.toDouble())).toFloat() * 60f
                drawCircle(
                    color = Color(0xFF228B22),
                    radius = 35f,
                    center = Offset(leafX, palmY - 20f)
                )
            }
            
            // Beach/Sand
            drawRect(
                color = Color(0xFFFFE4B5),
                topLeft = Offset(0f, size.height * 0.75f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.25f)
            )
            
            // Animated waves
            val waveY = size.height * 0.72f
            for (i in 0 until 5) {
                val xPos = (waveOffset + i * 100f) % (size.width + 100f) - 50f
                drawCircle(
                    color = Color(0xFF00CED1).copy(alpha = 0.6f),
                    radius = 30f,
                    center = Offset(xPos, waveY)
                )
            }
        }
    }
}

@Composable
private fun ForestBackground(modifier: Modifier) {
    // Firefly animation
    val fireflyPhase by rememberInfiniteTransition(label = "fireflies").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow"
    )
    
    val fireflies = remember {
        (0 until 20).map {
            Triple(Random.nextFloat(), Random.nextFloat() * 0.7f, Random.nextFloat())
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A3D1A), // Dark green
                        Color(0xFF2E5A2E), // Forest green
                        Color(0xFF3D7A3D)  // Lighter forest
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Tree silhouettes
            val treePositions = listOf(0.1f, 0.25f, 0.45f, 0.7f, 0.9f)
            treePositions.forEach { xRatio ->
                val treeX = size.width * xRatio
                val treeHeight = 150f + Random.nextFloat() * 100f
                
                // Trunk
                drawRect(
                    color = Color(0xFF4A3728),
                    topLeft = Offset(treeX - 15f, size.height - treeHeight),
                    size = androidx.compose.ui.geometry.Size(30f, treeHeight)
                )
                
                // Foliage triangles
                for (layer in 0 until 3) {
                    val layerY = size.height - treeHeight - layer * 40f
                    drawCircle(
                        color = Color(0xFF228B22),
                        radius = 50f - layer * 10f,
                        center = Offset(treeX, layerY)
                    )
                }
            }
            
            // Ground moss
            drawRect(
                color = Color(0xFF355E3B),
                topLeft = Offset(0f, size.height * 0.85f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.15f)
            )
            
            // Magical fireflies
            fireflies.forEach { (x, y, phase) ->
                val glow = sin((fireflyPhase + phase) * 2 * Math.PI).toFloat()
                val alpha = 0.3f + glow * 0.7f
                drawCircle(
                    color = Color(0xFFFFFF00).copy(alpha = alpha.coerceIn(0f, 1f)),
                    radius = 3f + glow * 2f,
                    center = Offset(x * size.width, y * size.height + 100f)
                )
            }
        }
    }
}

@Composable
private fun UnderwaterBackground(modifier: Modifier) {
    // Bubble animation
    val bubbleOffset by rememberInfiniteTransition(label = "bubbles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubbleFlow"
    )
    
    val bubbles = remember {
        (0 until 15).map {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 15f + 5f)
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF001F3F), // Deep ocean blue
                        Color(0xFF003366),
                        Color(0xFF006699)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Light rays from surface
            for (i in 0 until 4) {
                val rayX = size.width * (0.2f + i * 0.2f)
                drawLine(
                    color = Color(0xFF87CEFA).copy(alpha = 0.2f),
                    start = Offset(rayX, 0f),
                    end = Offset(rayX + 50f, size.height * 0.6f),
                    strokeWidth = 40f
                )
            }
            
            // Seaweed
            for (i in 0 until 6) {
                val seaweedX = size.width * (i.toFloat() / 6f + 0.05f)
                drawRect(
                    color = Color(0xFF2E8B57),
                    topLeft = Offset(seaweedX, size.height * 0.7f),
                    size = androidx.compose.ui.geometry.Size(10f, size.height * 0.3f)
                )
            }
            
            // Animated bubbles rising
            bubbles.forEach { (x, startY, radius) ->
                val animatedY = (startY + bubbleOffset) % 1.2f
                val yPos = size.height * (1f - animatedY)
                if (yPos > 0) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = radius,
                        center = Offset(x * size.width, yPos)
                    )
                }
            }
            
            // Small fish silhouettes
            drawCircle(
                color = Color(0xFFFF6B6B).copy(alpha = 0.7f),
                radius = 15f,
                center = Offset(size.width * 0.3f, size.height * 0.4f)
            )
            drawCircle(
                color = Color(0xFF6BCB77).copy(alpha = 0.7f),
                radius = 12f,
                center = Offset(size.width * 0.7f, size.height * 0.3f)
            )
        }
    }
}

@Composable
private fun SpaceBackground(modifier: Modifier) {
    // Star twinkle animation
    val starPhase by rememberInfiniteTransition(label = "space_stars").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle"
    )
    
    val stars = remember {
        (0 until 60).map {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat())
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C0C0C), // Deep black
                        Color(0xFF1A0A2E), // Dark purple
                        Color(0xFF16213E)  // Dark blue
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Stars
            stars.forEach { (x, y, phase) ->
                val twinkle = sin((starPhase + phase) * 2 * Math.PI).toFloat()
                val alpha = 0.4f + twinkle * 0.6f
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = 1.5f + twinkle,
                    center = Offset(x * size.width, y * size.height)
                )
            }
            
            // Planet (Saturn-like)
            val planetX = size.width * 0.75f
            val planetY = size.height * 0.25f
            drawCircle(
                color = Color(0xFFDEB887),
                radius = 45f,
                center = Offset(planetX, planetY)
            )
            // Ring
            drawOval(
                color = Color(0xFFD2B48C).copy(alpha = 0.6f),
                topLeft = Offset(planetX - 70f, planetY - 10f),
                size = androidx.compose.ui.geometry.Size(140f, 20f)
            )
            
            // Small distant planet
            drawCircle(
                color = Color(0xFF6A5ACD),
                radius = 20f,
                center = Offset(size.width * 0.2f, size.height * 0.15f)
            )
            
            // Nebula glow
            drawCircle(
                color = Color(0xFF9370DB).copy(alpha = 0.15f),
                radius = 150f,
                center = Offset(size.width * 0.4f, size.height * 0.6f)
            )
            drawCircle(
                color = Color(0xFF4169E1).copy(alpha = 0.1f),
                radius = 100f,
                center = Offset(size.width * 0.6f, size.height * 0.5f)
            )
        }
    }
}

@Composable
private fun CandyBackground(modifier: Modifier) {
    // Candy bobbing animation
    val bobOffset by rememberInfiniteTransition(label = "candy_bob").animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFB6C1), // Light pink
                        Color(0xFFFFDAB9), // Peach
                        Color(0xFFE6E6FA)  // Lavender
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Striped candy canes
            val candyPositions = listOf(0.1f, 0.3f, 0.7f, 0.9f)
            candyPositions.forEachIndexed { index, xRatio ->
                val candyX = size.width * xRatio
                val candyY = size.height * 0.75f + if (index % 2 == 0) bobOffset else -bobOffset
                
                // Candy stick
                drawRect(
                    color = Color.White,
                    topLeft = Offset(candyX - 8f, candyY),
                    size = androidx.compose.ui.geometry.Size(16f, 100f)
                )
                // Red stripes
                for (stripe in 0 until 4) {
                    drawRect(
                        color = Color(0xFFFF69B4),
                        topLeft = Offset(candyX - 8f, candyY + stripe * 25f),
                        size = androidx.compose.ui.geometry.Size(16f, 12f)
                    )
                }
            }
            
            // Lollipops
            val lollipopColors = listOf(Color(0xFFFF6B6B), Color(0xFF4ECDC4), Color(0xFFFFA500))
            lollipopColors.forEachIndexed { index, color ->
                val lollipopX = size.width * (0.2f + index * 0.3f)
                val lollipopY = 120f + bobOffset * (if (index % 2 == 0) 1 else -1)
                
                // Stick
                drawRect(
                    color = Color.White,
                    topLeft = Offset(lollipopX - 4f, lollipopY + 30f),
                    size = androidx.compose.ui.geometry.Size(8f, 60f)
                )
                // Circle candy
                drawCircle(
                    color = color,
                    radius = 35f,
                    center = Offset(lollipopX, lollipopY)
                )
                // Swirl
                drawCircle(
                    color = Color.White.copy(alpha = 0.5f),
                    radius = 20f,
                    center = Offset(lollipopX, lollipopY)
                )
            }
            
            // Ground (frosting-like)
            drawRect(
                color = Color(0xFFFFE4E1),
                topLeft = Offset(0f, size.height * 0.85f),
                size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.15f)
            )
        }
    }
}

@Composable
private fun VolcanicBackground(modifier: Modifier) {
    // Lava glow animation
    val lavaGlow by rememberInfiniteTransition(label = "lava").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    // Ember particles
    val emberPhase by rememberInfiniteTransition(label = "embers").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "emberFloat"
    )
    
    val embers = remember {
        (0 until 20).map {
            Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat())
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A0A0A), // Very dark red/black
                        Color(0xFF3D0C02), // Dark maroon
                        Color(0xFF8B0000)  // Dark red
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Volcanic mountain silhouette
            val volcanoPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width * 0.3f, size.height * 0.5f)
                lineTo(size.width * 0.45f, size.height * 0.35f)
                lineTo(size.width * 0.55f, size.height * 0.35f)
                lineTo(size.width * 0.7f, size.height * 0.5f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(
                path = volcanoPath,
                color = Color(0xFF2D0A0A)
            )
            
            // Lava at the top
            drawOval(
                color = Color(0xFFFF4500).copy(alpha = lavaGlow),
                topLeft = Offset(size.width * 0.4f, size.height * 0.32f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.2f, 30f)
            )
            drawOval(
                color = Color(0xFFFF6600).copy(alpha = lavaGlow * 0.7f),
                topLeft = Offset(size.width * 0.35f, size.height * 0.30f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.3f, 40f)
            )
            
            // Lava rivers
            drawRect(
                color = Color(0xFFFF4500).copy(alpha = lavaGlow * 0.8f),
                topLeft = Offset(size.width * 0.48f, size.height * 0.4f),
                size = androidx.compose.ui.geometry.Size(15f, size.height * 0.6f)
            )
            
            // Floating embers
            embers.forEach { (x, startY, phase) ->
                val animatedY = 1f - ((startY + emberPhase + phase) % 1.2f)
                val yPos = size.height * animatedY
                if (yPos > 0 && yPos < size.height) {
                    val alpha = (1f - animatedY).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFFFF6600).copy(alpha = alpha * 0.8f),
                        radius = 3f + Random.nextFloat() * 2f,
                        center = Offset(size.width * (0.3f + x * 0.4f), yPos)
                    )
                }
            }
            
            // Ground lava pool
            drawOval(
                color = Color(0xFFDC143C).copy(alpha = lavaGlow),
                topLeft = Offset(-50f, size.height * 0.9f),
                size = androidx.compose.ui.geometry.Size(size.width + 100f, 100f)
            )
        }
    }
}
