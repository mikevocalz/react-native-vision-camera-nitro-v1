package com.margelo.nitro.camera.extensions

import android.util.Size
import androidx.camera.core.DynamicRange
import androidx.camera.video.VideoCapabilities

/**
 * The resolutions the CameraX [androidx.camera.video.Recorder] can record in SDR.
 *
 * The Recorder only records at [androidx.camera.video.Quality] tiers, each backed by
 * one encoder profile, so these are the only sizes a `VideoOutput` can produce. The
 * camera's `SCALER_STREAM_CONFIGURATION_MAP` lists many more sizes that the Recorder
 * never selects.
 */
fun VideoCapabilities.getRecordableSizes(): Array<Size> {
  return getSupportedQualities(DynamicRange.SDR)
    .mapNotNull { getResolution(it, DynamicRange.SDR) }
    .distinct()
    .toTypedArray()
}
