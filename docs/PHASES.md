# Project phases and acceptance gates

The Android application is the product. The Vercel site is a companion engineering portal, not a browser substitute for native rendering.

## Phase 0 — Repository and architecture
- [x] Initialize repository and define project boundaries.
- [x] Document phases and acceptance gates.
- [ ] Record architecture decision records.

## Phase 1 — Reproducible Android native foundation
- [x] Kotlin Android application module.
- [x] C++20 shared library through Android Gradle Plugin and CMake.
- [x] JNI boundary and runtime diagnostics.
- [ ] CI build and APK artifact verified.
- [ ] Install and launch on target OnePlus device.

Exit gate: CI builds APK; app installs and launches on phone; runtime report is captured.

## Phase 2 — Vulkan device and Android surface
- [x] Query required Vulkan instance extensions.
- [x] Create Vulkan instance with Android surface extensions.
- [x] Create VkSurfaceKHR from Android Surface.
- [x] Enumerate physical devices and inspect graphics/present queues.
- [x] Check VK_KHR_swapchain, surface formats, present modes and capabilities.
- [x] Create a logical device and retrieve graphics/present queues.
- [ ] Compile and run on target device.
- [ ] Verify selected GPU and queue support from device output.

Exit gate: successful build and on-device creation of Vulkan instance, Android surface and logical device. Current code is committed; runtime verification is pending.

## Phase 3 — Swapchain and frame lifecycle
Create swapchain, image views, render pass, framebuffers, command pool and buffers, semaphores and fences. Acquire, submit and present frames. Recreate on resize and handle surface loss.

Exit gate: stable presentation through pause/resume and orientation changes, with validation enabled where supported.

## Phase 4 — Actual 3D renderer
Compile GLSL to SPIR-V; create graphics pipeline and descriptor layouts; implement vertex/index buffers and GPU memory allocation; render a lit indexed 3D mesh with depth testing; add textures and materials.

Exit gate: real GPU-rendered 3D geometry verified on phone.

## Phase 5 — Scene, assets and interaction
Load glTF 2.0 meshes and textures; implement camera orbit, pan and zoom; add transforms, scene graph and materials; validate malformed and oversized assets.

Exit gate: user can load and inspect supported 3D assets on-device.

## Phase 6 — Performance and reliability
Track CPU/GPU frame time where available, frame pacing and dropped frames; add memory accounting; handle backgrounding and thermal state; add native and instrumentation tests.

Exit gate: repeatable benchmark report with device, OS, GPU, build mode, duration and measured values.

## Phase 7 — Release engineering
Build reproducible debug and release APKs; add CI, static analysis and dependency review; document signing without committing keys; publish release artifacts and checksums.

Exit gate: clean CI build and installation test on target phone.

## Phase 8 — Vercel engineering portal
Publish architecture, status, supported devices, build instructions and actual benchmark data; link source, releases and test reports.

Exit gate: live site; every status claim links to verifiable evidence.

## Definition of done
A feature is complete only when its acceptance gate passes. Planned, stubbed, compiled-only and emulator-only functionality must be labelled accurately.
