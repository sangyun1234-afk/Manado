package com.example.idrkrwwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.DecimalFormat

class ExchangeWidget : AppWidgetProvider() {

    companion object {
        const val PREFS = "idr_krw_prefs"
        const val KEY_RATE = "rate_idr_per_krw" // 1 KRW당 IDR (기본값 13.81)
        const val KEY_INPUT = "input_text"
        const val KEY_IDR_TO_KRW = "is_idr_to_krw"
        const val DEFAULT_RATE = 13.81f

        private const val ACTION_KEY = "ACTION_KEY"
        private const val ACTION_TOGGLE = "ACTION_TOGGLE"
        private const val EXTRA_DIGIT = "EXTRA_DIGIT"

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ExchangeWidget::class.java))
            for (id in ids) updateWidget(context, manager, id)
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val rate = prefs.getFloat(KEY_RATE, DEFAULT_RATE).toDouble()
            val inputStr = prefs.getString(KEY_INPUT, "0") ?: "0"
            val isIdrToKrw = prefs.getBoolean(KEY_IDR_TO_KRW, true)

            val inputVal = inputStr.toDoubleOrNull() ?: 0.0
            val resultVal = if (isIdrToKrw) inputVal / rate else inputVal * rate
            val fmt = DecimalFormat("#,###")

            val views = RemoteViews(context.packageName, R.layout.widget_exchange)

            // 방향 및 환율 표시
            views.setTextViewText(R.id.tv_direction, if (isIdrToKrw) "IDR → KRW" else "KRW → IDR")
            views.setTextViewText(R.id.tv_rate, "1원 = %.2f Rp (설정)".format(rate))

            // 입력값 / 결과값 표시
            val inUnit = if (isIdrToKrw) "Rp" else "원"
            val outUnit = if (isIdrToKrw) "원" else "Rp"
            views.setTextViewText(R.id.tv_input, "${fmt.format(inputVal)} $inUnit")
            views.setTextViewText(R.id.tv_result, "${fmt.format(resultVal)} $outUnit")

            // 환율 텍스트 클릭 시 수동 설정 화면(MainActivity) 열기
            val settingsIntent = Intent(context, MainActivity::class.java)
            val settingsPi = PendingIntent.getActivity(
                context, 99, settingsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_rate, settingsPi)

            // 방향 전환 버튼
            val toggleIntent = Intent(context, ExchangeWidget::class.java).apply {
                action = ACTION_TOGGLE
            }
            val togglePi = PendingIntent.getBroadcast(
                context, 100, toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_direction, togglePi)

            // 키패드 버튼 연결
            val keys = mapOf(
                R.id.btn_0 to "0", R.id.btn_1 to "1", R.id.btn_2 to "2",
                R.id.btn_3 to "3", R.id.btn_4 to "4", R.id.btn_5 to "5",
                R.id.btn_6 to "6", R.id.btn_7 to "7", R.id.btn_8 to "8",
                R.id.btn_9 to "9", R.id.btn_000 to "000",
                R.id.btn_clear to "C", R.id.btn_back to "BACK"
            )
            for ((viewId, value) in keys) {
                val intent = Intent(context, ExchangeWidget::class.java).apply {
                    action = ACTION_KEY
                    putExtra(EXTRA_DIGIT, value)
                }
                val pi = PendingIntent.getBroadcast(
                    context, viewId, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(viewId, pi)
            }

            manager.updateAppWidget(widgetId, views)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) updateWidget(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        when (intent.action) {
            ACTION_TOGGLE -> {
                val current = prefs.getBoolean(KEY_IDR_TO_KRW, true)
                prefs.edit().putBoolean(KEY_IDR_TO_KRW, !current).apply()
                updateAllWidgets(context)
            }
            ACTION_KEY -> {
                val key = intent.getStringExtra(EXTRA_DIGIT) ?: return
                var current = prefs.getString(KEY_INPUT, "0") ?: "0"
                current = when (key) {
                    "C" -> "0"
                    "BACK" -> if (current.length <= 1) "0" else current.dropLast(1)
                    else -> {
                        val next = if (current == "0") key else current + key
                        if (next.length > 12) current else next // 최대 12자리 제한
                    }
                }
                if (current.isEmpty() || current == "000") current = "0"
                prefs.edit().putString(KEY_INPUT, current).apply()
                updateAllWidgets(context)
            }
        }
    }
}
