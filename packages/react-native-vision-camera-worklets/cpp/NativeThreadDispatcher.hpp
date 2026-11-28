///
/// NativeThreadDispatcher.hpp
/// VisionCamera
/// Copyright © 2025 Marc Rousavy @ Margelo
///

#pragma once

#include "NativeThreadAsyncQueue.hpp"
#include <NitroModules/Callback.hpp>
#include <NitroModules/Dispatcher.hpp>
#include <functional>
#include <memory>
#include <stdexcept>
#include <utility>

namespace margelo::nitro::camera::worklets {

/**
 * An implementation of `nitro::Dispatcher` that uses a `NativeThread` to run its jobs.
 *
 * Native outputs (e.g. the `CameraFrameOutput`) call into JS on their `NativeThread`
 * directly, outside of any job this Dispatcher started. A `NativeThread` may also run
 * on a pooled OS Thread (e.g. a serial `DispatchQueue`), so neither a `thread_local`
 * nor a `std::thread::id` can tell whether the caller is on it. `isOnDispatcher()`
 * therefore asks the `NativeThread` itself.
 */
class NativeThreadDispatcher : public nitro::Dispatcher {
public:
  explicit NativeThreadDispatcher(NativeThread thread) : _thread(std::move(thread)) {}

  void runSync(std::function<void()>&&) override {
    throw std::runtime_error("runSync(...) is not implemented for NativeThreadDispatcher!");
  }
  void runAsync(std::function<void()>&& function) override {
    _thread.runOnThread(Callback<void()>::make(std::move(function)));
  }
  bool isOnDispatcher() override {
    return _thread.isOnThread();
  }

private:
  NativeThread _thread;
};

} // namespace margelo::nitro::camera::worklets
