package com.salmanajmal.fruitfrenzy.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun GameOverScreen(
    score: Int,
    highScore: Int,
    level: Int,
    isNewHighScore: Boolean,
    onPlayAgainClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Score count-up animation
    var displayScore by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(score) {
        val steps = 30
        val increment = score / steps
        repeat(steps) { step ->
            displayScore = minOf((step + 1) * increment, score)
            kotlinx.coroutines.delay(30)
        }
        displayScore = score
    }
    
    // New high score celebration
    val celebrationScale by rememberInfiniteTransition(label = "celebrate").animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    // Golden shimmer for high score
    val shimmerOffset by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    // Confetti particles state
    val confettiParticles = remember {
        if (isNewHighScore) {
            List(30) {
                ConfettiParticle(
                    x = Random.nextFloat(),
                    delay = Random.nextInt(500),
                    color = listOf(
                        Color(0xFFFFD700),
                        Color(0xFFFF5722),
                        Color(0xFF4CAF50),
                        Color(0xFF2196F3),
                        Color(0xFFE91E63),
                        Color(0xFF9C27B0)
                    ).random(),
                    size = Random.nextFloat() * 8 + 6
                )
            }
        } else emptyList()
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1B2A),
                        Color(0xFF1B263B),
                        Color(0xFF415A77)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Confetti animation for new high scores
        if (isNewHighScore) {
            confettiParticles.forEachIndexed { index, particle ->
                val infiniteTransition = rememberInfiniteTransition(label = "confetti$index")
                
                val yOffset by infiniteTransition.animateFloat(
                    initialValue = -50f,
                    targetValue = 900f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 3000 + particle.delay,
                            delayMillis = particle.delay,
                            easing = LinearEasing
                        ),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "confettiY$index"
                )
                
                val xWobble by infiniteTransition.animateFloat(
                    initialValue = -30f,
                    targetValue = 30f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(500 + index * 50, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "confettiX$index"
                )
                
                val rotation by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000 + index * 100, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "confettiRot$index"
                )
                
                Box(
                    modifier = Modifier
                        .offset(
                            x = (particle.x * 400 - 200 + xWobble).dp,
                            y = yOffset.dp
                        )
                        .rotate(rotation)
                        .size(particle.size.dp)
                        .background(particle.color, CircleShape)
                )
            }
        }
        
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Game Over Title with glow
            Text(
                text = "GAME OVER",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                style = androidx.compose.ui.text.TextStyle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE94560),
                            Color(0xFFFF6B6B)
                        )
                    )
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Score Card with glassmorphism
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Final Score
                Text(
                    text = "FINAL SCORE",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f),
                    letterSpacing = 2.sp
                )
                Text(
                    text = displayScore.toString(),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    style = if (isNewHighScore) {
                        androidx.compose.ui.text.TextStyle(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFFFD700),
                                    Color(0xFFFF9800),
                                    Color(0xFFFFD700)
                                ),
                                startX = shimmerOffset,
                                endX = shimmerOffset + 300f
                            )
                        )
                    } else {
                        androidx.compose.ui.text.TextStyle(color = Color(0xFFFFD700))
                    },
                    modifier = if (isNewHighScore) Modifier.scale(celebrationScale) else Modifier
                )
                
                // New High Score indicator
                if (isNewHighScore) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF4CAF50), Color(0xFF8BC34A))
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .scale(celebrationScale)
                    ) {
                        Text(
                            text = "🎉 NEW HIGH SCORE! 🎉",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "🏆", fontSize = 18.sp)
                        Text(
                            text = "Best: $highScore",
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(emoji = "📊", label = "Level", value = level.toString())
                    StatItem(emoji = "⭐", label = "Score/Level", value = "${score / level.coerceAtLeast(1)}")
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Buttons
            GameOverButton(
                text = "🔄 PLAY AGAIN",
                onClick = onPlayAgainClick,
                colors = listOf(Color(0xFF4CAF50), Color(0xFF388E3C)),
                glowColor = Color(0xFF4CAF50)
            )
            
            GameOverButton(
                text = "🏠 MAIN MENU",
                onClick = onMainMenuClick,
                colors = listOf(Color(0xFF546E7A), Color(0xFF37474F)),
                glowColor = Color(0xFF78909C)
            )
        }
    }
}

@Composable
private fun StatItem(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = emoji, fontSize = 24.sp)
        Text(
            text = value,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

private data class ConfettiParticle(
    val x: Float,
    val delay: Int,
    val color: Color,
    val size: Float
)

@Composable
private fun GameOverButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "buttonScale"
    )
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 4.dp else 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = glowColor.copy(alpha = 0.4f),
                spotColor = glowColor.copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(colors),
                RoundedCornerShape(18.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.3f),
                        Color.White.copy(alpha = 0.05f)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                        onClick()
                    }
                )
            }
            .padding(vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
