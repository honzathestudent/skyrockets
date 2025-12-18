package com.example.skyrockets.engine

import com.example.skyrockets.game.*
import com.example.skyrockets.math.Matrix4

/**
 * Main game logic manager.
 */
class GameLoop {

    var state: GameState = GameState.MENU
        private set

    var score: Int = 0
        private set

    val player = Player()
    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    val starfield = Starfield()

    private var enemySpawnTimer = 0f
    private val enemySpawnInterval = 0.8f // Spawn enemy every 0.8 seconds

    // Camera position (follows player on Z axis)
    var cameraZ = 15f
        private set

    fun startGame() {
        state = GameState.PLAYING
        score = 0
        cameraZ = 15f
        player.reset()
        enemies.clear()
        bullets.clear()
    }

    fun gameOver() {
        state = GameState.GAME_OVER
    }

    fun returnToMenu() {
        state = GameState.MENU
    }

    fun update(deltaTime: Float) {
        if (state != GameState.PLAYING) return

        // Update player
        player.update(deltaTime)

        // Auto-shoot
        if (player.canShoot()) {
            player.shoot()?.let { bullets.add(it) }
        }

        // Update bullets
        bullets.forEach { it.update(deltaTime) }
        bullets.removeAll { !it.isActive }

        // Spawn enemies
        enemySpawnTimer += deltaTime
        if (enemySpawnTimer >= enemySpawnInterval) {
            enemySpawnTimer = 0f
            enemies.add(Enemy.spawn(player.position.z))
        }

        // Update enemies
        enemies.forEach { it.update(deltaTime) }
        enemies.removeAll { !it.isActive }

        // Update starfield
        starfield.update(deltaTime, player.position.z)

        // Check collisions
        checkCollisions()

        // Check game over
        if (player.isDead()) {
            gameOver()
        }
    }

    private fun checkCollisions() {
        // Bullets vs Enemies
        val bulletsToRemove = mutableListOf<Bullet>()
        val enemiesToRemove = mutableListOf<Enemy>()

        for (bullet in bullets) {
            for (enemy in enemies) {
                if (bullet.collidesWith(enemy)) {
                    bulletsToRemove.add(bullet)
                    enemiesToRemove.add(enemy)
                    score += 100
                    break
                }
            }
        }

        bullets.removeAll(bulletsToRemove)
        enemies.removeAll(enemiesToRemove)

        // Player vs Enemies
        for (enemy in enemies.toList()) {
            if (player.collidesWith(enemy)) {
                player.takeDamage(20)
                enemies.remove(enemy)
            }
        }
    }

    fun movePlayer(dx: Float, dy: Float) {
        if (state == GameState.PLAYING) {
            player.move(dx, dy)
        }
    }

    fun getViewProjectionMatrix(aspectRatio: Float): Matrix4 {
        // Perspective projection
        val projection = Matrix4.perspective(60f, aspectRatio, 0.1f, 200f)

        // Camera behind and above the player
        val view = Matrix4.lookAt(
            player.position.x, player.position.y + 3f, player.position.z + cameraZ,
            player.position.x, player.position.y, player.position.z - 10f,
            0f, 1f, 0f
        )

        // Combine view and projection
        val result = FloatArray(16)
        android.opengl.Matrix.multiplyMM(result, 0, projection.data, 0, view.data, 0)
        val vp = Matrix4()
        System.arraycopy(result, 0, vp.data, 0, 16)
        return vp
    }
}
