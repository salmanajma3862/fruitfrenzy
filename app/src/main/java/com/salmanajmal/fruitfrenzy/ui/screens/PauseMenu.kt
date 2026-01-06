package com.salmanajmal.fruitfrenzy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PauseMenu(
    onResumeClick: () -> Unit,
    onRestartClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    onHowToPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .shadow(16.dp, RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF37474F), Color(0xFF263238))
                    ),
                    RoundedCornerShape(24.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "⏸️ PAUSED",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            PauseButton(
                text = "▶️ RESUME",
                onClick = onResumeClick,
                colors = listOf(Color(0xFF4CAF50), Color(0xFF388E3C))
            )
            
            PauseButton(
                text = "🔄 RESTART",
                onClick = onRestartClick,
                colors = listOf(Color(0xFF2196F3), Color(0xFF1976D2))
            )
            
            PauseButton(
                text = "📖 HOW TO PLAY",
                onClick = onHowToPlayClick,
                colors = listOf(Color(0xFF9C27B0), Color(0xFF7B1FA2))
            )
            
            PauseButton(
                text = "🏠 MAIN MENU",
                onClick = onMainMenuClick,
                colors = listOf(Color(0xFF607D8B), Color(0xFF455A64))
            )
        }
    }
}

@Composable
private fun PauseButton(
    text: String,
    onClick: () -> Unit,
    colors: List<Color>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(colors),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
