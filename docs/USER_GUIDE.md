# User guide

## Workspace

The workspace has a command strip, graphics view, scene/model tree, properties panel and status line. The current layout targets touch-first Android use.

## Scene editing

Add a cube, sphere or cylinder from the command strip. Select an object in the model tree or tap its projected viewport bounds. The selected object is highlighted. The property panel supports X/Y translation, uniform scale and rotation around the vertical axis.

Drag with one finger to orbit the view. Pinch with two fingers to zoom. Use Fit to reset the camera.

## Projects

Use File > New project to start a scene. Use Save to write the current scene. Use File > Open project to open a project saved by this app. Use File > Export project JSON or Import project JSON to exchange a scene file through Android's system document picker.

Projects are stored in the app's private files directory. Android removes these files if the app is uninstalled. Export important projects to shared storage or another device.

## Current limits

This is an early scene editor, not a parametric CAD system. The viewport draws wireframe projections with Android Canvas. It does not use the Vulkan backend yet. The primitive editor does not support sketches, feature history, constraints, assemblies, mesh import, STEP/IGES, manufacturing drawings or engineering-grade measurement. Do not use it for production engineering decisions.
