package com.installer

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class GuideOverlayService : Service(), TextToSpeech.OnInitListener {
    private lateinit var windowManager: WindowManager
    private var panel: LinearLayout? = null
    private var step = 0
    private var tts: TextToSpeech? = null

    private val titles = listOf(
        "Play Market ашық", "Профиль суретін табыңыз",
        "Қажетті бөлімді таңдаңыз", "Экрандағы ақпаратты оқыңыз",
        "Дайын болғанда аяқтаңыз"
    )
    private val speech = listOf(
        "Google Play ашылды. Нұсқаулықты бастаймыз.",
        "Жоғарғы оң жақтағы профиль суретін табыңыз.",
        "Көрсетілген бөлімді өзіңіз таңдаңыз.",
        "Экрандағы ақпаратты мұқият оқыңыз.",
        "Нұсқаулық аяқталды. Қажетті орнатуды Google Play ішінде өзіңіз жалғастырыңыз."
    )

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        tts = TextToSpeech(this, this)
        showStep()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale("kk", "KZ")
        speak()
    }

    private fun showStep() {
        panel?.let { windowManager.removeView(it) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 18, 22, 18)
            setBackgroundColor(Color.rgb(28, 28, 30))
        }
        val count = TextView(this).apply {
            text = "${step + 1} / 5"
            textSize = 13f
            setTextColor(Color.LTGRAY)
        }
        val heading = TextView(this).apply {
            text = titles[step]
            textSize = 20f
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 12)
        }
        val note = TextView(this).apply {
            text = "Қызыл белгі — назар аудару керек аймақ. Әрекетті Google Play ішінде өзіңіз орындаңыз."
            textSize = 14f
            setTextColor(Color.LTGRAY)
        }
        val buttons = LinearLayout(this).apply { gravity = Gravity.END }
        val back = Button(this).apply {
            text = "←"
            isEnabled = step > 0
            setOnClickListener { if (step > 0) { step--; showStep(); speak() } }
        }
        val next = Button(this).apply {
            text = if (step == 4) "Аяқтау" else "Келесі →"
            setOnClickListener {
                if (step == 4) stopSelf()
                else { step++; showStep(); speak() }
            }
        }
        buttons.addView(back)
        buttons.addView(next)
        card.addView(count)
        card.addView(heading)
        card.addView(note)
        card.addView(buttons)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM
            y = 24
        }
        windowManager.addView(card, params)
        panel = card
    }

    private fun speak() { tts?.speak(speech[step], TextToSpeech.QUEUE_FLUSH, null, "guide_step_$step") }

    override fun onDestroy() {
        panel?.let { windowManager.removeView(it) }
        panel = null
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
