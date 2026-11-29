package com.margelo.nitro.camera.extensions

import android.hardware.camera2.CameraCharacteristics
import com.margelo.nitro.camera.PixelFormat
import com.margelo.nitro.camera.extensions.converters.fromImageFormat
import com.margelo.nitro.camera.utils.PixelRange

fun CameraCharacteristics.getPixelFormats(): Array<PixelFormat> {
  val streams =
    this[CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP]
      ?: return emptyArray()
  return streams.outputFormats
    .map { PixelFormat.fromImageFormat(it, PixelRange.UNKNOWN) }
    // Output formats with no PixelFormat (JPEG, HEIC, JPEG_R, DEPTH_JPEG, ...)
    // are encoded photo containers, not pixel formats a stream can deliver.
    .filter { it != PixelFormat.UNKNOWN }
    .distinct()
    .toTypedArray()
}
