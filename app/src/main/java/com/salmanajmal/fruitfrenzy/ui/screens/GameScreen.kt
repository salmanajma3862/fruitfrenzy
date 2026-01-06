package com.salmanajmal.fruitfrenzy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salmanajmal.fruitfrenzy.models.ActiveEvent
import com.salmanajmal.fruitfrenzy.models.GameState
import com.salmanajmal.fruitfrenzy.models.SpecialEvent
import com.salmanajmal.fruitfrenzy.ui.components.*

@Composable
fun GameScreen(
    gameState: GameState,
    onBasketMove: (Float) -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Background layer
        GameBackground(
            backgroundType = gameState.currentLevel.backgroundType
        )
        
        // Falling objects layer
        FallingObjects(
            objects = gameState.fallingObjects
        )
        
        // Particle effects layer
        ParticleEffects(
            particles = gameState.particleEffects
        )
        
        // Score popups layer (floating +10, +50, etc.)
        ScorePopups(
            popups = gameState.scorePopups
        )
        
        // Milestone celebration overlay (1000 point milestones)
        MilestoneCelebration(
            milestone = gameState.lastMilestone,
            isActive = gameState.lastMilestone > 0 && 
                       gameState.score >= gameState.lastMilestone && 
                       gameState.score < gameState.lastMilestone + 100
        )
        
        // Basket layer (handles touch input for entire screen)
        Basket(
            gameState = gameState,
            onMove = onBasketMove
        )
        
        // HUD layer (top)
        GameHUD(
            gameState = gameState,
            onPauseClick = onPauseClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
        )
        
        // Active event indicator
        gameState.activeEvent?.let { event ->
            if (!event.isExpired) {
                EventIndicator(
                    event = event,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 180.dp)
                )
            }
        }
    }
}

@Composable
private fun EventIndicator(
    event: ActiveEvent,
    modifier: Modifier = Modifier
) {
    val (emoji, text, color) = when (event.type) {
        SpecialEvent.RAINBOW_RUSH -> Triple("🌈", "RAINBOW RUSH!", Color(0xFFE91E63))
        SpecialEvent.FRUIT_TORNADO -> Triple("🌪️", "FRUIT TORNADO!", Color(0xFF9C27B0))
        SpecialEvent.COIN_RAIN -> Triple("💰", "COIN RAIN!", Color(0xFFFFD700))
    }
    
    val seconds = (event.remainingTime / 1000).toInt()
    
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(
                    color.copy(alpha = 0.9f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "$emoji $text ${seconds}s",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
