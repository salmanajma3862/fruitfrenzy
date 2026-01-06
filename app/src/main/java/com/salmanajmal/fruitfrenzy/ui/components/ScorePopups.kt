package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.ScorePopup

/**
 * Renders floating score popups that animate upward and fade out with pop entrance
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
    // Pop entrance animation
    val entranceScale by animateFloatAsState(
        targetValue = if (popup.progress < 0.1f) 1.4f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "entranceScale"
    )
    
    // Animate position upward
    val animatedProgress by animateFloatAsState(
        targetValue = popup.progress,
        animationSpec = tween(durationMillis = 50, easing = LinearEasing),
        label = "progress"
    )
    
    // Calculate offset based on progress (move up 120dp over lifetime)
    val yOffset = animatedProgress * 120f
    val alpha = (1f - animatedProgress * 1.2f).coerceIn(0f, 1f)
    
    // Convert normalized coordinates to screen position
    val xPos = with(density) { (popup.x * maxWidthPx - 30).toDp() }
    val yPos = with(density) { (popup.y * maxHeightPx).toDp() - yOffset.dp - 20.dp }
    
    // Size based on points (extract number from text)
    val points = popup.text.filter { it.isDigit() }.toIntOrNull() ?: 10
    val fontSize = when {
        points >= 100 -> 32.sp
        points >= 50 -> 28.sp
        points >= 20 -> 26.sp
        else -> 24.sp
    }
    
    Text(
        text = popup.text,
        color = popup.color,
        fontSize = fontSize,
        fontWeight = FontWeight.ExtraBold,
        textAlign = TextAlign.Center,
        style = androidx.compose.ui.text.TextStyle(
            shadow = Shadow(
                color = Color.Black.copy(alpha = 0.5f),
                offset = Offset(2f, 2f),
                blurRadius = 4f
            )
        ),
        modifier = Modifier
            .offset(x = xPos, y = yPos)
            .scale(entranceScale)
            .alpha(alpha)
    )
}
