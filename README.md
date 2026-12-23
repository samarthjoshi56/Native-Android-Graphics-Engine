# Native Android Graphics Engine (NAGE)

NAGE is an Android-first, CAD-style 3D workspace. It is designed around the core workflow of desktop engineering tools: create a project, add scene objects, select objects in a model tree, inspect properties, orbit the view, and save or exchange project files.

## Current implementation

- [x] Native Android application and Kotlin UI.
- [x] CAD-style workspace with graphics viewport, scene/model tree, property panel and status line.
- [x] Cube, sphere and cylinder wireframe primitives.
- [x] Select objects, orbit the view, pinch to zoom, move objects, scale and rotate.
- [x] Create, open and save local projects.
- [x] Import and export the NAGE JSON project format through Android's document picker.
- [x] Project format version field and input validation.
- [x] C++20 / JNI / Android NDK / CMake Vulkan capability inspection code.
- [ ] Real Vulkan swapchain and GPU-rendered 3D pipeline.
- [ ] Solid shaded geometry, depth buffer, materials, lights and textures.
- [ ] Undo/redo, constraints, dimensioned sketching, boolean CAD operations and assemblies.
- [ ] OBJ/glTF import, STEP/IGES interoperability and mesh export.
- [ ] Device verification on the target OnePlus phone.

**Important implementation boundary:** The current viewport is a native Android Canvas wireframe preview. The Vulkan C++ code currently checks device and surface capability; it does not render the viewport. Do not describe this build as a Vulkan CAD renderer or as a replacement for Siemens NX. The UI and project workflow are an initial functional application layer. The renderer and CAD kernel remain engineering work.

## Repository layout

- `app/` — Android application, scene editor and native C++ code.
- `docs/` — architecture, build instructions, file format and acceptance gates.
- `examples/` — starter project file.
- `assets/` — folders reserved for sample models and materials.
- `web/` — static Vercel engineering portal.

## Build on macOS (including Apple Silicon)

Install Android Studio and use its SDK Manager to install Android SDK Platform 35, Android NDK 27.2.12479018 and CMake 3.22.1. On an Apple Silicon Mac, install the command-line tools with Homebrew if needed: `brew install openjdk@17 gradle`. Set `JAVA_HOME` to JDK 17. Connect the Android phone with USB debugging enabled. Accept the Android SDK licences in Android Studio.

```bash
git clone https://github.com/samarthjoshi56/Native-Android-Graphics-Engine.git
cd Native-Android-Graphics-Engine
gradle --version
gradle --no-daemon assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.samarth.nativegraphics.debug/com.samarth.nativegraphics.MainActivity
```

If Gradle cannot find the Android SDK, set `ANDROID_HOME` to your SDK directory. On macOS, the default is usually `$HOME/Library/Android/sdk`.

## Use the app\n\nTo load the included starter scene, use File > Import project JSON and select `examples/Starter-Assembly/project.json` from the cloned repository (copy it to the phone first, or use Android Studio Device Explorer).

1. Start the app. It opens an editable scene with a cube.
2. Use `+ Cube`, `+ Sphere` or `+ Cylinder` to add primitives.
3. Select an object in the scene tree or tap its projected bounds in the viewport.
4. Drag in the viewport to orbit. Pinch to zoom.
5. Use the property controls to translate, scale and rotate the selected object.
6. Open **File** to create or open a project, or import/export a NAGE JSON file.
7. Press **Save** to persist the project in the app's private storage.

Saved projects are stored under the app's private `files/projects/<project-name>/project.json` directory. Export a JSON file to move it between devices.

## Project file format

See [docs/PROJECT_FORMAT.md](docs/PROJECT_FORMAT.md). The current file format stores primitive objects and transforms. It does not store arbitrary meshes, materials or textures yet.

## Engineering status

See [docs/PHASES.md](docs/PHASES.md). A feature is complete only after its build and runtime acceptance checks pass. CI compilation is not proof of correct device rendering.
