///
/// NativeBufferHelper.cpp
/// Copyright © Marc Rousavy @ Margelo
///

#include "NativeBufferHelper.hpp"
#include <android/hardware_buffer.h>
#include <android/hardware_buffer_jni.h>

namespace margelo::nitro::camera {

using namespace facebook;

jlong NativeBufferHelper::getHardwareBufferPointer(jni::alias_ref<jni::JClass>, jni::alias_ref<jni::JObject> hardwareBufferBoxed) {
#if __ANDROID_API__ >= 26
  AHardwareBuffer* hardwareBuffer = AHardwareBuffer_fromHardwareBuffer(jni::Environment::current(), hardwareBufferBoxed.get());
  AHardwareBuffer_acquire(hardwareBuffer);
  uintptr_t memoryAddress = reinterpret_cast<uintptr_t>(hardwareBuffer);
  return static_cast<jlong>(memoryAddress);
#else
  throw std::runtime_error("HardwareBuffers require minSdk 26 or higher!");
#endif
}

void NativeBufferHelper::releaseHardwareBufferPointer(jni::alias_ref<jni::JClass>, jlong hardwareBufferPointer) {
#if __ANDROID_API__ >= 26
  AHardwareBuffer* hardwareBuffer = reinterpret_cast<AHardwareBuffer*>(hardwareBufferPointer);
  AHardwareBuffer_release(hardwareBuffer);
#else
  throw std::runtime_error("HardwareBuffers require minSdk 26 or higher!");
#endif
}

jboolean NativeBufferHelper::canLockForCpuRead(jni::alias_ref<jni::JClass>, jni::alias_ref<jni::JObject> hardwareBufferBoxed) {
#if __ANDROID_API__ >= 26
  // A CPU-read usage flag does not guarantee that the buffer can be mapped
  // (camera buffers on the CI emulator fail AHardwareBuffer_lock), so lock and
  // unlock once to find out.
  AHardwareBuffer* hardwareBuffer = AHardwareBuffer_fromHardwareBuffer(jni::Environment::current(), hardwareBufferBoxed.get());
  void* address = nullptr;
  if (AHardwareBuffer_lock(hardwareBuffer, AHARDWAREBUFFER_USAGE_CPU_READ_OFTEN, -1, nullptr, &address) != 0) {
    return JNI_FALSE;
  }
  AHardwareBuffer_unlock(hardwareBuffer, nullptr);
  return JNI_TRUE;
#else
  return JNI_FALSE;
#endif
}

} // namespace margelo::nitro::camera
