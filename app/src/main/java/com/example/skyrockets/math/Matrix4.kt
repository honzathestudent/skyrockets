package com.example.skyrockets.math

import android.opengl.Matrix

/**
 * Simple 4x4 matrix wrapper for OpenGL transformations.
 */
class Matrix4 {
    val data = FloatArray(16)

    init {
        setIdentity()
    }

    fun setIdentity(): Matrix4 {
        Matrix.setIdentityM(data, 0)
        return this
    }

    fun translate(x: Float, y: Float, z: Float): Matrix4 {
        Matrix.translateM(data, 0, x, y, z)
        return this
    }

    fun translate(v: Vector3): Matrix4 {
        return translate(v.x, v.y, v.z)
    }

    fun rotate(angle: Float, x: Float, y: Float, z: Float): Matrix4 {
        Matrix.rotateM(data, 0, angle, x, y, z)
        return this
    }

    fun scale(x: Float, y: Float, z: Float): Matrix4 {
        Matrix.scaleM(data, 0, x, y, z)
        return this
    }

    fun multiply(other: Matrix4): Matrix4 {
        val result = FloatArray(16)
        Matrix.multiplyMM(result, 0, data, 0, other.data, 0)
        System.arraycopy(result, 0, data, 0, 16)
        return this
    }

    fun copy(): Matrix4 {
        val m = Matrix4()
        System.arraycopy(data, 0, m.data, 0, 16)
        return m
    }

    companion object {
        fun perspective(fov: Float, aspect: Float, near: Float, far: Float): Matrix4 {
            val m = Matrix4()
            Matrix.perspectiveM(m.data, 0, fov, aspect, near, far)
            return m
        }

        fun lookAt(
            eyeX: Float, eyeY: Float, eyeZ: Float,
            centerX: Float, centerY: Float, centerZ: Float,
            upX: Float, upY: Float, upZ: Float
        ): Matrix4 {
            val m = Matrix4()
            Matrix.setLookAtM(m.data, 0, eyeX, eyeY, eyeZ, centerX, centerY, centerZ, upX, upY, upZ)
            return m
        }
    }
}
