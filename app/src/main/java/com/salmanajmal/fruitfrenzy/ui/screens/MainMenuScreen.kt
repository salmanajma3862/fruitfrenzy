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
import kotlin.random.Random

@Composable
fun MainMenuScreen(
    highScore: Int,
    onPlayClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animated falling fruits for background decoration
    val fallingFruits = remember {
        listOf("🍎", "🍌", "🍊", "🍇", "🍓", "🍉").map { emoji ->
            Triple(emoji, Random.nextFloat(), Random.nextFloat() * 3 + 2)
        }
    }
    
    // Title bounce animation
    val titleScale by rememberInfiniteTransition(label = "title").animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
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
                        Color(0xFF2E7D32),
                        Color(0xFF4CAF50),
                        Color(0xFF81C784)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Animated background fruits
        fallingFruits.forEachIndexed { index, (emoji, xPos, speed) ->
            val yOffset by rememberInfiniteTransition(label = "fruit$index").animateFloat(
                initialValue = -100f,
                targetValue = 1200f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = (8000 / speed).toInt(),
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "y"
            )
            
            Text(
                text = emoji,
                fontSize = 40.sp,
                modifier = Modifier
                    .offset(
                        x = (xPos * 300 - 50).dp,
                        y = yOffset.dp
                    )
                    .scale(0.5f)
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(titleScale)
            ) {
                Text(
                    text = "🍎 FRUIT 🍊",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "FRENZY",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFEB3B)
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Play Button
            MenuButton(
                text = "🎮 PLAY",
                onClick = onPlayClick,
                colors = listOf(Color(0xFFFF5722), Color(0xFFE64A19))
            )
            
            // How to Play Button
            MenuButton(
                text = "📖 HOW TO PLAY",
                onClick = onHowToPlayClick,
                colors = listOf(Color(0xFF2196F3), Color(0xFF1976D2))
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // High Score
            if (highScore > 0) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🏆 HIGH SCORE",
                        fontSize = 18.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = highScore.toString(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700)
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(colors),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 48.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun HowToPlayScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1B263B)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "📖 HOW TO PLAY",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Instructions grid
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstructionRow("👆", "Drag to move your basket")
                InstructionRow("🍎🍌🍊", "Catch fruits for points!")
                InstructionRow("💣", "Avoid bombs! -1 life")
                InstructionRow("🍂", "Rotten fruit = -0.5 life")
                InstructionRow("🌶️", "Pepper stuns you 1 sec")
                InstructionRow("⚡", "Lightning reverses controls")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "🎯 POWER-UPS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
            
            Column(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstructionRow("🧲", "Magnet - attracts fruits")
                InstructionRow("🛡️", "Shield - blocks 1 bad item")
                InstructionRow("🎯", "Slow-Mo - 50% speed")
                InstructionRow("✨", "Score Boost - 2x points")
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "🔥 Build combos for bigger multipliers!",
                fontSize = 16.sp,
                color = Color(0xFFFFEB3B),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            MenuButton(
                text = "← BACK",
                onClick = onBackClick,
                colors = listOf(Color(0xFF607D8B), Color(0xFF455A64))
            )
        }
    }
}

@Composable
private fun InstructionRow(emoji: String, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = emoji,
            fontSize = 24.sp
        )
        Text(
            text = text,
            fontSize = 16.sp,
            color = Color.White
        )
    }
}
