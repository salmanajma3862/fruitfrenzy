package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.ScorePopup

/**
 * Renders floating score popups that animate upward and fade out
 */
@Composable
fun ScorePopups(
    popups: List<ScorePopup>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxWidthPx = constraints.maxWidth
        val maxHeightPx = constraints.maxHeight
        val density = LocalDensity.current
        
        popups.forEach { popup ->
            ScorePopupItem(
                popup = popup,
                maxWidthPx = maxWidthPx,
                maxHeightPx = maxHeightPx,
                density = density
            )
        }
    }
}

@Composable
private fun ScorePopupItem(
    popup: ScorePopup,
    maxWidthPx: Int,
    maxHeightPx: Int,
    density: androidx.compose.ui.unit.Density
) {
    // Animate position upward
    val animatedProgress by animateFloatAsState(
        targetValue = popup.progress,
        animationSpec = tween(durationMillis = 50, easing = LinearEasing),
        label = "progress"
    )
    
    // Calculate offset based on progress (move up 100dp over lifetime)
    val yOffset = animatedProgress * 100f
    val alpha = 1f - animatedProgress
    
    // Convert normalized coordinates to screen position
    val xPos = with(density) { (popup.x * maxWidthPx - 30).toDp() }
    val yPos = with(density) { (popup.y * maxHeightPx).toDp() - yOffset.dp - 20.dp }
    
    Text(
        text = popup.text,
        color = popup.color.copy(alpha = alpha.coerceIn(0f, 1f)),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .offset(x = xPos, y = yPos)
            .alpha(alpha.coerceIn(0f, 1f))
    )
}
