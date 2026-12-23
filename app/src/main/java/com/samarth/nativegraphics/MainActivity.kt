package com.samarth.nativegraphics

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.FrameLayout
import android.widget.TextView

class MainActivity : Activity(), SurfaceHolder.Callback {
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusView = TextView(this).apply {
            text = "Waiting for Android surface…"
            textSize = 14f
            setTextColor(0xFFE8EEF7.toInt())
            setPadding(24, 24, 24, 24)
            gravity = Gravity.CENTER
            setBackgroundColor(0xE6101722.toInt())
        }

        val surfaceView = SurfaceView(this).apply {
            holder.addCallback(this@MainActivity)
            setZOrderMediaOverlay(false)
        }
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFF101722.toInt())
            addView(surfaceView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))
            addView(statusView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ))
        }
        setContentView(root)
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        inspectSurface(holder.surface)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (width > 0 && height > 0) inspectSurface(holder.surface)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        statusView.text = "Android surface released. Waiting for surface recreation…"
    }

    private fun inspectSurface(surface: Surface) {
        statusView.text = "Inspecting Vulkan device and presentation support…"
        Thread {
            val report = runCatching { nativeInspectSurface(surface) }
                .getOrElse { "Native Vulkan inspection failed: " + it.message }
            runOnUiThread { if (!isFinishing) statusView.text = report }
        }.start()
    }

    private external fun nativeInspectSurface(surface: Surface): String

    companion object {
        init { System.loadLibrary("native_graphics") }
    }
}
