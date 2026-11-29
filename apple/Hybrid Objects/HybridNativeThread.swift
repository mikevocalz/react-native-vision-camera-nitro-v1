///
/// HybridNativeThread.swift
/// VisionCamera
/// Copyright © 2025 Marc Rousavy @ Margelo
///

import Foundation
import NitroModules

final class HybridNativeThread: HybridNativeThreadSpec {
  let queue: DispatchQueue
  private let queueSpecificKey = DispatchSpecificKey<Void>()

  init(queue: DispatchQueue) throws {
    self.queue = queue
    self.queue.setSpecific(key: queueSpecificKey, value: ())
    try super.init()
  }

  var id: String {
    return queue.label
  }

  func runOnThread(task: any Callback<(), Void>) throws {
    queue.async {
      task()
    }
  }

  func isOnThread() throws -> Bool {
    return DispatchQueue.getSpecific(key: queueSpecificKey) != nil
  }
}
