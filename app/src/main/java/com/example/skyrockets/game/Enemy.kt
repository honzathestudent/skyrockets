package com.example.skyrockets.game

import com.example.skyrockets.math.Vector3

/**
 * Enemy ship that moves toward the player.
 */
class Enemy(
    startPosition: Vector3,
    private val speed: Float = 8f
) : GameObject(
    position = startPosition.copy(),
    size = Vector3(1f, 1f, 1f),
    color = floatArrayOf(1f, 0.2f, 0.2f, 1f) // Red
) {
    init {
        vertexBuffer = createBuffer(CUBE_VERTICES)
    }

    override fun update(deltaTime: Float) {
        // Move toward player (positive Z direction)
        position.z += speed * deltaTime

        // Deactivate if passed the player
        if (position.z > 10f) {
            isActive = false
        }
    }

    companion object {
        fun spawn(playerZ: Float): Enemy {
            // Random position in front of player
            val x = (Math.random().toFloat() - 0.5f) * 16f // -8 to 8
            val y = (Math.random().toFloat() - 0.5f) * 10f // -5 to 5
            val z = playerZ - 50f - (Math.random().toFloat() * 20f) // Far ahead

            val speed = 8f + (Math.random().toFloat() * 6f) // 8 to 14

            return Enemy(Vector3(x, y, z), speed)
        }
    }
}
