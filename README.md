# Native Android Graphics Engine

A native Android graphics engine built with Kotlin, C++20, Android NDK, CMake and Vulkan.

The Android application is the product. The `web/` directory contains the Vercel-hosted engineering portal; it does not emulate or replace the native renderer. The Android Gradle project is at the repository root.

## Current implementation status

This repository is being built in verified phases. A phase is complete only after its acceptance tests pass on a real Android device or a suitable Vulkan-capable emulator.

- [x] Repository initialized and implementation plan documented.
- [x] Android Kotlin/C++20/JNI foundation committed.
- [ ] CI build and APK artifact verified.
- [ ] Vulkan instance, physical-device selection and Android surface creation.
- [ ] Swapchain and frame presentation.
- [ ] Graphics pipeline and indexed 3D mesh rendering.
- [ ] Camera, input, asset loading and materials.
- [ ] Lifecycle, synchronization, validation and profiling.
- [ ] Automated tests, release APK and Vercel engineering portal.

## Architecture

- `app/`: Android application and native C++ engine.
- `docs/`: architecture decisions, phase gates, build and test procedures.
- `web/`: static engineering portal for Vercel.

## Build prerequisites

- Android Studio
- Android SDK Platform 35
- Android NDK (side-by-side)
- CMake 3.22.1 or newer
- Vulkan-capable Android device (Android API 24 or newer)
- JDK 17 and Gradle 8.9

Vulkan support is checked at runtime. Android API level alone does not guarantee that a device has a usable Vulkan implementation.

## Build

Open the repository root in Android Studio and allow Gradle to sync. Build and run the `app` configuration on a physical Vulkan-capable device.

## Vercel

Configure a Vercel project with the repository root directory set to `web`. The website is documentation and project telemetry only. Native Vulkan execution remains on Android hardware.

## Engineering rules

1. Do not report untested functionality as complete.
2. Keep the renderer independent from the Android UI layer.
3. Check Vulkan capability and every Vulkan result.
4. Handle surface loss, resize, pause and resume.
5. Keep secrets and signing keys out of Git.
6. Record device, OS, GPU, build type and test conditions for benchmarks.
