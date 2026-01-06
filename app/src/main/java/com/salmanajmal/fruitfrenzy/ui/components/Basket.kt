package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.GameState

@Composable
fun Basket(
    gameState: GameState,
    onMove: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    // Bounce animation when catching
    var bounceTarget by remember { mutableFloatStateOf(1f) }
    val bounceScale by animateFloatAsState(
        targetValue = bounceTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce"
    )
    
    // Stun shake animation
    val stunShake by rememberInfiniteTransition(label = "stun").animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(50, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake"
    )
    
    // Shield glow animation
    val shieldGlow by rememberInfiniteTransition(label = "shield").animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )
    
    // Magnet pulse animation
    val magnetPulse by rememberInfiniteTransition(label = "magnet").animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    // Fire flicker animation for streak
    val fireFlicker by rememberInfiniteTransition(label = "fire").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker"
    )
    
    // Fire wave animation
    val fireWave by rememberInfiniteTransition(label = "fireWave").animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )
    
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val maxWidthPx = constraints.maxWidth.toFloat()
        val containerMaxHeight = maxHeight // Capture for use in nested scope
        val basketWidthDp = (maxWidthPx * gameState.effectiveBasketWidth / density.density).dp
        val basketHeightDp = 50.dp
        
        // Calculate basket position
        val basketX = gameState.basketPosition * maxWidthPx - (basketWidthDp.value * density.density / 2)
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        val newPosition = change.position.x / maxWidthPx
                        onMove(newPosition)
                    }
                }
        ) {
            // Basket
            Box(
                modifier = Modifier
                    .offset(x = with(density) { basketX.toDp() })
                    .absoluteOffset(y = (containerMaxHeight * 0.85f) - basketHeightDp / 2)
                    .width(basketWidthDp)
                    .height(basketHeightDp)
                    .graphicsLayer {
                        scaleX = bounceScale * (if (gameState.isMagnetActive) magnetPulse else 1f)
                        scaleY = bounceScale
                        translationX = if (gameState.isStunned) stunShake else 0f
                    }
            ) {
                // Shield effect
                if (gameState.isShieldActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = (-8).dp)
                            .padding(horizontal = (-8).dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .background(
                                Color(0xFF00BCD4).copy(alpha = 0.3f * shieldGlow)
                            )
                    )
                }
                
                // Magnet effect
                if (gameState.isMagnetActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = (-4).dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF2196F3).copy(alpha = 0.4f * magnetPulse),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
                
                // Main basket body with 3D effect
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
                            ambientColor = Color(0xFF3E2723).copy(alpha = 0.6f),
                            spotColor = Color(0xFF3E2723).copy(alpha = 0.6f)
                        )
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (gameState.isScoreBoostActive) {
                                    listOf(Color(0xFFFFD700), Color(0xFFC9A600), Color(0xFFB8860B))
                                } else {
                                    listOf(Color(0xFFA0522D), Color(0xFF8B4513), Color(0xFF5D3A1A))
                                }
                            )
                        )
                ) {
                    // 3D highlight on top edge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.4f),
                                        Color.White.copy(alpha = 0.1f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    
                    // Basket weave pattern (decorative lines)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) { index ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFF4A2C17).copy(alpha = 0.3f),
                                                Color(0xFF4A2C17).copy(alpha = 0.6f),
                                                Color(0xFF4A2C17).copy(alpha = 0.3f)
                                            )
                                        )
                                    )
                            )
                        }
                    }
                    
                    // Inner shadow at bottom for depth
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF3E2723).copy(alpha = 0.3f)
                                    )
                                )
                            )
                    )
                }
                
                // Size up indicator
                if (gameState.isSizeUpActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-16).dp)
                            .size(20.dp)
                            .background(Color(0xFF9C27B0), RoundedCornerShape(50))
                    )
                }
                
                // Fire effect when streak >= 3
                if (gameState.streak >= 3) {
                    val fireIntensity = (gameState.streak / 10f).coerceIn(0.3f, 1f)
                    
                    // Left flame
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 4.dp, y = (-20 - fireWave).dp)
                            .width(12.dp)
                            .height((20 + gameState.streak * 2).coerceAtMost(40).dp)
                            .alpha(fireFlicker * fireIntensity)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFEB3B),
                                        Color(0xFFFF9800),
                                        Color(0xFFFF5722),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp)
                            )
                    )
                    
                    // Center flame (bigger)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-25 - fireWave * 0.8f).dp)
                            .width(16.dp)
                            .height((25 + gameState.streak * 2).coerceAtMost(50).dp)
                            .alpha(fireFlicker * fireIntensity)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFEB3B),
                                        Color(0xFFFF9800),
                                        Color(0xFFE64A19),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp)
                            )
                    )
                    
                    // Right flame
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = (-18 - fireWave * 1.2f).dp)
                            .width(10.dp)
                            .height((18 + gameState.streak * 2).coerceAtMost(35).dp)
                            .alpha(fireFlicker * fireIntensity)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFFFFEB3B),
                                        Color(0xFFFF9800),
                                        Color(0xFFFF5722),
                                        Color.Transparent
                                    )
                                ),
                                RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp)
                            )
                    )
                    
                    // Streak counter
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-45).dp)
                    ) {
                        Text(
                            text = "🔥${gameState.streak}",
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
                
                // Fruit fill indicator (show recently caught fruits)
                if (gameState.recentlyCaughtFruits.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-5).dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        gameState.recentlyCaughtFruits.takeLast(3).forEach { fruit ->
                            val age = System.currentTimeMillis() - fruit.catchTime
                            val alpha = (1f - (age / 2000f)).coerceIn(0f, 1f)
                            Text(
                                text = fruit.emoji,
                                fontSize = 16.sp,
                                modifier = Modifier.alpha(alpha)
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Trigger bounce on score change
    LaunchedEffect(gameState.score) {
        bounceTarget = 0.85f
        kotlinx.coroutines.delay(50)
        bounceTarget = 1f
    }
}
