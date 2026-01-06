package com.salmanajmal.fruitfrenzy.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F3460)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Game Over Title
            Text(
                text = "GAME OVER",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE94560)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Score Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(20.dp))
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Final Score
                Text(
                    text = "SCORE",
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = displayScore.toString(),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD700),
                    modifier = if (isNewHighScore) Modifier.scale(celebrationScale) else Modifier
                )
                
                // New High Score indicator
                if (isNewHighScore) {
                    Text(
                        text = "🎉 NEW HIGH SCORE! 🎉",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.scale(celebrationScale)
                    )
                } else {
                    Text(
                        text = "Best: $highScore",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Level reached
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📊",
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Level Reached: $level",
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Buttons
            GameOverButton(
                text = "🔄 PLAY AGAIN",
                onClick = onPlayAgainClick,
                colors = listOf(Color(0xFF4CAF50), Color(0xFF388E3C))
            )
            
            GameOverButton(
                text = "🏠 MAIN MENU",
                onClick = onMainMenuClick,
                colors = listOf(Color(0xFF607D8B), Color(0xFF455A64))
            )
        }
    }
}

@Composable
private fun GameOverButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(colors),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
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
