package com.elsayad.autosender

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {
    private var numbersList = listOf<String>()
    private var currentIndex = 0
    private var messageText = ""
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val btnPerm = Button(this).apply {
            text = "1. تفعيل إذن الضغط التلقائي (مرة واحدة)"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }

        val etNumbers = EditText(this).apply {
            hint = "اكتب الأرقام هنا (كل رقم في سطر)"
            minLines = 4
        }

        val etMessage = EditText(this).apply {
            hint = "اكتب نص الرسالة هنا"
            minLines = 3
        }

        val tvStatus = TextView(this).apply { text = "الحالة: جاهز للإرسال" }

        val btnStart = Button(this).apply {
            text = "2. ابدأ الإرسال التلقائي للجميع"
            setOnClickListener {
                numbersList = etNumbers.text.toString().lines()
                    .map { it.trim() }.filter { it.isNotEmpty() }
                    .map { if (it.startsWith("01")) "2$it" else it }
                messageText = etMessage.text.toString()
                if (numbersList.isEmpty() || messageText.isEmpty()) {
                    Toast.makeText(this@MainActivity, "أدخل الأرقام والرسالة", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                currentIndex = 0
                AutoSendService.isRunning = true
                sendNext(tvStatus)
            }
        }

        val btnStop = Button(this).apply {
            text = "إيقاف الإرسال"
            setOnClickListener {
                AutoSendService.isRunning = false
                tvStatus.text = "تم الإيقاف عند رقم ${currentIndex + 1}"
            }
        }

        layout.addView(btnPerm)
        layout.addView(etNumbers)
        layout.addView(etMessage)
        layout.addView(tvStatus)
        layout.addView(btnStart)
        layout.addView(btnStop)
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        if (AutoSendService.isRunning && currentIndex < numbersList.size) {
            val tvStatus = (findViewById<LinearLayout>(android.R.id.content).getChildAt(0) as LinearLayout).getChildAt(3) as TextView
            handler.postDelayed({ sendNext(tvStatus) }, 6000)
        }
    }

    private fun sendNext(tvStatus: TextView) {
        if (!AutoSendService.isRunning || currentIndex >= numbersList.size) {
            AutoSendService.isRunning = false
            tvStatus.text = "اكتمل الإرسال لجميع الأرقام (${numbersList.size})"
            return
        }
        val num = numbersList[currentIndex]
        tvStatus.text = "جاري الإرسال إلى ($num) - رقم ${currentIndex + 1} من ${numbersList.size}"
        currentIndex++
        val url = "https://api.whatsapp.com/send?phone=$num&text=${URLEncoder.encode(messageText, "UTF-8")}"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
