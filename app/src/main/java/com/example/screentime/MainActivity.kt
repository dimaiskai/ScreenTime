package com.example.screentime

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private var taps = 0
    private var demoMinutes = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainScreen()
    }

    private fun mainScreen() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.rgb(245,247,250))

        val title = TextView(this)
        title.text = "ScreenTime"
        title.textSize = 30f
        title.gravity = Gravity.CENTER

        title.setOnClickListener {
            taps++
            if (taps >= 7) editor()
        }

        val time = TextView(this)
        time.textSize = 25f
        time.gravity = Gravity.CENTER
        time.text = "Экранное время: ${getMinutes()} мин."

        val button = Button(this)
        button.text = "Разрешить доступ"
        button.setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }

        val refresh = Button(this)
        refresh.text = "Обновить"
        refresh.setOnClickListener {
            time.text = "Экранное время: ${getMinutes()} мин."
        }

        layout.addView(title)
        layout.addView(time)
        layout.addView(button)
        layout.addView(refresh)

        setContentView(layout)
    }

    private fun getMinutes(): Long {
        val ops = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager

        if (ops.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                packageName
            ) != AppOpsManager.MODE_ALLOWED
        ) return 0

        val manager =
            getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val now = System.currentTimeMillis()
        val stats = manager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            now - 86400000,
            now
        )

        return stats.sumOf { it.totalTimeInForeground } / 60000
    }

    private fun editor() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(30,30,30,30)

        val input = EditText(this)
        input.hint = "Время в минутах"
        input.inputType = 2

        val save = Button(this)
        save.text = "Изменить"

        save.setOnClickListener {
            demoMinutes = input.text.toString().toIntOrNull() ?: 0
            val text = TextView(this)
            text.text = "Демо-время: $demoMinutes минут"
            layout.addView(text)
        }

        val back = Button(this)
        back.text = "Назад"
        back.setOnClickListener { mainScreen() }

        layout.addView(input)
        layout.addView(save)
        layout.addView(back)

        setContentView(layout)
    }
}
