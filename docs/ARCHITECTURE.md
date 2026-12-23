# Architecture

## Runtime layers
1. Android host: Activity, window and lifecycle.
2. JNI boundary: narrow Kotlin-to-C++ interface.
3. Engine core: platform-independent scene, camera, asset and renderer interfaces.
4. Vulkan backend: instance/device selection, surface, swapchain, resources, pipelines and frame scheduling.
5. Diagnostics: capability report, validation output and benchmark capture.

## Repository layout
The Android Gradle project lives at repository root. The `app/` module contains Kotlin UI code and the native C++ library. `docs/` contains engineering documentation. `web/` is a separate static Vercel portal.

## Phase 1 and Phase 2 implementation
The Kotlin Activity owns a SurfaceView and passes its Android Surface to native code through JNI. C++ acquires an ANativeWindow reference, checks required instance extensions, creates a Vulkan instance and Android VkSurfaceKHR, enumerates physical devices, checks swapchain support and graphics/presentation queue families, queries surface formats/present modes/capabilities, and creates a logical VkDevice for the first compatible candidate. The implementation then destroys temporary Vulkan objects and releases the native window.

This phase does not yet create a swapchain or submit rendering commands. The UI displays diagnostics, not rendered graphics.

## Platform boundary
The Android application runs Vulkan on the Android device GPU. Vercel hosts documentation and the engineering portal. It does not run the native engine.

## Device support
Vulkan is optional at runtime. The app checks instance extensions, device extensions and presentation support before selecting a backend. Minimum Android API level does not prove required Vulkan support.
