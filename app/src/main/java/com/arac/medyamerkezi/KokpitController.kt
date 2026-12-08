package com.arac.medyamerkezi

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.json.JSONArray
import org.json.JSONObject

class KokpitController(private val context: Context, private val rootView: View) {

    private val panelHome = rootView.findViewById(R.id.panelHome) as ScrollView
    private val panelWeb = rootView.findViewById(R.id.panelWeb) as LinearLayout
    private val panelIptv = rootView.findViewById(R.id.panelIptv) as LinearLayout
    private val panelApps = rootView.findViewById(R.id.panelApps) as LinearLayout
    private val panelSettings = rootView.findViewById(R.id.panelSettings) as ScrollView

    private val txtTopTitle = rootView.findViewById(R.id.txtTopTitle) as TextView
    private val browserBar = rootView.findViewById(R.id.browserBar) as LinearLayout
    private val editWebUrl = rootView.findViewById(R.id.editWebUrl) as EditText
    private val webView = rootView.findViewById(R.id.webView) as WebView
    private val listIptvChannels = rootView.findViewById(R.id.listIptvChannels) as ListView
    private val playerView = rootView.findViewById(R.id.playerView) as PlayerView
    private val listInstalledApps = rootView.findViewById(R.id.listInstalledApps) as ListView
    private val listSettingsChannels = rootView.findViewById(R.id.listSettingsChannels) as ListView

    private val editKokpitUrl = rootView.findViewById(R.id.editKokpitUrl) as EditText
    private val editChannelName = rootView.findViewById(R.id.editChannelName) as EditText
    private val editChannelUrl = rootView.findViewById(R.id.editChannelUrl) as EditText

    private var exoPlayer: ExoPlayer? = null
    private val channelNames = mutableListOf<String>()
    private val channelUrls = mutableListOf<String>()
    private val appLabels = mutableListOf<String>()
    private val appPackages = mutableListOf<String>()

    fun setup() {
        // WebView Ayarları
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        // Üst Çubuk Butonları
        (rootView.findViewById(R.id.btnTopHome) as Button).setOnClickListener { showHome() }
        (rootView.findViewById(R.id.btnTopSettings) as Button).setOnClickListener { showSettings() }
        (rootView.findViewById(R.id.btnTopBack) as Button).setOnClickListener {
            if (panelWeb.visibility == View.VISIBLE && webView.canGoBack()) {
                webView.goBack()
            } else {
                showHome()
            }
        }

        // TV Box 3D Kart Butonları
        (rootView.findViewById(R.id.cardKokpit) as Button).setOnClickListener {
            val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
            val url = prefs.getString("kokpit_url", "https://veloce-auto.ai.studio") ?: "https://veloce-auto.ai.studio"
            openWeb("Özel Kokpit", url, false)
        }

        (rootView.findViewById(R.id.cardYoutube) as Button).setOnClickListener {
            openWeb("YouTube", "https://m.youtube.com", false)
        }

        (rootView.findViewById(R.id.cardIptv) as Button).setOnClickListener {
            showIptv()
        }

        (rootView.findViewById(R.id.cardNetflix) as Button).setOnClickListener {
            val launchIntent = context.packageManager.getLaunchIntentForPackage("com.netflix.mediaclient")
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            } else {
                openWeb("Netflix", "https://www.netflix.com", false)
            }
        }

        (rootView.findViewById(R.id.cardBrowser) as Button).setOnClickListener {
            openWeb("Google / Web", "https://www.google.com", true)
        }

        (rootView.findViewById(R.id.cardApps) as Button).setOnClickListener {
            showApps()
        }

        // Web Adres Çubuğu Git
        (rootView.findViewById(R.id.btnWebGo) as Button).setOnClickListener {
            val query = editWebUrl.text.toString().trim()
            if (query.isNotEmpty()) {
                val target = if (query.contains(".") && !query.contains(" ")) {
                    if (query.startsWith("http")) query else "https://$query"
                } else {
                    "https://www.google.com/search?q=${Uri.encode(query)}"
                }
                webView.loadUrl(target)
            }
        }

        // Play Store Aç Butonu
        (rootView.findViewById(R.id.btnOpenPlayStore) as Button).setOnClickListener {
            val playIntent = context.packageManager.getLaunchIntentForPackage("com.android.vending")
            if (playIntent != null) {
                playIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(playIntent)
            } else {
                Toast.makeText(context, "Play Store bulunamadı.", Toast.LENGTH_SHORT).show()
            }
        }

        // Ayarlar Kaydet Butonları
        (rootView.findViewById(R.id.btnSaveKokpit) as Button).setOnClickListener {
            val url = editKokpitUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
                prefs.edit().putString("kokpit_url", url).apply()
                Toast.makeText(context, "Kokpit linki kaydedildi!", Toast.LENGTH_SHORT).show()
            }
        }

        (rootView.findViewById(R.id.btnAddChannel) as Button).setOnClickListener {
            val name = editChannelName.text.toString().trim()
            val url = editChannelUrl.text.toString().trim()
            if (name.isNotEmpty() && url.isNotEmpty()) {
                channelNames.add(name)
                channelUrls.add(url)
                saveChannels()
                refreshChannelLists()
                editChannelName.text.clear()
                editChannelUrl.text.clear()
                Toast.makeText(context, "$name eklendi!", Toast.LENGTH_SHORT).show()
            }
        }

        // IPTV Kanal Seçimi
        listIptvChannels.setOnItemClickListener { _, _, position, _ ->
            if (position in channelUrls.indices) {
                startIptv(channelUrls[position])
            }
        }

        // Ayarlardan Kanal Silme
        listSettingsChannels.setOnItemClickListener { _, _, position, _ ->
            if (position in channelNames.indices) {
                val deleted = channelNames.removeAt(position)
                channelUrls.removeAt(position)
                saveChannels()
                refreshChannelLists()
                Toast.makeText(context, "$deleted silindi.", Toast.LENGTH_SHORT).show()
            }
        }

        // Yüklü Uygulamayı Başlatma
        listInstalledApps.setOnItemClickListener { _, _, position, _ ->
            if (position in appPackages.indices) {
                val intent = context.packageManager.getLaunchIntentForPackage(appPackages[position])
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            }
        }

        showHome()
    }

    private fun hideAllPanels() {
        exoPlayer?.pause()
        panelHome.visibility = View.GONE
        panelWeb.visibility = View.GONE
        panelIptv.visibility = View.GONE
        panelApps.visibility = View.GONE
        panelSettings.visibility = View.GONE
    }

    private fun showHome() {
        hideAllPanels()
        txtTopTitle.text = "Araç TV Box Kokpit"
        panelHome.visibility = View.VISIBLE
    }

    private fun openWeb(title: String, url: String, showBar: Boolean) {
        hideAllPanels()
        txtTopTitle.text = title
        browserBar.visibility = if (showBar) View.VISIBLE else View.GONE
        panelWeb.visibility = View.VISIBLE
        webView.loadUrl(url)
    }

    private fun showIptv() {
        hideAllPanels()
        txtTopTitle.text = "Canlı TV / IPTV"
        panelIptv.visibility = View.VISIBLE
        loadChannels()
        refreshChannelLists()
        if (channelUrls.isNotEmpty()) {
            startIptv(channelUrls[0])
        }
    }

    private fun showApps() {
        hideAllPanels()
        txtTopTitle.text = "Yüklü Uygulamalar"
        panelApps.visibility = View.VISIBLE
        loadInstalledApps()
    }

    private fun showSettings() {
        hideAllPanels()
        txtTopTitle.text = "Ayarlar & Kanallar"
        panelSettings.visibility = View.VISIBLE
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        editKokpitUrl.setText(prefs.getString("kokpit_url", "https://veloce-auto.ai.studio"))
        loadChannels()
        refreshChannelLists()
    }

    private fun loadInstalledApps() {
        appLabels.clear()
        appPackages.clear()
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null)
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = pm.queryIntentActivities(mainIntent, 0)
        for (info in apps) {
            val label = info.loadLabel(pm).toString()
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName) {
                appLabels.add(label)
                appPackages.add(pkg)
            }
        }
        val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, appLabels)
        listInstalledApps.adapter = adapter
    }

    private fun loadChannels() {
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("iptv_channels_json", null)
        channelNames.clear()
        channelUrls.clear()
        if (jsonStr == null) {
            channelNames.add("TRT 1")
            channelUrls.add("https://tv-trt1.medya.trt.com.tr/master.m3u8")
            channelNames.add("TRT Haber")
            channelUrls.add("https://tv-trthaber.medya.trt.com.tr/master.m3u8")
            saveChannels()
        } else {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                channelNames.add(obj.getString("name"))
                channelUrls.add(obj.getString("url"))
            }
        }
    }

    private fun saveChannels() {
        val arr = JSONArray()
        for (i in channelNames.indices) {
            val obj = JSONObject()
            obj.put("name", channelNames[i])
            obj.put("url", channelUrls[i])
            arr.put(obj)
        }
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putString("iptv_channels_json", arr.toString()).apply()
    }

    private fun refreshChannelLists() {
        val adapter1 = ArrayAdapter(context, android.R.layout.simple_list_item_1, channelNames)
        val adapter2 = ArrayAdapter(context, android.R.layout.simple_list_item_1, channelNames)
        listIptvChannels.adapter = adapter1
        listSettingsChannels.adapter = adapter2
    }

    private fun startIptv(streamUrl: String) {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build()
            playerView.player = exoPlayer
        }
        exoPlayer?.setMediaItem(MediaItem.fromUri(streamUrl))
        exoPlayer?.prepare()
        exoPlayer?.play()
    }

    fun release() {
        exoPlayer?.release()
        exoPlayer = null
    }
}
