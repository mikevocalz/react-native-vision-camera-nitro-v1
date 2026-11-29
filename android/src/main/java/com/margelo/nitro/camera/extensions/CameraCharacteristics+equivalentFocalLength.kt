package com.margelo.nitro.camera.extensions

import android.hardware.camera2.CameraCharacteristics
import kotlin.math.hypot

// Diagonal of a 36 x 24 mm full-frame sensor, in millimeters.
private const val FULL_FRAME_DIAGONAL_MM = 43.2666

/**
 * This camera's focal length as a 35 mm-equivalent value, from its first
 * available focal length and the physical size of its sensor. Null if either
 * is unknown.
 */
val CameraCharacteristics.equivalentFocalLength: Double?
  get() {
    val focalLength = focalLength ?: return null
    val sensorSize = this[CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE] ?: return null
    val sensorDiagonal = hypot(sensorSize.width.toDouble(), sensorSize.height.toDouble())
    if (sensorDiagonal <= 0.0) return null
    return focalLength * FULL_FRAME_DIAGONAL_MM / sensorDiagonal
  }
