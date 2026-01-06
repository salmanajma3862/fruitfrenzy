package com.salmanajmal.fruitfrenzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.salmanajmal.fruitfrenzy.game.GameViewModel
import com.salmanajmal.fruitfrenzy.models.GameScreen
import com.salmanajmal.fruitfrenzy.ui.screens.*
import com.salmanajmal.fruitfrenzy.ui.theme.FruitFrenzyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FruitFrenzyTheme {
                FruitFrenzyApp()
            }
        }
    }
}

@Composable
fun FruitFrenzyApp(
    viewModel: GameViewModel = viewModel()
) {
    val gameState by viewModel.gameState.collectAsState()
    
    when (gameState.gameScreen) {
        GameScreen.MAIN_MENU -> {
            MainMenuScreen(
                highScore = gameState.highScore,
                onPlayClick = { viewModel.startGame() },
                onHowToPlayClick = { viewModel.showHowToPlay() },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        GameScreen.HOW_TO_PLAY -> {
            HowToPlayScreen(
                onBackClick = { viewModel.goToMainMenu() },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        GameScreen.PLAYING -> {
            GameScreen(
                gameState = gameState,
                onBasketMove = { position -> viewModel.moveBasket(position) },
                onPauseClick = { viewModel.pauseGame() },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        GameScreen.PAUSED -> {
            // Show game screen behind pause menu
            GameScreen(
                gameState = gameState,
                onBasketMove = { },
                onPauseClick = { },
                modifier = Modifier.fillMaxSize()
            )
            
            PauseMenu(
                onResumeClick = { viewModel.resumeGame() },
                onRestartClick = { viewModel.startGame() },
                onMainMenuClick = { viewModel.goToMainMenu() },
                onHowToPlayClick = { viewModel.showHowToPlay() },
                modifier = Modifier.fillMaxSize()
            )
        }
        
        GameScreen.GAME_OVER -> {
            GameOverScreen(
                score = gameState.score,
                highScore = gameState.highScore,
                level = gameState.level,
                isNewHighScore = gameState.score >= gameState.highScore && gameState.score > 0,
                onPlayAgainClick = { viewModel.startGame() },
                onMainMenuClick = { viewModel.goToMainMenu() },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}