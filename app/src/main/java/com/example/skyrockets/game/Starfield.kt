package com.example.skyrockets.game

import android.opengl.GLES20
import com.example.skyrockets.engine.ShaderProgram
import com.example.skyrockets.math.Matrix4
import com.example.skyrockets.math.Vector3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.random.Random

/**
 * Background starfield effect.
 */
class Starfield(private val starCount: Int = 200) {
    
    private val stars = mutableListOf<Star>()
    private var vertexBuffer: FloatBuffer? = null
    private val starSpeed = 30f
    private val spawnDistance = 100f
    private val despawnDistance = 20f

    data class Star(var position: Vector3, var brightness: Float)

    init {
        // Initialize stars
        for (i in 0 until starCount) {
            stars.add(createStar(randomZ = true))
        }
        updateBuffer()
    }

    private fun createStar(randomZ: Boolean): Star {
        val x = (Random.nextFloat() - 0.5f) * 60f
        val y = (Random.nextFloat() - 0.5f) * 40f
        val z = if (randomZ) {
            -Random.nextFloat() * spawnDistance
        } else {
            -spawnDistance
        }
        val brightness = 0.3f + Random.nextFloat() * 0.7f
        return Star(Vector3(x, y, z), brightness)
    }

    fun update(deltaTime: Float, playerZ: Float) {
        for (star in stars) {
            star.position.z += starSpeed * deltaTime

            // Respawn if passed player
            if (star.position.z > playerZ + despawnDistance) {
                val newStar = createStar(randomZ = false)
                star.position = newStar.position
                star.position.z += playerZ
                star.brightness = newStar.brightness
            }
        }
        updateBuffer()
    }

    private fun updateBuffer() {
        val vertices = FloatArray(starCount * 3)
        for (i in stars.indices) {
            vertices[i * 3] = stars[i].position.x
            vertices[i * 3 + 1] = stars[i].position.y
            vertices[i * 3 + 2] = stars[i].position.z
        }

        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(vertices)
                position(0)
            }
    }

    fun render(shader: ShaderProgram, viewProjection: Matrix4) {
        shader.use()
        shader.setUniformMatrix4fv("uMVPMatrix", viewProjection.data)
        shader.setUniform4f("uColor", 1f, 1f, 1f, 1f)

        val positionHandle = shader.getAttributeLocation("aPosition")
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(
            positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer
        )

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, starCount)
        GLES20.glDisableVertexAttribArray(positionHandle)
    }
}
