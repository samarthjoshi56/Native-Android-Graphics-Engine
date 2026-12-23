# Architecture

## Runtime layers
1. Android host: Activity, window and lifecycle.
2. JNI boundary: narrow Kotlin-to-C++ interface.
3. Engine core: platform-independent scene, camera, asset and renderer interfaces.
4. Vulkan backend: instance/device selection, surface, swapchain, resources, pipelines and frame scheduling.
5. Diagnostics: capability report, validation output and benchmark capture.

## Repository layout
The Android Gradle project lives at repository root. The `app/` module contains Kotlin UI code and the native C++ library. `docs/` contains engineering documentation. `web/` is a separate static Vercel portal.

## Platform boundary
The Android application runs Vulkan on the Android device GPU. Vercel hosts documentation and the engineering portal. It does not run the native engine.

## Initial implementation
Phase 1 contains a Kotlin shell, C++20 shared library and JNI runtime report. It queries Vulkan loader and instance extension availability. It does not yet create a Vulkan device, swapchain or render frames.

## Device support
Vulkan is optional at runtime. The application must enumerate physical devices and verify presentation support before selecting a backend. Minimum Android API level does not prove required Vulkan support.
