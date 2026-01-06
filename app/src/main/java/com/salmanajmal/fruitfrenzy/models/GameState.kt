package com.salmanajmal.fruitfrenzy.models

/**
 * Game difficulty levels with their configuration
 */
data class GameLevel(
    val levelNumber: Int,
    val name: String,
    val minObjects: Int,
    val maxObjects: Int,
    val fallSpeedMultiplier: Float,
    val goodFruitChance: Float,
    val rottenChance: Float,
    val bombChance: Float,
    val pepperLightningChance: Float,
    val powerUpChance: Float,
    val backgroundType: BackgroundType
) {
    companion object {
        fun forLevel(level: Int): GameLevel = when {
            level <= 10 -> GameLevel(
                levelNumber = level,
                name = "The Orchard",
                minObjects = 2,
                maxObjects = 3,
                fallSpeedMultiplier = 1f,
                goodFruitChance = 0.70f,
                rottenChance = 0.20f,
                bombChance = 0.10f,
                pepperLightningChance = 0f,
                powerUpChance = 0.05f,
                backgroundType = BackgroundType.ORCHARD
            )
            level <= 25 -> GameLevel(
                levelNumber = level,
                name = "The Storm",
                minObjects = 3,
                maxObjects = 5,
                fallSpeedMultiplier = 1.5f,
                goodFruitChance = 0.60f,
                rottenChance = 0.25f,
                bombChance = 0.15f,
                pepperLightningChance = 0f,
                powerUpChance = 0.05f,
                backgroundType = BackgroundType.STORM
            )
            level <= 50 -> GameLevel(
                levelNumber = level,
                name = "The Chaos",
                minObjects = 5,
                maxObjects = 7,
                fallSpeedMultiplier = 2f,
                goodFruitChance = 0.50f,
                rottenChance = 0.30f,
                bombChance = 0.15f,
                pepperLightningChance = 0.05f,
                powerUpChance = 0.04f,
                backgroundType = BackgroundType.SUNSET
            )
            else -> GameLevel(
                levelNumber = level,
                name = "Endless Frenzy",
                minObjects = 6,
                maxObjects = 10,
                fallSpeedMultiplier = 2.5f,
                goodFruitChance = 0.45f,
                rottenChance = 0.30f,
                bombChance = 0.20f,
                pepperLightningChance = 0.05f,
                powerUpChance = 0.03f,
                backgroundType = BackgroundType.NIGHT
            )
        }
    }
}

enum class BackgroundType {
    ORCHARD,  // Bright sunny day with trees
    STORM,    // Cloudy, wind blowing
    SUNSET,   // Dramatic sky
    NIGHT     // Stars
}

/**
 * Weather conditions that affect gameplay
 */
enum class Weather {
    SUNNY,  // Normal gameplay
    RAINY,  // Fruits fall faster
    WINDY   // Fruits drift horizontally
}

/**
 * Main game state - immutable for Compose state management
 */
data class GameState(
    // Core game stats
    val score: Int = 0,
    val highScore: Int = 0,
    val lives: Float = 3f,
    val maxLives: Float = 5f,
    val level: Int = 1,
    val levelProgress: Float = 0f, // 0-1 progress to next level
    
    // Combo system
    val combo: Int = 0,
    val perfectCatches: Int = 0,
    val consecutivePerfects: Int = 0,
    
    // Basket state
    val basketPosition: Float = 0.5f, // 0-1 normalized horizontal position
    val basketWidth: Float = 0.15f,   // 15% of screen width default
    
    // Falling objects
    val fallingObjects: List<FallingObjectInstance> = emptyList(),
    
    // Power-ups & effects
    val activePowerUp: ActivePowerUp? = null,
    val activeEvent: ActiveEvent? = null,
    
    // Status effects
    val isStunned: Boolean = false,
    val stunEndTime: Long = 0L,
    val controlsReversed: Boolean = false,
    val controlsReversedEndTime: Long = 0L,
    
    // Game flow
    val gameScreen: GameScreen = GameScreen.MAIN_MENU,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    
    // Particle effects queue
    val particleEffects: List<ParticleEffect> = emptyList(),
    
    // Weather
    val weather: Weather = Weather.SUNNY,
    
    // Timing
    val lastFrameTime: Long = System.currentTimeMillis(),
    val gameStartTime: Long = 0L,
    val lastSpawnTime: Long = 0L
) {
    val comboMultiplier: Int
        get() = when {
            combo >= 10 -> 5
            combo >= 5 -> 3
            combo >= 3 -> 2
            else -> 1
        }
    
    val isShieldActive: Boolean
        get() = activePowerUp?.type == PowerUpType.SHIELD && 
                !(activePowerUp.shieldUsed) && 
                !activePowerUp.isExpired
    
    val isMagnetActive: Boolean
        get() = activePowerUp?.type == PowerUpType.MAGNET && !activePowerUp.isExpired
    
    val isSlowMoActive: Boolean
        get() = activePowerUp?.type == PowerUpType.SLOW_MO && !activePowerUp.isExpired
    
    val isSizeUpActive: Boolean
        get() = activePowerUp?.type == PowerUpType.SIZE_UP && !activePowerUp.isExpired
    
    val isScoreBoostActive: Boolean
        get() = activePowerUp?.type == PowerUpType.SCORE_BOOST && !activePowerUp.isExpired
    
    val effectiveBasketWidth: Float
        get() = if (isSizeUpActive) basketWidth * 1.5f else basketWidth
    
    val currentLevel: GameLevel
        get() = GameLevel.forLevel(level)
    
    // Points needed to reach next level (increases with level)
    val pointsToNextLevel: Int
        get() = level * 100
}

enum class GameScreen {
    MAIN_MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
    HOW_TO_PLAY
}

/**
 * Particle effect for visual feedback
 */
data class ParticleEffect(
    val id: String = java.util.UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val type: ParticleType,
    val color: androidx.compose.ui.graphics.Color,
    val startTime: Long = System.currentTimeMillis(),
    val duration: Long = 500L
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() - startTime > duration
    
    val progress: Float
        get() = ((System.currentTimeMillis() - startTime).toFloat() / duration).coerceIn(0f, 1f)
}

enum class ParticleType {
    JUICE_SPLASH,    // When catching fruit
    EXPLOSION,       // When catching bomb
    SPARKLE,         // Combo sparkles
    FIREWORKS,       // Big combo milestones
    PERFECT          // Perfect catch indicator
}
