package com.arac.medyamerkezi

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PhoneMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_main)

        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val editIptvUrl = findViewById<EditText>(R.id.editIptvUrl)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val txtStatus = findViewById<TextView>(R.id.txtStatus)

        val savedUrl = prefs.getString("iptv_url", "https://tv-trt1.medya.trt.com.tr/master.m3u8")
        editIptvUrl.setText(savedUrl)

        btnSave.setOnClickListener {
            val newUrl = editIptvUrl.text.toString().trim()
            if (newUrl.isNotEmpty()) {
                prefs.edit().putString("iptv_url", newUrl).apply()
                txtStatus.text = "Kaydedildi! Araç ekranında bu yayın açılacak."
            } else {
                txtStatus.text = "Lütfen geçerli bir link girin."
            }
        }
    }
}
