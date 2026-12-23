# Engineering references

This project uses these references for implementation guidance. They are not copied implementations. Check each dependency and asset license before reuse.

## Android and Vulkan

- [Android Developers — Getting started with Vulkan](https://developer.android.com/ndk/guides/graphics/getting-started): Android NDK setup and the Khronos sample workflow.
- [Android Developers — Beginning Vulkan on Android](https://developer.android.com/codelabs/beginning-vulkan-on-android): Android surface, swapchain, synchronization and frame presentation concepts.
- [Android Open Source Project — Implement Vulkan](https://source.android.com/docs/core/graphics/implement-vulkan): loader, driver and device capability requirements.
- [Vulkan Documentation Project — Android tutorial](https://docs.vulkan.org/tutorial/latest/14_Android.html): Android surface creation and lifecycle handling.
- [KhronosGroup/Vulkan-Samples](https://github.com/KhronosGroup/Vulkan-Samples): C++20 Vulkan samples, Android build instructions, reusable framework patterns, glTF loader and UI overlay examples.
- [Khronos Vulkan-Samples framework](https://github.com/KhronosGroup/Vulkan-Samples/tree/main/framework): reference for scene graphs, asset loading, reusable Vulkan objects and GUI integration.
- [Sascha Willems — Vulkan samples](https://github.com/SaschaWillems/Vulkan): additional Vulkan examples and learning material.

## Siemens NX workflow references

- [Siemens NX — Modeling a part for the first time](https://blogs.sw.siemens.com/designcenter/nx-how-to-series-modeling-a-part-for-the-first-time/): new part templates, sketch workflow and feature navigator.
- [Siemens NX Advanced Designer tutorials](https://static.sw.cdn.siemens.com/siemens-disw-assets/public/4oaMfhByXKVq30l1aSlSfC/en-US/nx-advanced-designer-tutorials-README.pdf): user interface, sketch editing, Part Navigator and assembly workflow.
- [Siemens NX Viewer fact sheet](https://www.plm.automation.siemens.com/en_us/Images/7589_tcm1023-48001.pdf): assembly and model navigation, layers, visibility, measurement and PMI review.

## Design implications

A useful engineering workspace needs more than a 3D viewport. It needs project lifecycle, object/feature hierarchy, editable parameters, clear selection, file exchange, validation, and recovery. NX feature history and parametric sketch constraints are not equivalent to a primitive scene list. NAGE's current primitive editor is an initial layer only.

## Current gaps against these references

- No parametric sketch solver or feature dependency graph.
- No CAD kernel and no native Parasolid/STEP/IGES processing.
- No real Vulkan swapchain or GPU render pipeline.
- No glTF/OBJ loader, materials, textures or assembly constraints.
- No model measurement, PMI, drawings or manufacturing tools.
- No automated on-device acceptance suite yet.
