package com.example.skyrockets.game

import com.example.skyrockets.math.Vector3

/**
 * Player spaceship with health,  movement and shooting.
 */
class Player : GameObject(
    position = Vector3(0f, 0f, 0f),
    size = Vector3(1f, 0.5f, 1.5f),
    color = floatArrayOf(0.2f, 0.6f, 1f, 1f) // Blue
) {
    var health: Int = 100
    val maxHealth: Int = 100
    
    private var shootCooldown: Float = 0f
    private val shootInterval: Float = 0.15f // Seconds between shots

    // Movement bounds
    private val boundsX = 8f
    private val boundsY = 5f

    // Ship vertices (simple arrow/triangle shape)
    private val shipVertices = floatArrayOf(
        // Main body (pointing forward in -Z)
        0f, 0f, -0.75f,     -0.5f, 0f, 0.5f,     0.5f, 0f, 0.5f,  // Bottom
        0f, 0.25f, -0.5f,   -0.4f, 0f, 0.4f,     0.4f, 0f, 0.4f,  // Top
        // Left wing
        -0.5f, 0f, 0.5f,    -1f, 0f, 0.5f,       -0.5f, 0f, 0f,
        // Right wing
        0.5f, 0f, 0.5f,     0.5f, 0f, 0f,        1f, 0f, 0.5f,
        // Cockpit
        0f, 0.2f, -0.3f,    -0.2f, 0.1f, 0.1f,   0.2f, 0.1f, 0.1f
    )

    init {
        vertexBuffer = createBuffer(shipVertices)
    }

    override fun update(deltaTime: Float) {
        if (shootCooldown > 0) {
            shootCooldown -= deltaTime
        }
    }

    fun move(dx: Float, dy: Float) {
        position.x += dx
        position.y += dy

        // Clamp to bounds
        position.x = position.x.coerceIn(-boundsX, boundsX)
        position.y = position.y.coerceIn(-boundsY, boundsY)
    }

    fun canShoot(): Boolean = shootCooldown <= 0f

    fun shoot(): Bullet? {
        if (!canShoot()) return null
        shootCooldown = shootInterval
        return Bullet(Vector3(position.x, position.y, position.z - 1f))
    }

    fun takeDamage(amount: Int) {
        health -= amount
        if (health < 0) health = 0
    }

    fun isDead(): Boolean = health <= 0

    fun reset() {
        position.set(0f, 0f, 0f)
        health = maxHealth
        shootCooldown = 0f
        isActive = true
    }
}
