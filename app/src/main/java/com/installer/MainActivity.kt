package com.installer

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var start: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(10, 10, 10))
        }
        val title = TextView(this).apply {
            text = "Орнатушы"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 24)
        }
        val permission = Button(this).apply {
            text = "Қабаттасу рұқсатын беру"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        }
        start = Button(this).apply {
            text = "Нұсқаулықты бастау"
            isEnabled = false
            setOnClickListener { openGuide() }
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(permission)
        layout.addView(start)
        setContentView(layout)
        refreshPermission()
    }

    override fun onResume() {
        super.onResume()
        refreshPermission()
    }

    private fun refreshPermission() {
        val granted = Settings.canDrawOverlays(this)
        status.text = if (granted) "Қабаттасу рұқсаты берілді" else "Алдымен қабаттасу рұқсатын беріңіз"
        start.isEnabled = granted
    }

    private fun openGuide() {
        if (!Settings.canDrawOverlays(this)) {
            refreshPermission()
            return
        }
        startService(Intent(this, GuideOverlayService::class.java))
        val launch = packageManager.getLaunchIntentForPackage("com.android.vending")
        if (launch != null) startActivity(launch)
        else status.text = "Google Play бұл құрылғыда табылмады."
    }
}
