package com.salmanajmal.fruitfrenzy.models

import androidx.compose.ui.graphics.Color
import java.util.UUID

/**
 * Represents all types of objects that can fall in the game
 */
sealed class FallingObject {
    abstract val points: Int
    abstract val emoji: String
    abstract val color: Color
    
    // Good fruits - catch these!
    sealed class Fruit(
        override val points: Int,
        override val emoji: String,
        override val color: Color
    ) : FallingObject() {
        data object Apple : Fruit(10, "🍎", Color(0xFFE53935))
        data object Banana : Fruit(15, "🍌", Color(0xFFFFEB3B))
        data object Orange : Fruit(20, "🍊", Color(0xFFFF9800))
        data object Grapes : Fruit(30, "🍇", Color(0xFF9C27B0))
        data object Strawberry : Fruit(25, "🍓", Color(0xFFE91E63))
        data object Watermelon : Fruit(50, "🍉", Color(0xFF4CAF50))
        data object Golden : Fruit(100, "⭐", Color(0xFFFFD700))
    }
    
    // Bad objects - avoid these!
    data object Bomb : FallingObject() {
        override val points: Int = 0
        override val emoji: String = "💣"
        override val color: Color = Color(0xFF212121)
    }
    
    data object RottenFruit : FallingObject() {
        override val points: Int = -20
        override val emoji: String = "🍂"
        override val color: Color = Color(0xFF795548)
    }
    
    data object Pepper : FallingObject() {
        override val points: Int = 0
        override val emoji: String = "🌶️"
        override val color: Color = Color(0xFFD32F2F)
    }
    
    data object Lightning : FallingObject() {
        override val points: Int = 0
        override val emoji: String = "⚡"
        override val color: Color = Color(0xFFFFEB3B)
    }
    
    // Power-ups
    sealed class PowerUp(
        override val emoji: String,
        override val color: Color,
        val duration: Long // in milliseconds
    ) : FallingObject() {
        override val points: Int = 0
        
        data object Magnet : PowerUp("🧲", Color(0xFF2196F3), 5000L)
        data object Shield : PowerUp("🛡️", Color(0xFF00BCD4), 8000L)
        data object SlowMo : PowerUp("🎯", Color(0xFF3F51B5), 4000L)
        data object SizeUp : PowerUp("🔄", Color(0xFF9C27B0), 6000L)
        data object ScoreBoost : PowerUp("✨", Color(0xFFFFD700), 10000L)
    }
    
    // Special items
    data object Heart : FallingObject() {
        override val points: Int = 0
        override val emoji: String = "❤️"
        override val color: Color = Color(0xFFE91E63)
    }
    
    data object Coin : FallingObject() {
        override val points: Int = 50
        override val emoji: String = "🪙"
        override val color: Color = Color(0xFFFFD700)
    }
}

/**
 * Represents an instance of a falling object in the game world
 */
data class FallingObjectInstance(
    val id: String = UUID.randomUUID().toString(),
    val type: FallingObject,
    var x: Float,           // Horizontal position (0-1 normalized)
    var y: Float,           // Vertical position (0 = top, 1 = bottom)
    val speed: Float,       // Fall speed multiplier
    val swayAmount: Float = 0f,  // Horizontal sway for windy conditions
    val rotation: Float = 0f,    // Current rotation angle
    val rotationSpeed: Float = (Math.random() * 2 - 1).toFloat() * 3f, // Random rotation
    val spawnTime: Long = System.currentTimeMillis()
)

/**
 * Power-up types for easier handling
 */
enum class PowerUpType {
    MAGNET,
    SHIELD,
    SLOW_MO,
    SIZE_UP,
    SCORE_BOOST
}

/**
 * Currently active power-up with remaining time
 */
data class ActivePowerUp(
    val type: PowerUpType,
    val startTime: Long,
    val duration: Long,
    var shieldUsed: Boolean = false // For shield - track if it blocked something
) {
    val remainingTime: Long
        get() = maxOf(0L, (startTime + duration) - System.currentTimeMillis())
    
    val isExpired: Boolean
        get() = remainingTime <= 0
}

/**
 * Special events that can occur during gameplay
 */
enum class SpecialEvent {
    RAINBOW_RUSH,    // Only good fruits fall for 15 seconds
    FRUIT_TORNADO,   // Items spin in circular pattern
    COIN_RAIN        // Only coins fall for 8 seconds
}

/**
 * Active special event with timing
 */
data class ActiveEvent(
    val type: SpecialEvent,
    val startTime: Long,
    val duration: Long
) {
    val remainingTime: Long
        get() = maxOf(0L, (startTime + duration) - System.currentTimeMillis())
    
    val isExpired: Boolean
        get() = remainingTime <= 0
}
