package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.ParticleEffect
import com.salmanajmal.fruitfrenzy.models.ParticleType
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ParticleEffects(
    particles: List<ParticleEffect>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        particles.forEach { particle ->
            when (particle.type) {
                ParticleType.JUICE_SPLASH -> JuiceSplash(particle)
                ParticleType.EXPLOSION -> Explosion(particle)
                ParticleType.STINK_CLOUD -> StinkCloud(particle)
                ParticleType.SPARKLE -> Sparkle(particle)
                ParticleType.FIREWORKS -> Fireworks(particle)
                ParticleType.PERFECT -> PerfectText(particle)
            }
        }
    }
}

@Composable
private fun JuiceSplash(particle: ParticleEffect) {
    val density = LocalDensity.current
    
    // Generate random particle positions once
    val splashParticles = remember(particle.id) {
        (0 until 8).map {
            val angle = (it * 45f + Random.nextFloat() * 20f) * (Math.PI / 180f)
            val distance = 30f + Random.nextFloat() * 40f
            Pair(angle.toFloat(), distance)
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            easing = FastOutSlowInEasing
        ),
        label = "splash"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = particle.x * size.width
        val centerY = particle.y * size.height
        
        splashParticles.forEach { (angle, distance) ->
            val currentDistance = distance * progress
            val x = centerX + cos(angle) * currentDistance
            val y = centerY + sin(angle) * currentDistance - (progress * 20f)
            
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val radius = 6f * (1f - progress * 0.5f)
            
            drawCircle(
                color = particle.color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun Explosion(particle: ParticleEffect) {
    val explosionParticles = remember(particle.id) {
        (0 until 16).map {
            val angle = it * 22.5f * (Math.PI / 180f)
            val distance = 50f + Random.nextFloat() * 50f
            Triple(angle.toFloat(), distance, Color(0xFFFF5722).copy(
                red = Random.nextFloat() * 0.3f + 0.7f,
                green = Random.nextFloat() * 0.3f,
                blue = 0f
            ))
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            easing = FastOutLinearInEasing
        ),
        label = "explosion"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = particle.x * size.width
        val centerY = particle.y * size.height
        
        // Central flash
        if (progress < 0.3f) {
            val flashAlpha = 1f - (progress / 0.3f)
            val flashRadius = 30f + progress * 50f
            drawCircle(
                color = Color.White.copy(alpha = flashAlpha),
                radius = flashRadius,
                center = Offset(centerX, centerY)
            )
        }
        
        // Flying particles
        explosionParticles.forEach { (angle, distance, color) ->
            val currentDistance = distance * progress
            val x = centerX + cos(angle) * currentDistance
            val y = centerY + sin(angle) * currentDistance + (progress * progress * 30f)
            
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val radius = 8f * (1f - progress * 0.7f)
            
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun StinkCloud(particle: ParticleEffect) {
    // Generate stink cloud particles (green/brown colors)
    val stinkParticles = remember(particle.id) {
        (0 until 12).map {
            val angle = Random.nextFloat() * 360f * (Math.PI / 180f)
            val distance = 20f + Random.nextFloat() * 40f
            val colorChoice = Random.nextFloat()
            val color = when {
                colorChoice < 0.33f -> Color(0xFF4A6B2A) // Dark green
                colorChoice < 0.66f -> Color(0xFF6B5B3A) // Brown
                else -> Color(0xFF8B9556) // Olive green
            }
            Triple(angle.toFloat(), distance, color)
        }
    }
    
    // Fly particles that buzz around
    val flyParticles = remember(particle.id) {
        (0 until 5).map {
            val startAngle = Random.nextFloat() * 360f
            val radius = 25f + Random.nextFloat() * 20f
            Pair(startAngle, radius)
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            easing = FastOutSlowInEasing
        ),
        label = "stink"
    )
    
    // Fly buzzing animation
    val flyAngle by rememberInfiniteTransition(label = "fly").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flyBuzz"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = particle.x * size.width
        val centerY = particle.y * size.height
        
        // Draw stink cloud (rising, expanding green/brown particles)
        stinkParticles.forEach { (angle, distance, color) ->
            val expandProgress = progress * 1.5f
            val currentDistance = distance * expandProgress
            val riseAmount = progress * 60f // Rise upward
            val x = centerX + cos(angle) * currentDistance
            val y = centerY + sin(angle) * currentDistance - riseAmount
            
            val alpha = (1f - progress * 0.8f).coerceIn(0f, 0.8f)
            val radius = (8f + progress * 4f) * (1f - progress * 0.3f)
            
            // Draw fuzzy cloud particle
            drawCircle(
                color = color.copy(alpha = alpha * 0.5f),
                radius = radius * 1.5f,
                center = Offset(x, y)
            )
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, y)
            )
        }
        
        // Draw flies buzzing around
        if (progress < 0.8f) {
            flyParticles.forEach { (startAngle, radius) ->
                val currentAngle = (startAngle + flyAngle) * (Math.PI / 180f).toFloat()
                val flyX = centerX + cos(currentAngle) * radius * (1f - progress * 0.5f)
                val flyY = centerY + sin(currentAngle) * radius * (1f - progress * 0.5f) - progress * 40f
                
                val alpha = (1f - progress * 1.2f).coerceIn(0f, 1f)
                
                // Fly body
                drawCircle(
                    color = Color.Black.copy(alpha = alpha),
                    radius = 3f,
                    center = Offset(flyX, flyY)
                )
            }
        }
    }
}

@Composable
private fun Sparkle(particle: ParticleEffect) {
    val sparkles = remember(particle.id) {
        (0 until 6).map {
            val angle = Random.nextFloat() * 360f * (Math.PI / 180f)
            val distance = Random.nextFloat() * 30f
            Pair(angle.toFloat(), distance)
        }
    }
    
    val progress by rememberInfiniteTransition(label = "sparkle").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = particle.x * size.width
        val centerY = particle.y * size.height
        
        sparkles.forEachIndexed { index, (angle, distance) ->
            val phase = (index * 0.2f + progress) % 1f
            val x = centerX + cos(angle) * distance
            val y = centerY + sin(angle) * distance
            
            val alpha = sin(phase * Math.PI).toFloat()
            
            drawCircle(
                color = particle.color.copy(alpha = alpha),
                radius = 4f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun Fireworks(particle: ParticleEffect) {
    val density = LocalDensity.current
    
    val fireworkTrails = remember(particle.id) {
        (0 until 12).map {
            val angle = it * 30f * (Math.PI / 180f)
            val distance = 80f + Random.nextFloat() * 40f
            val color = listOf(
                Color(0xFFFF5722),
                Color(0xFFFFD700),
                Color(0xFF4CAF50),
                Color(0xFF2196F3),
                Color(0xFFE91E63)
            ).random()
            Triple(angle.toFloat(), distance, color)
        }
    }
    
    val progress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            easing = FastOutSlowInEasing
        ),
        label = "fireworks"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = particle.x * size.width
        val centerY = particle.y * size.height
        
        fireworkTrails.forEach { (angle, distance, color) ->
            val currentDistance = distance * progress
            val x = centerX + cos(angle) * currentDistance
            val y = centerY + sin(angle) * currentDistance + (progress * progress * 40f)
            
            // Draw trail
            val trailLength = 5
            for (i in 0 until trailLength) {
                val trailProgress = (progress - i * 0.03f).coerceIn(0f, 1f)
                val tx = centerX + cos(angle) * (distance * trailProgress)
                val ty = centerY + sin(angle) * (distance * trailProgress) + (trailProgress * trailProgress * 40f)
                
                val alpha = ((1f - progress) * (1f - i * 0.2f)).coerceIn(0f, 1f)
                val radius = (6f - i) * (1f - progress * 0.5f)
                
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius.coerceAtLeast(1f),
                    center = Offset(tx, ty)
                )
            }
        }
    }
}

@Composable
private fun PerfectText(particle: ParticleEffect) {
    val density = LocalDensity.current
    
    val scale by animateFloatAsState(
        targetValue = 1.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = 0f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            delayMillis = 200
        ),
        label = "alpha"
    )
    
    val yOffset by animateFloatAsState(
        targetValue = -50f,
        animationSpec = tween(
            durationMillis = particle.duration.toInt(),
            easing = FastOutSlowInEasing
        ),
        label = "yOffset"
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Text(
            text = "PERFECT!",
            color = Color(0xFFFFD700).copy(alpha = 1f - alpha),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .offset(
                    x = with(density) { (particle.x * 1000).toDp() - 50.dp },
                    y = with(density) { (particle.y * 1800 + yOffset).toDp() }
                )
                .scale(scale)
                .alpha(1f - alpha)
        )
    }
}

/**
 * Modifier extension for screen shake effect
 */
@Composable
fun Modifier.screenShake(isShaking: Boolean): Modifier {
    if (!isShaking) return this
    
    val shakeX by rememberInfiniteTransition(label = "shakeX").animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(50, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "x"
    )
    
    val shakeY by rememberInfiniteTransition(label = "shakeY").animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(60, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "y"
    )
    
    return this.offset(x = shakeX.dp, y = shakeY.dp)
}
