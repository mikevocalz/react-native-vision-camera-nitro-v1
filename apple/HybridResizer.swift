//
//  HybridResizer.swift
//  VisionCamera
//
//  Created by Marc Rousavy on 29.10.25.
//

import AVFoundation
import CoreVideo
import NitroModules
import VisionCamera

/// High-level iOS resizer that turns camera frames into GPU-backed JS-visible output frames.
final class HybridResizer: HybridResizerSpec {
  private var pipeline: MetalResizerPipeline?

  init(options: ResizerOptions) throws {
    self.pipeline = try MetalResizerPipeline(options: options)
    try super.init()
  }

  var memorySize: Int {
    return pipeline?.outputByteCount ?? 0
  }

  func dispose() {
    pipeline = nil
  }

  func resize(frame: any HybridFrameSpec) throws -> any HybridGPUFrameSpec {
    guard let pipeline else {
      throw RuntimeError("This Resizer has already been disposed!")
    }
    let sampleBuffer = try sampleBuffer(from: frame)
    let pixelBuffer = try pixelBuffer(from: sampleBuffer)
    let rotationDegrees = frame.orientation.shaderRotationDegrees
    let isMirrored = frame.isMirrored
    let outputBufferView = try pipeline.run(
      pixelBuffer: pixelBuffer,
      rotationDegrees: rotationDegrees,
      isMirrored: isMirrored)

    return try HybridGPUFrame(outputBufferView: outputBufferView)
  }

  func canResize(frame: any HybridFrameSpec) throws -> Bool {
    guard pipeline != nil,
      let nativeFrame = frame as? any NativeFrame,
      let sampleBuffer = nativeFrame.sampleBuffer
    else {
      return false
    }
    return CMSampleBufferGetImageBuffer(sampleBuffer) != nil
  }

  private func sampleBuffer(from frame: any HybridFrameSpec) throws -> CMSampleBuffer {
    guard let nativeFrame = frame as? any NativeFrame else {
      throw RuntimeError("The given Frame is not of type `NativeFrame`!")
    }
    guard let sampleBuffer = nativeFrame.sampleBuffer else {
      throw RuntimeError("The given Frame's `sampleBuffer` is no longer valid!")
    }
    return sampleBuffer
  }

  private func pixelBuffer(from sampleBuffer: CMSampleBuffer) throws -> CVPixelBuffer {
    guard let pixelBuffer = CMSampleBufferGetImageBuffer(sampleBuffer) else {
      throw RuntimeError("The given Frame does not contain a valid image buffer!")
    }
    return pixelBuffer
  }
}
