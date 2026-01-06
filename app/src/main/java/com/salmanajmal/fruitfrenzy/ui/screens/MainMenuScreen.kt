package com.salmanajmal.fruitfrenzy.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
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
fun MainMenuScreen(
    highScore: Int,
    onPlayClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animated falling fruits for background decoration
    val fallingFruits = remember {
        listOf("🍎", "🍌", "🍊", "🍇", "🍓", "🍉", "🥝", "🍑").map { emoji ->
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
    
    // Animated gradient for title
    val gradientOffset by rememberInfiniteTransition(label = "gradient").animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gradientOffset"
    )
    
    // Sparkle animation for decorative effect
    val sparkleAlpha by rememberInfiniteTransition(label = "sparkle").animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkleAlpha"
    )
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1B5E20),
                        Color(0xFF2E7D32),
                        Color(0xFF4CAF50),
                        Color(0xFF81C784)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Animated background fruits (larger and more varied)
        fallingFruits.forEachIndexed { index, (emoji, xPos, speed) ->
            val yOffset by rememberInfiniteTransition(label = "fruit$index").animateFloat(
                initialValue = -100f,
                targetValue = 1400f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = (10000 / speed).toInt(),
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Restart
                ),
                label = "y"
            )
            
            val rotation by rememberInfiniteTransition(label = "rot$index").animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000 + index * 500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "rotation"
            )
            
            Text(
                text = emoji,
                fontSize = 48.sp,
                modifier = Modifier
                    .offset(
                        x = (xPos * 350 - 75).dp,
                        y = yOffset.dp
                    )
                    .scale(0.6f + (index % 3) * 0.15f)
            )
        }
        
        // Floating sparkles
        repeat(5) { i ->
            val sparkleX by rememberInfiniteTransition(label = "sparkX$i").animateFloat(
                initialValue = -20f,
                targetValue = 20f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000 + i * 300, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "sx"
            )
            Text(
                text = "✨",
                fontSize = 24.sp,
                modifier = Modifier
                    .offset(
                        x = (i * 80 - 160 + sparkleX).dp,
                        y = (-180 + i * 20).dp
                    )
                    .scale(sparkleAlpha * 0.8f + 0.2f)
            )
        }
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Title with animated gradient
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.scale(titleScale)
            ) {
                Text(
                    text = "🍎 FRUIT 🍊",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "FRENZY",
                    fontSize = 60.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFFFEB3B),
                                Color(0xFFFF9800),
                                Color(0xFFFFEB3B),
                                Color(0xFFFFC107)
                            ),
                            startX = gradientOffset,
                            endX = gradientOffset + 500f
                        )
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Play Button
            MenuButton(
                text = "🎮 PLAY",
                onClick = onPlayClick,
                colors = listOf(Color(0xFFFF5722), Color(0xFFE64A19)),
                glowColor = Color(0xFFFF5722)
            )
            
            // How to Play Button
            MenuButton(
                text = "📖 HOW TO PLAY",
                onClick = onHowToPlayClick,
                colors = listOf(Color(0xFF2196F3), Color(0xFF1976D2)),
                glowColor = Color(0xFF2196F3)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // High Score with glassmorphism card
            if (highScore > 0) {
                Box(
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.5f),
                                    Color.White.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 32.dp, vertical = 20.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏆 HIGH SCORE",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = highScore.toString(),
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold,
                            style = androidx.compose.ui.text.TextStyle(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFD700),
                                        Color(0xFFFFA000)
                                    )
                                )
                            )
                        )
                    }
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
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "buttonScale"
    )
    
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.8f else 0.4f,
        animationSpec = tween(100),
        label = "glow"
    )
    
    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 4.dp else 12.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = glowColor.copy(alpha = glowAlpha),
                spotColor = glowColor.copy(alpha = glowAlpha)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(colors),
                RoundedCornerShape(20.dp)
            )
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.4f),
                        Color.White.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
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
            .padding(horizontal = 52.dp, vertical = 18.dp),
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
                colors = listOf(Color(0xFF607D8B), Color(0xFF455A64)),
                glowColor = Color(0xFF78909C)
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
