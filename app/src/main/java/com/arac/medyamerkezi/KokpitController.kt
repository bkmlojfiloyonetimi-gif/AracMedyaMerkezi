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
    data class AppTile(val id: String, val icon: String, val title: String, val color: Int)

    // Ana Ekran (Izgara)
    private val panelHomeGrid = rootView.findViewById(R.id.panelHomeGrid) as LinearLayout
    private val panelWorkspace = rootView.findViewById(R.id.panelWorkspace) as LinearLayout
    private val homeGridContainer = rootView.findViewById(R.id.homeGridContainer) as LinearLayout
    private val txtHomeClock = rootView.findViewById(R.id.txtHomeClock) as TextView
    private val txtEditHint = rootView.findViewById(R.id.txtEditHint) as TextView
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

    // Paneller
    private val panelTv = rootView.findViewById(R.id.panelTv) as LinearLayout
    private val panelWeb = rootView.findViewById(R.id.panelWeb) as LinearLayout
    private val panelSettings = rootView.findViewById(R.id.panelSettings) as LinearLayout

    // TV Bileşenleri
    private val tvTopBar = rootView.findViewById(R.id.tvTopBar) as LinearLayout
    private val playlistScroll = rootView.findViewById(R.id.playlistScroll) as HorizontalScrollView
    private val playlistChipsContainer = rootView.findViewById(R.id.playlistChipsContainer) as LinearLayout
    private val channelListPanel = rootView.findViewById(R.id.channelListPanel) as LinearLayout
    private val playerBottomBar = rootView.findViewById(R.id.playerBottomBar) as LinearLayout
    private val editChannelSearch = rootView.findViewById(R.id.editChannelSearch) as EditText
    private val listIptvChannels = rootView.findViewById(R.id.listIptvChannels) as ListView
    private val playerView = rootView.findViewById(R.id.playerView) as PlayerView
    private val txtNowPlaying = rootView.findViewById(R.id.txtNowPlaying) as TextView
    private val btnResizeMode = rootView.findViewById(R.id.btnResizeMode) as Button
    private val btnFullscreen = rootView.findViewById(R.id.btnFullscreen) as Button
    private val btnExitFullscreen = rootView.findViewById(R.id.btnExitFullscreen) as Button

    // Web Bileşenleri
    private val browserBar = rootView.findViewById(R.id.browserBar) as LinearLayout
    private val editWebUrl = rootView.findViewById(R.id.editWebUrl) as EditText
    private val webView = rootView.findViewById(R.id.webView) as WebView

    // Ayarlar Bileşenleri
    private val tabM3u = rootView.findViewById(R.id.tabM3u) as Button
    private val tabXtream = rootView.findViewById(R.id.tabXtream) as Button
    private val tabGoogle = rootView.findViewById(R.id.tabGoogle) as Button
    private val tabGeneral = rootView.findViewById(R.id.tabGeneral) as Button
    private val secM3u = rootView.findViewById(R.id.secM3u) as LinearLayout
    private val secXtream = rootView.findViewById(R.id.secXtream) as ScrollView
    private val secGoogle = rootView.findViewById(R.id.secGoogle) as LinearLayout
    private val secGeneral = rootView.findViewById(R.id.secGeneral) as LinearLayout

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
    private val allChannels = mutableListOf<ChannelItem>()
    private val filteredChannels = mutableListOf<ChannelItem>()
    private val appTiles = mutableListOf<AppTile>()

    private var currentChannelIndex = -1
    private var currentPlaylistIndex = 0
    private var isFullscreen = false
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

        (rootView.findViewById(R.id.btnPrevChannel) as Button).setOnClickListener {
            if (filteredChannels.isNotEmpty()) {
                val prev = if (currentChannelIndex > 0) currentChannelIndex - 1 else filteredChannels.size - 1
                playChannelAt(prev)
            }
        }

        (rootView.findViewById(R.id.btnNextChannel) as Button).setOnClickListener {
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
        (rootView.findViewById(R.id.btnWebBack) as Button).setOnClickListener {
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
                val prefs = context.getSharedPreferences("AracMedyaAyarlar", Context.MODE_PRIVATE)
                prefs.edit().putString("kokpit_url", url).apply()
                Toast.makeText(context, "Kokpit linki kaydedildi!", Toast.LENGTH_SHORT).show()
            }
        }

        (rootView.findViewById(R.id.btnResetDefaults) as Button).setOnClickListener {
            playlists.clear()
            addDefaultPlaylists()
            savePlaylists()
            refreshSettingsPlaylistList()
            Toast.makeText(context, "3 hazır Türk TV listesi geri yüklendi!", Toast.LENGTH_SHORT).show()
        }

        // Başlangıç: Uygulama Izgarasını Yükle ve Göster
        loadPlaylists()
        loadAppTilesOrder()
        showHomeGrid()
    }

    // =========================================================
    // ANA EKRAN IZGARASI & YER DEĞİŞTİRME MANTIĞI
    // =========================================================
    private fun loadAppTilesOrder() {
        val defaultMap = mapOf(
            "tv" to AppTile("tv", "📺", "Canlı TV / IPTV", 0xFF2563EB.toInt()),
            "youtube" to AppTile("youtube", "▶", "YouTube", 0xFFDC2626.toInt()),
            "chrome" to AppTile("chrome", "🌐", "Google Chrome", 0xFF0284C7.toInt()),
            "kokpit" to AppTile("kokpit", "🚗", "Özel Kokpit", 0xFF0F172A.toInt()),
            "google" to AppTile("google", "👤", "Google Hesabım", 0xFF059669.toInt()),
            "settings" to AppTile("settings", "⚙", "Ayarlar & Listeler", 0xFF475569.toInt())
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
            btnToggleEditOrder.setBackgroundResource(R.drawable.btn_3d_card)
            btnToggleEditOrder.setTextColor(0xFF0F172A.toInt())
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
                    btn.setTextColor(tile.color)

                    if (isEditOrderMode && index == selectedSwapIndex) {
                        btn.setBackgroundResource(R.drawable.btn_3d_amber)
                        btn.setTextColor(0xFFFFFFFF.toInt())
                    } else {
                        btn.setBackgroundResource(R.drawable.btn_3d_card)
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
        val allNavs = listOf(navTv, navYoutube, navChrome, navKokpit, navSettings)
        for (btn in allNavs) {
            if (btn == activeBtn) {
                btn.setBackgroundResource(R.drawable.btn_3d_dark)
                btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.setBackgroundResource(R.drawable.btn_3d_card)
                btn.setTextColor(0xFF0F172A.toInt())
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
        secM3u.visibility = if (index == 0) View.VISIBLE else View.GONE
        secXtream.visibility = if (index == 1) View.VISIBLE else View.GONE
        secGoogle.visibility = if (index == 2) View.VISIBLE else View.GONE
        secGeneral.visibility = if (index == 3) View.VISIBLE else View.GONE

        val tabs = listOf(tabM3u, tabXtream, tabGoogle, tabGeneral)
        for (i in tabs.indices) {
            if (i == index) {
                tabs[i].setBackgroundResource(R.drawable.btn_3d_dark)
                tabs[i].setTextColor(0xFFFFFFFF.toInt())
            } else {
                tabs[i].setBackgroundResource(R.drawable.btn_3d_card)
                tabs[i].setTextColor(0xFF0F172A.toInt())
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
        listSettingsPlaylists.adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, names)
    }

    private fun buildPlaylistChips() {
        playlistChipsContainer.removeAllViews()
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
                btn.setBackgroundResource(R.drawable.btn_3d_card)
                btn.setTextColor(0xFF0F172A.toInt())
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
                (view.findViewById(R.id.txtChIndex) as TextView).text = String.format("%02d", position + 1)
                (view.findViewById(R.id.txtChName) as TextView).text = item.name
                return view
            }
        }
    }

    private fun playChannelAt(position: Int) {
        if (position !in filteredChannels.indices) return
        currentChannelIndex = position
        val ch = filteredChannels[position]
        txtNowPlaying.text = "🔴 CANLI • ${ch.name}"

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
