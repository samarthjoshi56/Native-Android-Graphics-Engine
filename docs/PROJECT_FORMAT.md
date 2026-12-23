# NAGE project file format

The current format is UTF-8 JSON. The root object contains:

- `format`: must be `nage-scene`.
- `version`: integer format version. Current version: 1.
- `name`: project display name.
- `objects`: array of scene primitives.

Each object contains `id`, `name`, `type`, `x`, `y`, `z`, `scale` and `rotation`. Supported types are `Cube`, `Sphere` and `Cylinder`. Positions, scale and rotation are numeric values in the current scene's unitless coordinate system.

Example:

```json
{
  "format": "nage-scene",
  "version": 1,
  "name": "Starter Assembly",
  "objects": [
    {
      "id": "root-cube",
      "name": "Base",
      "type": "Cube",
      "x": 0,
      "y": 0,
      "z": 0,
      "scale": 1,
      "rotation": 0
    }
  ]
}
```

The current loader validates the format identifier and primitive type. It does not yet enforce object-count limits, unique IDs, numeric ranges or schema migration. Treat files from unknown sources as untrusted.
