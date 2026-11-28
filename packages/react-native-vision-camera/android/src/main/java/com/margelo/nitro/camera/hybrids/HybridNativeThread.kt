package com.margelo.nitro.camera.hybrids

import com.margelo.nitro.core.Callback
import com.margelo.nitro.core.invoke

import com.margelo.nitro.camera.HybridNativeThreadSpec
import com.margelo.nitro.camera.utils.IdentifiableExecutor

class HybridNativeThread(
  val executor: IdentifiableExecutor,
) : HybridNativeThreadSpec() {
  override val id: String
    get() = executor.toString()

  override fun runOnThread(task: Callback<() -> Unit>) {
    executor.execute { task() }
  }

  override fun isOnThread(): Boolean = executor.isRunningOnExecutor

  override fun dispose() {
    super.dispose()
  }
}
