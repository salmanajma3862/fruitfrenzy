package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.FallingObject
import com.salmanajmal.fruitfrenzy.models.FallingObjectInstance

@Composable
fun FallingObjects(
    objects: List<FallingObjectInstance>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val maxWidthPx = constraints.maxWidth.toFloat()
        val maxHeightPx = constraints.maxHeight.toFloat()
        
        objects.forEach { obj ->
            FallingObjectView(
                instance = obj,
                maxWidthPx = maxWidthPx,
                maxHeightPx = maxHeightPx
            )
        }
    }
}

@Composable
private fun BoxWithConstraintsScope.FallingObjectView(
    instance: FallingObjectInstance,
    maxWidthPx: Float,
    maxHeightPx: Float
) {
    val density = LocalDensity.current
    
    // Calculate position
    val xPos = with(density) { (instance.x * maxWidthPx).toDp() }
    val yPos = with(density) { (instance.y * maxHeightPx).toDp() }
    
    // Size based on object type
    val size = when (instance.type) {
        is FallingObject.Fruit.Watermelon -> 56.dp
        is FallingObject.Fruit.Grapes -> 36.dp
        is FallingObject.Coin -> 32.dp
        else -> 44.dp
    }
    
    // Pulsing animation for bombs
    val bombPulse = if (instance.type is FallingObject.Bomb) {
        rememberInfiniteTransition(label = "bomb").animateFloat(
            initialValue = 1f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        ).value
    } else 1f
    
    // Spinning for coins
    val coinSpin = if (instance.type is FallingObject.Coin) {
        rememberInfiniteTransition(label = "coin").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spin"
        ).value
    } else instance.rotation
    
    // Fade in animation
    val alpha by animateFloatAsState(
        targetValue = if (instance.y > 0f) 1f else 0f,
        animationSpec = tween(100),
        label = "alpha"
    )
    
    Box(
        modifier = Modifier
            .offset(x = xPos - size / 2, y = yPos - size / 2)
            .size(size)
            .alpha(alpha)
            .rotate(if (instance.type is FallingObject.Coin) coinSpin else instance.rotation)
            .scale(bombPulse)
    ) {
        Text(
            text = instance.type.emoji,
            fontSize = when (instance.type) {
                is FallingObject.Fruit.Watermelon -> 48.sp
                is FallingObject.Fruit.Grapes -> 28.sp
                is FallingObject.Coin -> 24.sp
                else -> 36.sp
            },
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxSize()
        )
    }
}
