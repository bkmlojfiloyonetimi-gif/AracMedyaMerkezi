package com.arac.medyamerkezi

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class PhoneMainActivity : AppCompatActivity() {

    private lateinit var listPhoneChannels: ListView
    private val channelNames = mutableListOf<String>()
    private val channelUrls = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_main)

        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)

        val editKokpitUrl = findViewById<EditText>(R.id.editKokpitUrl)
        val btnSaveKokpit = findViewById<Button>(R.id.btnSaveKokpit)
        val editChannelName = findViewById<EditText>(R.id.editChannelName)
        val editChannelUrl = findViewById<EditText>(R.id.editChannelUrl)
        val btnAddChannel = findViewById<Button>(R.id.btnAddChannel)
        listPhoneChannels = findViewById(R.id.listPhoneChannels)

        // Özel Kokpit linkini yükle
        val savedKokpit = prefs.getString("kokpit_url", "https://veloce-auto.ai.studio")
        editKokpitUrl.setText(savedKokpit)

        btnSaveKokpit.setOnClickListener {
            val url = editKokpitUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                prefs.edit().putString("kokpit_url", url).apply()
                Toast.makeText(this, "Kokpit linki kaydedildi!", Toast.LENGTH_SHORT).show()
            }
        }

        // Kanal listesini hazırla
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, channelNames)
        listPhoneChannels.adapter = adapter
        loadChannels()

        // Yeni kanal ekleme
        btnAddChannel.setOnClickListener {
            val name = editChannelName.text.toString().trim()
            val url = editChannelUrl.text.toString().trim()
            if (name.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "Lütfen kanal adı ve linkini girin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            channelNames.add(name)
            channelUrls.add(url)
            saveChannels()
            adapter.notifyDataSetChanged()
            editChannelName.text.clear()
            editChannelUrl.text.clear()
            Toast.makeText(this, "$name listeye eklendi.", Toast.LENGTH_SHORT).show()
        }

        // Kanala tıklayınca silme onayı
        listPhoneChannels.setOnItemClickListener { _, _, position, _ ->
            val selectedName = channelNames[position]
            AlertDialog.Builder(this)
                .setTitle("Kanalı Sil")
                .setMessage("'$selectedName' kanalını listeden silmek istiyor musunuz?")
                .setPositiveButton("Sil") { _, _ ->
                    channelNames.removeAt(position)
                    channelUrls.removeAt(position)
                    saveChannels()
                    adapter.notifyDataSetChanged()
                }
                .setNegativeButton("İptal", null)
                .show()
        }
    }

    private fun loadChannels() {
        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("iptv_channels_json", null)
        channelNames.clear()
        channelUrls.clear()

        if (jsonStr == null) {
            // İlk açılış için örnek kanallar
            channelNames.add("TRT 1")
            channelUrls.add("https://tv-trt1.medya.trt.com.tr/master.m3u8")
            channelNames.add("TRT Haber")
            channelUrls.add("https://tv-trthaber.medya.trt.com.tr/master.m3u8")
            saveChannels()
        } else {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                channelNames.add(obj.getString("name"))
                channelUrls.add(obj.getString("url"))
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun saveChannels() {
        val jsonArray = JSONArray()
        for (i in channelNames.indices) {
            val obj = JSONObject()
            obj.put("name", channelNames[i])
            obj.put("url", channelUrls[i])
            jsonArray.put(obj)
        }
        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putString("iptv_channels_json", jsonArray.toString()).apply()
    }
}
