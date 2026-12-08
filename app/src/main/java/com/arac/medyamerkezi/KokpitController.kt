package com.arac.medyamerkezi

import android.content.ContentUris
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.SurfaceHolder
import android.view.SurfaceView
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
import android.widget.ImageView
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
    data class MediaFileItem(val title: String, val uri: Uri, val type: String)
    data class AppTile(val id: String, val icon: String, val title: String, val subtitle: String, val accentColor: Int)
    data class BrandTheme(val id: String, val name: String, val accent: Int, val dayBg: Int, val nightBg: Int)

    private val brandThemes = listOf(
        BrandTheme("default", "Standart Kokpit", 0xFF2563EB.toInt(), 0xFFF4F6F9.toInt(), 0xFF0B1120.toInt()),
        BrandTheme("tesla", "Tesla", 0xFFE31937.toInt(), 0xFFF8FAFC.toInt(), 0xFF09090B.toInt()),
        BrandTheme("mercedes", "Mercedes-Benz", 0xFF00ADEF.toInt(), 0xFFF1F5F9.toInt(), 0xFF060B19.toInt()),
        BrandTheme("bmw", "BMW M-Sport", 0xFF1C69D4.toInt(), 0xFFF0F4F8.toInt(), 0xFF070D19.toInt()),
        BrandTheme("audi", "Audi Sport", 0xFFBB0A30.toInt(), 0xFFF5F5F5.toInt(), 0xFF111111.toInt()),
        BrandTheme("porsche", "Porsche", 0xFFD5001C.toInt(), 0xFFFAF8F5.toInt(), 0xFF120F0E.toInt()),
        BrandTheme("kia", "Kia Modern", 0xFFEA580C.toInt(), 0xFFF4F6F8.toInt(), 0xFF0F1419.toInt()),
        BrandTheme("volvo", "Volvo Nordic", 0xFF003057.toInt(), 0xFFF2F5F7.toInt(), 0xFF0B131E.toInt())
    )

    // Ana Kök & Izgara
    private val rootKokpitFrame = rootView.findViewById(R.id.rootKokpitFrame) as FrameLayout
    private val panelHomeGrid = rootView.findViewById(R.id.panelHomeGrid) as LinearLayout
    private val homeTopBar = rootView.findViewById(R.id.homeTopBar) as LinearLayout
    private val panelWorkspace = rootView.findViewById(R.id.panelWorkspace) as LinearLayout
    private val homeGridContainer = rootView.findViewById(R.id.homeGridContainer) as LinearLayout
    private val txtHomeClock = rootView.findViewById(R.id.txtHomeClock) as TextView
    private val txtHomeTitle = rootView.findViewById(R.id.txtHomeTitle) as TextView
    private val txtEditHint = rootView.findViewById(R.id.txtEditHint) as TextView
    private val btnOrientHome = rootView.findViewById(R.id.btnOrientHome) as Button
    private val btnThemeHome = rootView.findViewById(R.id.btnThemeHome) as Button
    private val btnToggleEditOrder = rootView.findViewById(R.id.btnToggleEditOrder) as Button

    // Sol Menü
    private val sidebarContainer = rootView.findViewById(R.id.sidebarContainer) as LinearLayout
    private val sidebarDivider = rootView.findViewById(R.id.sidebarDivider) as View
    private val txtClock = rootView.findViewById(R.id.txtClock) as TextView
    private val navHome = rootView.findViewById(R.id.navHome) as Button
    private val navTv = rootView.findViewById(R.id.navTv) as Button
    private val navYoutube = rootView.findViewById(R.id.navYoutube) as Button
    private val navGallery = rootView.findViewById(R.id.navGallery) as Button
    private val navMirror = rootView.findViewById(R.id.navMirror) as Button
    private val navChrome = rootView.findViewById(R.id.navChrome) as Button
    private val navKokpit = rootView.findViewById(R.id.navKokpit) as Button
    private val navSettings = rootView.findViewById(R.id.navSettings) as Button
    private val navTheme = rootView.findViewById(R.id.navTheme) as Button

    // Paneller
    private val panelTv = rootView.findViewById(R.id.panelTv) as LinearLayout
    private val panelGallery = rootView.findViewById(R.id.panelGallery) as LinearLayout
    private val panelMirror = rootView.findViewById(R.id.panelMirror) as LinearLayout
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

    // Galeri Bileşenleri
    private val btnGalVideos = rootView.findViewById(R.id.btnGalVideos) as Button
    private val btnGalAudio = rootView.findViewById(R.id.btnGalAudio) as Button
    private val btnGalImages = rootView.findViewById(R.id.btnGalImages) as Button
    private val btnGalRefresh = rootView.findViewById(R.id.btnGalRefresh) as Button
    private val listGalleryItems = rootView.findViewById(R.id.listGalleryItems) as ListView
    private val galleryPlayerView = rootView.findViewById(R.id.galleryPlayerView) as PlayerView
    private val galleryImageView = rootView.findViewById(R.id.galleryImageView) as ImageView

    // Yansıtma Bileşenleri
    private val txtMirrorStatus = rootView.findViewById(R.id.txtMirrorStatus) as TextView
    private val btnStartMirror = rootView.findViewById(R.id.btnStartMirror) as Button
    private val btnStopMirror = rootView.findViewById(R.id.btnStopMirror) as Button
    private val mirrorSurfaceView = rootView.findViewById(R.id.mirrorSurfaceView) as SurfaceView

    // Web Bileşenleri
    private val browserBar = rootView.findViewById(R.id.browserBar) as LinearLayout
    private val btnWebBack = rootView.findViewById(R.id.btnWebBack) as Button
    private val editWebUrl = rootView.findViewById(R.id.editWebUrl) as EditText
    private val webView = rootView.findViewById(R.id.webView) as WebView

    // Ayarlar Bileşenleri
    private val tabM3u = rootView.findViewById(R.id.tabM3u) as Button
    private val tabXtream = rootView.findViewById(R.id.tabXtream) as Button
    private val tabBrands = rootView.findViewById(R.id.tabBrands) as Button
    private val tabProfile = rootView.findViewById(R.id.tabProfile) as Button
    private val secM3u = rootView.findViewById(R.id.secM3u) as LinearLayout
    private val secXtream = rootView.findViewById(R.id.secXtream) as ScrollView
    private val secXtreamBox = rootView.findViewById(R.id.secXtreamBox) as LinearLayout
    private val secBrands = rootView.findViewById(R.id.secBrands) as ScrollView
    private val brandButtonsContainer = rootView.findViewById(R.id.brandButtonsContainer) as LinearLayout
    private val secProfile = rootView.findViewById(R.id.secProfile) as ScrollView
    private val secProfileBox = rootView.findViewById(R.id.secProfileBox) as LinearLayout
    private val txtProfileLabel = rootView.findViewById(R.id.txtProfileLabel) as TextView
    private val editProfileEmail = rootView.findViewById(R.id.editProfileEmail) as EditText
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
    private var galleryPlayer: ExoPlayer? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    private val playlists = mutableListOf<PlaylistItem>()
    private val favoriteChannels = mutableListOf<ChannelItem>()
    private val allChannels = mutableListOf<ChannelItem>()
    private val filteredChannels = mutableListOf<ChannelItem>()
    private val galleryFiles = mutableListOf<MediaFileItem>()
    private val appTiles = mutableListOf<AppTile>()

    private var currentPlayingChannel: ChannelItem? = null
    private var currentChannelIndex = -1
    private var currentPlaylistIndex = 0
    private var currentGalleryType = "video"
    private var currentSettingsTab = 0
    private var activeNavBtn: Button = navTv
    private var isFullscreen = false
    private var isNightMode = false
    private var currentBrandId = "default"
    private var currentOrientMode = "auto"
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

    // Aktif E-Posta Profiline Özel SharedPreferences
    private fun getGlobalPrefs(): SharedPreferences =
        context.getSharedPreferences("AracMedyaGlobal", Context.MODE_PRIVATE)

    private fun getActiveEmail(): String =
        getGlobalPrefs().getString("active_email", "varsayilan") ?: "varsayilan"

    private fun getProfilePrefs(): SharedPreferences {
        val safeKey = getActiveEmail().lowercase(Locale.getDefault()).replace(Regex("[^a-z0-9]"), "_")
        return context.getSharedPreferences("AracMedya_Profil_$safeKey", Context.MODE_PRIVATE)
    }

    private fun currentBrand(): BrandTheme =
        brandThemes.firstOrNull { it.id == currentBrandId } ?: brandThemes[0]

    fun setup() {
        mainHandler.post(clockRunnable)
        loadProfileState()

        // WebView Ayarları
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.settings.userAgentString = webView.settings.userAgentString
            .replace("; wv", "")
            .replace("Version/4.0 ", "")
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        // Yön Değiştirme Butonu (Oto -> Yatay -> Dikey)
        btnOrientHome.setOnClickListener {
            currentOrientMode = when (currentOrientMode) {
                "auto" -> "landscape"
                "landscape" -> "portrait"
                else -> "auto"
            }
            getProfilePrefs().edit().putString("orient_mode", currentOrientMode).apply()
            updateOrientButton()
            (context as? PhoneMainActivity)?.applyOrientationMode(currentOrientMode)
        }

        btnThemeHome.setOnClickListener { toggleNightMode() }
        navTheme.setOnClickListener { toggleNightMode() }

        btnToggleEditOrder.setOnClickListener {
            isEditOrderMode = !isEditOrderMode
            selectedSwapIndex = -1
            updateEditModeUi()
            renderHomeGrid()
        }

        // Sol Menü
        navHome.setOnClickListener { showHomeGrid() }
        navTv.setOnClickListener { openAppById("tv") }
        navYoutube.setOnClickListener { openAppById("youtube") }
        navGallery.setOnClickListener { openAppById("gallery") }
        navMirror.setOnClickListener { openAppById("mirror") }
        navChrome.setOnClickListener { openAppById("chrome") }
        navKokpit.setOnClickListener { openAppById("kokpit") }
        navSettings.setOnClickListener { openAppById("settings") }

        // TV Kontrolleri
        (rootView.findViewById(R.id.btnQuickAddIptv) as Button).setOnClickListener { openAppById("settings") }
        btnResizeMode.setOnClickListener {
            resizeModeState = (resizeModeState + 1) % 3
            when (resizeModeState) {
                0 -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; btnResizeMode.text = "📐 Sığdır" }
                1 -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL; btnResizeMode.text = "📐 Doldur" }
                else -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM; btnResizeMode.text = "📐 Yakın" }
            }
        }
        btnFullscreen.setOnClickListener { toggleFullscreen(true) }
        btnExitFullscreen.setOnClickListener { toggleFullscreen(false) }

        btnFavCurrent.setOnClickListener {
            currentPlayingChannel?.let { toggleFavorite(it) }
                ?: Toast.makeText(context, "Önce bir kanal seçin.", Toast.LENGTH_SHORT).show()
        }
        btnPrevChannel.setOnClickListener {
            if (filteredChannels.isNotEmpty()) {
                val prev = if (currentChannelIndex > 0) currentChannelIndex - 1 else filteredChannels.size - 1
                playChannelAt(prev)
            }
        }
        btnNextChannel.setOnClickListener {
            if (filteredChannels.isNotEmpty()) {
                playChannelAt((currentChannelIndex + 1) % filteredChannels.size)
            }
        }
        editChannelSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterChannels(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        listIptvChannels.setOnItemClickListener { _, _, pos, _ -> playChannelAt(pos) }

        // Galeri Kontrolleri
        btnGalVideos.setOnClickListener { currentGalleryType = "video"; reloadGallery() }
        btnGalAudio.setOnClickListener { currentGalleryType = "audio"; reloadGallery() }
        btnGalImages.setOnClickListener { currentGalleryType = "image"; reloadGallery() }
        btnGalRefresh.setOnClickListener {
            (context as? PhoneMainActivity)?.requestMediaPermissions()
            reloadGallery()
        }
        listGalleryItems.setOnItemClickListener { _, _, pos, _ ->
            if (pos in galleryFiles.indices) playGalleryItem(galleryFiles[pos])
        }

        // Ekran Yansıtma Kontrolleri
        btnStartMirror.setOnClickListener {
            val act = context as? PhoneMainActivity
            if (act != null) {
                act.requestScreenMirrorStart()
            } else {
                Toast.makeText(context, "Yansıtmayı önce telefondaki uygulamadan başlatın.", Toast.LENGTH_LONG).show()
            }
        }
        btnStopMirror.setOnClickListener {
            ScreenMirrorManager.stopAll()
            refreshMirrorUi()
            Toast.makeText(context, "Ekran yansıtma durduruldu.", Toast.LENGTH_SHORT).show()
        }
        mirrorSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                if (ScreenMirrorManager.isRunning()) {
                    ScreenMirrorManager.attachSurface(
                        holder.surface,
                        mirrorSurfaceView.width,
                        mirrorSurfaceView.height,
                        context.resources.displayMetrics.densityDpi
                    )
                }
            }
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                if (ScreenMirrorManager.isRunning()) {
                    ScreenMirrorManager.attachSurface(holder.surface, width, height, context.resources.displayMetrics.densityDpi)
                }
            }
            override fun surfaceDestroyed(holder: SurfaceHolder) {
                ScreenMirrorManager.detachSurface()
            }
        })

        // Web Kontrolleri
        btnWebBack.setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        (rootView.findViewById(R.id.btnWebGo) as Button).setOnClickListener {
            val q = editWebUrl.text.toString().trim()
            if (q.isNotEmpty()) {
                val target = if (q.contains(".") && !q.contains(" ")) {
                    if (q.startsWith("http")) q else "https://$q"
                } else {
                    "https://www.google.com/search?q=${Uri.encode(q)}"
                }
                webView.loadUrl(target)
            }
        }

        // Ayarlar Sekmeleri
        tabM3u.setOnClickListener { showSettingsTab(0) }
        tabXtream.setOnClickListener { showSettingsTab(1) }
        tabBrands.setOnClickListener { showSettingsTab(2) }
        tabProfile.setOnClickListener { showSettingsTab(3) }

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
            }
        }

        (rootView.findViewById(R.id.btnAddXtream) as Button).setOnClickListener {
            val name = editXtreamName.text.toString().trim().ifEmpty { "Xtream IPTV" }
            var server = editXtreamServer.text.toString().trim()
            val user = editXtreamUser.text.toString().trim()
            val pass = editXtreamPass.text.toString().trim()
            if (server.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(context, "Tüm alanları doldurun.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!server.startsWith("http")) server = "http://$server"
            server = server.trimEnd('/')
            val url = "$server/get.php?username=${Uri.encode(user)}&password=${Uri.encode(pass)}&type=m3u_plus&output=m3u8"
            playlists.add(PlaylistItem("🔑 $name", url))
            savePlaylists()
            refreshSettingsPlaylistList()
            editXtreamName.text.clear(); editXtreamServer.text.clear(); editXtreamUser.text.clear(); editXtreamPass.text.clear()
            Toast.makeText(context, "$name eklendi!", Toast.LENGTH_SHORT).show()
        }

        listSettingsPlaylists.setOnItemClickListener { _, _, pos, _ ->
            if (pos in playlists.indices) {
                val rem = playlists.removeAt(pos)
                savePlaylists()
                refreshSettingsPlaylistList()
                Toast.makeText(context, "${rem.name} silindi.", Toast.LENGTH_SHORT).show()
            }
        }

        // Kişisel Profil E-Posta Değiştirme
        (rootView.findViewById(R.id.btnSaveProfile) as Button).setOnClickListener {
            val mail = editProfileEmail.text.toString().trim()
            if (mail.isNotEmpty()) {
                getGlobalPrefs().edit().putString("active_email", mail).apply()
                loadProfileState()
                applyTheme()
                Toast.makeText(context, "$mail profili aktif edildi!", Toast.LENGTH_SHORT).show()
            }
        }

        (rootView.findViewById(R.id.btnGoogleSignIn) as Button).setOnClickListener {
            highlightNav(navChrome)
            openWeb("https://accounts.google.com/ServiceLogin", true)
        }

        (rootView.findViewById(R.id.btnSaveKokpit) as Button).setOnClickListener {
            val url = editKokpitUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                getProfilePrefs().edit().putString("kokpit_url", url).apply()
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

        applyTheme()
        showHomeGrid()
    }

    private fun loadProfileState() {
        val p = getProfilePrefs()
        isNightMode = p.getBoolean("is_night_mode", false)
        currentBrandId = p.getString("brand_id", "default") ?: "default"
        currentOrientMode = p.getString("orient_mode", "auto") ?: "auto"
        (context as? PhoneMainActivity)?.applyOrientationMode(currentOrientMode)
        loadPlaylists()
        loadFavorites()
        loadAppTilesOrder()
    }

    fun onOrientationChanged() {
        if (panelHomeGrid.visibility == View.VISIBLE) renderHomeGrid()
    }

    private fun updateOrientButton() {
        btnOrientHome.text = when (currentOrientMode) {
            "landscape" -> "📱 Yatay"
            "portrait" -> "📱 Dikey"
            else -> "🔄 Oto"
        }
    }

    // =========================================================
    // TEMA & MARKA YÖNETİMİ
    // =========================================================
    private fun cardBgRes(): Int = if (isNightMode) R.drawable.btn_3d_card_night else R.drawable.btn_3d_card
    private fun primaryTextColor(): Int = if (isNightMode) 0xFFF8FAFC.toInt() else 0xFF0F172A.toInt()
    private fun secondaryTextColor(): Int = if (isNightMode) 0xFFCBD5E1.toInt() else 0xFF64748B.toInt()
    private fun surfaceBgColor(): Int = if (isNightMode) 0xFF1E293B.toInt() else 0xFFFFFFFF.toInt()
    private fun inputBgColor(): Int = if (isNightMode) 0xFF0F172A.toInt() else 0xFFF8FAFC.toInt()

    private fun toggleNightMode() {
        isNightMode = !isNightMode
        getProfilePrefs().edit().putBoolean("is_night_mode", isNightMode).apply()
        applyTheme()
    }

    private fun applyTheme() {
        val brand = currentBrand()
        val bgMain = if (isNightMode) brand.nightBg else brand.dayBg
        val sidebarBg = if (isNightMode) 0xFF111827.toInt() else 0xFFFFFFFF.toInt()
        val dividerBg = if (isNightMode) 0xFF1E293B.toInt() else 0xFFE2E8F0.toInt()
        val cardRes = cardBgRes()
        val textPri = primaryTextColor()
        val textSec = secondaryTextColor()

        rootKokpitFrame.setBackgroundColor(bgMain)
        homeTopBar.setBackgroundResource(cardRes)
        txtHomeClock.setTextColor(textPri)
        txtHomeTitle.text = "${brand.name} • ${getActiveEmail()}"
        txtHomeTitle.setTextColor(brand.accent)

        updateOrientButton()
        btnOrientHome.setBackgroundResource(cardRes)
        btnOrientHome.setTextColor(textPri)

        btnThemeHome.text = if (isNightMode) "☀ Gündüz" else "🌙 Gece"
        btnThemeHome.setBackgroundResource(cardRes)
        btnThemeHome.setTextColor(textPri)

        navTheme.text = if (isNightMode) "☀\nGündüz" else "🌙\nGece"
        navTheme.setBackgroundResource(cardRes)
        navTheme.setTextColor(textPri)

        updateEditModeUi()

        sidebarContainer.setBackgroundColor(sidebarBg)
        sidebarDivider.setBackgroundColor(dividerBg)
        txtClock.setTextColor(textPri)
        highlightNav(activeNavBtn)

        txtTvTitle.setTextColor(textPri)
        btnResizeMode.setBackgroundResource(cardRes); btnResizeMode.setTextColor(textPri)
        editChannelSearch.setBackgroundResource(cardRes); editChannelSearch.setTextColor(textPri); editChannelSearch.setHintTextColor(textSec)
        playerBottomBar.setBackgroundResource(cardRes); txtNowPlaying.setTextColor(textPri)
        btnFavCurrent.setBackgroundResource(cardRes)
        btnPrevChannel.setBackgroundResource(cardRes); btnPrevChannel.setTextColor(textPri)
        btnNextChannel.setBackgroundResource(cardRes); btnNextChannel.setTextColor(textPri)
        updateCurrentFavButton()

        txtMirrorStatus.setTextColor(textPri)

        browserBar.setBackgroundColor(dividerBg)
        btnWebBack.setBackgroundResource(cardRes); btnWebBack.setTextColor(textPri)
        editWebUrl.setBackgroundColor(surfaceBgColor()); editWebUrl.setTextColor(textPri); editWebUrl.setHintTextColor(textSec)

        secXtreamBox.setBackgroundColor(surfaceBgColor())
        secProfileBox.setBackgroundColor(surfaceBgColor())
        txtProfileLabel.setTextColor(textPri)
        txtKokpitLabel.setTextColor(textPri)
        btnResetDefaults.setBackgroundResource(cardRes); btnResetDefaults.setTextColor(textPri)
        listSettingsPlaylists.setBackgroundColor(surfaceBgColor())

        val inputs = listOf(editM3uName, editM3uUrl, editXtreamName, editXtreamServer, editXtreamUser, editXtreamPass, editProfileEmail, editKokpitUrl)
        for (inp in inputs) {
            inp.setBackgroundColor(inputBgColor())
            inp.setTextColor(textPri)
            inp.setHintTextColor(textSec)
        }

        buildBrandButtons()
        showSettingsTab(currentSettingsTab)
        renderHomeGrid()
        buildPlaylistChips()
        filterChannels(editChannelSearch.text.toString())
        refreshSettingsPlaylistList()
    }

    private fun buildBrandButtons() {
        brandButtonsContainer.removeAllViews()
        for (b in brandThemes) {
            val btn = Button(context)
            btn.text = if (b.id == currentBrandId) "✓ ${b.name} (Aktif)" else "🚘 ${b.name}"
            btn.isAllCaps = false
            btn.textSize = 14f
            if (b.id == currentBrandId) {
                btn.setBackgroundResource(R.drawable.btn_3d_amber)
                btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.setBackgroundResource(cardBgRes())
                btn.setTextColor(primaryTextColor())
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, (48 * context.resources.displayMetrics.density).toInt())
            lp.setMargins(0, 0, 0, (8 * context.resources.displayMetrics.density).toInt())
            btn.layoutParams = lp
            btn.setOnClickListener {
                currentBrandId = b.id
                getProfilePrefs().edit().putString("brand_id", b.id).apply()
                applyTheme()
                Toast.makeText(context, "${b.name} teması uygulandı!", Toast.LENGTH_SHORT).show()
            }
            brandButtonsContainer.addView(btn)
        }
    }

    // =========================================================
    // VELOCE TARZI 3D KART IZGARASI
    // =========================================================
    private fun loadAppTilesOrder() {
        val defaultMap = mapOf(
            "tv" to AppTile("tv", "📺", "Canlı TV", "Xtream & M3U Kanallar", 0xFFF59E0B.toInt()),
            "youtube" to AppTile("youtube", "▶", "YouTube", "Canlı arama & video", 0xFFEF4444.toInt()),
            "gallery" to AppTile("gallery", "📁", "Galeri", "Resim • Video • Müzik", 0xFFF59E0B.toInt()),
            "mirror" to AppTile("mirror", "📲", "Ekran Yansıtma", "Telefonu araca yansıt", 0xFF8B5CF6.toInt()),
            "chrome" to AppTile("chrome", "🌐", "Chrome", "Google & Web Tarayıcı", 0xFF0284C7.toInt()),
            "kokpit" to AppTile("kokpit", "🚗", "Özel Kokpit", "AI Studio Web Kokpit", 0xFF10B981.toInt()),
            "settings" to AppTile("settings", "⚙", "Ayarlar", "Tema, Profil & Listeler", 0xFFEC4899.toInt())
        )
        val savedOrder = getProfilePrefs().getString("home_grid_order", "tv,youtube,gallery,mirror,chrome,kokpit,settings")!!
        val ids = savedOrder.split(",").filter { defaultMap.containsKey(it) }.toMutableList()
        for (key in defaultMap.keys) if (!ids.contains(key)) ids.add(key)
        appTiles.clear()
        for (id in ids) appTiles.add(defaultMap[id]!!)
    }

    private fun saveAppTilesOrder() {
        getProfilePrefs().edit().putString("home_grid_order", appTiles.joinToString(",") { it.id }).apply()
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
        val isPortrait = context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        val columns = if (isPortrait) 2 else 3
        val rows = (appTiles.size + columns - 1) / columns
        val density = context.resources.displayMetrics.density
        val cardHeight = ((if (isPortrait) 152 else 138) * density).toInt()
        val marginPx = (6 * density).toInt()

        for (r in 0 until rows) {
            val rowLayout = LinearLayout(context)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            val rowParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, cardHeight)
            rowParams.setMargins(0, 0, 0, marginPx * 2)
            rowLayout.layoutParams = rowParams

            for (c in 0 until columns) {
                val index = r * columns + c
                if (index < appTiles.size) {
                    val tile = appTiles[index]
                    val cardView = LayoutInflater.from(context).inflate(R.layout.item_home_tile, rowLayout, false)
                    val tileRoot = cardView.findViewById(R.id.tileRoot) as LinearLayout
                    val tileIcon = cardView.findViewById(R.id.tileIcon) as TextView
                    val tileTitle = cardView.findViewById(R.id.tileTitle) as TextView
                    val tileArrow = cardView.findViewById(R.id.tileArrow) as TextView
                    val tileSubtitle = cardView.findViewById(R.id.tileSubtitle) as TextView
                    val tileAccentBar = cardView.findViewById(R.id.tileAccentBar) as View

                    tileIcon.text = tile.icon
                    tileIcon.setBackgroundResource(cardBgRes())
                    tileTitle.text = tile.title
                    tileTitle.setTextColor(primaryTextColor())
                    tileArrow.setTextColor(secondaryTextColor())
                    tileSubtitle.text = tile.subtitle
                    tileSubtitle.setTextColor(secondaryTextColor())
                    tileAccentBar.setBackgroundColor(if (currentBrandId != "default") currentBrand().accent else tile.accentColor)

                    if (isEditOrderMode && index == selectedSwapIndex) {
                        tileRoot.setBackgroundResource(R.drawable.btn_3d_amber)
                        tileTitle.setTextColor(0xFFFFFFFF.toInt())
                        tileSubtitle.setTextColor(0xFFFFFFFF.toInt())
                    } else {
                        tileRoot.setBackgroundResource(cardBgRes())
                    }

                    val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    lp.setMargins(marginPx, 0, marginPx, 0)
                    cardView.layoutParams = lp

                    cardView.setOnClickListener {
                        if (isEditOrderMode) {
                            if (selectedSwapIndex == -1) {
                                selectedSwapIndex = index; renderHomeGrid()
                            } else if (selectedSwapIndex == index) {
                                selectedSwapIndex = -1; renderHomeGrid()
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

                    cardView.setOnLongClickListener {
                        if (!isEditOrderMode) {
                            isEditOrderMode = true
                            selectedSwapIndex = index
                            updateEditModeUi()
                            renderHomeGrid()
                        }
                        true
                    }
                    rowLayout.addView(cardView)
                } else {
                    val spacer = View(context)
                    spacer.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
                    rowLayout.addView(spacer)
                }
            }
            homeGridContainer.addView(rowLayout)
        }
    }

    private fun hideAllWorkspacePanels() {
        toggleFullscreen(false)
        exoPlayer?.pause()
        galleryPlayer?.pause()
        panelTv.visibility = View.GONE
        panelGallery.visibility = View.GONE
        panelMirror.visibility = View.GONE
        panelWeb.visibility = View.GONE
        panelSettings.visibility = View.GONE
    }

    private fun showHomeGrid() {
        hideAllWorkspacePanels()
        panelWorkspace.visibility = View.GONE
        panelHomeGrid.visibility = View.VISIBLE
        renderHomeGrid()
    }

    private fun openAppById(id: String) {
        panelHomeGrid.visibility = View.GONE
        panelWorkspace.visibility = View.VISIBLE
        when (id) {
            "tv" -> { highlightNav(navTv); showTvPanel() }
            "youtube" -> { highlightNav(navYoutube); openWeb("https://m.youtube.com", false) }
            "gallery" -> { highlightNav(navGallery); showGalleryPanel() }
            "mirror" -> { highlightNav(navMirror); showMirrorPanel() }
            "chrome" -> { highlightNav(navChrome); openWeb("https://www.google.com", true) }
            "kokpit" -> {
                highlightNav(navKokpit)
                val url = getProfilePrefs().getString("kokpit_url", "https://veloce-auto.ai.studio") ?: "https://veloce-auto.ai.studio"
                openWeb(url, false)
            }
            "settings" -> { highlightNav(navSettings); showSettingsPanel(0) }
        }
    }

    private fun highlightNav(activeBtn: Button) {
        activeNavBtn = activeBtn
        val allNavs = listOf(navTv, navYoutube, navGallery, navMirror, navChrome, navKokpit, navSettings)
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

    // =========================================================
    // GALERİ (VİDEO, MÜZİK, RESİM)
    // =========================================================
    private fun showGalleryPanel() {
        hideAllWorkspacePanels()
        panelGallery.visibility = View.VISIBLE
        reloadGallery()
    }

    fun reloadGallery() {
        galleryFiles.clear()
        val uri = when (currentGalleryType) {
            "audio" -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            "image" -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            else -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val projection = arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME)
        try {
            context.contentResolver.query(uri, projection, null, null, "${MediaStore.MediaColumns.DATE_ADDED} DESC")?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                var count = 0
                while (cursor.moveToNext() && count < 100) {
                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol) ?: "Medya"
                    val contentUri = ContentUris.withAppendedId(uri, id)
                    galleryFiles.add(MediaFileItem(name, contentUri, currentGalleryType))
                    count++
                }
            }
        } catch (_: Exception) {}

        val galBtns = listOf(btnGalVideos to "video", btnGalAudio to "audio", btnGalImages to "image")
        for ((b, t) in galBtns) {
            if (t == currentGalleryType) {
                b.setBackgroundResource(R.drawable.btn_3d_dark); b.setTextColor(0xFFFFFFFF.toInt())
            } else {
                b.setBackgroundResource(cardBgRes()); b.setTextColor(primaryTextColor())
            }
        }

        val labels = if (galleryFiles.isEmpty()) listOf("Dosya yok veya İzin gerekli") else galleryFiles.map { it.title }
        listGalleryItems.adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, labels) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(primaryTextColor())
                v.setBackgroundResource(if (isNightMode) R.drawable.bg_channel_item_night else R.drawable.bg_channel_item)
                return v
            }
        }
    }

    private fun playGalleryItem(item: MediaFileItem) {
        if (item.type == "image") {
            galleryPlayer?.pause()
            galleryPlayerView.visibility = View.GONE
            galleryImageView.visibility = View.VISIBLE
            galleryImageView.setImageURI(item.uri)
        } else {
            galleryImageView.visibility = View.GONE
            galleryPlayerView.visibility = View.VISIBLE
            if (galleryPlayer == null) {
                galleryPlayer = ExoPlayer.Builder(context).build()
                galleryPlayerView.player = galleryPlayer
            }
            galleryPlayer?.setMediaItem(MediaItem.fromUri(item.uri))
            galleryPlayer?.prepare()
            galleryPlayer?.play()
        }
    }

    // =========================================================
    // EKRAN YANSITMA
    // =========================================================
    private fun showMirrorPanel() {
        hideAllWorkspacePanels()
        panelMirror.visibility = View.VISIBLE
        refreshMirrorUi()
    }

    fun refreshMirrorUi() {
        if (ScreenMirrorManager.isRunning()) {
            txtMirrorStatus.text = "🟢 Ekran Yansıtma Aktif"
            if (mirrorSurfaceView.holder.surface.isValid) {
                ScreenMirrorManager.attachSurface(
                    mirrorSurfaceView.holder.surface,
                    mirrorSurfaceView.width,
                    mirrorSurfaceView.height,
                    context.resources.displayMetrics.densityDpi
                )
            }
        } else {
            txtMirrorStatus.text = "📲 Yansıtma Kapalı (Telefondan Başlatın)"
        }
    }

    // =========================================================
    // TV, FAVORİLER, WEB & AYARLAR
    // =========================================================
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
        if (full) playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
    }

    private fun showTvPanel() {
        hideAllWorkspacePanels()
        panelTv.visibility = View.VISIBLE
        buildPlaylistChips()
        if (allChannels.isEmpty() && playlists.isNotEmpty()) {
            currentPlaylistIndex = 0
            buildPlaylistChips()
            fetchM3uPlaylist(0)
        }
    }

    private fun openWeb(url: String, showBar: Boolean) {
        hideAllWorkspacePanels()
        panelWeb.visibility = View.VISIBLE
        browserBar.visibility = if (showBar) View.VISIBLE else View.GONE
        webView.loadUrl(url)
    }

    private fun showSettingsPanel(initialTab: Int) {
        hideAllWorkspacePanels()
        panelSettings.visibility = View.VISIBLE
        editProfileEmail.setText(if (getActiveEmail() == "varsayilan") "" else getActiveEmail())
        editKokpitUrl.setText(getProfilePrefs().getString("kokpit_url", "https://veloce-auto.ai.studio"))
        refreshSettingsPlaylistList()
        showSettingsTab(initialTab)
    }

    private fun showSettingsTab(index: Int) {
        currentSettingsTab = index
        secM3u.visibility = if (index == 0) View.VISIBLE else View.GONE
        secXtream.visibility = if (index == 1) View.VISIBLE else View.GONE
        secBrands.visibility = if (index == 2) View.VISIBLE else View.GONE
        secProfile.visibility = if (index == 3) View.VISIBLE else View.GONE

        val tabs = listOf(tabM3u, tabXtream, tabBrands, tabProfile)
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

    private fun loadFavorites() {
        val jsonStr = getProfilePrefs().getString("favorite_channels_json", null)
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
            val obj = JSONObject(); obj.put("name", ch.name); obj.put("url", ch.url); arr.put(obj)
        }
        getProfilePrefs().edit().putString("favorite_channels_json", arr.toString()).apply()
    }

    private fun isFavorite(url: String): Boolean = favoriteChannels.any { it.url == url }

    private fun toggleFavorite(channel: ChannelItem) {
        val idx = favoriteChannels.indexOfFirst { it.url == channel.url }
        if (idx != -1) {
            favoriteChannels.removeAt(idx)
            Toast.makeText(context, "${channel.name} favorilerden çıkarıldı.", Toast.LENGTH_SHORT).show()
        } else {
            favoriteChannels.add(0, channel)
            Toast.makeText(context, "⭐ ${channel.name} favorilere eklendi!", Toast.LENGTH_SHORT).show()
        }
        saveFavorites()
        updateCurrentFavButton()
        if (currentPlaylistIndex == -1) {
            allChannels.clear(); allChannels.addAll(favoriteChannels)
        }
        buildPlaylistChips()
        filterChannels(editChannelSearch.text.toString())
    }

    private fun updateCurrentFavButton() {
        val ch = currentPlayingChannel
        if (ch != null && isFavorite(ch.url)) {
            btnFavCurrent.text = "★"; btnFavCurrent.setTextColor(0xFFF59E0B.toInt())
        } else {
            btnFavCurrent.text = "☆"; btnFavCurrent.setTextColor(0xFF94A3B8.toInt())
        }
    }

    private fun addDefaultPlaylists() {
        playlists.add(PlaylistItem("1. Türk TV (Onur)", "https://onureroz.com/indirmeler/turk/index.m3u"))
        playlists.add(PlaylistItem("2. Türk TV (M3U)", "https://m3u.ch/pl/1d84259d4bf3a9832067b3c4be608cbe_6f37cddc89cc539132a35d2ac0248c89.m3u"))
        playlists.add(PlaylistItem("3. Türk TV (Antensiz)", "https://antensiztv.com.tr/turktv.m3u"))
    }

    private fun loadPlaylists() {
        val jsonStr = getProfilePrefs().getString("m3u_playlists_json", null)
        playlists.clear()
        if (jsonStr == null) {
            addDefaultPlaylists(); savePlaylists()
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
            val obj = JSONObject(); obj.put("name", item.name); obj.put("url", item.url); arr.put(obj)
        }
        getProfilePrefs().edit().putString("m3u_playlists_json", arr.toString()).apply()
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
        val favBtn = Button(context)
        favBtn.text = "⭐ Favoriler (${favoriteChannels.size})"
        favBtn.textSize = 11f; favBtn.isAllCaps = false; favBtn.setPadding(20, 0, 20, 0)
        val favLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT)
        favLp.setMargins(0, 0, 8, 0); favBtn.layoutParams = favLp
        if (currentPlaylistIndex == -1) {
            favBtn.setBackgroundResource(R.drawable.btn_3d_amber); favBtn.setTextColor(0xFFFFFFFF.toInt())
        } else {
            favBtn.setBackgroundResource(cardBgRes()); favBtn.setTextColor(primaryTextColor())
        }
        favBtn.setOnClickListener {
            currentPlaylistIndex = -1; buildPlaylistChips()
            allChannels.clear(); allChannels.addAll(favoriteChannels)
            filterChannels(editChannelSearch.text.toString())
        }
        playlistChipsContainer.addView(favBtn)

        for (i in playlists.indices) {
            val btn = Button(context)
            btn.text = playlists[i].name
            btn.textSize = 11f; btn.isAllCaps = false; btn.setPadding(20, 0, 20, 0)
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT)
            lp.setMargins(0, 0, 8, 0); btn.layoutParams = lp
            if (i == currentPlaylistIndex) {
                btn.setBackgroundResource(R.drawable.btn_3d_amber); btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.setBackgroundResource(cardBgRes()); btn.setTextColor(primaryTextColor())
            }
            btn.setOnClickListener {
                currentPlaylistIndex = i; buildPlaylistChips(); fetchM3uPlaylist(i)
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
                conn.connectTimeout = 10000; conn.readTimeout = 12000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                val reader = BufferedReader(InputStreamReader(conn.inputStream))
                var line: String?; var currentName = ""
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line!!.trim()
                    if (trimmed.startsWith("#EXTINF")) {
                        val c = trimmed.lastIndexOf(",")
                        currentName = if (c != -1 && c + 1 < trimmed.length) trimmed.substring(c + 1).trim() else "Kanal ${parsed.size + 1}"
                    } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                        parsed.add(ChannelItem(currentName.ifEmpty { "Kanal ${parsed.size + 1}" }, trimmed))
                        currentName = ""
                    }
                }
                reader.close()
            } catch (_: Exception) {
                mainHandler.post { txtNowPlaying.text = "⚠ Liste yüklenemedi" }
                return@Thread
            }
            mainHandler.post {
                allChannels.clear(); allChannels.addAll(parsed)
                filterChannels(editChannelSearch.text.toString())
                if (filteredChannels.isNotEmpty()) playChannelAt(0)
            }
        }.start()
    }

    private fun filterChannels(query: String) {
        filteredChannels.clear()
        val q = query.trim().lowercase(Locale.getDefault())
        for (ch in allChannels) if (q.isEmpty() || ch.name.lowercase(Locale.getDefault()).contains(q)) filteredChannels.add(ch)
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
                txtName.text = item.name; txtName.setTextColor(primaryTextColor())

                val fav = isFavorite(item.url)
                btnStar.text = if (fav) "★" else "☆"
                btnStar.setTextColor(if (fav) 0xFFF59E0B.toInt() else 0xFF94A3B8.toInt())
                btnStar.setOnClickListener { toggleFavorite(item) }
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
        exoPlayer?.release(); exoPlayer = null
        galleryPlayer?.release(); galleryPlayer = null
    }
}
