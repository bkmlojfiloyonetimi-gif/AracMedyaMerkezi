package com.arac.medyamerkezi

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

@OptIn(UnstableApi::class)
class KokpitController(private val context: Context, private val rootView: View) {

    data class PlaylistItem(val name: String, val url: String)
    data class ChannelItem(val name: String, val url: String)
    data class AppTile(val id: String, val icon: String, val title: String, val dayColor: Int, val nightColor: Int)

    // Ana Kök & Izgara
    private val rootKokpitFrame = rootView.findViewById(R.id.rootKokpitFrame) as FrameLayout
    private val panelHomeGrid = rootView.findViewById(R.id.panelHomeGrid) as LinearLayout
    private val homeTopBar = rootView.findViewById(R.id.homeTopBar) as LinearLayout
    private val panelWorkspace = rootView.findViewById(R.id.panelWorkspace) as LinearLayout
    private val homeGridContainer = rootView.findViewById(R.id.homeGridContainer) as LinearLayout
    private val txtHomeClock = rootView.findViewById(R.id.txtHomeClock) as TextView
    private val txtHomeTitle = rootView.findViewById(R.id.txtHomeTitle) as TextView
    private val txtEditHint = rootView.findViewById(R.id.txtEditHint) as TextView
    private val btnThemeHome = rootView.findViewById(R.id.btnThemeHome) as Button
    private val btnToggleEditOrder = rootView.findViewById(R.id.btnToggleEditOrder) as Button

    // Sol Menü
    private val sidebarContainer = rootView.findViewById(R.id.sidebarContainer) as LinearLayout
    private val sidebarDivider = rootView.findViewById(R.id.sidebarDivider) as View
    private val txtClock = rootView.findViewById(R.id.txtClock) as TextView
    private val navHome = rootView.findViewById(R.id.navHome) as Button
    private val navKokpit = rootView.findViewById(R.id.navKokpit) as Button
    private val navTv = rootView.findViewById(R.id.navTv) as Button
    private val navYoutube = rootView.findViewById(R.id.navYoutube) as Button
    private val navChrome = rootView.findViewById(R.id.navChrome) as Button
    private val navSettings = rootView.findViewById(R.id.navSettings) as Button
    private val navTheme = rootView.findViewById(R.id.navTheme) as Button

    // Paneller
    private val panelTv = rootView.findViewById(R.id.panelTv) as LinearLayout
    private val panelWeb = rootView.findViewById(R.id.panelWeb) as LinearLayout
    private val panelSettings = rootView.findViewById(R.id.panelSettings) as LinearLayout

    // TV Bileşenleri
    private val tvTopBar = rootView.findViewById(R.id.tvTopBar) as LinearLayout
    private val txtTvTitle = rootView.findViewById(R.id.txtTvTitle) as TextView
    private val playlistScroll = rootView.findViewById(R.id.playlistScroll) as HorizontalScrollView
    private val playlistChipsContainer = rootView.findViewById(R.id.playlistChipsContainer) as LinearLayout
    private val channelListPanel = rootView.findViewById(R.id.channelListPanel) as LinearLayout
    private val playerBottomBar = rootView.findViewById(R.id.playerBottomBar) as LinearLayout
    private val editChannelSearch = rootView.findViewById(R.id.editChannelSearch) as EditText
    private val listIptvChannels = rootView.findViewById(R.id.listIptvChannels) as ListView
    private val playerView = rootView.findViewById(R.id.playerView) as PlayerView
    private val txtNowPlaying = rootView.findViewById(R.id.txtNowPlaying) as TextView
    private val btnFavCurrent = rootView.findViewById(R.id.btnFavCurrent) as Button
    private val btnPrevChannel = rootView.findViewById(R.id.btnPrevChannel) as Button
    private val btnNextChannel = rootView.findViewById(R.id.btnNextChannel) as Button
    private val btnResizeMode = rootView.findViewById(R.id.btnResizeMode) as Button
    private val btnFullscreen = rootView.findViewById(R.id.btnFullscreen) as Button
    private val btnExitFullscreen = rootView.findViewById(R.id.btnExitFullscreen) as Button

    // Web Bileşenleri
    private val browserBar = rootView.findViewById(R.id.browserBar) as LinearLayout
    private val btnWebBack = rootView.findViewById(R.id.btnWebBack) as Button
    private val editWebUrl = rootView.findViewById(R.id.editWebUrl) as EditText
    private val webView = rootView.findViewById(R.id.webView) as WebView

    // Ayarlar Bileşenleri
    private val tabM3u = rootView.findViewById(R.id.tabM3u) as Button
    private val tabXtream = rootView.findViewById(R.id.tabXtream) as Button
    private val tabGoogle = rootView.findViewById(R.id.tabGoogle) as Button
    private val tabGeneral = rootView.findViewById(R.id.tabGeneral) as Button
    private val secM3u = rootView.findViewById(R.id.secM3u) as LinearLayout
    private val secXtream = rootView.findViewById(R.id.secXtream) as ScrollView
    private val secXtreamBox = rootView.findViewById(R.id.secXtreamBox) as LinearLayout
    private val secGoogle = rootView.findViewById(R.id.secGoogle) as LinearLayout
    private val txtGoogleTitle = rootView.findViewById(R.id.txtGoogleTitle) as TextView
    private val txtGoogleDesc = rootView.findViewById(R.id.txtGoogleDesc) as TextView
    private val secGeneral = rootView.findViewById(R.id.secGeneral) as LinearLayout
    private val txtKokpitLabel = rootView.findViewById(R.id.txtKokpitLabel) as TextView
    private val btnResetDefaults = rootView.findViewById(R.id.btnResetDefaults) as Button

    private val editM3uName = rootView.findViewById(R.id.editM3uName) as EditText
    private val editM3uUrl = rootView.findViewById(R.id.editM3uUrl) as EditText
    private val listSettingsPlaylists = rootView.findViewById(R.id.listSettingsPlaylists) as ListView

    private val editXtreamName = rootView.findViewById(R.id.editXtreamName) as EditText
    private val editXtreamServer = rootView.findViewById(R.id.editXtreamServer) as EditText
    private val editXtreamUser = rootView.findViewById(R.id.editXtreamUser) as EditText
    private val editXtreamPass = rootView.findViewById(R.id.editXtreamPass) as EditText
    private val editKokpitUrl = rootView.findViewById(R.id.editKokpitUrl) as EditText

    private var exoPlayer: ExoPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val playlists = mutableListOf<PlaylistItem>()
    private val favoriteChannels = mutableListOf<ChannelItem>()
    private val allChannels = mutableListOf<ChannelItem>()
    private val filteredChannels = mutableListOf<ChannelItem>()
    private val appTiles = mutableListOf<AppTile>()

    private var currentPlayingChannel: ChannelItem? = null
    private var currentChannelIndex = -1
    private var currentPlaylistIndex = 0 // -1: Favoriler, 0..n: M3U Listeleri
    private var currentSettingsTab = 0
    private var activeNavBtn: Button = navTv
    private var isFullscreen = false
    private var isNightMode = false
    private var resizeModeState = 0
    private var isEditOrderMode = false
    private var selectedSwapIndex = -1

    private val clockRunnable = object : Runnable {
        override fun run() {
            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            txtClock.text = timeStr
            txtHomeClock.text = timeStr
            mainHandler.postDelayed(this, 15000)
        }
    }

    fun setup() {
        mainHandler.post(clockRunnable)

        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        isNightMode = prefs.getBoolean("is_night_mode", false)

        // Google / Gmail Oturum Açma Uyumlu WebView Ayarları
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        val cleanUa = webView.settings.userAgentString
            .replace("; wv", "")
            .replace("Version/4.0 ", "")
        webView.settings.userAgentString = cleanUa

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        // Gece / Gündüz Tema Geçiş Butonları
        btnThemeHome.setOnClickListener { toggleNightMode() }
        navTheme.setOnClickListener { toggleNightMode() }

        // Ana Ekran Sıralama Modu Butonu
        btnToggleEditOrder.setOnClickListener {
            isEditOrderMode = !isEditOrderMode
            selectedSwapIndex = -1
            updateEditModeUi()
            renderHomeGrid()
        }

        // Sol Menü Butonları
        navHome.setOnClickListener { showHomeGrid() }
        navTv.setOnClickListener { openAppById("tv") }
        navYoutube.setOnClickListener { openAppById("youtube") }
        navChrome.setOnClickListener { openAppById("chrome") }
        navKokpit.setOnClickListener { openAppById("kokpit") }
        navSettings.setOnClickListener { openAppById("settings") }

        // TV Üst Butonları
        (rootView.findViewById(R.id.btnQuickAddIptv) as Button).setOnClickListener {
            openAppById("settings")
        }

        btnResizeMode.setOnClickListener {
            resizeModeState = (resizeModeState + 1) % 3
            when (resizeModeState) {
                0 -> {
                    playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    btnResizeMode.text = "📐 Sığdır"
                }
                1 -> {
                    playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                    btnResizeMode.text = "📐 Doldur"
                }
                else -> {
                    playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    btnResizeMode.text = "📐 Yakınlaştır"
                }
            }
        }

        btnFullscreen.setOnClickListener { toggleFullscreen(true) }
        btnExitFullscreen.setOnClickListener { toggleFullscreen(false) }

        // Şu An Çalan Kanalı Favoriye Ekle / Çıkar
        btnFavCurrent.setOnClickListener {
            val ch = currentPlayingChannel
            if (ch != null) {
                toggleFavorite(ch)
            } else {
                Toast.makeText(context, "Önce bir kanal seçin.", Toast.LENGTH_SHORT).show()
            }
        }

        btnPrevChannel.setOnClickListener {
            if (filteredChannels.isNotEmpty()) {
                val prev = if (currentChannelIndex > 0) currentChannelIndex - 1 else filteredChannels.size - 1
                playChannelAt(prev)
            }
        }

        btnNextChannel.setOnClickListener {
            if (filteredChannels.isNotEmpty()) {
                val next = (currentChannelIndex + 1) % filteredChannels.size
                playChannelAt(next)
            }
        }

        editChannelSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterChannels(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        listIptvChannels.setOnItemClickListener { _, _, position, _ ->
            playChannelAt(position)
        }

        // Web Tarayıcı Butonları
        btnWebBack.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }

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

        // Ayarlar Sekmeleri
        tabM3u.setOnClickListener { showSettingsTab(0) }
        tabXtream.setOnClickListener { showSettingsTab(1) }
        tabGoogle.setOnClickListener { showSettingsTab(2) }
        tabGeneral.setOnClickListener { showSettingsTab(3) }

        // Google Hesabı Giriş Butonu
        (rootView.findViewById(R.id.btnGoogleSignIn) as Button).setOnClickListener {
            highlightNav(navChrome)
            openWeb("https://accounts.google.com/ServiceLogin", true)
            Toast.makeText(context, "Giriş yaptıktan sonra YouTube ve Chrome otomatik açılır.", Toast.LENGTH_LONG).show()
        }

        // Yeni M3U Listesi Ekle
        (rootView.findViewById(R.id.btnAddM3u) as Button).setOnClickListener {
            val name = editM3uName.text.toString().trim()
            val url = editM3uUrl.text.toString().trim()
            if (name.isNotEmpty() && url.isNotEmpty()) {
                playlists.add(PlaylistItem(name, url))
                savePlaylists()
                refreshSettingsPlaylistList()
                editM3uName.text.clear()
                editM3uUrl.text.clear()
                Toast.makeText(context, "$name eklendi!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Liste adı ve M3U linkini girin.", Toast.LENGTH_SHORT).show()
            }
        }

        // Xtream Codes Hesabı Ekle
        (rootView.findViewById(R.id.btnAddXtream) as Button).setOnClickListener {
            val name = editXtreamName.text.toString().trim().ifEmpty { "Xtream IPTV" }
            var server = editXtreamServer.text.toString().trim()
            val user = editXtreamUser.text.toString().trim()
            val pass = editXtreamPass.text.toString().trim()

            if (server.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(context, "Sunucu, kullanıcı adı ve şifre zorunludur.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!server.startsWith("http")) server = "http://$server"
            server = server.trimEnd('/')

            val xtreamM3uUrl = "$server/get.php?username=${Uri.encode(user)}&password=${Uri.encode(pass)}&type=m3u_plus&output=m3u8"
            playlists.add(PlaylistItem("🔑 $name", xtreamM3uUrl))
            savePlaylists()
            refreshSettingsPlaylistList()
            editXtreamName.text.clear()
            editXtreamServer.text.clear()
            editXtreamUser.text.clear()
            editXtreamPass.text.clear()
            Toast.makeText(context, "$name eklendi! Canlı TV'den izleyebilirsiniz.", Toast.LENGTH_LONG).show()
        }

        listSettingsPlaylists.setOnItemClickListener { _, _, position, _ ->
            if (position in playlists.indices) {
                val removed = playlists.removeAt(position)
                savePlaylists()
                refreshSettingsPlaylistList()
                Toast.makeText(context, "${removed.name} silindi.", Toast.LENGTH_SHORT).show()
            }
        }

        (rootView.findViewById(R.id.btnSaveKokpit) as Button).setOnClickListener {
            val url = editKokpitUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                prefs.edit().putString("kokpit_url", url).apply()
                Toast.makeText(context, "Kokpit linki kaydedildi!", Toast.LENGTH_SHORT).show()
            }
        }

        btnResetDefaults.setOnClickListener {
            playlists.clear()
            addDefaultPlaylists()
            savePlaylists()
            refreshSettingsPlaylistList()
            Toast.makeText(context, "3 hazır Türk TV listesi geri yüklendi!", Toast.LENGTH_SHORT).show()
        }

        // Başlangıç Verilerini Yükle ve Temayı Uygula
        loadPlaylists()
        loadFavorites()
        loadAppTilesOrder()
        applyTheme()
        showHomeGrid()
    }

    // =========================================================
    // GECE / GÜNDÜZ TEMA YÖNETİMİ
    // =========================================================
    private fun cardBgRes(): Int = if (isNightMode) R.drawable.btn_3d_card_night else R.drawable.btn_3d_card
    private fun primaryTextColor(): Int = if (isNightMode) 0xFFF8FAFC.toInt() else 0xFF0F172A.toInt()
    private fun secondaryTextColor(): Int = if (isNightMode) 0xFFCBD5E1.toInt() else 0xFF475569.toInt()
    private fun surfaceBgColor(): Int = if (isNightMode) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
    private fun inputBgColor(): Int = if (isNightMode) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt()

    private fun toggleNightMode() {
        isNightMode = !isNightMode
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_night_mode", isNightMode).apply()
        applyTheme()
    }

    private fun applyTheme() {
        val bgMain = if (isNightMode) 0xFF0B1120.toInt() else 0xFFF4F6F9.toInt()
        val sidebarBg = if (isNightMode) 0xFF111827.toInt() else 0xFFFFFFFF.toInt()
        val dividerBg = if (isNightMode) 0xFF1E293B.toInt() else 0xFFE2E8F0.toInt()
        val cardRes = cardBgRes()
        val textPri = primaryTextColor()
        val textSec = secondaryTextColor()

        rootKokpitFrame.setBackgroundColor(bgMain)

        // Ana Ekran Üst Bar
        homeTopBar.setBackgroundResource(cardRes)
        txtHomeClock.setTextColor(textPri)
        txtHomeTitle.setTextColor(textSec)

        btnThemeHome.text = if (isNightMode) "☀ Gündüz" else "🌙 Gece"
        btnThemeHome.setBackgroundResource(cardRes)
        btnThemeHome.setTextColor(textPri)

        navTheme.text = if (isNightMode) "☀\nGündüz" else "🌙\nGece"
        navTheme.setBackgroundResource(cardRes)
        navTheme.setTextColor(textPri)

        updateEditModeUi()

        // Sol Menü
        sidebarContainer.setBackgroundColor(sidebarBg)
        sidebarDivider.setBackgroundColor(dividerBg)
        txtClock.setTextColor(textPri)
        highlightNav(activeNavBtn)

        // TV Paneli
        txtTvTitle.setTextColor(textPri)
        btnResizeMode.setBackgroundResource(cardRes)
        btnResizeMode.setTextColor(textPri)
        editChannelSearch.setBackgroundResource(cardRes)
        editChannelSearch.setTextColor(textPri)
        editChannelSearch.setHintTextColor(textSec)
        playerBottomBar.setBackgroundResource(cardRes)
        txtNowPlaying.setTextColor(textPri)
        btnFavCurrent.setBackgroundResource(cardRes)
        btnPrevChannel.setBackgroundResource(cardRes)
        btnPrevChannel.setTextColor(textPri)
        btnNextChannel.setBackgroundResource(cardRes)
        btnNextChannel.setTextColor(textPri)
        updateCurrentFavButton()

        // Web Bar
        browserBar.setBackgroundColor(dividerBg)
        btnWebBack.setBackgroundResource(cardRes)
        btnWebBack.setTextColor(textPri)
        editWebUrl.setBackgroundColor(surfaceBgColor())
        editWebUrl.setTextColor(textPri)
        editWebUrl.setHintTextColor(textSec)

        // Ayarlar Paneli
        secXtreamBox.setBackgroundColor(surfaceBgColor())
        secGoogle.setBackgroundColor(surfaceBgColor())
        txtGoogleTitle.setTextColor(textPri)
        txtGoogleDesc.setTextColor(textSec)
        secGeneral.setBackgroundColor(surfaceBgColor())
        txtKokpitLabel.setTextColor(textPri)
        btnResetDefaults.setBackgroundResource(cardRes)
        btnResetDefaults.setTextColor(textPri)
        listSettingsPlaylists.setBackgroundColor(surfaceBgColor())

        val inputs = listOf(editM3uName, editM3uUrl, editXtreamName, editXtreamServer, editXtreamUser, editXtreamPass, editKokpitUrl)
        for (inp in inputs) {
            inp.setBackgroundColor(inputBgColor())
            inp.setTextColor(textPri)
            inp.setHintTextColor(textSec)
        }

        showSettingsTab(currentSettingsTab)
        renderHomeGrid()
        buildPlaylistChips()
        filterChannels(editChannelSearch.text.toString())
        refreshSettingsPlaylistList()
    }

    // =========================================================
    // FAVORİ KANALLAR YÖNETİMİ
    // =========================================================
    private fun loadFavorites() {
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("favorite_channels_json", null)
        favoriteChannels.clear()
        if (jsonStr != null) {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                favoriteChannels.add(ChannelItem(obj.getString("name"), obj.getString("url")))
            }
        }
    }

    private fun saveFavorites() {
        val arr = JSONArray()
        for (ch in favoriteChannels) {
            val obj = JSONObject()
            obj.put("name", ch.name)
            obj.put("url", ch.url)
            arr.put(obj)
        }
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putString("favorite_channels_json", arr.toString()).apply()
    }

    private fun isFavorite(url: String): Boolean {
        return favoriteChannels.any { it.url == url }
    }

    private fun toggleFavorite(channel: ChannelItem) {
        val existingIdx = favoriteChannels.indexOfFirst { it.url == channel.url }
        if (existingIdx != -1) {
            favoriteChannels.removeAt(existingIdx)
            Toast.makeText(context, "${channel.name} favorilerden çıkarıldı.", Toast.LENGTH_SHORT).show()
        } else {
            favoriteChannels.add(0, channel)
            Toast.makeText(context, "⭐ ${channel.name} favorilere eklendi!", Toast.LENGTH_SHORT).show()
        }
        saveFavorites()
        updateCurrentFavButton()

        if (currentPlaylistIndex == -1) {
            allChannels.clear()
            allChannels.addAll(favoriteChannels)
        }
        buildPlaylistChips()
        filterChannels(editChannelSearch.text.toString())
    }

    private fun updateCurrentFavButton() {
        val ch = currentPlayingChannel
        if (ch != null && isFavorite(ch.url)) {
            btnFavCurrent.text = "★"
            btnFavCurrent.setTextColor(0xFFF59E0B.toInt())
        } else {
            btnFavCurrent.text = "☆"
            btnFavCurrent.setTextColor(0xFF94A3B8.toInt())
        }
    }

    // =========================================================
    // ANA EKRAN IZGARASI & YER DEĞİŞTİRME MANTIĞI
    // =========================================================
    private fun loadAppTilesOrder() {
        val defaultMap = mapOf(
            "tv" to AppTile("tv", "📺", "Canlı TV / IPTV", 0xFF2563EB.toInt(), 0xFF60A5FA.toInt()),
            "youtube" to AppTile("youtube", "▶", "YouTube", 0xFFDC2626.toInt(), 0xFFF87171.toInt()),
            "chrome" to AppTile("chrome", "🌐", "Google Chrome", 0xFF0284C7.toInt(), 0xFF38BDF8.toInt()),
            "kokpit" to AppTile("kokpit", "🚗", "Özel Kokpit", 0xFF0F172A.toInt(), 0xFFF8FAFC.toInt()),
            "google" to AppTile("google", "👤", "Google Hesabım", 0xFF059669.toInt(), 0xFF34D399.toInt()),
            "settings" to AppTile("settings", "⚙", "Ayarlar & Listeler", 0xFF475569.toInt(), 0xFFCBD5E1.toInt())
        )
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val savedOrder = prefs.getString("home_grid_order", "tv,youtube,chrome,kokpit,google,settings")!!
        val ids = savedOrder.split(",").filter { defaultMap.containsKey(it) }.toMutableList()
        for (key in defaultMap.keys) {
            if (!ids.contains(key)) ids.add(key)
        }
        appTiles.clear()
        for (id in ids) {
            appTiles.add(defaultMap[id]!!)
        }
    }

    private fun saveAppTilesOrder() {
        val orderStr = appTiles.joinToString(",") { it.id }
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putString("home_grid_order", orderStr).apply()
    }

    private fun updateEditModeUi() {
        if (isEditOrderMode) {
            btnToggleEditOrder.text = "✓ Bitti"
            btnToggleEditOrder.setBackgroundResource(R.drawable.btn_3d_amber)
            btnToggleEditOrder.setTextColor(0xFFFFFFFF.toInt())
            txtEditHint.visibility = View.VISIBLE
        } else {
            btnToggleEditOrder.text = "⇄ Sırala"
            btnToggleEditOrder.setBackgroundResource(cardBgRes())
            btnToggleEditOrder.setTextColor(primaryTextColor())
            txtEditHint.visibility = View.GONE
        }
    }

    private fun renderHomeGrid() {
        homeGridContainer.removeAllViews()
        val columns = 3
        val rows = (appTiles.size + columns - 1) / columns
        val density = context.resources.displayMetrics.density
        val cardHeight = (108 * density).toInt()
        val marginPx = (8 * density).toInt()

        for (r in 0 until rows) {
            val rowLayout = LinearLayout(context)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            val rowParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                cardHeight
            )
            rowParams.setMargins(0, 0, 0, marginPx * 2)
            rowLayout.layoutParams = rowParams

            for (c in 0 until columns) {
                val index = r * columns + c
                if (index < appTiles.size) {
                    val tile = appTiles[index]
                    val btn = Button(context)
                    btn.text = "${tile.icon}\n${tile.title}"
                    btn.textSize = 15f
                    btn.isAllCaps = false
                    btn.setTextColor(if (isNightMode) tile.nightColor else tile.dayColor)

                    if (isEditOrderMode && index == selectedSwapIndex) {
                        btn.setBackgroundResource(R.drawable.btn_3d_amber)
                        btn.setTextColor(0xFFFFFFFF.toInt())
                    } else {
                        btn.setBackgroundResource(cardBgRes())
                    }

                    val btnParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    btnParams.setMargins(marginPx, 0, marginPx, 0)
                    btn.layoutParams = btnParams

                    btn.setOnClickListener {
                        if (isEditOrderMode) {
                            if (selectedSwapIndex == -1) {
                                selectedSwapIndex = index
                                renderHomeGrid()
                            } else if (selectedSwapIndex == index) {
                                selectedSwapIndex = -1
                                renderHomeGrid()
                            } else {
                                Collections.swap(appTiles, selectedSwapIndex, index)
                                saveAppTilesOrder()
                                selectedSwapIndex = -1
                                renderHomeGrid()
                            }
                        } else {
                            openAppById(tile.id)
                        }
                    }

                    btn.setOnLongClickListener {
                        if (!isEditOrderMode) {
                            isEditOrderMode = true
                            selectedSwapIndex = index
                            updateEditModeUi()
                            renderHomeGrid()
                        }
                        true
                    }
                    rowLayout.addView(btn)
                } else {
                    val spacer = View(context)
                    spacer.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    rowLayout.addView(spacer)
                }
            }
            homeGridContainer.addView(rowLayout)
        }
    }

    private fun showHomeGrid() {
        toggleFullscreen(false)
        exoPlayer?.pause()
        panelWorkspace.visibility = View.GONE
        panelHomeGrid.visibility = View.VISIBLE
        renderHomeGrid()
    }

    private fun openAppById(id: String) {
        panelHomeGrid.visibility = View.GONE
        panelWorkspace.visibility = View.VISIBLE
        when (id) {
            "tv" -> {
                highlightNav(navTv)
                showTvPanel()
            }
            "youtube" -> {
                highlightNav(navYoutube)
                openWeb("https://m.youtube.com", false)
            }
            "chrome" -> {
                highlightNav(navChrome)
                openWeb("https://www.google.com", true)
            }
            "kokpit" -> {
                highlightNav(navKokpit)
                val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
                val url = prefs.getString("kokpit_url", "https://veloce-auto.ai.studio") ?: "https://veloce-auto.ai.studio"
                openWeb(url, false)
            }
            "google" -> {
                highlightNav(navSettings)
                showSettingsPanel(2)
            }
            "settings" -> {
                highlightNav(navSettings)
                showSettingsPanel(0)
            }
        }
    }

    private fun highlightNav(activeBtn: Button) {
        activeNavBtn = activeBtn
        val allNavs = listOf(navTv, navYoutube, navChrome, navKokpit, navSettings)
        for (btn in allNavs) {
            if (btn == activeBtn) {
                btn.setBackgroundResource(if (isNightMode) R.drawable.btn_3d_primary else R.drawable.btn_3d_dark)
                btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.setBackgroundResource(cardBgRes())
                btn.setTextColor(primaryTextColor())
            }
        }
    }

    private fun toggleFullscreen(full: Boolean) {
        isFullscreen = full
        val vis = if (full) View.GONE else View.VISIBLE
        sidebarContainer.visibility = vis
        sidebarDivider.visibility = vis
        tvTopBar.visibility = vis
        playlistScroll.visibility = vis
        channelListPanel.visibility = vis
        playerBottomBar.visibility = vis
        btnExitFullscreen.visibility = if (full) View.VISIBLE else View.GONE

        val pad = if (full) 0 else (10 * context.resources.displayMetrics.density).toInt()
        panelTv.setPadding(pad, pad, pad, pad)
        if (full) {
            playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
        }
    }

    private fun showTvPanel() {
        toggleFullscreen(false)
        panelWeb.visibility = View.GONE
        panelSettings.visibility = View.GONE
        panelTv.visibility = View.VISIBLE
        buildPlaylistChips()
        if (allChannels.isEmpty() && playlists.isNotEmpty()) {
            currentPlaylistIndex = 0
            buildPlaylistChips()
            fetchM3uPlaylist(0)
        }
    }

    private fun openWeb(url: String, showBar: Boolean) {
        toggleFullscreen(false)
        exoPlayer?.pause()
        panelTv.visibility = View.GONE
        panelSettings.visibility = View.GONE
        panelWeb.visibility = View.VISIBLE
        browserBar.visibility = if (showBar) View.VISIBLE else View.GONE
        webView.loadUrl(url)
    }

    private fun showSettingsPanel(initialTab: Int) {
        toggleFullscreen(false)
        exoPlayer?.pause()
        panelTv.visibility = View.GONE
        panelWeb.visibility = View.GONE
        panelSettings.visibility = View.VISIBLE
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        editKokpitUrl.setText(prefs.getString("kokpit_url", "https://veloce-auto.ai.studio"))
        refreshSettingsPlaylistList()
        showSettingsTab(initialTab)
    }

    private fun showSettingsTab(index: Int) {
        currentSettingsTab = index
        secM3u.visibility = if (index == 0) View.VISIBLE else View.GONE
        secXtream.visibility = if (index == 1) View.VISIBLE else View.GONE
        secGoogle.visibility = if (index == 2) View.VISIBLE else View.GONE
        secGeneral.visibility = if (index == 3) View.VISIBLE else View.GONE

        val tabs = listOf(tabM3u, tabXtream, tabGoogle, tabGeneral)
        for (i in tabs.indices) {
            if (i == index) {
                tabs[i].setBackgroundResource(if (isNightMode) R.drawable.btn_3d_primary else R.drawable.btn_3d_dark)
                tabs[i].setTextColor(0xFFFFFFFF.toInt())
            } else {
                tabs[i].setBackgroundResource(cardBgRes())
                tabs[i].setTextColor(primaryTextColor())
            }
        }
    }

    private fun addDefaultPlaylists() {
        playlists.add(PlaylistItem("1. Türk TV (Onur)", "https://onureroz.com/indirmeler/turk/index.m3u"))
        playlists.add(PlaylistItem("2. Türk TV (M3U)", "https://m3u.ch/pl/1d84259d4bf3a9832067b3c4be608cbe_6f37cddc89cc539132a35d2ac0248c89.m3u"))
        playlists.add(PlaylistItem("3. Türk TV (Antensiz)", "https://antensiztv.com.tr/turktv.m3u"))
    }

    private fun loadPlaylists() {
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("m3u_playlists_json", null)
        playlists.clear()
        if (jsonStr == null) {
            addDefaultPlaylists()
            savePlaylists()
        } else {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                playlists.add(PlaylistItem(obj.getString("name"), obj.getString("url")))
            }
        }
    }

    private fun savePlaylists() {
        val arr = JSONArray()
        for (item in playlists) {
            val obj = JSONObject()
            obj.put("name", item.name)
            obj.put("url", item.url)
            arr.put(obj)
        }
        val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
        prefs.edit().putString("m3u_playlists_json", arr.toString()).apply()
    }

    private fun refreshSettingsPlaylistList() {
        val names = playlists.map { "${it.name}\n${it.url}" }
        listSettingsPlaylists.adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, names) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(primaryTextColor())
                return v
            }
        }
    }

    private fun buildPlaylistChips() {
        playlistChipsContainer.removeAllViews()

        // 1. Başa Sabit "⭐ Favoriler" Sekmesi
        val favBtn = Button(context)
        favBtn.text = "⭐ Favoriler (${favoriteChannels.size})"
        favBtn.textSize = 11f
        favBtn.isAllCaps = false
        favBtn.setPadding(22, 0, 22, 0)
        val favParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.MATCH_PARENT
        )
        favParams.setMargins(0, 0, 10, 0)
        favBtn.layoutParams = favParams

        if (currentPlaylistIndex == -1) {
            favBtn.setBackgroundResource(R.drawable.btn_3d_amber)
            favBtn.setTextColor(0xFFFFFFFF.toInt())
        } else {
            favBtn.setBackgroundResource(cardBgRes())
            favBtn.setTextColor(primaryTextColor())
        }

        favBtn.setOnClickListener {
            currentPlaylistIndex = -1
            buildPlaylistChips()
            allChannels.clear()
            allChannels.addAll(favoriteChannels)
            filterChannels(editChannelSearch.text.toString())
            if (filteredChannels.isNotEmpty()) {
                txtNowPlaying.text = "⭐ Favoriler (${filteredChannels.size} kanal)"
            } else {
                txtNowPlaying.text = "☆ Henüz favori kanal eklemediniz"
            }
        }
        playlistChipsContainer.addView(favBtn)

        // 2. Kayıtlı M3U / Xtream Listeleri
        for (i in playlists.indices) {
            val btn = Button(context)
            btn.text = playlists[i].name
            btn.textSize = 11f
            btn.isAllCaps = false
            btn.setPadding(22, 0, 22, 0)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            params.setMargins(0, 0, 10, 0)
            btn.layoutParams = params

            if (i == currentPlaylistIndex) {
                btn.setBackgroundResource(R.drawable.btn_3d_amber)
                btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.setBackgroundResource(cardBgRes())
                btn.setTextColor(primaryTextColor())
            }

            btn.setOnClickListener {
                currentPlaylistIndex = i
                buildPlaylistChips()
                fetchM3uPlaylist(i)
            }
            playlistChipsContainer.addView(btn)
        }
    }

    private fun fetchM3uPlaylist(index: Int) {
        if (index !in playlists.indices) return
        val playlist = playlists[index]
        txtNowPlaying.text = "⏳ ${playlist.name} yükleniyor..."

        Thread {
            val parsed = mutableListOf<ChannelItem>()
            try {
                val conn = URL(playlist.url).openConnection() as HttpURLConnection
                conn.connectTimeout = 10000
                conn.readTimeout = 12000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                var line: String?
                var currentName = ""
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line!!.trim()
                    if (trimmed.startsWith("#EXTINF")) {
                        val commaIdx = trimmed.lastIndexOf(",")
                        currentName = if (commaIdx != -1 && commaIdx + 1 < trimmed.length) {
                            trimmed.substring(commaIdx + 1).trim()
                        } else {
                            "Kanal ${parsed.size + 1}"
                        }
                    } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                        val chName = currentName.ifEmpty { "Kanal ${parsed.size + 1}" }
                        parsed.add(ChannelItem(chName, trimmed))
                        currentName = ""
                    }
                }
                reader.close()
            } catch (e: Exception) {
                mainHandler.post {
                    txtNowPlaying.text = "⚠ Liste yüklenemedi (Bağlantı hatası)"
                }
                return@Thread
            }

            mainHandler.post {
                allChannels.clear()
                allChannels.addAll(parsed)
                filterChannels(editChannelSearch.text.toString())
                if (filteredChannels.isNotEmpty()) {
                    txtNowPlaying.text = "✅ ${playlist.name} (${filteredChannels.size} kanal)"
                    playChannelAt(0)
                } else {
                    txtNowPlaying.text = "⚠ Bu listede kanal bulunamadı."
                }
            }
        }.start()
    }

    private fun filterChannels(query: String) {
        filteredChannels.clear()
        val q = query.trim().lowercase(Locale.getDefault())
        for (ch in allChannels) {
            if (q.isEmpty() || ch.name.lowercase(Locale.getDefault()).contains(q)) {
                filteredChannels.add(ch)
            }
        }
        listIptvChannels.adapter = object : ArrayAdapter<ChannelItem>(context, R.layout.item_channel_row, filteredChannels) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_channel_row, parent, false)
                val item = filteredChannels[position]

                val rowRoot = view.findViewById(R.id.channelRowRoot) as LinearLayout
                val txtIdx = view.findViewById(R.id.txtChIndex) as TextView
                val txtName = view.findViewById(R.id.txtChName) as TextView
                val btnStar = view.findViewById(R.id.btnFavStar) as TextView

                rowRoot.setBackgroundResource(if (isNightMode) R.drawable.bg_channel_item_night else R.drawable.bg_channel_item)
                txtIdx.text = String.format("%02d", position + 1)
                txtIdx.setBackgroundColor(if (isNightMode) 0xFF1E3A8A.toInt() else 0xFFEFF6FF.toInt())
                txtIdx.setTextColor(if (isNightMode) 0xFF93C5FD.toInt() else 0xFF2563EB.toInt())
                txtName.text = item.name
                txtName.setTextColor(primaryTextColor())

                val fav = isFavorite(item.url)
                btnStar.text = if (fav) "★" else "☆"
                btnStar.setTextColor(if (fav) 0xFFF59E0B.toInt() else 0xFF94A3B8.toInt())
                btnStar.setOnClickListener {
                    toggleFavorite(item)
                }
                return view
            }
        }
    }

    private fun playChannelAt(position: Int) {
        if (position !in filteredChannels.indices) return
        currentChannelIndex = position
        val ch = filteredChannels[position]
        currentPlayingChannel = ch
        txtNowPlaying.text = "🔴 CANLI • ${ch.name}"
        updateCurrentFavButton()

        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build()
            playerView.player = exoPlayer
        }
        exoPlayer?.setMediaItem(MediaItem.fromUri(ch.url))
        exoPlayer?.prepare()
        exoPlayer?.play()
    }

    fun release() {
        mainHandler.removeCallbacks(clockRunnable)
        exoPlayer?.release()
        exoPlayer = null
    }
}
