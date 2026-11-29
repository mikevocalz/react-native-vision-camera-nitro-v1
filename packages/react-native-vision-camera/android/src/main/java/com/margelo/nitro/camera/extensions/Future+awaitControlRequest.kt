package com.margelo.nitro.camera.extensions

import androidx.camera.core.CameraControl
import com.google.common.util.concurrent.ListenableFuture

/**
 * Awaits a CameraX [CameraControl] request (zoom, torch, exposure).
 *
 * CameraX cancels a pending request with [CameraControl.OperationCanceledException]
 * when a newer request for the same control replaces it ("Cancelled due to
 * another zoom value being set", "There is a new enableTorch being set"), or
 * when the camera stops and resets its controls. Neither is a failure of the
 * caller's request: the newer value wins, or the session the value was meant
 * for has stopped. Other errors still throw.
 */
suspend fun ListenableFuture<*>.awaitControlRequest() {
  try {
    await()
  } catch (_: CameraControl.OperationCanceledException) {
    // Superseded by a newer request, or the camera stopped.
  }
}
