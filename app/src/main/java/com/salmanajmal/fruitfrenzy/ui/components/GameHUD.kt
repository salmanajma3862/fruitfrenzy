package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.GameState
import com.salmanajmal.fruitfrenzy.models.PowerUpType
import kotlin.math.roundToInt

@Composable
fun GameHUD(
    gameState: GameState,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Level progress bar at very top with shimmer
        LevelProgressBar(
            level = gameState.level,
            progress = gameState.levelProgress,
            levelName = gameState.currentLevel.name
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Main HUD row with pause button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Lives with heartbeat
            LivesDisplay(lives = gameState.lives)
            
            // Center: Score with glow
            ScoreDisplay(
                score = gameState.score,
                highScore = gameState.highScore
            )
            
            // Right: Combo + Pause
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ComboDisplay(
                    combo = gameState.combo,
                    multiplier = gameState.comboMultiplier
                )
                
                // Pause button
                PauseButton(onClick = onPauseClick)
            }
        }
        
        // Active power-up indicator
        gameState.activePowerUp?.let { powerUp ->
            if (!powerUp.isExpired) {
                Spacer(modifier = Modifier.height(8.dp))
                PowerUpIndicator(
                    type = powerUp.type,
                    remainingMs = powerUp.remainingTime,
                    totalMs = powerUp.duration
                )
            }
        }
        
        // Status effects
        if (gameState.isStunned || gameState.controlsReversed) {
            Spacer(modifier = Modifier.height(4.dp))
            StatusEffects(
                isStunned = gameState.isStunned,
                controlsReversed = gameState.controlsReversed
            )
        }
    }
}

@Composable
private fun PauseButton(onClick: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "pauseScale"
    )
    
    Box(
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF546E7A),
                        Color(0xFF37474F)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.2f),
                shape = CircleShape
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
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "⏸",
            fontSize = 18.sp
        )
    }
}

@Composable
private fun LevelProgressBar(
    level: Int,
    progress: Float,
    levelName: String
) {
    // Shimmer animation for progress bar
    val shimmerOffset by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Level badge
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF2196F3), Color(0xFF1976D2))
                        ),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Level $level",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = levelName,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Enhanced progress bar with shimmer effect
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF4CAF50),
                                Color(0xFF8BC34A),
                                Color(0xFF4CAF50)
                            ),
                            startX = shimmerOffset * 500f,
                            endX = shimmerOffset * 500f + 200f
                        ),
                        RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

@Composable
private fun LivesDisplay(lives: Float) {
    val fullHearts = lives.toInt()
    val hasHalfHeart = lives % 1 >= 0.5f
    val isLowLife = lives <= 1f
    
    // Heartbeat animation when low on lives
    val heartbeatScale by rememberInfiniteTransition(label = "heartbeat").animateFloat(
        initialValue = 1f,
        targetValue = if (isLowLife) 1.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isLowLife) 400 else 1000,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beat"
    )
    
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Show hearts with heartbeat effect on last heart
        repeat(fullHearts) { index ->
            val shouldBeat = isLowLife && index == fullHearts - 1
            Text(
                text = "❤️",
                fontSize = 24.sp,
                modifier = Modifier.scale(if (shouldBeat) heartbeatScale else 1f)
            )
        }
        
        if (hasHalfHeart) {
            Text(
                text = "💔",
                fontSize = 24.sp,
                modifier = Modifier.scale(if (isLowLife && fullHearts == 0) heartbeatScale else 1f)
            )
        }
        
        // Empty hearts for max lives indicator
        val emptyHearts = 5 - fullHearts - (if (hasHalfHeart) 1 else 0)
        repeat(emptyHearts.coerceAtMost(2)) {
            Text(
                text = "🖤",
                fontSize = 18.sp,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

@Composable
private fun ScoreDisplay(
    score: Int,
    highScore: Int
) {
    var previousScore by remember { mutableIntStateOf(score) }
    
    // Shimmer effect for score
    val shimmerOffset by rememberInfiniteTransition(label = "scoreShimmer").animateFloat(
        initialValue = 0f,
        targetValue = 500f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    
    // Pop animation on score change
    val scale by animateFloatAsState(
        targetValue = if (score != previousScore) 1.3f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale",
        finishedListener = { previousScore = score }
    )
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = score.toString(),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            style = androidx.compose.ui.text.TextStyle(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFFD700),
                        Color(0xFFFFA000),
                        Color(0xFFFFD700)
                    ),
                    startX = shimmerOffset,
                    endX = shimmerOffset + 200f
                )
            ),
            modifier = Modifier.scale(scale)
        )
        
        if (highScore > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "🏆",
                    fontSize = 12.sp
                )
                Text(
                    text = "$highScore",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun ComboDisplay(
    combo: Int,
    multiplier: Int
) {
    if (combo >= 3) {
        val pulseAnimation by rememberInfiniteTransition(label = "combo").animateFloat(
            initialValue = 1f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(300, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        
        val multiplierColor by animateColorAsState(
            targetValue = when (multiplier) {
                5 -> Color(0xFFFF5722)
                3 -> Color(0xFFFF9800)
                else -> Color(0xFFFFEB3B)
            },
            animationSpec = tween(300),
            label = "color"
        )
        
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "${multiplier}x",
                color = multiplierColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.scale(pulseAnimation)
            )
            Text(
                text = "Combo: $combo",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
        }
    } else {
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "1x",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 20.sp
            )
        }
    }
}

@Composable
private fun PowerUpIndicator(
    type: PowerUpType,
    remainingMs: Long,
    totalMs: Long
) {
    val emoji = when (type) {
        PowerUpType.MAGNET -> "🧲"
        PowerUpType.SHIELD -> "🛡️"
        PowerUpType.SLOW_MO -> "🎯"
        PowerUpType.SIZE_UP -> "🔄"
        PowerUpType.SCORE_BOOST -> "✨"
    }
    
    val color = when (type) {
        PowerUpType.MAGNET -> Color(0xFF2196F3)
        PowerUpType.SHIELD -> Color(0xFF00BCD4)
        PowerUpType.SLOW_MO -> Color(0xFF3F51B5)
        PowerUpType.SIZE_UP -> Color(0xFF9C27B0)
        PowerUpType.SCORE_BOOST -> Color(0xFFFFD700)
    }
    
    val progress = remainingMs.toFloat() / totalMs
    val seconds = (remainingMs / 1000f).roundToInt()
    
    Row(
        modifier = Modifier
            .background(color.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = emoji, fontSize = 20.sp)
        
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(6.dp)
                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .background(color, RoundedCornerShape(3.dp))
            )
        }
        
        Text(
            text = "${seconds}s",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatusEffects(
    isStunned: Boolean,
    controlsReversed: Boolean
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isStunned) {
            val shake by rememberInfiniteTransition(label = "stun").animateFloat(
                initialValue = -3f,
                targetValue = 3f,
                animationSpec = infiniteRepeatable(
                    animation = tween(50),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "shake"
            )
            
            Box(
                modifier = Modifier
                    .offset(x = shake.dp)
                    .background(Color(0xFFD32F2F).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "🌶️ STUNNED!",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        if (controlsReversed) {
            val flash by rememberInfiniteTransition(label = "flash").animateFloat(
                initialValue = 0.5f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(200),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "flash"
            )
            
            Box(
                modifier = Modifier
                    .background(Color(0xFFFFEB3B).copy(alpha = 0.8f * flash), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "⚡ REVERSED!",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
