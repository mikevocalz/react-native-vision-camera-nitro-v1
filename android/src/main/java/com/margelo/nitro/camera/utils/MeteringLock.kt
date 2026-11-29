package com.margelo.nitro.camera.utils

import android.os.SystemClock
import com.margelo.nitro.camera.MeteringMode

/**
 * The metering modes a `focusTo(..., { adaptiveness: 'locked' })` call locked.
 *
 * CameraX exposes no AF/AE/AWB lock state, so the controller records what it
 * asked CameraX for. The lock ends when CameraX auto-cancels the action
 * ([expiresAtMillis], on [SystemClock.elapsedRealtime]), on `resetFocus()`, or on
 * the next `focusTo(...)`.
 */
data class MeteringLock(
  val modes: Set<MeteringMode>,
  val expiresAtMillis: Long?,
) {
  fun isLocked(mode: MeteringMode): Boolean {
    if (mode !in modes) return false
    val expiresAt = expiresAtMillis ?: return true
    return SystemClock.elapsedRealtime() < expiresAt
  }

  companion object {
    val NONE = MeteringLock(emptySet(), null)
  }
}
