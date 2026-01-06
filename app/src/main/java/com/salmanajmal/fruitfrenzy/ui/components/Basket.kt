package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
                
                // Main basket body
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(8.dp, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (gameState.isScoreBoostActive) {
                                    listOf(Color(0xFFFFD700), Color(0xFFB8860B))
                                } else {
                                    listOf(Color(0xFF8B4513), Color(0xFF5D3A1A))
                                }
                            )
                        )
                ) {
                    // Basket weave pattern (decorative lines)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF4A2C17).copy(alpha = 0.5f))
                            )
                        }
                    }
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
