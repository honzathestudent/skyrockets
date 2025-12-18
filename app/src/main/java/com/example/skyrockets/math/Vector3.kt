package com.example.skyrockets.math

import kotlin.math.sqrt

/**
 * Simple 3D vector class for game math operations.
 */
data class Vector3(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    fun set(x: Float, y: Float, z: Float): Vector3 {
        this.x = x
        this.y = y
        this.z = z
        return this
    }

    fun add(other: Vector3): Vector3 {
        return Vector3(x + other.x, y + other.y, z + other.z)
    }

    fun subtract(other: Vector3): Vector3 {
        return Vector3(x - other.x, y - other.y, z - other.z)
    }

    fun scale(factor: Float): Vector3 {
        return Vector3(x * factor, y * factor, z * factor)
    }

    fun length(): Float {
        return sqrt(x * x + y * y + z * z)
    }

    fun normalize(): Vector3 {
        val len = length()
        return if (len > 0) Vector3(x / len, y / len, z / len) else Vector3()
    }

    fun distanceTo(other: Vector3): Float {
        val dx = x - other.x
        val dy = y - other.y
        val dz = z - other.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun copy(): Vector3 = Vector3(x, y, z)

    companion object {
        val ZERO = Vector3(0f, 0f, 0f)
        val FORWARD = Vector3(0f, 0f, -1f)
        val UP = Vector3(0f, 1f, 0f)
        val RIGHT = Vector3(1f, 0f, 0f)
    }
}
