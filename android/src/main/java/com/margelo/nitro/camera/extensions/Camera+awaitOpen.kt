package com.margelo.nitro.camera.extensions

import android.os.Handler
import android.os.Looper
import androidx.camera.core.Camera
import androidx.camera.core.CameraState
import androidx.lifecycle.Observer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Suspends until this [Camera] is open.
 *
 * CameraX cancels zoom, torch and exposure requests with "Camera is not
 * active" while the camera is closed, for example between `configure(...)`
 * and `start()`. Waiting for [CameraState.Type.OPEN] lets such a request take
 * effect once the session runs. [androidx.lifecycle.LiveData] observers must
 * be added and removed on the main thread.
 */
suspend fun Camera.awaitOpen() {
  val state = cameraInfo.cameraState
  if (state.value?.type == CameraState.Type.OPEN) return

  withContext(Dispatchers.Main.immediate) {
    suspendCancellableCoroutine { continuation ->
      val observer =
        object : Observer<CameraState> {
          override fun onChanged(value: CameraState) {
            if (value.type != CameraState.Type.OPEN) return
            state.removeObserver(this)
            if (continuation.isActive) continuation.resume(Unit)
          }
        }
      state.observeForever(observer)
      continuation.invokeOnCancellation {
        Handler(Looper.getMainLooper()).post { state.removeObserver(observer) }
      }
    }
  }
}
