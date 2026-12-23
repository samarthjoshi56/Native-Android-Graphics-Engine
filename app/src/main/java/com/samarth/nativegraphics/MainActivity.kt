package com.samarth.nativegraphics

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.*

data class SceneItem(
    val id: String,
    var name: String,
    val type: String,
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f,
    var scale: Float = 1f,
    var rotation: Float = 0f
)

class MainActivity : Activity() {
    private val items = mutableListOf<SceneItem>()
    private var selectedId: String? = null
    private var projectName = "Untitled"
    private lateinit var viewport: ModelViewport
    private lateinit var tree: LinearLayout
    private lateinit var inspector: LinearLayout
    private lateinit var titleView: TextView
    private lateinit var status: TextView
    private val projectRoot by lazy { File(filesDir, "projects").apply { mkdirs() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 24, 34)
        window.navigationBarColor = Color.rgb(18, 24, 34)
        if (items.isEmpty()) items.add(SceneItem(java.util.UUID.randomUUID().toString(), "Cube 1", "Cube"))
        selectedId = items.firstOrNull()?.id
        buildWorkspace()
        refreshAll()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(text: String, size: Float = 12f, color: Int = 0xFFE7EDF5.toInt()) =
        TextView(this).apply { this.text = text; textSize = size; setTextColor(color); setPadding(dp(8), dp(5), dp(8), dp(5)) }

    private fun button(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text; textSize = 11f; isAllCaps = false
        setPadding(dp(5), 0, dp(5), 0)
        setOnClickListener { action() }
    }

    private fun buildWorkspace() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF111821.toInt()) }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(6), dp(4), dp(6), dp(4)); setBackgroundColor(0xFF1A2532.toInt()) }
        titleView = label("NAGE  /  $projectName", 14f).apply { setTypeface(null, 1) }
        top.addView(titleView, LinearLayout.LayoutParams(0, dp(44), 1f))
        top.addView(button("File") { fileMenu() })
        top.addView(button("Save") { saveProject() })
        root.addView(top)

        val actions = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(dp(6), dp(5), dp(6), dp(5)); setBackgroundColor(0xFF202C3A.toInt()) }
        actions.addView(button("＋  Add") { addMenu() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(button("Objects") { showObjects() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(button("View") { viewMenu() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(button("File") { fileMenu() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(actions)

        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(6), dp(5), dp(6), dp(4)) }
        val viewportTitle = label("3D VIEW  ·  Drag to rotate  ·  Pinch or use zoom controls", 11f, 0xFF9FB0C4.toInt())
        body.addView(viewportTitle)
        viewport = ModelViewport(this, items) { id -> selectedId = id; refreshTree(); refreshInspector(); if (id != null) showInspector() }
        body.addView(viewport, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        val cameraBar = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(0, dp(6), 0, dp(4)) }
        cameraBar.addView(button("−  Zoom out") { viewport.zoomBy(0.8f) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        cameraBar.addView(button("＋  Zoom in") { viewport.zoomBy(1.25f) }, LinearLayout.LayoutParams(0, dp(48), 1f))
        cameraBar.addView(button("Fit") { viewport.resetCamera() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        body.addView(cameraBar)
        tree = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        inspector = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(body, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        status = label("Ready  ·  Local project storage", 10f, 0xFF9FB0C4.toInt()).apply { setBackgroundColor(0xFF1A2532.toInt()) }
        root.addView(status)
        setContentView(root)
    }

    private fun addMenu() {
        val choices = arrayOf("Cube", "Sphere", "Cylinder")
        AlertDialog.Builder(this).setTitle("Add to scene")
            .setItems(choices) { _, which -> addItem(choices[which]) }
            .setNegativeButton("Cancel", null).show()
    }

    private fun showObjects() {
        refreshTree()
        val names = items.map { it.name + "  ·  " + it.type }.toTypedArray()
        if (items.isEmpty()) {
            AlertDialog.Builder(this).setTitle("Scene objects").setMessage("Your scene is empty. Tap Add to create an object.")
                .setPositiveButton("OK", null).show()
            return
        }
        AlertDialog.Builder(this).setTitle("Scene objects").setItems(names) { _, which ->
            selectedId = items[which].id
            refreshAll()
            showInspector()
        }.setNeutralButton("Delete selected") { _, _ -> deleteSelected() }
            .setNegativeButton("Close", null).show()
    }

    private fun showInspector() {
        val item = items.firstOrNull { it.id == selectedId } ?: return
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), dp(4), dp(8), dp(4)) }
        panel.addView(label(item.name + "  ·  " + item.type, 16f, 0xFF17212D.toInt()))
        fun valueRow(title: () -> String, minus: () -> Unit, plus: () -> Unit) {
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            val value = label(title(), 14f, 0xFF17212D.toInt())
            row.addView(value, LinearLayout.LayoutParams(0, dp(52), 1f))
            row.addView(button("−") { minus(); value.text = title(); viewport.invalidate() }, LinearLayout.LayoutParams(dp(64), dp(52)))
            row.addView(button("+") { plus(); value.text = title(); viewport.invalidate() }, LinearLayout.LayoutParams(dp(64), dp(52)))
            panel.addView(row)
        }
        valueRow({ "Move X  ·  %.2f".format(item.x) }, { item.x -= .25f }, { item.x += .25f })
        valueRow({ "Move Y  ·  %.2f".format(item.y) }, { item.y -= .25f }, { item.y += .25f })
        valueRow({ "Move Z  ·  %.2f".format(item.z) }, { item.z -= .25f }, { item.z += .25f })
        valueRow({ "Scale  ·  %.2f".format(item.scale) }, { item.scale = (item.scale * .9f).coerceAtLeast(.1f) }, { item.scale = (item.scale * 1.1f).coerceAtMost(10f) })
        valueRow({ "Rotate  ·  %.0f°".format(item.rotation) }, { item.rotation -= 15f }, { item.rotation += 15f })
        AlertDialog.Builder(this).setTitle("Object properties").setView(panel)
            .setNeutralButton("Delete object") { _, _ -> deleteSelected() }
            .setPositiveButton("Done", null).show()
        viewport.invalidate()
    }

    private fun viewMenu() {
        val options = arrayOf("Fit all objects", "Top view", "Front view", "Side view", "Reset view")
        AlertDialog.Builder(this).setTitle("Camera view").setItems(options) { _, which ->
            when (which) {
                0 -> viewport.fitObjects()
                1 -> viewport.setCamera(0f, 89f)
                2 -> viewport.setCamera(0f, 0f)
                3 -> viewport.setCamera(90f, 0f)
                4 -> viewport.resetCamera()
            }
        }.show()
    }

    private fun addItem(type: String) {
        val count = items.count { it.type == type } + 1
        val item = SceneItem(java.util.UUID.randomUUID().toString(), "$type $count", type,
            x = (items.size % 3 - 1) * 1.5f, z = (items.size / 3) * 1.5f)
        items.add(item); selectedId = item.id; refreshAll(); setStatus("$type added")
    }

    private fun deleteSelected() {
        val id = selectedId ?: return
        items.removeAll { it.id == id }; selectedId = items.lastOrNull()?.id
        refreshAll(); setStatus("Object deleted")
    }

    private fun refreshAll() { titleView.text = "NAGE  /  $projectName"; refreshTree(); refreshInspector(); viewport.setSelected(selectedId); viewport.invalidate() }
    private fun refreshTree() {
        tree.removeAllViews()
        items.forEach { item ->
            val row = label((if (item.id == selectedId) "▸ " else "   ") + item.name + "  ·  " + item.type, 11f)
            row.setBackgroundColor(if (item.id == selectedId) 0xFF34465A.toInt() else Color.TRANSPARENT)
            row.setOnClickListener { selectedId = item.id; refreshTree(); refreshInspector(); viewport.setSelected(selectedId); viewport.invalidate() }
            tree.addView(row)
        }
        if (items.isEmpty()) tree.addView(label("No objects. Add a primitive.", 10f, 0xFF9FB0C4.toInt()))
    }

    private fun refreshInspector() {
        inspector.removeAllViews()
        val item = items.firstOrNull { it.id == selectedId }
        if (item == null) { inspector.addView(label("Select an object", 11f)); return }
        inspector.addView(label(item.name, 12f))
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(button("X−") { item.x -= .25f; refreshInspector(); viewport.invalidate() })
        controls.addView(button("X+") { item.x += .25f; refreshInspector(); viewport.invalidate() })
        controls.addView(button("Y−") { item.y -= .25f; refreshInspector(); viewport.invalidate() })
        controls.addView(button("Y+") { item.y += .25f; refreshInspector(); viewport.invalidate() })
        inspector.addView(controls)
        val scaleControls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scaleControls.addView(button("Scale −") { item.scale = (item.scale * .9f).coerceAtLeast(.1f); refreshInspector(); viewport.invalidate() })
        scaleControls.addView(button("Scale +") { item.scale = (item.scale * 1.1f).coerceAtMost(10f); refreshInspector(); viewport.invalidate() })
        scaleControls.addView(button("Rotate") { item.rotation += 15f; viewport.invalidate() })
        inspector.addView(scaleControls)
        inspector.addView(label("X %.2f  Y %.2f  Z %.2f  S %.2f".format(item.x,item.y,item.z,item.scale), 10f, 0xFFB8C8D8.toInt()))
    }

    private fun fileMenu() {
        val options = arrayOf("New project", "Open project", "Save project", "Export project JSON", "Import project JSON")
        AlertDialog.Builder(this).setTitle("Project").setItems(options) { _, which ->
            when (which) {
                0 -> newProjectDialog()
                1 -> openProjectDialog()
                2 -> saveProject()
                3 -> exportProject()
                4 -> importProject()
            }
        }.show()
    }

    private fun newProjectDialog() {
        val input = EditText(this).apply { setText("New Project"); setSingleLine() }
        AlertDialog.Builder(this).setTitle("Create project").setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Create") { _, _ ->
                projectName = safeName(input.text.toString())
                items.clear(); addItem("Cube"); saveProject()
            }.show()
    }

    private fun openProjectDialog() {
        val folders = projectRoot.listFiles()?.filter { File(it, "project.json").isFile }.orEmpty()
        if (folders.isEmpty()) { setStatus("No saved projects yet"); return }
        AlertDialog.Builder(this).setTitle("Open project").setItems(folders.map { it.name }.toTypedArray()) { _, which ->
            runCatching { loadFromFile(File(folders[which], "project.json")) }
                .onFailure { setStatus("Open failed: ${it.message}") }
        }.show()
    }

    private fun saveProject() {
        runCatching {
            val folder = File(projectRoot, safeName(projectName)).apply { mkdirs() }
            val root = JSONObject().put("format", "nage-scene").put("version", 1).put("name", projectName)
            val array = JSONArray()
            items.forEach { o -> array.put(JSONObject().put("id",o.id).put("name",o.name).put("type",o.type)
                .put("x",o.x.toDouble()).put("y",o.y.toDouble()).put("z",o.z.toDouble())
                .put("scale",o.scale.toDouble()).put("rotation",o.rotation.toDouble())) }
            root.put("objects", array)
            val target = File(folder, "project.json")
            val temp = File(folder, "project.json.tmp")
            temp.writeText(root.toString(2))
            if (target.exists()) target.delete()
            check(temp.renameTo(target)) { "Could not commit project file" }
            setStatus("Saved  ·  ${target.relativeTo(filesDir)}")
        }.onFailure { setStatus("Save failed: ${it.message}") }
    }

    private fun loadFromFile(file: File) {
        require(file.isFile && file.length() <= 5L * 1024L * 1024L) { "Project file is missing or exceeds 5 MB" }
        val root = JSONObject(file.readText())
        require(root.optString("format") == "nage-scene") { "Unsupported project format" }
        val loaded = mutableListOf<SceneItem>()
        val array = root.getJSONArray("objects")
        require(array.length() <= 500) { "Project exceeds the 500-object limit" }
        val seenIds = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val type = o.getString("type")
            require(type in listOf("Cube","Sphere","Cylinder")) { "Unknown primitive: $type" }
            val id = o.getString("id"); val name = o.getString("name")
            require(id.isNotBlank() && id.length <= 128 && seenIds.add(id)) { "Object ID is blank, too long or duplicated" }
            require(name.isNotBlank() && name.length <= 80) { "Object name must contain 1–80 characters" }
            val x=o.getDouble("x"); val y=o.getDouble("y"); val z=o.getDouble("z")
            val scale=o.getDouble("scale"); val rotation=o.getDouble("rotation")
            require(listOf(x,y,z,scale,rotation).all { it.isFinite() }) { "Object contains a non-finite number" }
            require(abs(x)<=10000 && abs(y)<=10000 && abs(z)<=10000) { "Object position is outside supported range" }
            require(scale in 0.01..100.0 && abs(rotation)<=36000) { "Object transform is outside supported range" }
            loaded.add(SceneItem(id,name,type,x.toFloat(),y.toFloat(),z.toFloat(),scale.toFloat(),rotation.toFloat()))
        }
        projectName = root.optString("name", file.parentFile?.name ?: "Imported")
        items.clear(); items.addAll(loaded); selectedId = items.firstOrNull()?.id
        refreshAll(); setStatus("Opened ${file.name}  ·  ${items.size} objects")
    }

    private fun exportProject() {
        val intent = android.content.Intent(android.content.Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE); type = "application/json"
            putExtra(android.content.Intent.EXTRA_TITLE, "${safeName(projectName)}.nage.json")
        }
        startActivityForResult(intent, 41)
    }

    private fun importProject() {
        val intent = android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(android.content.Intent.CATEGORY_OPENABLE); type = "application/json"
        }
        startActivityForResult(intent, 42)
    }

    @Deprecated("Handled for Android document picker compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        runCatching {
            if (requestCode == 41) {
                saveProject()
                val folder = File(projectRoot, safeName(projectName)).apply { mkdirs() }
                val local = File(folder, "project.json")
                if (!local.exists()) saveProject()
                contentResolver.openOutputStream(uri)?.use { out -> out.write(local.readBytes()) }
                    ?: error("Cannot write selected file")
                setStatus("Project exported")
            } else if (requestCode == 42) {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                    val temp = File(cacheDir, "import-project.json")
                    temp.writeText(reader.readText()); loadFromFile(temp)
                } ?: error("Cannot read selected file")
            }
        }.onFailure { setStatus("File operation failed: ${it.message}") }
    }

    private fun safeName(value: String) = value.trim().replace(Regex("[^A-Za-z0-9 _-]"), "").replace(Regex("\\s+"), "_").take(48).ifBlank { "Untitled" }
    private fun setStatus(message: String) { status.text = message }
}

class ModelViewport(context: android.content.Context, private val objects: List<SceneItem>, private val onSelect: (String?) -> Unit) : View(context) {
    private val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    private var yaw = -25f
    private var pitch = 22f
    private var zoom = 1f
    private var downX = 0f
    private var downY = 0f
    private var lastDistance = 0f
    private var moved = false
    private val projected = mutableListOf<Pair<String, android.graphics.RectF>>()

    init { setBackgroundColor(0xFF0B1119.toInt()) }

    fun resetCamera() { yaw = -25f; pitch = 22f; zoom = 1f; invalidate() }
    fun zoomBy(factor: Float) { zoom = (zoom * factor).coerceIn(.25f, 5f); invalidate() }
    fun setCamera(newYaw: Float, newPitch: Float) { yaw = newYaw; pitch = newPitch.coerceIn(-89f, 89f); invalidate() }
    fun fitObjects() {
        if (objects.isEmpty()) { resetCamera(); return }
        val extent = objects.maxOf { max(abs(it.x), max(abs(it.y), abs(it.z))) + it.scale }
        zoom = (2.5f / (extent + 1f)).coerceIn(.35f, 3.5f)
        yaw = -25f; pitch = 22f; invalidate()
    }

    override fun onDraw(canvas: android.graphics.Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        p.style = android.graphics.Paint.Style.STROKE; p.strokeWidth = 1f; p.color = 0xFF263647.toInt()
        val centerX = w/2f; val centerY = h/2f
        for (i in -10..10) {
            val a = project(i.toFloat(),0f,-10f); val b = project(i.toFloat(),0f,10f)
            val c = project(-10f,0f,i.toFloat()); val d = project(10f,0f,i.toFloat())
            canvas.drawLine(a.first,a.second,b.first,b.second,p); canvas.drawLine(c.first,c.second,d.first,d.second,p)
        }
        drawAxis(canvas, 3f,0f,0f,0xFFE56B6B.toInt())
        drawAxis(canvas, 0f,3f,0f,0xFF6BCB87.toInt())
        drawAxis(canvas, 0f,0f,3f,0xFF6B9DE5.toInt())
        projected.clear()
        objects.forEach { item ->
            val segments = geometrySegments(item)
            val pts = segments.flatMap { listOf(project(it.first[0],it.first[1],it.first[2]), project(it.second[0],it.second[1],it.second[2])) }
            p.color = if (item.id == selectedId) Color.YELLOW else 0xFF8CB8E8.toInt()
            p.strokeWidth = if (item.id == selectedId) 3f else 2f
            segments.forEach { edge ->
                val a = project(edge.first[0],edge.first[1],edge.first[2])
                val b = project(edge.second[0],edge.second[1],edge.second[2])
                canvas.drawLine(a.first,a.second,b.first,b.second,p)
            }
            val minX = pts.minOf { it.first }; val maxX = pts.maxOf { it.first }
            val minY = pts.minOf { it.second }; val maxY = pts.maxOf { it.second }
            projected.add(item.id to android.graphics.RectF(minX,minY,maxX,maxY))
            p.style = android.graphics.Paint.Style.FILL; p.textSize = 11f; p.color = 0xFFE7EDF5.toInt()
            canvas.drawText(item.name, (minX+maxX)/2f, minY-5f, p); p.style = android.graphics.Paint.Style.STROKE
        }
        p.style = android.graphics.Paint.Style.FILL; p.textSize = 10f; p.color = 0xFF9FB0C4.toInt()
        canvas.drawText("NAGE 3D WORKSPACE  ·  ORBIT / ZOOM", dp(8).toFloat(), h-dp(8), p)
    }

    private var selectedId: String? = null
    fun setSelected(id: String?) { selectedId = id; invalidate() }

    private fun geometrySegments(o: SceneItem): List<Pair<FloatArray,FloatArray>> {
        val s = o.scale * .65f
        val result = mutableListOf<Pair<FloatArray,FloatArray>>()
        fun point(x: Float, y: Float, z: Float): FloatArray {
            val r = Math.toRadians(o.rotation.toDouble())
            val rx = (x*cos(r) - z*sin(r)).toFloat()
            val rz = (x*sin(r) + z*cos(r)).toFloat()
            return floatArrayOf(rx+o.x, y+o.y, rz+o.z)
        }
        fun line(a: FloatArray, b: FloatArray) { result.add(point(a[0],a[1],a[2]) to point(b[0],b[1],b[2])) }
        when (o.type) {
            "Sphere" -> {
                val steps = 20
                for (plane in 0..2) for (i in 0 until steps) {
                    val a = i * 2f * Math.PI.toFloat() / steps
                    val b = (i+1) * 2f * Math.PI.toFloat() / steps
                    fun ring(t: Float): FloatArray {
                        val u=s*cos(t); val v=s*sin(t)
                        return when(plane) { 0 -> floatArrayOf(u,v,0f); 1 -> floatArrayOf(u,0f,v); else -> floatArrayOf(0f,u,v) }
                    }
                    line(ring(a),ring(b))
                }
            }
            "Cylinder" -> {
                val steps=20
                for (i in 0 until steps) {
                    val a=i*2f*Math.PI.toFloat()/steps; val b=(i+1)*2f*Math.PI.toFloat()/steps
                    val x1=s*cos(a); val z1=s*sin(a); val x2=s*cos(b); val z2=s*sin(b)
                    line(floatArrayOf(x1,-s,z1),floatArrayOf(x2,-s,z2))
                    line(floatArrayOf(x1,s,z1),floatArrayOf(x2,s,z2))
                    if (i%4==0) line(floatArrayOf(x1,-s,z1),floatArrayOf(x1,s,z1))
                }
            }
            else -> {
                val c=cubeCorners(o)
                val edges=arrayOf(0 to 1,1 to 2,2 to 3,3 to 0,4 to 5,5 to 6,6 to 7,7 to 4,0 to 4,1 to 5,2 to 6,3 to 7)
                edges.forEach { result.add(c[it.first] to c[it.second]) }
            }
        }
        return result
    }

    private fun cubeCorners(o: SceneItem): List<FloatArray> {
        val s = o.scale * .65f
        val r = Math.toRadians(o.rotation.toDouble())
        return (0..7).map { i ->
            var x = if (i and 1 == 0) -s else s
            val y = if (i and 2 == 0) -s else s
            var z = if (i and 4 == 0) -s else s
            val rx = x*cos(r).toFloat() - z*sin(r).toFloat()
            z = x*sin(r).toFloat() + z*cos(r).toFloat(); x = rx
            floatArrayOf(x+o.x,y+o.y,z+o.z)
        }
    }

    private fun project(x: Float,y: Float,z: Float): Pair<Float,Float> {
        val yr = Math.toRadians(yaw.toDouble()); val pr = Math.toRadians(pitch.toDouble())
        val rx = x*cos(yr).toFloat()-z*sin(yr).toFloat()
        val rz = x*sin(yr).toFloat()+z*cos(yr).toFloat()
        val ry = y*cos(pr).toFloat()-rz*sin(pr).toFloat()
        val depth = (y*sin(pr)+rz*cos(pr)).toFloat()+9f
        val factor = min(width,height)*.095f*zoom/(depth.coerceAtLeast(1f))
        return Pair(width/2f+rx*factor, height/2f-ry*factor)
    }

    private fun drawAxis(c: android.graphics.Canvas, x: Float,y: Float,z: Float,color: Int) {
        val a=project(0f,0f,0f); val b=project(x,y,z)
        p.color=color; p.strokeWidth=2f; c.drawLine(a.first,a.second,b.first,b.second,p)
    }
    private fun dp(v: Int) = (v*resources.displayMetrics.density).toInt()

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX=e.x; downY=e.y; moved=false; lastDistance=0f; return true }
            MotionEvent.ACTION_POINTER_DOWN -> { if (e.pointerCount>=2) lastDistance=distance(e); return true }
            MotionEvent.ACTION_MOVE -> {
                if (e.pointerCount>=2) {
                    val d=distance(e); if (lastDistance>0f) zoom=(zoom*d/lastDistance).coerceIn(.35f,3.5f); lastDistance=d
                } else {
                    val dx=e.x-downX; val dy=e.y-downY
                    if (abs(dx)+abs(dy)>4f) moved=true
                    yaw += dx*.45f; pitch=(pitch+dy*.35f).coerceIn(-80f,80f)
                    downX=e.x; downY=e.y
                }
                invalidate(); return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    val hit=projected.asReversed().firstOrNull { it.second.contains(e.x,e.y) }?.first
                    onSelect(hit); setSelected(hit)
                }
                performClick(); return true
            }
        }
        return true
    }
    private fun distance(e: MotionEvent): Float {
        val dx=e.getX(0)-e.getX(1); val dy=e.getY(0)-e.getY(1); return sqrt(dx*dx+dy*dy)
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
