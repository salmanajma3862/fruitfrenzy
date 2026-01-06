package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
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
        // Level progress bar at very top
        LevelProgressBar(
            level = gameState.level,
            progress = gameState.levelProgress,
            levelName = gameState.currentLevel.name
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Main HUD row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Lives
            LivesDisplay(lives = gameState.lives)
            
            // Center: Score
            ScoreDisplay(
                score = gameState.score,
                highScore = gameState.highScore
            )
            
            // Right: Combo
            ComboDisplay(
                combo = gameState.combo,
                multiplier = gameState.comboMultiplier
            )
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
private fun LevelProgressBar(
    level: Int,
    progress: Float,
    levelName: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Level $level",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = levelName,
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = Color(0xFF4CAF50),
            trackColor = Color.White.copy(alpha = 0.2f),
        )
    }
}

@Composable
private fun LivesDisplay(lives: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fullHearts = lives.toInt()
        val hasHalfHeart = lives % 1 >= 0.5f
        
        repeat(fullHearts) {
            Text(text = "❤️", fontSize = 24.sp)
        }
        
        if (hasHalfHeart) {
            Text(
                text = "💔",
                fontSize = 24.sp
            )
        }
        
        // Empty hearts for max lives indicator
        val emptyHearts = 5 - fullHearts - (if (hasHalfHeart) 1 else 0)
        repeat(emptyHearts.coerceAtMost(2)) {
            Text(
                text = "🖤",
                fontSize = 20.sp,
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
            color = Color(0xFFFFD700),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.scale(scale)
        )
        
        if (highScore > 0) {
            Text(
                text = "Best: $highScore",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp
            )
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
