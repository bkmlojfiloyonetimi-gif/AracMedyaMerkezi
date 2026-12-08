package com.arac.medyamerkezi

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.android.apps.auto.sdk.CarActivity
import org.json.JSONArray

class MainCarActivity : CarActivity() {

    private lateinit var webContainer: LinearLayout
    private lateinit var browserBar: LinearLayout
    private lateinit var iptvContainer: LinearLayout
    private lateinit var webView: WebView
    private lateinit var editWebUrl: EditText
    private lateinit var listCarChannels: ListView
    private lateinit var playerView: PlayerView

    private var exoPlayer: ExoPlayer? = null
    private val channelNames = mutableListOf<String>()
    private val channelUrls = mutableListOf<String>()

    override fun onCreate(bundle: Bundle?) {
        super.onCreate(bundle)
        setContentView(R.layout.activity_car_main)

        webContainer = findViewById(R.id.webContainer) as LinearLayout
        browserBar = findViewById(R.id.browserBar) as LinearLayout
        iptvContainer = findViewById(R.id.iptvContainer) as LinearLayout
        webView = findViewById(R.id.webView) as WebView
        editWebUrl = findViewById(R.id.editWebUrl) as EditText
        listCarChannels = findViewById(R.id.listCarChannels) as ListView
        playerView = findViewById(R.id.playerView) as PlayerView

        // WebView Ayarları
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        // İlk açılışta Özel Kokpit (AI Studio) yüklensin
        openKokpit()

        // 1. Özel Kokpit Butonu
        (findViewById(R.id.btnKokpit) as Button).setOnClickListener {
            openKokpit()
        }

        // 2. YouTube Butonu
        (findViewById(R.id.btnYoutube) as Button).setOnClickListener {
            showWebMode(showAddressBar = false)
            webView.loadUrl("https://m.youtube.com")
        }

        // 3. Google / Web Tarayıcı Butonu
        (findViewById(R.id.btnBrowser) as Button).setOnClickListener {
            showWebMode(showAddressBar = true)
            webView.loadUrl("https://www.google.com")
        }

        // Adres çubuğu Git Butonu
        (findViewById(R.id.btnWebGo) as Button).setOnClickListener {
            val query = editWebUrl.text.toString().trim()
            if (query.isNotEmpty()) {
                val targetUrl = if (query.contains(".") && !query.contains(" ")) {
                    if (query.startsWith("http")) query else "https://$query"
                } else {
                    "https://www.google.com/search?q=${Uri.encode(query)}"
                }
                webView.loadUrl(targetUrl)
            }
        }

        // Geri Butonu
        (findViewById(R.id.btnWebBack) as Button).setOnClickListener {
            if (webView.canGoBack()) {
                webView.goBack()
            }
        }

        // 4. Canlı TV / IPTV Butonu
        (findViewById(R.id.btnIptv) as Button).setOnClickListener {
            webContainer.visibility = View.GONE
            iptvContainer.visibility = View.VISIBLE
            loadAndShowChannels()
        }

        // Kanal listesinden seçim yapıldığında oynat
        listCarChannels.setOnItemClickListener { _, _, position, _ ->
            if (position in channelUrls.indices) {
                startIptv(channelUrls[position])
            }
        }
    }

    private fun openKokpit() {
        showWebMode(showAddressBar = false)
        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val kokpitUrl = prefs.getString("kokpit_url", "https://veloce-auto.ai.studio")
            ?: "https://veloce-auto.ai.studio"
        webView.loadUrl(kokpitUrl)
    }

    private fun showWebMode(showAddressBar: Boolean) {
        exoPlayer?.pause()
        iptvContainer.visibility = View.GONE
        webContainer.visibility = View.VISIBLE
        browserBar.visibility = if (showAddressBar) View.VISIBLE else View.GONE
    }

    private fun loadAndShowChannels() {
        val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("iptv_channels_json", null)
        channelNames.clear()
        channelUrls.clear()

        if (jsonStr == null) {
            channelNames.add("TRT 1")
            channelUrls.add("https://tv-trt1.medya.trt.com.tr/master.m3u8")
            channelNames.add("TRT Haber")
            channelUrls.add("https://tv-trthaber.medya.trt.com.tr/master.m3u8")
        } else {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                channelNames.add(obj.getString("name"))
                channelUrls.add(obj.getString("url"))
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, channelNames)
        listCarChannels.adapter = adapter

        if (channelUrls.isNotEmpty() && exoPlayer == null) {
            startIptv(channelUrls[0])
        }
    }

    private fun startIptv(streamUrl: String) {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(this).build()
            playerView.player = exoPlayer
        }
        val mediaItem = MediaItem.fromUri(streamUrl)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        exoPlayer?.play()
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }
}
