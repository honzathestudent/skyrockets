package com.example.skyrockets.game

import android.opengl.GLES20
import com.example.skyrockets.engine.ShaderProgram
import com.example.skyrockets.math.Matrix4
import com.example.skyrockets.math.Vector3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Base class for all game objects with position, size, and rendering capability.
 */
open class GameObject(
    var position: Vector3 = Vector3(),
    var size: Vector3 = Vector3(1f, 1f, 1f),
    var color: FloatArray = floatArrayOf(1f, 1f, 1f, 1f)
) {
    var isActive: Boolean = true
    protected var vertexBuffer: FloatBuffer? = null
    protected var vertexCount: Int = 0

    open fun update(deltaTime: Float) {
        // Override in subclasses
    }

    open fun render(shader: ShaderProgram, viewProjection: Matrix4) {
        if (!isActive || vertexBuffer == null) return

        shader.use()

        // Build model matrix
        val model = Matrix4()
        model.translate(position)
        model.scale(size.x, size.y, size.z)

        // Calculate MVP
        val mvp = viewProjection.copy()
        mvp.multiply(model)

        shader.setUniformMatrix4fv("uMVPMatrix", mvp.data)
        shader.setUniform4f("uColor", color[0], color[1], color[2], color[3])

        val positionHandle = shader.getAttributeLocation("aPosition")
        GLES20.glEnableVertexAttribArray(positionHandle)
        GLES20.glVertexAttribPointer(
            positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer
        )

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        GLES20.glDisableVertexAttribArray(positionHandle)
    }

    /**
     * Simple AABB collision check.
     */
    fun collidesWith(other: GameObject): Boolean {
        if (!isActive || !other.isActive) return false

        val minA = Vector3(
            position.x - size.x / 2,
            position.y - size.y / 2,
            position.z - size.z / 2
        )
        val maxA = Vector3(
            position.x + size.x / 2,
            position.y + size.y / 2,
            position.z + size.z / 2
        )

        val minB = Vector3(
            other.position.x - other.size.x / 2,
            other.position.y - other.size.y / 2,
            other.position.z - other.size.z / 2
        )
        val maxB = Vector3(
            other.position.x + other.size.x / 2,
            other.position.y + other.size.y / 2,
            other.position.z + other.size.z / 2
        )

        return minA.x <= maxB.x && maxA.x >= minB.x &&
               minA.y <= maxB.y && maxA.y >= minB.y &&
               minA.z <= maxB.z && maxA.z >= minB.z
    }

    protected fun createBuffer(vertices: FloatArray): FloatBuffer {
        vertexCount = vertices.size / 3
        val buffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
        buffer.put(vertices)
        buffer.position(0)
        return buffer
    }

    companion object {
        // Simple cube vertices (for enemies)
        val CUBE_VERTICES = floatArrayOf(
            // Front face
            -0.5f, -0.5f, 0.5f,  0.5f, -0.5f, 0.5f,  0.5f, 0.5f, 0.5f,
            -0.5f, -0.5f, 0.5f,  0.5f, 0.5f, 0.5f,  -0.5f, 0.5f, 0.5f,
            // Back face
            -0.5f, -0.5f, -0.5f,  -0.5f, 0.5f, -0.5f,  0.5f, 0.5f, -0.5f,
            -0.5f, -0.5f, -0.5f,  0.5f, 0.5f, -0.5f,  0.5f, -0.5f, -0.5f,
            // Top face
            -0.5f, 0.5f, -0.5f,  -0.5f, 0.5f, 0.5f,  0.5f, 0.5f, 0.5f,
            -0.5f, 0.5f, -0.5f,  0.5f, 0.5f, 0.5f,  0.5f, 0.5f, -0.5f,
            // Bottom face
            -0.5f, -0.5f, -0.5f,  0.5f, -0.5f, -0.5f,  0.5f, -0.5f, 0.5f,
            -0.5f, -0.5f, -0.5f,  0.5f, -0.5f, 0.5f,  -0.5f, -0.5f, 0.5f,
            // Right face
            0.5f, -0.5f, -0.5f,  0.5f, 0.5f, -0.5f,  0.5f, 0.5f, 0.5f,
            0.5f, -0.5f, -0.5f,  0.5f, 0.5f, 0.5f,  0.5f, -0.5f, 0.5f,
            // Left face
            -0.5f, -0.5f, -0.5f,  -0.5f, -0.5f, 0.5f,  -0.5f, 0.5f, 0.5f,
            -0.5f, -0.5f, -0.5f,  -0.5f, 0.5f, 0.5f,  -0.5f, 0.5f, -0.5f
        )
    }
}
