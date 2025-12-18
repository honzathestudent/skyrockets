package com.example.skyrockets.game

import com.example.skyrockets.math.Vector3

/**
 * Laser bullet fired by the player.
 */
class Bullet(
    startPosition: Vector3
) : GameObject(
    position = startPosition.copy(),
    size = Vector3(0.1f, 0.1f, 0.5f),
    color = floatArrayOf(0f, 1f, 0.5f, 1f) // Green laser
) {
    private val speed: Float = 60f

    // Simple elongated box for bullet
    private val bulletVertices = floatArrayOf(
        // Front face
        -0.5f, -0.5f, -0.5f,  0.5f, -0.5f, -0.5f,  0.5f, 0.5f, -0.5f,
        -0.5f, -0.5f, -0.5f,  0.5f, 0.5f, -0.5f,  -0.5f, 0.5f, -0.5f,
        // Back face
        -0.5f, -0.5f, 0.5f,  -0.5f, 0.5f, 0.5f,  0.5f, 0.5f, 0.5f,
        -0.5f, -0.5f, 0.5f,  0.5f, 0.5f, 0.5f,  0.5f, -0.5f, 0.5f,
        // Top
        -0.5f, 0.5f, -0.5f,  0.5f, 0.5f, -0.5f,  0.5f, 0.5f, 0.5f,
        -0.5f, 0.5f, -0.5f,  0.5f, 0.5f, 0.5f,  -0.5f, 0.5f, 0.5f,
        // Bottom
        -0.5f, -0.5f, -0.5f,  -0.5f, -0.5f, 0.5f,  0.5f, -0.5f, 0.5f,
        -0.5f, -0.5f, -0.5f,  0.5f, -0.5f, 0.5f,  0.5f, -0.5f, -0.5f
    )

    init {
        vertexBuffer = createBuffer(bulletVertices)
    }

    override fun update(deltaTime: Float) {
        // Move forward (negative Z)
        position.z -= speed * deltaTime

        // Deactivate if too far
        if (position.z < -100f) {
            isActive = false
        }
    }
}
