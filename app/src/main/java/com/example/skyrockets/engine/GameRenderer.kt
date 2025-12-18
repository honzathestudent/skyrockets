package com.example.skyrockets.engine

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import com.example.skyrockets.game.GameState
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * OpenGL ES 2.0 renderer for the game.
 */
class GameRenderer(
    private val gameLoop: GameLoop,
    private val onStateChange: (GameState) -> Unit
) : GLSurfaceView.Renderer {

    private var shader: ShaderProgram? = null
    private var aspectRatio: Float = 1f
    private var lastTime: Long = System.nanoTime()
    private var previousState: GameState = GameState.MENU

    // Simple vertex shader
    private val vertexShaderCode = """
        uniform mat4 uMVPMatrix;
        attribute vec4 aPosition;
        void main() {
            gl_Position = uMVPMatrix * aPosition;
            gl_PointSize = 3.0;
        }
    """.trimIndent()

    // Simple fragment shader
    private val fragmentShaderCode = """
        precision mediump float;
        uniform vec4 uColor;
        void main() {
            gl_FragColor = uColor;
        }
    """.trimIndent()

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.02f, 0.02f, 0.08f, 1f) // Dark blue-black space
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        shader = ShaderProgram(vertexShaderCode, fragmentShaderCode)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspectRatio = width.toFloat() / height.toFloat()
    }

    override fun onDrawFrame(gl: GL10?) {
        // Calculate delta time
        val currentTime = System.nanoTime()
        val deltaTime = (currentTime - lastTime) / 1_000_000_000f
        lastTime = currentTime

        // Clamp delta time to avoid large jumps
        val clampedDelta = deltaTime.coerceAtMost(0.1f)

        // Update game logic
        gameLoop.update(clampedDelta)

        // Check for state changes
        if (gameLoop.state != previousState) {
            previousState = gameLoop.state
            onStateChange(gameLoop.state)
        }

        // Clear screen
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Only render during gameplay
        if (gameLoop.state != GameState.PLAYING) return

        val shaderProgram = shader ?: return
        val viewProjection = gameLoop.getViewProjectionMatrix(aspectRatio)

        // Render starfield (background)
        gameLoop.starfield.render(shaderProgram, viewProjection)

        // Render player
        gameLoop.player.render(shaderProgram, viewProjection)

        // Render enemies
        for (enemy in gameLoop.enemies) {
            enemy.render(shaderProgram, viewProjection)
        }

        // Render bullets
        for (bullet in gameLoop.bullets) {
            bullet.render(shaderProgram, viewProjection)
        }
    }
}
