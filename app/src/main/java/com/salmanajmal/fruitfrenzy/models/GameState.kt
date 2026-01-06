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
        // All available backgrounds that cycle each level
        private val backgrounds = BackgroundType.entries.toTypedArray()
        
        // Level names for each tier
        private fun levelName(level: Int, bg: BackgroundType): String = when (bg) {
            BackgroundType.ORCHARD -> "The Orchard"
            BackgroundType.STORM -> "The Storm"
            BackgroundType.SUNSET -> "Sunset Valley"
            BackgroundType.NIGHT -> "Night Garden"
            BackgroundType.BEACH -> "Tropical Beach"
            BackgroundType.FOREST -> "Mystic Forest"
            BackgroundType.UNDERWATER -> "Ocean Depths"
            BackgroundType.SPACE -> "Cosmic Voyage"
            BackgroundType.CANDY -> "Candy Land"
            BackgroundType.VOLCANIC -> "Volcanic Fury"
        }
        
        fun forLevel(level: Int): GameLevel {
            // Background changes every level, cycling through all 10
            val bgIndex = (level - 1) % backgrounds.size
            val background = backgrounds[bgIndex]
            
            // Difficulty scales with level
            val difficultyTier = when {
                level <= 3 -> 1   // Easy
                level <= 7 -> 2   // Medium
                level <= 12 -> 3  // Hard
                else -> 4         // Endless
            }
            
            return when (difficultyTier) {
                1 -> GameLevel(
                    levelNumber = level,
                    name = levelName(level, background),
                    minObjects = 2,
                    maxObjects = 3,
                    fallSpeedMultiplier = 1f,
                    goodFruitChance = 0.70f,
                    rottenChance = 0.20f,
                    bombChance = 0.10f,
                    pepperLightningChance = 0f,
                    powerUpChance = 0.05f,
                    backgroundType = background
                )
                2 -> GameLevel(
                    levelNumber = level,
                    name = levelName(level, background),
                    minObjects = 3,
                    maxObjects = 5,
                    fallSpeedMultiplier = 1.3f,
                    goodFruitChance = 0.65f,
                    rottenChance = 0.22f,
                    bombChance = 0.13f,
                    pepperLightningChance = 0f,
                    powerUpChance = 0.05f,
                    backgroundType = background
                )
                3 -> GameLevel(
                    levelNumber = level,
                    name = levelName(level, background),
                    minObjects = 4,
                    maxObjects = 6,
                    fallSpeedMultiplier = 1.7f,
                    goodFruitChance = 0.55f,
                    rottenChance = 0.28f,
                    bombChance = 0.15f,
                    pepperLightningChance = 0.02f,
                    powerUpChance = 0.04f,
                    backgroundType = background
                )
                else -> GameLevel(
                    levelNumber = level,
                    name = levelName(level, background),
                    minObjects = 5,
                    maxObjects = 8,
                    fallSpeedMultiplier = 2f + (level - 12) * 0.05f,
                    goodFruitChance = 0.50f,
                    rottenChance = 0.30f,
                    bombChance = 0.17f,
                    pepperLightningChance = 0.03f,
                    powerUpChance = 0.03f,
                    backgroundType = background
                )
            }
        }
    }
}

enum class BackgroundType {
    ORCHARD,     // Bright sunny day with trees
    STORM,       // Cloudy, wind blowing
    SUNSET,      // Dramatic sky
    NIGHT,       // Stars
    BEACH,       // Tropical beach with palm trees
    FOREST,      // Enchanted green forest
    UNDERWATER,  // Ocean/underwater theme
    SPACE,       // Galaxy/stars/planets
    CANDY,       // Candy land theme
    VOLCANIC     // Volcanic/lava theme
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
    
    // Score popups (floating +10, +50, etc.)
    val scorePopups: List<ScorePopup> = emptyList(),
    
    // Recently caught fruits for basket fill display
    val recentlyCaughtFruits: List<CaughtFruit> = emptyList(),
    
    // Streak tracking (consecutive catches without miss, for fire effect)
    val streak: Int = 0,
    
    // Last milestone reached (1000, 2000, etc.) for celebration trigger
    val lastMilestone: Int = 0,
    
    // Weather
    val weather: Weather = Weather.SUNNY,
    
    // Timing
    val lastFrameTime: Long = System.currentTimeMillis(),
    val gameStartTime: Long = 0L,
    val lastSpawnTime: Long = 0L,
    
    // Magnet instant collection trigger
    val magnetJustActivated: Boolean = false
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
    STINK_CLOUD,     // When catching rotten fruit
    SPARKLE,         // Combo sparkles
    FIREWORKS,       // Big combo milestones
    PERFECT          // Perfect catch indicator
}

/**
 * Floating score popup that animates upward
 */
data class ScorePopup(
    val id: String = java.util.UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val text: String,
    val color: androidx.compose.ui.graphics.Color,
    val startTime: Long = System.currentTimeMillis()
) {
    val isExpired: Boolean get() = System.currentTimeMillis() - startTime > 1000L
    val progress: Float get() = ((System.currentTimeMillis() - startTime) / 1000f).coerceIn(0f, 1f)
}

/**
 * Recently caught fruit for basket fill display
 */
data class CaughtFruit(
    val emoji: String,
    val catchTime: Long = System.currentTimeMillis()
) {
    val isExpired: Boolean get() = System.currentTimeMillis() - catchTime > 2000L
}
