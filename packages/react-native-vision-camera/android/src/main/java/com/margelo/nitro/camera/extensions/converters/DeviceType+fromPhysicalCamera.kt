package com.margelo.nitro.camera.extensions.converters

import android.hardware.camera2.CameraCharacteristics
import com.margelo.nitro.camera.DeviceType
import com.margelo.nitro.camera.extensions.equivalentFocalLength

// Lenses within 10% of the logical camera's focal length count as the same lens type.
private const val SAME_LENS_TOLERANCE = 0.1

/**
 * Classifies one physical camera of a logical multi-camera.
 *
 * CameraX's PhysicalCameraInfoAdapter throws on `intrinsicZoomRatio`, so this
 * compares the physical camera's 35 mm-equivalent focal length with the
 * logical camera's, which reports the focal length of its default (wide) lens.
 */
fun DeviceType.Companion.fromPhysicalCamera(
  physical: CameraCharacteristics?,
  logical: CameraCharacteristics?,
): DeviceType {
  val physicalFocalLength = physical?.equivalentFocalLength ?: return DeviceType.UNKNOWN
  val logicalFocalLength = logical?.equivalentFocalLength ?: return DeviceType.UNKNOWN
  val ratio = physicalFocalLength / logicalFocalLength
  return when {
    ratio < 1.0 - SAME_LENS_TOLERANCE -> DeviceType.ULTRA_WIDE_ANGLE
    ratio > 1.0 + SAME_LENS_TOLERANCE -> DeviceType.TELEPHOTO
    else -> DeviceType.WIDE_ANGLE
  }
}
