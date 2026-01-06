package com.salmanajmal.fruitfrenzy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Full-screen celebration overlay for 1000-point milestones
 */
@Composable
fun MilestoneCelebration(
    milestone: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isActive || milestone <= 0) return
    
    var startTime by remember { mutableLongStateOf(0L) }
    LaunchedEffect(milestone) {
        startTime = System.currentTimeMillis()
    }
    
    val progress by produceState(initialValue = 0f, milestone) {
        while (true) {
            val elapsed = System.currentTimeMillis() - startTime
            value = (elapsed / 2000f).coerceIn(0f, 1f)
            if (value >= 1f) break
            kotlinx.coroutines.delay(16)
        }
    }
    
    // Only show for first 2 seconds
    if (progress >= 1f) return
    
    // Flash effect at start
    val flashAlpha = if (progress < 0.1f) (0.1f - progress) * 5f else 0f
    
    // Scale animation
    val scale by animateFloatAsState(
        targetValue = if (progress < 0.2f) 1.3f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    // Text alpha
    val textAlpha = when {
        progress < 0.2f -> progress * 5f
        progress > 0.8f -> (1f - progress) * 5f
        else -> 1f
    }.coerceIn(0f, 1f)
    
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Flash overlay
        if (flashAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha))
            )
        }
        
        // Milestone text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scale)
                .alpha(textAlpha)
        ) {
            Text(
                text = "🎉",
                fontSize = 64.sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFFD700),
                                Color(0xFFFF9800),
                                Color(0xFFFFD700)
                            )
                        ),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 32.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "${milestone} POINTS!",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "🔥 Keep Going! 🔥",
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
