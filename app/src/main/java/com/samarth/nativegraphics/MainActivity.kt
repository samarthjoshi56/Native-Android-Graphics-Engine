package com.samarth.nativegraphics

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var statusView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusView = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFFE8EEF7.toInt())
            setPadding(24, 24, 24, 24)
            text = "Checking native graphics runtime…"
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(0xFF101722.toInt())
            addView(TextView(this@MainActivity).apply {
                text = "NATIVE ANDROID GRAPHICS ENGINE"
                textSize = 18f
                setTextColor(0xFFFFFFFF.toInt())
            })
            addView(statusView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        Thread {
            val report = runCatching { nativeGetRuntimeReport() }
                .getOrElse { "Native runtime check failed: " + it.message }
            runOnUiThread { statusView.text = report }
        }.start()
    }

    private external fun nativeGetRuntimeReport(): String

    companion object {
        init { System.loadLibrary("native_graphics") }
    }
}
