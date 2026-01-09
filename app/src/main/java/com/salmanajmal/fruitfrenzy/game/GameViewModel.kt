package com.salmanajmal.fruitfrenzy.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salmanajmal.fruitfrenzy.models.*
import com.salmanajmal.fruitfrenzy.audio.SoundManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

class GameViewModel : ViewModel() {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    // Audio
    private val soundManager = SoundManager()
    
    private var gameLoopActive = false
    private val frameDelay = 16L // ~60 FPS
    
    // Constants
    companion object {
        const val BASKET_Y_POSITION = 0.85f
        const val CATCH_THRESHOLD = 0.08f
        const val PERFECT_CATCH_THRESHOLD = 0.03f
        const val SPAWN_INTERVAL = 800L
        const val STUN_DURATION = 1000L
        const val REVERSE_DURATION = 3000L
        const val BASE_FALL_SPEED = 0.008f
        const val POINTS_PER_LIFE = 100
        const val POINTS_PER_LEVEL = 1000
    }
    
    fun startGame() {
        _gameState.update {
            GameState(
                gameScreen = GameScreen.PLAYING,
                gameStartTime = System.currentTimeMillis(),
                lastSpawnTime = System.currentTimeMillis(),
                highScore = it.highScore
            )
        }
        startGameLoop()
    }
    
    fun pauseGame() {
        _gameState.update { it.copy(isPaused = true, gameScreen = GameScreen.PAUSED) }
    }
    
    fun resumeGame() {
        _gameState.update { 
            it.copy(
                isPaused = false, 
                gameScreen = GameScreen.PLAYING,
                lastFrameTime = System.currentTimeMillis()
            ) 
        }
    }
    
    fun goToMainMenu() {
        gameLoopActive = false
        _gameState.update { 
            GameState(
                gameScreen = GameScreen.MAIN_MENU,
                highScore = maxOf(it.highScore, it.score)
            ) 
        }
    }
    
    fun showHowToPlay() {
        _gameState.update { it.copy(gameScreen = GameScreen.HOW_TO_PLAY) }
    }
    
    fun moveBasket(newPosition: Float) {
        val state = _gameState.value
        if (state.isStunned || state.isPaused || state.isGameOver) return
        
        val actualPosition = if (state.controlsReversed) {
            1f - newPosition
        } else {
            newPosition
        }
        
        _gameState.update {
            it.copy(basketPosition = actualPosition.coerceIn(0f, 1f))
        }
    }
    
    private fun startGameLoop() {
        if (gameLoopActive) return
        gameLoopActive = true
        
        viewModelScope.launch {
            while (gameLoopActive) {
                val state = _gameState.value
                
                if (!state.isPaused && !state.isGameOver && state.gameScreen == GameScreen.PLAYING) {
                    updateGame()
                }
                
                delay(frameDelay)
            }
        }
    }
    
    private fun updateGame() {
        val currentTime = System.currentTimeMillis()
        val state = _gameState.value
        
        // Calculate delta time
        val deltaTime = (currentTime - state.lastFrameTime) / 1000f
        
        // Update stun status
        val isStunned = state.isStunned && currentTime < state.stunEndTime
        val controlsReversed = state.controlsReversed && currentTime < state.controlsReversedEndTime
        
        // Move falling objects
        val speedMultiplier = if (state.isSlowMoActive) 0.5f else 1f
        val levelSpeed = state.currentLevel.fallSpeedMultiplier
        
        val updatedObjects = state.fallingObjects.mapNotNull { obj ->
            val newY = obj.y + (BASE_FALL_SPEED * obj.speed * levelSpeed * speedMultiplier * 60 * deltaTime)
            
            // Apply magnet effect
            val newX = if (state.isMagnetActive && obj.type is FallingObject.Fruit) {
                val magnetPull = (state.basketPosition - obj.x) * 0.02f
                (obj.x + magnetPull).coerceIn(0f, 1f)
            } else {
                // Normal sway
                obj.x + obj.swayAmount * deltaTime
            }
            
            if (newY > 1.1f) null // Remove if off screen
            else obj.copy(
                y = newY, 
                x = newX,
                rotation = obj.rotation + obj.rotationSpeed * deltaTime * 60
            )
        }
        
        // Check collisions
        val (remainingObjects, newState) = checkCollisions(updatedObjects, state.copy(
            isStunned = isStunned,
            controlsReversed = controlsReversed
        ))
        
        // Handle magnet instant collection of all fruits
        val (finalObjects, finalState) = if (newState.magnetJustActivated) {
            collectAllFruitsWithMagnet(remainingObjects, newState)
        } else {
            Pair(remainingObjects, newState)
        }
        
        // Spawn new objects
        val shouldSpawn = currentTime - state.lastSpawnTime > SPAWN_INTERVAL
        val spawnedObjects = if (shouldSpawn) {
            spawnObjects(finalState)
        } else {
            emptyList()
        }
        
        // Clean up expired particles
        val activeParticles = state.particleEffects.filter { !it.isExpired }
        
        // Clean up expired score popups
        val activePopups = finalState.scorePopups.filter { !it.isExpired }
        
        // Clean up expired caught fruits
        val activeCaughtFruits = finalState.recentlyCaughtFruits.filter { !it.isExpired }
        
        // Check for expired power-ups
        val activePowerUp = finalState.activePowerUp?.let { 
            if (it.isExpired) null else it 
        }
        
        // Update level progress and check for level up
        val (newLevel, newLevelProgress) = calculateLevelAndProgress(finalState)
        
        // Trigger Rainbow Rush every 5 levels
        val activeEvent = if (newLevel > state.level && newLevel % 5 == 0) {
            ActiveEvent(SpecialEvent.RAINBOW_RUSH, currentTime, 15000L)
        } else {
            state.activeEvent?.let { if (it.isExpired) null else it }
        }
        
        _gameState.update {
            finalState.copy(
                fallingObjects = finalObjects + spawnedObjects,
                lastFrameTime = currentTime,
                lastSpawnTime = if (shouldSpawn) currentTime else state.lastSpawnTime,
                particleEffects = activeParticles,
                scorePopups = activePopups,
                recentlyCaughtFruits = activeCaughtFruits,
                activePowerUp = activePowerUp,
                activeEvent = activeEvent,
                level = newLevel,
                levelProgress = newLevelProgress,
                magnetJustActivated = false
            )
        }
    }
    
    /**
     * Collect all fruits and coins on screen when magnet is activated.
     * Returns the remaining non-fruit objects and updated game state.
     */
    private fun collectAllFruitsWithMagnet(
        objects: List<FallingObjectInstance>,
        state: GameState
    ): Pair<List<FallingObjectInstance>, GameState> {
        val remainingObjects = mutableListOf<FallingObjectInstance>()
        var currentState = state
        val newParticles = mutableListOf<ParticleEffect>()
        val newPopups = mutableListOf<ScorePopup>()
        val newCaughtFruits = mutableListOf<CaughtFruit>()
        
        for (obj in objects) {
            when (val type = obj.type) {
                is FallingObject.Fruit -> {
                    // Collect this fruit
                    var points = type.points
                    points *= currentState.comboMultiplier
                    if (currentState.isScoreBoostActive) points *= 2
                    
                    val newCombo = currentState.combo + 1
                    val newScore = currentState.score + points
                    
                    // Create score popup
                    newPopups.add(ScorePopup(
                        x = obj.x,
                        y = obj.y,
                        text = "+$points 🧲",
                        color = type.color
                    ))
                    
                    // Play rapid pop sound
                    // We randomise pitch slightly or just play pop here
                    // Since magnet collects many at once, multiple overlapping pops might trigger
                    // This is acceptable, creating a "chorus" effect
                    soundManager.playPop()
                    
                    // Add caught fruit for basket display
                    newCaughtFruits.add(CaughtFruit(emoji = type.emoji))
                    
                    // Add particle effect
                    newParticles.add(ParticleEffect(
                        x = obj.x,
                        y = obj.y,
                        type = ParticleType.SPARKLE,
                        color = type.color
                    ))
                    
                    currentState = currentState.copy(
                        score = newScore,
                        combo = newCombo,
                        streak = currentState.streak + 1
                    )
                }
                is FallingObject.Coin -> {
                    // Also collect coins with magnet
                    var points = type.points
                    if (currentState.isScoreBoostActive) points *= 2
                    points *= currentState.comboMultiplier
                    
                    newPopups.add(ScorePopup(
                        x = obj.x,
                        y = obj.y,
                        text = "+$points 🧲",
                        color = androidx.compose.ui.graphics.Color(0xFFFFD700)
                    ))
                    
                    soundManager.playPop()
                    
                    newParticles.add(ParticleEffect(
                        x = obj.x,
                        y = obj.y,
                        type = ParticleType.SPARKLE,
                        color = androidx.compose.ui.graphics.Color(0xFFFFD700)
                    ))
                    
                    currentState = currentState.copy(
                        score = currentState.score + points,
                        combo = currentState.combo + 1
                    )
                }
                else -> {
                    // Keep other objects (bombs, rotten fruits, power-ups, etc.)
                    remainingObjects.add(obj)
                }
            }
        }
        
        // Update state with all the collected items
        val updatedCaughtFruits = (currentState.recentlyCaughtFruits + newCaughtFruits).takeLast(5)
        
        return Pair(
            remainingObjects,
            currentState.copy(
                particleEffects = currentState.particleEffects + newParticles,
                scorePopups = currentState.scorePopups + newPopups,
                recentlyCaughtFruits = updatedCaughtFruits,
                magnetJustActivated = false
            )
        )
    }
    
    private fun checkCollisions(
        objects: List<FallingObjectInstance>,
        state: GameState
    ): Pair<List<FallingObjectInstance>, GameState> {
        val remainingObjects = mutableListOf<FallingObjectInstance>()
        var currentState = state
        val newParticles = mutableListOf<ParticleEffect>()
        
        for (obj in objects) {
            val caught = isCaught(obj, currentState)
            val missed = obj.y > BASKET_Y_POSITION + 0.05f && obj.type is FallingObject.Fruit
            
            if (caught) {
                val (updatedState, particles) = handleCatch(obj, currentState)
                currentState = updatedState
                newParticles.addAll(particles)
            } else if (missed) {
                // Missed a fruit - reset combo and streak
                if (obj.type is FallingObject.Fruit) {
                    currentState = currentState.copy(combo = 0, consecutivePerfects = 0, streak = 0)
                }
            } else {
                remainingObjects.add(obj)
            }
        }
        
        return Pair(
            remainingObjects, 
            currentState.copy(particleEffects = currentState.particleEffects + newParticles)
        )
    }
    
    private fun isCaught(obj: FallingObjectInstance, state: GameState): Boolean {
        val basketLeft = state.basketPosition - state.effectiveBasketWidth / 2
        val basketRight = state.basketPosition + state.effectiveBasketWidth / 2
        
        val inBasketX = obj.x >= basketLeft && obj.x <= basketRight
        val atBasketY = obj.y >= BASKET_Y_POSITION - CATCH_THRESHOLD && 
                        obj.y <= BASKET_Y_POSITION + CATCH_THRESHOLD
        
        return inBasketX && atBasketY
    }
    
    private fun isPerfectCatch(obj: FallingObjectInstance, state: GameState): Boolean {
        return abs(obj.x - state.basketPosition) < PERFECT_CATCH_THRESHOLD
    }
    
    private fun handleCatch(
        obj: FallingObjectInstance,
        state: GameState
    ): Pair<GameState, List<ParticleEffect>> {
        val particles = mutableListOf<ParticleEffect>()
        var newState = state
        val currentTime = System.currentTimeMillis()
        
        when (val type = obj.type) {
            is FallingObject.Fruit -> {
                val isPerfect = isPerfectCatch(obj, state)
                var points = type.points
                
                // Apply combo multiplier
                points *= state.comboMultiplier
                
                // Apply score boost
                if (state.isScoreBoostActive) points *= 2
                
                // Perfect catch bonus
                if (isPerfect) points += 5
                
                val newCombo = state.combo + 1
                val newPerfects = if (isPerfect) state.consecutivePerfects + 1 else 0
                val newStreak = state.streak + 1
                
                // Life recovery every 100 points
                val newLives = if ((state.score + points) / POINTS_PER_LIFE > state.score / POINTS_PER_LIFE) {
                    minOf(state.maxLives, state.lives + 1)
                } else {
                    state.lives
                }
                
                // Check for milestone (every 1000 points)
                val currentMilestone = state.lastMilestone
                val newScore = state.score + points
                val newMilestone = (newScore / 1000) * 1000
                val reachedNewMilestone = newMilestone > currentMilestone && newMilestone > 0
                
                // Create score popup
                val popupText = if (isPerfect) "+$points ★" else "+$points"
                val scorePopup = ScorePopup(
                    x = obj.x,
                    y = obj.y,
                    text = popupText,
                    color = if (state.comboMultiplier >= 3) androidx.compose.ui.graphics.Color(0xFFFF5722)
                           else if (isPerfect) androidx.compose.ui.graphics.Color(0xFFFFD700)
                           else type.color
                )
                
                // Add caught fruit for basket display
                val caughtFruit = CaughtFruit(emoji = type.emoji)
                val updatedCaughtFruits = (state.recentlyCaughtFruits + caughtFruit).takeLast(5)
                
                newState = state.copy(
                    score = newScore,
                    combo = newCombo,
                    consecutivePerfects = newPerfects,
                    perfectCatches = state.perfectCatches + if (isPerfect) 1 else 0,
                    lives = newLives,
                    streak = newStreak,
                    lastMilestone = if (reachedNewMilestone) newMilestone else currentMilestone,
                    scorePopups = state.scorePopups + scorePopup,
                    recentlyCaughtFruits = updatedCaughtFruits
                )
                
                // Add particle effect
                particles.add(ParticleEffect(
                    x = obj.x,
                    y = obj.y,
                    type = if (isPerfect) ParticleType.PERFECT else ParticleType.JUICE_SPLASH,
                    color = type.color
                ))
                
                // Combo milestone effects
                if (newCombo == 10) {
                    particles.add(ParticleEffect(
                        x = obj.x,
                        y = obj.y,
                        type = ParticleType.FIREWORKS,
                        color = androidx.compose.ui.graphics.Color(0xFFFFD700),
                        duration = 1000L
                    ))
                    
                    // Play special sound for combo 10
                    soundManager.playPerfect()
                }
                
                // Play catch sound
                if (isPerfect) {
                    soundManager.playPerfect()
                } else {
                    soundManager.playPop()
                }
                
                // Add milestone celebration particle
                if (reachedNewMilestone) {
                    particles.add(ParticleEffect(
                        x = 0.5f,
                        y = 0.3f,
                        type = ParticleType.FIREWORKS,
                        color = androidx.compose.ui.graphics.Color(0xFFFFD700),
                        duration = 1500L
                    ))
                }
            }
            
            is FallingObject.Bomb -> {
                if (state.isShieldActive) {
                    // Shield blocks bomb
                    newState = state.copy(
                        activePowerUp = state.activePowerUp?.copy(shieldUsed = true)
                    )
                } else {
                    val newLives = state.lives - 1
                    
                    // Create damage popup
                    val damagePopup = ScorePopup(
                        x = obj.x,
                        y = obj.y,
                        text = "-1 ❤️",
                        color = androidx.compose.ui.graphics.Color(0xFFFF0000)
                    )
                    
                    newState = if (newLives <= 0) {
                        state.copy(
                            lives = 0f,
                            isGameOver = true,
                            gameScreen = GameScreen.GAME_OVER,
                            highScore = maxOf(state.highScore, state.score),
                            scorePopups = state.scorePopups + damagePopup
                        )
                    } else {
                        state.copy(
                            lives = newLives, 
                            combo = 0,
                            scorePopups = state.scorePopups + damagePopup
                        )
                    }
                    
                    // Play bomb/damage sound
                    if (newLives <= 0) {
                        soundManager.playGameOver()
                    } else {
                        soundManager.playBomb()
                    }
                    
                    particles.add(ParticleEffect(
                        x = obj.x,
                        y = obj.y,
                        type = ParticleType.EXPLOSION,
                        color = type.color,
                        duration = 800L
                    ))
                }
            }
            
            is FallingObject.RottenFruit -> {
                if (state.isShieldActive) {
                    newState = state.copy(
                        activePowerUp = state.activePowerUp?.copy(shieldUsed = true)
                    )
                } else {
                    val newLives = state.lives - 0.5f
                    
                    // Create damage popup showing points lost
                    val damagePopup = ScorePopup(
                        x = obj.x,
                        y = obj.y,
                        text = "${type.points}",
                        color = androidx.compose.ui.graphics.Color(0xFF795548)
                    )
                    
                    newState = if (newLives <= 0) {
                        state.copy(
                            lives = 0f,
                            isGameOver = true,
                            gameScreen = GameScreen.GAME_OVER,
                            highScore = maxOf(state.highScore, state.score),
                            score = maxOf(0, state.score + type.points),
                            scorePopups = state.scorePopups + damagePopup
                        )
                    } else {
                        state.copy(
                            lives = newLives, 
                            combo = 0,
                            score = maxOf(0, state.score + type.points),
                            scorePopups = state.scorePopups + damagePopup
                        )
                    }
                    
                    if (newLives <= 0) soundManager.playGameOver() else soundManager.playRotten()
                    
                    // Add stink cloud particle effect
                    particles.add(ParticleEffect(
                        x = obj.x,
                        y = obj.y,
                        type = ParticleType.STINK_CLOUD,
                        color = androidx.compose.ui.graphics.Color(0xFF795548),
                        duration = 700L
                    ))
                }
            }
            
            is FallingObject.Pepper -> {
                newState = state.copy(
                    isStunned = true,
                    stunEndTime = currentTime + STUN_DURATION,
                    combo = 0
                )
                soundManager.playRotten() // Use rotten sound for bad effects
            }
            
            is FallingObject.Lightning -> {
                newState = state.copy(
                    controlsReversed = true,
                    controlsReversedEndTime = currentTime + REVERSE_DURATION,
                    combo = 0
                )
                soundManager.playRotten()
            }
            
            is FallingObject.PowerUp -> {
                val powerUpType = when (type) {
                    is FallingObject.PowerUp.Magnet -> PowerUpType.MAGNET
                    is FallingObject.PowerUp.Shield -> PowerUpType.SHIELD
                    is FallingObject.PowerUp.SlowMo -> PowerUpType.SLOW_MO
                    is FallingObject.PowerUp.SizeUp -> PowerUpType.SIZE_UP
                    is FallingObject.PowerUp.ScoreBoost -> PowerUpType.SCORE_BOOST
                }
                
                newState = state.copy(
                    activePowerUp = ActivePowerUp(
                        type = powerUpType,
                        startTime = currentTime,
                        duration = type.duration
                    )
                )
                
                // If magnet is caught, immediately mark all fruits to be collected
                if (powerUpType == PowerUpType.MAGNET) {
                    newState = newState.copy(
                        magnetJustActivated = true
                    )
                }
                
                particles.add(ParticleEffect(
                    x = obj.x,
                    y = obj.y,
                    type = ParticleType.SPARKLE,
                    color = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                ))
                
                soundManager.playPowerUp()
            }
            
            is FallingObject.Heart -> {
                newState = state.copy(
                    lives = minOf(state.maxLives, state.lives + 1)
                )
                soundManager.playPowerUp()
            }
            
            is FallingObject.Coin -> {
                var points = type.points
                if (state.isScoreBoostActive) points *= 2
                points *= state.comboMultiplier
                
                newState = state.copy(
                    score = state.score + points,
                    combo = state.combo + 1
                )
                soundManager.playPop()
            }
        }
        
        return Pair(newState, particles)
    }
    
    private fun spawnObjects(state: GameState): List<FallingObjectInstance> {
        val level = state.currentLevel
        val event = state.activeEvent
        
        // Random number of objects to spawn this cycle
        val numToSpawn = if (state.fallingObjects.size < level.minObjects) {
            Random.nextInt(1, 3)
        } else if (state.fallingObjects.size < level.maxObjects) {
            if (Random.nextFloat() < 0.3f) 1 else 0
        } else {
            0
        }
        
        return (0 until numToSpawn).map {
            val type = when {
                // Special events override normal spawning
                event?.type == SpecialEvent.COIN_RAIN -> FallingObject.Coin
                event?.type == SpecialEvent.RAINBOW_RUSH -> getRandomFruit()
                else -> getRandomObject(level)
            }
            
            FallingObjectInstance(
                type = type,
                x = Random.nextFloat() * 0.8f + 0.1f, // Avoid edges
                y = -0.1f,
                speed = 0.8f + Random.nextFloat() * 0.4f,
                swayAmount = if (state.weather == Weather.WINDY) {
                    (Random.nextFloat() - 0.5f) * 0.02f
                } else 0f
            )
        }
    }
    
    private fun getRandomFruit(): FallingObject.Fruit {
        val rand = Random.nextFloat()
        return when {
            rand < 0.30f -> FallingObject.Fruit.Apple
            rand < 0.50f -> FallingObject.Fruit.Banana
            rand < 0.65f -> FallingObject.Fruit.Orange
            rand < 0.80f -> FallingObject.Fruit.Strawberry
            rand < 0.92f -> FallingObject.Fruit.Grapes
            else -> FallingObject.Fruit.Watermelon
        }
    }
    
    private fun getRandomObject(level: GameLevel): FallingObject {
        val rand = Random.nextFloat()
        var cumulative = 0f
        
        // Power-up chance
        cumulative += level.powerUpChance
        if (rand < cumulative) return getRandomPowerUp()
        
        // Heart chance (rare)
        cumulative += 0.01f
        if (rand < cumulative) return FallingObject.Heart
        
        // Good fruit chance
        cumulative += level.goodFruitChance
        if (rand < cumulative) return getRandomFruit()
        
        // Rotten fruit chance
        cumulative += level.rottenChance
        if (rand < cumulative) return FallingObject.RottenFruit
        
        // Pepper/Lightning chance
        cumulative += level.pepperLightningChance
        if (rand < cumulative) {
            return if (Random.nextBoolean()) FallingObject.Pepper else FallingObject.Lightning
        }
        
        // Bomb (remaining probability)
        return FallingObject.Bomb
    }
    
    private fun getRandomPowerUp(): FallingObject.PowerUp {
        return listOf(
            FallingObject.PowerUp.Magnet,
            FallingObject.PowerUp.Shield,
            FallingObject.PowerUp.SlowMo,
            FallingObject.PowerUp.SizeUp,
            FallingObject.PowerUp.ScoreBoost
        ).random()
    }
    
    /**
     * Calculate current level and progress based on total score.
     * Level 1 = 0-999 points, Level 2 = 1000-1999 points, etc.
     */
    private fun calculateLevelAndProgress(state: GameState): Pair<Int, Float> {
        val score = state.score
        
        // Simple calculation: every 1000 points = 1 level
        val level = (score / POINTS_PER_LEVEL) + 1
        
        // Progress within current level (0 to 999 maps to 0.0 to 0.99)
        val pointsInCurrentLevel = score % POINTS_PER_LEVEL
        val progress = pointsInCurrentLevel.toFloat() / POINTS_PER_LEVEL.toFloat()
        
        return Pair(level, progress.coerceIn(0f, 0.99f))
    }
}
