# Project phases and acceptance gates

## Phase 0 — Repository and architecture
- [x] Root Android Gradle project and source layout.
- [x] Architecture and implementation limits documented.

## Phase 1 — Native Android foundation
- [x] Kotlin Android app, C++20 shared library, JNI and CMake.
- [x] CI debug APK build previously passed.
- [ ] Re-run CI on the latest workspace commits.
- [ ] Install and verify on the target OnePlus phone.

## Phase 2 — Vulkan capability inspection
- [x] Query Vulkan instance extensions.
- [x] Create Vulkan instance and Android surface in the inspection path.
- [x] Enumerate physical devices and inspect swapchain/queue/surface support.
- [x] Create and destroy a logical device during inspection.
- [ ] Verify runtime output on a real Vulkan-capable phone.

**Limit:** this is capability inspection only. It is not a persistent renderer and does not present frames.

## Phase 3 — Project workspace
- [x] Native Android CAD-style workspace layout.
- [x] Scene tree and object selection.
- [x] Cube, sphere and cylinder wireframe primitives.
- [x] Orbit and pinch zoom.
- [x] Basic translate, scale and rotate controls.
- [x] Local project save/open and JSON import/export.
- [ ] Add automated file-format tests and robust schema limits.
- [ ] Verify touch behavior and persistence on target phone.

**Limit:** viewport is currently an Android Canvas wireframe projection, not a Vulkan renderer.

## Phase 4 — GPU renderer
- [ ] Persistent Vulkan engine state and serialized surface lifecycle.
- [ ] Swapchain, image views, render pass, framebuffers and synchronization.
- [ ] Depth-tested solid geometry, shaders and indexed GPU buffers.
- [ ] Resize, pause/resume, surface-loss and out-of-date handling.
- [ ] Vulkan validation and device test evidence.

## Phase 5 — CAD model and asset system
- [ ] Scene graph with parent/child transforms and assemblies.
- [ ] Mesh model, materials, lights and texture management.
- [ ] OBJ and glTF 2.0 import/export.
- [ ] Parametric sketch, dimension and feature-history design.
- [ ] STEP/IGES support requires a suitable CAD kernel; do not fake this with renamed mesh files.

## Phase 6 — Editing reliability
- [ ] Undo/redo command history.
- [ ] Autosave and recovery.
- [ ] Object naming, layers, visibility and grouping.
- [ ] Input validation, limits and malformed-file tests.
- [ ] Performance, memory and thermal measurements.

## Phase 7 — Release
- [ ] Reproducible debug/release builds and signing documentation.
- [ ] Instrumentation tests on supported Android devices.
- [ ] Publish checksums and release notes.

## Phase 8 — Engineering portal
- [ ] Deploy latest portal from the `web/` directory.
- [ ] Publish only verified build and device results.

## Definition of done

A feature is complete only when its acceptance tests pass. A successful compile does not prove correct rendering or device behavior. Never label a planned, stubbed or untested feature as complete.
