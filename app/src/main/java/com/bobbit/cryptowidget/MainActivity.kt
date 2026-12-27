package com.bobbit.cryptowidget

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val et = findViewById<EditText>(R.id.etCoins)
        val status = findViewById<TextView>(R.id.tvStatus)
        val btnSave = findViewById<MaterialButton>(R.id.btnSave)
        val btnRefresh = findViewById<MaterialButton>(R.id.btnRefresh)

        et.setText(Prefs.getCoinsRaw(this))
        status.text = "آخرین: ${Prefs.getLastTime(this)}\n${Prefs.getLastText(this)}"

        PriceWorker.schedule(this)

        btnSave.setOnClickListener {
            Prefs.setCoins(this, et.text.toString())
            Toast.makeText(this, "ذخیره شد", Toast.LENGTH_SHORT).show()
            refreshNow(status)
        }

        btnRefresh.setOnClickListener {
            refreshNow(status)
        }
    }

    private fun refreshNow(status: TextView) {
        status.text = "در حال دریافت…"
        thread {
            try {
                WidgetUpdater.updateAll(applicationContext)
                runOnUiThread {
                    status.text = "آخرین: ${Prefs.getLastTime(this)}\n${Prefs.getLastText(this)}"
                    Toast.makeText(this, "به‌روز شد", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "خطا: ${e.message}"
                    Toast.makeText(this, "خطا در دریافت قیمت", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
