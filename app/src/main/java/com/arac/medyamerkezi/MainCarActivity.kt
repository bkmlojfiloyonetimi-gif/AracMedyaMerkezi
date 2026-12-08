package com.arac.medyamerkezi

import android.content.Context
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.android.apps.auto.sdk.CarActivity

class MainCarActivity : CarActivity() {

    private lateinit var webView: WebView
    private lateinit var playerView: PlayerView
    private var exoPlayer: ExoPlayer? = null

    override fun onCreate(bundle: Bundle?) {
        super.onCreate(bundle)
        setContentView(R.layout.activity_car_main)

        webView = findViewById(R.id.webView) as WebView
        playerView = findViewById(R.id.playerView) as PlayerView

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        webView.loadUrl("https://m.youtube.com")

        (findViewById(R.id.btnYoutube) as Button).setOnClickListener {
            exoPlayer?.pause()
            playerView.visibility = View.GONE
            webView.visibility = View.VISIBLE
        }

        (findViewById(R.id.btnIptv) as Button).setOnClickListener {
            webView.visibility = View.GONE
            playerView.visibility = View.VISIBLE
            val prefs = getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
            val savedUrl = prefs.getString("iptv_url", "https://tv-trt1.medya.trt.com.tr/master.m3u8")
                ?: "https://tv-trt1.medya.trt.com.tr/master.m3u8"
            startIptv(savedUrl)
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
