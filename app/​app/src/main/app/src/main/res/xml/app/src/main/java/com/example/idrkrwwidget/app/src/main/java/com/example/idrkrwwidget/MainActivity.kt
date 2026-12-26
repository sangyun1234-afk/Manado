package com.example.idrkrwwidget

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences(ExchangeWidget.PREFS, Context.MODE_PRIVATE)
        val etRate = findViewById<EditText>(R.id.et_rate)
        val btnSave = findViewById<Button>(R.id.btn_save)
        val btnReset = findViewById<Button>(R.id.btn_reset)

        val currentRate = prefs.getFloat(ExchangeWidget.KEY_RATE, ExchangeWidget.DEFAULT_RATE)
        etRate.setText(currentRate.toString())

        btnSave.setOnClickListener {
            val newRate = etRate.text.toString().toFloatOrNull()
            if (newRate != null && newRate > 0f) {
                prefs.edit().putFloat(ExchangeWidget.KEY_RATE, newRate).apply()
                ExchangeWidget.updateAllWidgets(this)
                Toast.makeText(this, "환율이 저장되었습니다 (1원 = $newRate Rp)", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "올바른 숫자를 입력해 주세요", Toast.LENGTH_SHORT).show()
            }
        }

        btnReset.setOnClickListener {
            etRate.setText(ExchangeWidget.DEFAULT_RATE.toString())
            prefs.edit().putFloat(ExchangeWidget.KEY_RATE, ExchangeWidget.DEFAULT_RATE).apply()
            ExchangeWidget.updateAllWidgets(this)
            Toast.makeText(this, "기본 환율(13.81)로 복원되었습니다", Toast.LENGTH_SHORT).show()
        }
    }
}
