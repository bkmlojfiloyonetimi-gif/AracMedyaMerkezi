package com.arac.medyamerkezi

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebStorage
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
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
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
    data class ChannelItem(val name: String, val url: String, val sourceName: String = "Canlı TV")
    data class MediaFileItem(val title: String, val uri: Uri, val type: String)
    data class AppTile(val id: String, val title: String)

    private val isPhoneDevice: Boolean = context is PhoneMainActivity
    private val licenseManager = LicenseManager(context)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    // Kök & Ana Ekran
    private val rootKokpitFrame = rootView.findViewById(R.id.rootKokpitFrame) as FrameLayout
    private val panelHomeGrid = rootView.findViewById(R.id.panelHomeGrid) as LinearLayout
    private val homeTopBar = rootView.findViewById(R.id.homeTopBar) as LinearLayout
    private val txtHomeClock = rootView.findViewById(R.id.txtHomeClock) as TextView
    private val txtHomeTitle = rootView.findViewById(R.id.txtHomeTitle) as TextView
    private val txtHomeLicenseBadge = rootView.findViewById(R.id.txtHomeLicenseBadge) as TextView
    private val btnOrientHome = rootView.findViewById(R.id.btnOrientHome) as Button
    private val btnThemeHome = rootView.findViewById(R.id.btnThemeHome) as Button
    private val btnToggleEditOrder = rootView.findViewById(R.id.btnToggleEditOrder) as Button
    private val txtEditHint = rootView.findViewById(R.id.txtEditHint) as TextView
    private val homeGridContainer = rootView.findViewById(R.id.homeGridContainer) as LinearLayout

    // Çalışma Alanı & Temiz Üst Bar
    private val panelWorkspace = rootView.findViewById(R.id.panelWorkspace) as LinearLayout
    private val workspaceTopBar = rootView.findViewById(R.id.workspaceTopBar) as LinearLayout
    private val topBarDivider = rootView.findViewById(R.id.topBarDivider) as View
    private val btnGlobalBack = rootView.findViewById(R.id.btnGlobalBack) as Button
    private val btnGlobalHome = rootView.findViewById(R.id.btnGlobalHome) as Button
    private val txtWorkspaceTitle = rootView.findViewById(R.id.txtWorkspaceTitle) as TextView
    private val btnWebCredentials = rootView.findViewById(R.id.btnWebCredentials) as Button
    private val btnGlobalKeyboard = rootView.findViewById(R.id.btnGlobalKeyboard) as Button

    // Sol Menü
    private val sidebarContainer = rootView.findViewById(R.id.sidebarContainer) as LinearLayout
    private val sidebarDivider = rootView.findViewById(R.id.sidebarDivider) as View
    private val txtClock = rootView.findViewById(R.id.txtClock) as TextView
    private val navYoutube = rootView.findViewById(R.id.navYoutube) as Button
    private val navYtKids = rootView.findViewById(R.id.navYtKids) as Button
    private val navTv = rootView.findViewById(R.id.navTv) as Button
    private val navNetflix = rootView.findViewById(R.id.navNetflix) as Button
    private val navBein = rootView.findViewById(R.id.navBein) as Button
    private val navChrome = rootView.findViewById(R.id.navChrome) as Button
    private val navGallery = rootView.findViewById(R.id.navGallery) as Button
    private val navMirror = rootView.findViewById(R.id.navMirror) as Button
    private val navKokpit = rootView.findViewById(R.id.navKokpit) as Button
    private val navSettings = rootView.findViewById(R.id.navSettings) as Button

    // Alt Paneller
    private val panelTv = rootView.findViewById(R.id.panelTv) as LinearLayout
    private val panelGallery = rootView.findViewById(R.id.panelGallery) as LinearLayout
    private val panelMirror = rootView.findViewById(R.id.panelMirror) as LinearLayout
    private val panelWeb = rootView.findViewById(R.id.panelWeb) as LinearLayout
    private val panelSettings = rootView.findViewById(R.id.panelSettings) as LinearLayout

    // TV Bileşenleri
    private val tvPlayerColumn = rootView.findViewById(R.id.tvPlayerColumn) as LinearLayout
    private val tvTopBar = rootView.findViewById(R.id.tvTopBar) as LinearLayout
    private val txtNowPlaying = rootView.findViewById(R.id.txtNowPlaying) as TextView
    private val btnFavCurrent = rootView.findViewById(R.id.btnFavCurrent) as Button
    private val btnResizeMode = rootView.findViewById(R.id.btnResizeMode) as Button
    private val btnQuickAddIptv = rootView.findViewById(R.id.btnQuickAddIptv) as Button
    private val playerView = rootView.findViewById(R.id.playerView) as PlayerView
    private val tvZappingOverlay = rootView.findViewById(R.id.tvZappingOverlay) as LinearLayout
    private val txtZappingChannel = rootView.findViewById(R.id.txtZappingChannel) as TextView
    private val btnExitFullscreen = rootView.findViewById(R.id.btnExitFullscreen) as Button
    private val playerBottomBar = rootView.findViewById(R.id.playerBottomBar) as LinearLayout
    private val btnPrevChannel = rootView.findViewById(R.id.btnPrevChannel) as Button
    private val btnPlayPauseTv = rootView.findViewById(R.id.btnPlayPauseTv) as Button
    private val btnNextChannel = rootView.findViewById(R.id.btnNextChannel) as Button
    private val btnTvMute = rootView.findViewById(R.id.btnTvMute) as Button
    private val btnTvVolDown = rootView.findViewById(R.id.btnTvVolDown) as Button
    private val seekTvVolume = rootView.findViewById(R.id.seekTvVolume) as SeekBar
    private val btnTvVolUp = rootView.findViewById(R.id.btnTvVolUp) as Button
    private val txtTvVolPercent = rootView.findViewById(R.id.txtTvVolPercent) as TextView
    private val btnFullscreen = rootView.findViewById(R.id.btnFullscreen) as Button
    private val channelListPanel = rootView.findViewById(R.id.channelListPanel) as LinearLayout
    private val editChannelSearch = rootView.findViewById(R.id.editChannelSearch) as EditText
    private val btnSearchKb = rootView.findViewById(R.id.btnSearchKb) as Button
    private val playlistScroll = rootView.findViewById(R.id.playlistScroll) as HorizontalScrollView
    private val playlistChipsContainer = rootView.findViewById(R.id.playlistChipsContainer) as LinearLayout
    private val listIptvChannels = rootView.findViewById(R.id.listIptvChannels) as ListView

    // Galeri Bileşenleri
    private val btnGalVideos = rootView.findViewById(R.id.btnGalVideos) as Button
    private val btnGalAudio = rootView.findViewById(R.id.btnGalAudio) as Button
    private val btnGalImages = rootView.findViewById(R.id.btnGalImages) as Button
    private val btnGalRefresh = rootView.findViewById(R.id.btnGalRefresh) as Button
    private val listGalleryItems = rootView.findViewById(R.id.listGalleryItems) as ListView
    private val galleryPlayerView = rootView.findViewById(R.id.galleryPlayerView) as PlayerView
    private val galleryImageView = rootView.findViewById(R.id.galleryImageView) as ImageView

    // Ekran Yansıtma Bileşenleri
    private val txtMirrorStatus = rootView.findViewById(R.id.txtMirrorStatus) as TextView
    private val btnStartMirror = rootView.findViewById(R.id.btnStartMirror) as Button
    private val btnStopMirror = rootView.findViewById(R.id.btnStopMirror) as Button
    private val mirrorSurfaceView = rootView.findViewById(R.id.mirrorSurfaceView) as SurfaceView
    private val mirrorPhoneInfoCard = rootView.findViewById(R.id.mirrorPhoneInfoCard) as LinearLayout
    private val txtMirrorPhoneMsg = rootView.findViewById(R.id.txtMirrorPhoneMsg) as TextView

    // Web & Alt Ses Barı Bileşenleri
    private val browserBar = rootView.findViewById(R.id.browserBar) as LinearLayout
    private val btnWebBack = rootView.findViewById(R.id.btnWebBack) as Button
    private val btnWebReload = rootView.findViewById(R.id.btnWebReload) as Button
    private val editWebUrl = rootView.findViewById(R.id.editWebUrl) as EditText
    private val btnWebKb = rootView.findViewById(R.id.btnWebKb) as Button
    private val btnWebGo = rootView.findViewById(R.id.btnWebGo) as Button
    private val webView = rootView.findViewById(R.id.webView) as WebView
    private val webBottomMediaBar = rootView.findViewById(R.id.webBottomMediaBar) as LinearLayout
    private val btnWebMute = rootView.findViewById(R.id.btnWebMute) as Button
    private val btnWebVolDown = rootView.findViewById(R.id.btnWebVolDown) as Button
    private val seekWebVolume = rootView.findViewById(R.id.seekWebVolume) as SeekBar
    private val btnWebVolUp = rootView.findViewById(R.id.btnWebVolUp) as Button
    private val txtWebVolPercent = rootView.findViewById(R.id.txtWebVolPercent) as TextView
    private val fullscreenWebContainer = rootView.findViewById(R.id.fullscreenWebContainer) as FrameLayout

    // Ayarlar Bileşenleri
    private val tabM3u = rootView.findViewById(R.id.tabM3u) as Button
    private val tabXtream = rootView.findViewById(R.id.tabXtream) as Button
    private val tabThemes = rootView.findViewById(R.id.tabThemes) as Button
    private val tabLicense = rootView.findViewById(R.id.tabLicense) as Button
    private val tabGeneral = rootView.findViewById(R.id.tabGeneral) as Button
    private val secM3u = rootView.findViewById(R.id.secM3u) as LinearLayout
    private val editM3uName = rootView.findViewById(R.id.editM3uName) as EditText
    private val editM3uUrl = rootView.findViewById(R.id.editM3uUrl) as EditText
    private val btnAddM3u = rootView.findViewById(R.id.btnAddM3u) as Button
    private val settingsPlaylistsContainer = rootView.findViewById(R.id.settingsPlaylistsContainer) as LinearLayout
    private val secXtream = rootView.findViewById(R.id.secXtream) as ScrollView
    private val secXtreamBox = rootView.findViewById(R.id.secXtreamBox) as LinearLayout
    private val editXtreamName = rootView.findViewById(R.id.editXtreamName) as EditText
    private val editXtreamServer = rootView.findViewById(R.id.editXtreamServer) as EditText
    private val editXtreamUser = rootView.findViewById(R.id.editXtreamUser) as EditText
    private val editXtreamPass = rootView.findViewById(R.id.editXtreamPass) as EditText
    private val btnAddXtream = rootView.findViewById(R.id.btnAddXtream) as Button
    private val secThemes = rootView.findViewById(R.id.secThemes) as ScrollView
    private val themeButtonsContainer = rootView.findViewById(R.id.themeButtonsContainer) as LinearLayout

    // Lisans & Yönetici
    private val secLicense = rootView.findViewById(R.id.secLicense) as ScrollView
    private val licStatusCard = rootView.findViewById(R.id.licStatusCard) as LinearLayout
    private val txtLicStatusTitle = rootView.findViewById(R.id.txtLicStatusTitle) as TextView
    private val txtLicDeviceId = rootView.findViewById(R.id.txtLicDeviceId) as TextView
    private val txtLicCountdown = rootView.findViewById(R.id.txtLicCountdown) as TextView
    private val editLicenseKey = rootView.findViewById(R.id.editLicenseKey) as EditText
    private val btnLicKb = rootView.findViewById(R.id.btnLicKb) as Button
    private val btnActivateLicense = rootView.findViewById(R.id.btnActivateLicense) as Button
    private val accountCard = rootView.findViewById(R.id.accountCard) as LinearLayout
    private val txtAccountEmail = rootView.findViewById(R.id.txtAccountEmail) as TextView
    private val btnLogoutAccount = rootView.findViewById(R.id.btnLogoutAccount) as Button
    private val adminPanelBox = rootView.findViewById(R.id.adminPanelBox) as LinearLayout
    private val txtAdminHeader = rootView.findViewById(R.id.txtAdminHeader) as TextView
    private val btnPlanUnl = rootView.findViewById(R.id.btnPlanUnl) as Button
    private val btnPlanYr = rootView.findViewById(R.id.btnPlanYr) as Button
    private val btnPlanMo = rootView.findViewById(R.id.btnPlanMo) as Button
    private val editAdminTargetEmail = rootView.findViewById(R.id.editAdminTargetEmail) as EditText
    private val editAdminNote = rootView.findViewById(R.id.editAdminNote) as EditText
    private val btnAdminGenerateKey = rootView.findViewById(R.id.btnAdminGenerateKey) as Button
    private val adminKeysContainer = rootView.findViewById(R.id.adminKeysContainer) as LinearLayout

    // Genel Ayarlar
    private val secGeneral = rootView.findViewById(R.id.secGeneral) as ScrollView
    private val secGeneralBox = rootView.findViewById(R.id.secGeneralBox) as LinearLayout
    private val txtOrientLabel = rootView.findViewById(R.id.txtOrientLabel) as TextView
    private val btnSetOrientAuto = rootView.findViewById(R.id.btnSetOrientAuto) as Button
    private val btnSetOrientLand = rootView.findViewById(R.id.btnSetOrientLand) as Button
    private val btnSetOrientPort = rootView.findViewById(R.id.btnSetOrientPort) as Button
    private val btnGoogleSignIn = rootView.findViewById(R.id.btnGoogleSignIn) as Button
    private val adminKokpitConfigBox = rootView.findViewById(R.id.adminKokpitConfigBox) as LinearLayout
    private val txtKokpitLabel = rootView.findViewById(R.id.txtKokpitLabel) as TextView
    private val editKokpitUrl = rootView.findViewById(R.id.editKokpitUrl) as EditText
    private val btnSaveKokpit = rootView.findViewById(R.id.btnSaveKokpit) as Button
    private val btnResetDefaults = rootView.findViewById(R.id.btnResetDefaults) as Button

    // Giriş & Kilit Ekranı
    private val panelAuthGate = rootView.findViewById(R.id.panelAuthGate) as LinearLayout
    private val authCardBox = rootView.findViewById(R.id.authCardBox) as LinearLayout
    private val txtGateTitle = rootView.findViewById(R.id.txtGateTitle) as TextView
    private val txtGateSubtitle = rootView.findViewById(R.id.txtGateSubtitle) as TextView
    private val gateLoginSection = rootView.findViewById(R.id.gateLoginSection) as LinearLayout
    private val editGateEmail = rootView.findViewById(R.id.editGateEmail) as EditText
    private val btnGateEmailKb = rootView.findViewById(R.id.btnGateEmailKb) as Button
    private val btnGateContinue = rootView.findViewById(R.id.btnGateContinue) as Button
    private val gateLockSection = rootView.findViewById(R.id.gateLockSection) as LinearLayout
    private val txtGateDeviceId = rootView.findViewById(R.id.txtGateDeviceId) as TextView
    private val editGateLicKey = rootView.findViewById(R.id.editGateLicKey) as EditText
    private val btnGateLicKb = rootView.findViewById(R.id.btnGateLicKb) as Button
    private val btnGateActivate = rootView.findViewById(R.id.btnGateActivate) as Button
    private val btnGateSwitchEmail = rootView.findViewById(R.id.btnGateSwitchEmail) as Button

    // Klavye
    private val keyboardContainer = rootView.findViewById(R.id.keyboardContainer) as FrameLayout
    private lateinit var carKeyboard: CarKeyboardView

    // Oynatıcılar & Durum
    private var exoPlayer: ExoPlayer? = null
    private var galleryPlayer: ExoPlayer? = null
    private var customWebView: View? = null
    private var customWebCallback: WebChromeClient.CustomViewCallback? = null

    private val playlists = mutableListOf<PlaylistItem>()
    private val favoriteChannels = mutableListOf<ChannelItem>()
    private val allChannels = mutableListOf<ChannelItem>()
    private val filteredChannels = mutableListOf<ChannelItem>()
    private val galleryFiles = mutableListOf<MediaFileItem>()
    private val appTiles = mutableListOf<AppTile>()
    private val navHistory = mutableListOf<String>()

    private var currentAppId = "home"
    private var currentThemeId = "tvbox_dark"
    private var currentOrientMode = "auto"
    private var currentPlayingChannel: ChannelItem? = null
    private var currentChannelIndex = -1
    private var currentPlaylistIndex = -2 // -2: Tüm Listeler, -1: Sadece Favoriler, 0..n: Tek Liste
    private var currentGalleryType = "video"
    private var currentSettingsTab = 0
    private var selectedAdminPlan = "UNL1"
    private var activeNavBtn: Button = navTv
    private var isFullscreen = false
    private var isMuted = false
    private var lastNonZeroVol = 60
    private var resizeModeState = 0
    private var isEditOrderMode = false
    private var selectedSwapIndex = -1
    private var activeWebAppKey = "" // "netflix" veya "bein"

    private val tickerRunnable = object : Runnable {
        override fun run() {
            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            txtClock.text = timeStr
            txtHomeClock.text = timeStr
            updateLicenseIndicators()
            mainHandler.postDelayed(this, 1000)
        }
    }

    private fun currentPack(): ThemeEngine.ThemePack = ThemeEngine.byId(currentThemeId)

    private fun getGlobalPrefs(): SharedPreferences =
        context.getSharedPreferences("AracMedya_SecureGlobal", Context.MODE_PRIVATE)

    private fun getProfilePrefs(): SharedPreferences {
        val mail = licenseManager.getLoggedInEmail() ?: "varsayilan"
        val safeKey = mail.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "_")
        return context.getSharedPreferences("AracMedya_Profil_$safeKey", Context.MODE_PRIVATE)
    }

    fun setup() {
        carKeyboard = CarKeyboardView(context)
        keyboardContainer.removeAllViews()
        keyboardContainer.addView(carKeyboard)

        setupWebView()
        setupVolumeControls()
        setupListeners()
        setupMirrorSurface()

        loadProfileState()
        applyTheme()
        mainHandler.post(tickerRunnable)
        checkAuthAndStart(promptGoogleLoginIfNew = false)
    }

    // =========================================================
    // HESAP İZOLASYONU: ÇIKIŞTA & HESAP DEĞİŞİMİNDE TAM TEMİZLİK
    // =========================================================
    private fun wipeWebViewSessionCompletely() {
        try {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearCache(true)
            webView.clearHistory()
            webView.clearFormData()
            WebStorage.getInstance().deleteAllData()
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        } catch (_: Exception) {}
    }

    private fun performFullLogout() {
        stopAllBackgroundMedia()
        wipeWebViewSessionCompletely()
        licenseManager.logout()
        getGlobalPrefs().edit().remove("last_webview_email").apply()
        allChannels.clear()
        filteredChannels.clear()
        currentPlayingChannel = null
        editGateEmail.text.clear()
        showAuthGate(isLockMode = false)
        Toast.makeText(context, "Tüm hesap oturumlarından güvenle çıkış yapıldı.", Toast.LENGTH_SHORT).show()
    }

    private fun checkAuthAndStart(promptGoogleLoginIfNew: Boolean) {
        val email = licenseManager.getLoggedInEmail()
        if (email == null) {
            showAuthGate(isLockMode = false)
            return
        }

        // Farklı bir Gmail hesabı ile girildiyse eski hesabın WebView oturumunu anında sil
        val lastWebEmail = getGlobalPrefs().getString("last_webview_email", null)
        val accountChanged = lastWebEmail != null && !lastWebEmail.equals(email, ignoreCase = true)
        if (accountChanged) {
            wipeWebViewSessionCompletely()
        }
        getGlobalPrefs().edit().putString("last_webview_email", email).apply()

        val status = licenseManager.checkAccess(email)
        if (!status.isAllowed) {
            showAuthGate(isLockMode = true)
            return
        }

        panelAuthGate.visibility = View.GONE
        carKeyboard.hide()
        allChannels.clear()
        filteredChannels.clear()
        currentPlayingChannel = null
        loadProfileState()
        applyTheme()

        if (promptGoogleLoginIfNew && (accountChanged || lastWebEmail == null)) {
            openAppById("chrome")
            webView.loadUrl("https://accounts.google.com/ServiceLogin?Email=${Uri.encode(email)}")
            Toast.makeText(context, "$email için Google şifrenizi girin; YouTube ve Chrome hesabınızla eşleşecek.", Toast.LENGTH_LONG).show()
        } else {
            showHomeGrid()
        }
    }

    private fun showAuthGate(isLockMode: Boolean) {
        stopAllBackgroundMedia()
        panelHomeGrid.visibility = View.GONE
        panelWorkspace.visibility = View.GONE
        panelAuthGate.visibility = View.VISIBLE
        if (isLockMode) {
            val mail = licenseManager.getLoggedInEmail() ?: ""
            txtGateTitle.text = "🔒 Deneme Süresi Doldu"
            txtGateSubtitle.text = "$mail hesabı için 24 saatlik deneme tamamlandı.\nYöneticiden aldığınız lisans anahtarını girin."
            txtGateDeviceId.text = "Cihaz Kimliği: ${licenseManager.getDeviceId()}"
            gateLoginSection.visibility = View.GONE
            gateLockSection.visibility = View.VISIBLE
        } else {
            txtGateTitle.text = "🚗 MEDIA CAR Kokpit"
            txtGateSubtitle.text = "Gmail adresinizle giriş yapın. Her kullanıcı kendi YouTube, Chrome, Netflix, beIN ve TV ayarlarını güvenle saklar."
            gateLoginSection.visibility = View.VISIBLE
            gateLockSection.visibility = View.GONE
        }
    }

    private fun updateLicenseIndicators() {
        val mail = licenseManager.getLoggedInEmail() ?: return
        val status = licenseManager.checkAccess(mail)
        if (!status.isAllowed && panelAuthGate.visibility != View.VISIBLE) {
            showAuthGate(isLockMode = true)
            return
        }
        txtHomeLicenseBadge.text = when {
            status.isAdmin -> "🛡 Yönetici"
            status.isLicensed -> "✓ ${status.planLabel}"
            else -> "⏳ ${licenseManager.formatCountdown(status.remainingTrialMs)}"
        }
        if (panelSettings.visibility == View.VISIBLE && secLicense.visibility == View.VISIBLE) {
            txtLicStatusTitle.text = status.planLabel
            txtLicDeviceId.text = "Cihaz Kimliği: ${status.deviceId}"
            txtLicCountdown.text = if (status.isAdmin || status.isLicensed) "AKTİF" else licenseManager.formatCountdown(status.remainingTrialMs)
        }
    }

    // =========================================================
    // WEBVIEW, YOUTUBE TAM EKRAN & OTOMATİK GİRİŞ DOLDURMA
    // =========================================================
    private fun setupWebView() {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.userAgentString = webView.settings.userAgentString
            .replace("; wv", "")
            .replace("Version/4.0 ", "")

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (activeWebAppKey == "netflix" || activeWebAppKey == "bein") {
                    tryAutoFillSavedCredentials(activeWebAppKey)
                }
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) return
                if (customWebView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customWebView = view
                customWebCallback = callback
                carKeyboard.hide()
                fullscreenWebContainer.removeAllViews()
                fullscreenWebContainer.addView(
                    view,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )
                val exitBtn = Button(context).apply {
                    text = "✕ Tam Ekrandan Çık"
                    textSize = 12f
                    isAllCaps = false
                    setTextColor(0xFFFFFFFF.toInt())
                    background = ThemeEngine.accentButton3D(context, currentPack(), 10f)
                    setPadding(24, 10, 24, 10)
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP or Gravity.END
                    ).apply { setMargins(16, 16, 16, 16) }
                    setOnClickListener { exitWebFullscreen() }
                }
                fullscreenWebContainer.addView(exitBtn)
                fullscreenWebContainer.visibility = View.VISIBLE
            }

            override fun onHideCustomView() {
                exitWebFullscreen()
            }
        }
    }

    private fun exitWebFullscreen() {
        if (customWebView != null) {
            fullscreenWebContainer.removeAllViews()
            fullscreenWebContainer.visibility = View.GONE
            customWebCallback?.onCustomViewHidden()
            customWebView = null
            customWebCallback = null
        }
    }

    // Gmail Profiline Özel Netflix / beIN CONNECT "Beni Hatırla" Kasası
    private fun showCredentialsDialog(appKey: String) {
        val label = if (appKey == "netflix") "Netflix" else "beIN CONNECT"
        val prefs = getProfilePrefs()
        val savedUser = prefs.getString("cred_${appKey}_user", "") ?: ""
        val savedPass = prefs.getString("cred_${appKey}_pass", "") ?: ""

        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val etUser = EditText(context).apply {
            hint = "$label E-posta / Kullanıcı Adı"
            setText(savedUser)
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }
        val etPass = EditText(context).apply {
            hint = "$label Şifre"
            setText(savedPass)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        box.addView(etUser)
        box.addView(etPass)

        AlertDialog.Builder(context)
            .setTitle("🔑 $label — Beni Hatırla")
            .setMessage("Bilgileriniz sadece aktif Gmail profilinize (${licenseManager.getLoggedInEmail()}) kaydedilir.")
            .setView(box)
            .setPositiveButton("Kaydet ve Doldur") { _, _ ->
                prefs.edit()
                    .putString("cred_${appKey}_user", etUser.text.toString().trim())
                    .putString("cred_${appKey}_pass", etPass.text.toString())
                    .apply()
                tryAutoFillSavedCredentials(appKey)
                Toast.makeText(context, "$label bilgileri profilinize kaydedildi.", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Bilgileri Sil") { _, _ ->
                prefs.edit().remove("cred_${appKey}_user").remove("cred_${appKey}_pass").apply()
                Toast.makeText(context, "$label kayıtlı bilgileri silindi.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("İptal", null)
            .show()
    }

    private fun tryAutoFillSavedCredentials(appKey: String) {
        val prefs = getProfilePrefs()
        val user = prefs.getString("cred_${appKey}_user", "") ?: ""
        val pass = prefs.getString("cred_${appKey}_pass", "") ?: ""
        if (user.isEmpty() || pass.isEmpty()) return
        val uEsc = user.replace("\\", "\\\\").replace("'", "\\'")
        val pEsc = pass.replace("\\", "\\\\").replace("'", "\\'")
        val js = """
            (function() {
                var u = document.querySelector('input[type="email"], input[name="userLoginId"], input[name="username"], input[type="text"]');
                var p = document.querySelector('input[type="password"]');
                function setVal(el, val) {
                    if (!el) return;
                    var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
                    setter.call(el, val);
                    el.dispatchEvent(new Event('input', { bubbles: true }));
                    el.dispatchEvent(new Event('change', { bubbles: true }));
                }
                if (u && !u.value) setVal(u, '$uEsc');
                if (p && !p.value) setVal(p, '$pEsc');
            })();
        """.trimIndent()
        webView.evaluateJavascript(js, null)
    }

    // =========================================================
    // SENKRONİZE VİDEO ALTI SES KONTROLLERİ (TV + YOUTUBE/WEB)
    // =========================================================
    private fun setupVolumeControls() {
        syncVolumeUi()
        val seekListener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) setVolumePercent(progress)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        }
        seekTvVolume.setOnSeekBarChangeListener(seekListener)
        seekWebVolume.setOnSeekBarChangeListener(seekListener)

        val volDownAction = View.OnClickListener { setVolumePercent((seekTvVolume.progress - 10).coerceAtLeast(0)) }
        val volUpAction = View.OnClickListener { setVolumePercent((seekTvVolume.progress + 10).coerceAtMost(100)) }
        val muteAction = View.OnClickListener {
            if (isMuted || seekTvVolume.progress == 0) {
                isMuted = false
                setVolumePercent(if (lastNonZeroVol > 0) lastNonZeroVol else 50)
            } else {
                lastNonZeroVol = seekTvVolume.progress
                isMuted = true
                setVolumePercent(0)
            }
        }
        btnTvVolDown.setOnClickListener(volDownAction)
        btnWebVolDown.setOnClickListener(volDownAction)
        btnTvVolUp.setOnClickListener(volUpAction)
        btnWebVolUp.setOnClickListener(volUpAction)
        btnTvMute.setOnClickListener(muteAction)
        btnWebMute.setOnClickListener(muteAction)
    }

    private fun syncVolumeUi() {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val pct = ((cur * 100f) / max).toInt().coerceIn(0, 100)
        seekTvVolume.progress = pct
        seekWebVolume.progress = pct
        txtTvVolPercent.text = "%$pct"
        txtWebVolPercent.text = "%$pct"
        val icon = if (pct == 0) "🔇" else "🔊"
        btnTvMute.text = icon
        btnWebMute.text = icon
    }

    private fun setVolumePercent(percent: Int) {
        val pct = percent.coerceIn(0, 100)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = Math.round((pct / 100f) * max)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        syncVolumeUi()
        if (pct > 0) isMuted = false
    }

    // =========================================================
    // DİNLEYİCİLER
    // =========================================================
    private fun setupListeners() {
        btnGateEmailKb.setOnClickListener { carKeyboard.showForEditText(editGateEmail) }
        btnGateLicKb.setOnClickListener { carKeyboard.showForEditText(editGateLicKey) }
        btnGateContinue.setOnClickListener {
            val mail = editGateEmail.text.toString().trim()
            if (!mail.contains("@") || !mail.contains(".")) {
                Toast.makeText(context, "Lütfen geçerli bir Gmail adresi girin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            licenseManager.setLoggedInEmail(mail)
            carKeyboard.hide()
            checkAuthAndStart(promptGoogleLoginIfNew = true)
        }
        btnGateActivate.setOnClickListener {
            val mail = licenseManager.getLoggedInEmail() ?: return@setOnClickListener
            val (ok, msg) = licenseManager.activateLicense(editGateLicKey.text.toString(), mail)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            if (ok) {
                editGateLicKey.text.clear()
                checkAuthAndStart(promptGoogleLoginIfNew = false)
            }
        }
        btnGateSwitchEmail.setOnClickListener { performFullLogout() }

        btnOrientHome.setOnClickListener {
            currentOrientMode = when (currentOrientMode) {
                "auto" -> "landscape"
                "landscape" -> "portrait"
                else -> "auto"
            }
            saveAndApplyOrientation(currentOrientMode)
        }
        btnThemeHome.setOnClickListener {
            val idx = ThemeEngine.themes.indexOfFirst { it.id == currentThemeId }
            val next = ThemeEngine.themes[(idx + 1) % ThemeEngine.themes.size]
            currentThemeId = next.id
            getProfilePrefs().edit().putString("theme_id", currentThemeId).apply()
            applyTheme()
            Toast.makeText(context, "Tema: ${next.name}", Toast.LENGTH_SHORT).show()
        }
        btnToggleEditOrder.setOnClickListener {
            isEditOrderMode = !isEditOrderMode
            selectedSwapIndex = -1
            updateEditModeUi()
            renderHomeGrid()
        }

        btnGlobalHome.setOnClickListener { showHomeGrid() }
        btnGlobalBack.setOnClickListener { handleGlobalBack() }
        btnWebCredentials.setOnClickListener {
            if (activeWebAppKey == "netflix" || activeWebAppKey == "bein") {
                showCredentialsDialog(activeWebAppKey)
            }
        }
        btnGlobalKeyboard.setOnClickListener {
            if (carKeyboard.visibility == View.VISIBLE) {
                carKeyboard.hide()
            } else if (panelWeb.visibility == View.VISIBLE) {
                carKeyboard.showForWebView(webView)
            } else if (panelTv.visibility == View.VISIBLE) {
                carKeyboard.showForEditText(editChannelSearch)
            } else {
                val focused = rootView.findFocus() as? EditText
                if (focused != null) carKeyboard.showForEditText(focused)
                else carKeyboard.showForWebView(webView)
            }
        }

        navYoutube.setOnClickListener { openAppById("youtube") }
        navYtKids.setOnClickListener { openAppById("ytkids") }
        navTv.setOnClickListener { openAppById("tv") }
        navNetflix.setOnClickListener { openAppById("netflix") }
        navBein.setOnClickListener { openAppById("bein") }
        navChrome.setOnClickListener { openAppById("chrome") }
        navGallery.setOnClickListener { openAppById("gallery") }
        navMirror.setOnClickListener { openAppById("mirror") }
        navKokpit.setOnClickListener { openAppById("kokpit") }
        navSettings.setOnClickListener { openAppById("settings") }

        btnQuickAddIptv.setOnClickListener { openAppById("settings") }
        btnSearchKb.setOnClickListener { carKeyboard.showForEditText(editChannelSearch) }
        btnResizeMode.setOnClickListener {
            resizeModeState = (resizeModeState + 1) % 3
            when (resizeModeState) {
                0 -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; btnResizeMode.text = "📐 Sığdır" }
                1 -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL; btnResizeMode.text = "📐 Doldur" }
                else -> { playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM; btnResizeMode.text = "📐 Yakın" }
            }
        }
        btnFullscreen.setOnClickListener { toggleTvFullscreen(true) }
        btnExitFullscreen.setOnClickListener { toggleTvFullscreen(false) }
        btnPlayPauseTv.setOnClickListener {
            val p = exoPlayer ?: return@setOnClickListener
            if (p.isPlaying) { p.pause(); btnPlayPauseTv.text = "▶" }
            else { p.play(); btnPlayPauseTv.text = "⏸" }
        }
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

        btnStartMirror.setOnClickListener {
            val act = context as? PhoneMainActivity
            if (act != null) act.requestScreenMirrorStart()
            else Toast.makeText(context, "Yansıtmayı önce telefondaki uygulamadan başlatın.", Toast.LENGTH_LONG).show()
        }
        btnStopMirror.setOnClickListener {
            ScreenMirrorManager.stopAll()
            refreshMirrorUi()
            Toast.makeText(context, "Ekran yansıtma durduruldu.", Toast.LENGTH_SHORT).show()
        }

        btnWebBack.setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        btnWebReload.setOnClickListener { webView.reload() }
        btnWebKb.setOnClickListener { carKeyboard.showForEditText(editWebUrl) { navigateWebInput() } }
        btnWebGo.setOnClickListener { navigateWebInput() }

        tabM3u.setOnClickListener { showSettingsTab(0) }
        tabXtream.setOnClickListener { showSettingsTab(1) }
        tabThemes.setOnClickListener { showSettingsTab(2) }
        tabLicense.setOnClickListener { showSettingsTab(3) }
        tabGeneral.setOnClickListener { showSettingsTab(4) }

        btnAddM3u.setOnClickListener {
            val name = editM3uName.text.toString().trim()
            val url = editM3uUrl.text.toString().trim()
            if (name.isNotEmpty() && url.isNotEmpty()) {
                playlists.add(PlaylistItem(name, url))
                savePlaylists()
                renderSettingsPlaylists()
                editM3uName.text.clear(); editM3uUrl.text.clear()
                Toast.makeText(context, "$name eklendi!", Toast.LENGTH_SHORT).show()
            }
        }
        btnAddXtream.setOnClickListener {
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
            renderSettingsPlaylists()
            editXtreamName.text.clear(); editXtreamServer.text.clear(); editXtreamUser.text.clear(); editXtreamPass.text.clear()
            Toast.makeText(context, "$name eklendi!", Toast.LENGTH_SHORT).show()
        }

        btnLicKb.setOnClickListener { carKeyboard.showForEditText(editLicenseKey) }
        btnActivateLicense.setOnClickListener {
            val mail = licenseManager.getLoggedInEmail() ?: return@setOnClickListener
            val (ok, msg) = licenseManager.activateLicense(editLicenseKey.text.toString(), mail)
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            if (ok) { editLicenseKey.text.clear(); updateLicenseIndicators() }
        }
        btnLogoutAccount.setOnClickListener { performFullLogout() }
        btnPlanUnl.setOnClickListener { selectedAdminPlan = "UNL1"; styleAdminPlanButtons() }
        btnPlanYr.setOnClickListener { selectedAdminPlan = "YR01"; styleAdminPlanButtons() }
        btnPlanMo.setOnClickListener { selectedAdminPlan = "MO01"; styleAdminPlanButtons() }
        btnAdminGenerateKey.setOnClickListener {
            val target = editAdminTargetEmail.text.toString().trim()
            if (!target.contains("@")) {
                Toast.makeText(context, "Müşteri Gmail adresini girin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val created = licenseManager.generateLicenseKey(target, selectedAdminPlan, editAdminNote.text.toString())
            copyToClipboard(created.key)
            editAdminTargetEmail.text.clear(); editAdminNote.text.clear()
            renderAdminKeys()
            Toast.makeText(context, "Üretildi ve kopyalandı: ${created.key}", Toast.LENGTH_LONG).show()
        }

        btnSetOrientAuto.setOnClickListener { saveAndApplyOrientation("auto") }
        btnSetOrientLand.setOnClickListener { saveAndApplyOrientation("landscape") }
        btnSetOrientPort.setOnClickListener { saveAndApplyOrientation("portrait") }
        btnGoogleSignIn.setOnClickListener {
            val mail = licenseManager.getLoggedInEmail() ?: ""
            openAppById("chrome")
            webView.loadUrl("https://accounts.google.com/ServiceLogin?Email=${Uri.encode(mail)}")
        }
        btnSaveKokpit.setOnClickListener {
            val url = editKokpitUrl.text.toString().trim()
            if (url.isNotEmpty()) {
                getProfilePrefs().edit().putString("kokpit_url", url).apply()
                Toast.makeText(context, "Özel Kokpit linki kaydedildi!", Toast.LENGTH_SHORT).show()
            }
        }
        btnResetDefaults.setOnClickListener {
            playlists.clear(); addDefaultPlaylists(); savePlaylists(); renderSettingsPlaylists()
            Toast.makeText(context, "3 hazır Türk TV listesi geri yüklendi!", Toast.LENGTH_SHORT).show()
        }

        if (!isPhoneDevice) {
            val autoKbFields = listOf(
                editChannelSearch, editWebUrl, editM3uName, editM3uUrl,
                editXtreamName, editXtreamServer, editXtreamUser, editXtreamPass,
                editLicenseKey, editAdminTargetEmail, editAdminNote, editKokpitUrl,
                editGateEmail, editGateLicKey
            )
            for (et in autoKbFields) et.setOnClickListener { carKeyboard.showForEditText(et) }
        }
    }

    private fun navigateWebInput() {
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

    private fun handleGlobalBack() {
        carKeyboard.hide()
        if (fullscreenWebContainer.visibility == View.VISIBLE) { exitWebFullscreen(); return }
        if (isFullscreen) { toggleTvFullscreen(false); return }
        if (panelWeb.visibility == View.VISIBLE && webView.canGoBack()) { webView.goBack(); return }
        if (navHistory.isNotEmpty()) {
            val prevId = navHistory.removeAt(navHistory.lastIndex)
            if (prevId == "home") showHomeGrid() else openAppById(prevId, recordHistory = false)
        } else {
            showHomeGrid()
        }
    }

    // =========================================================
    // ARKA PLANI %100 KAPATAN EKRAN GEÇİŞLERİ + YUMUŞAK ANİMASYON
    // =========================================================
    private fun stopAllBackgroundMedia() {
        exitWebFullscreen()
        toggleTvFullscreen(false)
        carKeyboard.hide()

        exoPlayer?.stop()
        exoPlayer?.clearMediaItems()
        galleryPlayer?.stop()
        galleryPlayer?.clearMediaItems()

        webView.stopLoading()
        webView.loadUrl("about:blank")
        webView.onPause()

        activeWebAppKey = ""
        btnWebCredentials.visibility = View.GONE
        panelTv.visibility = View.GONE
        panelGallery.visibility = View.GONE
        panelMirror.visibility = View.GONE
        panelWeb.visibility = View.GONE
        panelSettings.visibility = View.GONE
    }

    private fun animateSmoothEntry(target: View) {
        target.alpha = 0f
        target.scaleX = 0.97f
        target.scaleY = 0.97f
        target.visibility = View.VISIBLE
        target.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(200)
            .start()
    }

    private fun showHomeGrid() {
        stopAllBackgroundMedia()
        currentAppId = "home"
        currentPlayingChannel = null
        navHistory.clear()
        panelWorkspace.visibility = View.GONE
        renderHomeGrid()
        animateSmoothEntry(panelHomeGrid)
    }

    private fun openAppById(id: String, recordHistory: Boolean = true) {
        if (recordHistory && currentAppId != id) {
            navHistory.add(currentAppId)
            if (navHistory.size > 15) navHistory.removeAt(0)
        }
        currentAppId = id
        panelHomeGrid.visibility = View.GONE
        if (panelWorkspace.visibility != View.VISIBLE) {
            animateSmoothEntry(panelWorkspace)
        }
        syncVolumeUi()

        when (id) {
            "youtube" -> {
                txtWorkspaceTitle.text = "YouTube"
                highlightNav(navYoutube)
                openWeb("https://m.youtube.com", showBar = false, appKey = "")
            }
            "ytkids" -> {
                txtWorkspaceTitle.text = "YouTube Kids"
                highlightNav(navYtKids)
                openWeb("https://www.youtubekids.com", showBar = false, appKey = "")
            }
            "tv" -> {
                txtWorkspaceTitle.text = "Canlı TV & IPTV"
                highlightNav(navTv)
                showTvPanel()
            }
            "netflix" -> {
                txtWorkspaceTitle.text = "Netflix"
                highlightNav(navNetflix)
                openWeb("https://www.netflix.com/tr/login", showBar = false, appKey = "netflix")
            }
            "bein" -> {
                txtWorkspaceTitle.text = "beIN CONNECT"
                highlightNav(navBein)
                openWeb("https://www.beinconnect.com.tr", showBar = false, appKey = "bein")
            }
            "chrome" -> {
                txtWorkspaceTitle.text = "Google Chrome"
                highlightNav(navChrome)
                openWeb("https://www.google.com", showBar = true, appKey = "")
            }
            "gallery" -> {
                txtWorkspaceTitle.text = "Galeri"
                highlightNav(navGallery)
                showGalleryPanel()
            }
            "mirror" -> {
                txtWorkspaceTitle.text = "Ekran Yansıtma"
                highlightNav(navMirror)
                showMirrorPanel()
            }
            "kokpit" -> {
                txtWorkspaceTitle.text = "Özel Kokpit"
                highlightNav(navKokpit)
                val url = getProfilePrefs().getString("kokpit_url", "https://veloce-auto.ai.studio") ?: "https://veloce-auto.ai.studio"
                openWeb(url, showBar = false, appKey = "")
            }
            "settings" -> {
                txtWorkspaceTitle.text = "Ayarlar"
                highlightNav(navSettings)
                showSettingsPanel(0)
            }
        }
    }

    // =========================================================
    // TEMA UYGULAMA
    // =========================================================
    private fun applyTheme() {
        val pack = currentPack()
        rootKokpitFrame.setBackgroundColor(pack.bgMain)

        homeTopBar.background = ThemeEngine.card3D(context, pack, 14f)
        txtHomeClock.setTextColor(pack.textPrimary)
        txtHomeTitle.text = "MEDIA CAR • ${licenseManager.getLoggedInEmail() ?: ""}"
        txtHomeTitle.setTextColor(pack.accent)
        txtHomeLicenseBadge.background = ThemeEngine.roundedBox(context, pack.inputBg, pack.accent, 8f)
        txtHomeLicenseBadge.setTextColor(pack.accent)

        styleCardBtn(btnOrientHome, pack)
        styleCardBtn(btnThemeHome, pack)
        updateOrientButton()
        updateEditModeUi()

        workspaceTopBar.setBackgroundColor(pack.topBarBg)
        topBarDivider.setBackgroundColor(pack.cardBorder)
        sidebarContainer.setBackgroundColor(pack.sidebarBg)
        sidebarDivider.setBackgroundColor(pack.cardBorder)
        txtClock.setTextColor(pack.textPrimary)
        txtWorkspaceTitle.setTextColor(pack.textPrimary)

        styleCardBtn(btnGlobalBack, pack)
        btnGlobalHome.background = ThemeEngine.accentButton3D(context, pack, 10f)
        btnWebCredentials.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnGlobalKeyboard, pack)
        highlightNav(activeNavBtn)

        // TV
        txtNowPlaying.setTextColor(pack.textPrimary)
        styleCardBtn(btnFavCurrent, pack)
        styleCardBtn(btnResizeMode, pack)
        btnQuickAddIptv.background = ThemeEngine.accentButton3D(context, pack, 10f)
        playerBottomBar.background = ThemeEngine.card3D(context, pack, 12f)
        styleCardBtn(btnPrevChannel, pack)
        btnPlayPauseTv.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnNextChannel, pack)
        styleCardBtn(btnTvMute, pack)
        styleCardBtn(btnTvVolDown, pack)
        styleCardBtn(btnTvVolUp, pack)
        txtTvVolPercent.setTextColor(pack.textPrimary)
        btnFullscreen.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleInput(editChannelSearch, pack)
        styleCardBtn(btnSearchKb, pack)
        updateCurrentFavButton()

        // Web Alt Ses Barı
        webBottomMediaBar.setBackgroundColor(pack.topBarBg)
        styleCardBtn(btnWebMute, pack)
        styleCardBtn(btnWebVolDown, pack)
        styleCardBtn(btnWebVolUp, pack)
        txtWebVolPercent.setTextColor(pack.textPrimary)

        // Galeri & Yansıtma
        btnGalRefresh.background = ThemeEngine.accentButton3D(context, pack, 10f)
        txtMirrorStatus.setTextColor(pack.textPrimary)
        btnStartMirror.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnStopMirror, pack)
        mirrorPhoneInfoCard.background = ThemeEngine.card3D(context, pack, 14f)
        txtMirrorPhoneMsg.setTextColor(pack.textSecondary)

        // Web Bar
        browserBar.setBackgroundColor(pack.topBarBg)
        styleCardBtn(btnWebBack, pack)
        styleCardBtn(btnWebReload, pack)
        styleInput(editWebUrl, pack)
        styleCardBtn(btnWebKb, pack)
        btnWebGo.background = ThemeEngine.accentButton3D(context, pack, 10f)

        // Ayarlar
        val inputs = listOf(
            editM3uName, editM3uUrl, editXtreamName, editXtreamServer, editXtreamUser, editXtreamPass,
            editLicenseKey, editAdminTargetEmail, editAdminNote, editKokpitUrl, editGateEmail, editGateLicKey
        )
        for (inp in inputs) styleInput(inp, pack)

        btnAddM3u.background = ThemeEngine.accentButton3D(context, pack, 10f)
        btnAddXtream.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnLicKb, pack)
        btnActivateLicense.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnLogoutAccount, pack)
        btnAdminGenerateKey.background = ThemeEngine.accentButton3D(context, pack, 10f)
        btnGoogleSignIn.background = ThemeEngine.accentButton3D(context, pack, 10f)
        btnSaveKokpit.background = ThemeEngine.accentButton3D(context, pack, 10f)
        styleCardBtn(btnResetDefaults, pack)
        styleCardBtn(btnSetOrientAuto, pack)
        styleCardBtn(btnSetOrientLand, pack)
        styleCardBtn(btnSetOrientPort, pack)

        secXtreamBox.background = ThemeEngine.card3D(context, pack, 14f)
        licStatusCard.background = ThemeEngine.card3D(context, pack, 14f, true)
        accountCard.background = ThemeEngine.card3D(context, pack, 14f)
        adminPanelBox.background = ThemeEngine.card3D(context, pack, 14f)
        secGeneralBox.background = ThemeEngine.card3D(context, pack, 14f)

        txtLicStatusTitle.setTextColor(pack.textPrimary)
        txtLicDeviceId.setTextColor(pack.textSecondary)
        txtLicCountdown.setTextColor(pack.accent)
        txtAccountEmail.setTextColor(pack.textPrimary)
        txtAdminHeader.setTextColor(pack.accent)
        txtOrientLabel.setTextColor(pack.textPrimary)
        txtKokpitLabel.setTextColor(pack.textPrimary)

        authCardBox.background = ThemeEngine.card3D(context, pack, 16f, true)
        txtGateTitle.setTextColor(pack.textPrimary)
        txtGateSubtitle.setTextColor(pack.textSecondary)
        txtGateDeviceId.setTextColor(pack.accent)
        styleCardBtn(btnGateEmailKb, pack)
        styleCardBtn(btnGateLicKb, pack)
        btnGateContinue.background = ThemeEngine.accentButton3D(context, pack, 12f)
        btnGateActivate.background = ThemeEngine.accentButton3D(context, pack, 12f)
        styleCardBtn(btnGateSwitchEmail, pack)

        carKeyboard.applyTheme(pack)
        buildThemeButtons()
        showSettingsTab(currentSettingsTab)
        styleAdminPlanButtons()
        renderHomeGrid()
        buildPlaylistChips()
        filterChannels(editChannelSearch.text.toString())
        renderSettingsPlaylists()
    }

    private fun styleCardBtn(btn: Button, pack: ThemeEngine.ThemePack) {
        btn.background = ThemeEngine.card3D(context, pack, 10f)
        btn.setTextColor(pack.textPrimary)
    }

    private fun styleInput(et: EditText, pack: ThemeEngine.ThemePack) {
        et.background = ThemeEngine.roundedBox(context, pack.inputBg, pack.cardBorder, 10f)
        et.setTextColor(pack.textPrimary)
        et.setHintTextColor(pack.textSecondary)
    }

    private fun buildThemeButtons() {
        val pack = currentPack()
        themeButtonsContainer.removeAllViews()
        for (t in ThemeEngine.themes) {
            val active = t.id == currentThemeId
            val btn = Button(context).apply {
                text = if (active) "✓ ${t.name} (Aktif)" else t.name
                isAllCaps = false; textSize = 13f
                background = if (active) ThemeEngine.accentButton3D(context, pack, 12f) else ThemeEngine.card3D(context, pack, 12f)
                setTextColor(if (active) 0xFFFFFFFF.toInt() else pack.textPrimary)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (46 * context.resources.displayMetrics.density).toInt()
                ).apply { bottomMargin = (8 * context.resources.displayMetrics.density).toInt() }
                setOnClickListener {
                    currentThemeId = t.id
                    getProfilePrefs().edit().putString("theme_id", t.id).apply()
                    applyTheme()
                }
            }
            themeButtonsContainer.addView(btn)
        }
    }

    // =========================================================
    // ANA IZGARA (CANLI GERÇEK AMBLEMLER, ALT YAZISIZ)
    // =========================================================
    private fun loadProfileState() {
        val p = getProfilePrefs()
        currentThemeId = p.getString("theme_id", "tvbox_dark") ?: "tvbox_dark"
        currentOrientMode = p.getString("orient_mode", "auto") ?: "auto"
        (context as? PhoneMainActivity)?.applyOrientationMode(currentOrientMode)
        loadPlaylists()
        loadFavorites()
        loadAppTilesOrder()
    }

    private fun saveAndApplyOrientation(mode: String) {
        currentOrientMode = mode
        getProfilePrefs().edit().putString("orient_mode", mode).apply()
        updateOrientButton()
        (context as? PhoneMainActivity)?.applyOrientationMode(mode)
    }

    private fun updateOrientButton() {
        btnOrientHome.text = when (currentOrientMode) {
            "landscape" -> "📱 Yatay"
            "portrait" -> "📱 Dikey"
            else -> "🔄 Oto"
        }
    }

    fun onOrientationChanged() {
        if (panelHomeGrid.visibility == View.VISIBLE) renderHomeGrid()
    }

    private fun loadAppTilesOrder() {
        val defaultMap = linkedMapOf(
            "youtube" to AppTile("youtube", "YouTube"),
            "ytkids" to AppTile("ytkids", "YouTube Kids"),
            "tv" to AppTile("tv", "Canlı TV"),
            "netflix" to AppTile("netflix", "Netflix"),
            "bein" to AppTile("bein", "beIN CONNECT"),
            "chrome" to AppTile("chrome", "Google Chrome"),
            "gallery" to AppTile("gallery", "Galeri"),
            "mirror" to AppTile("mirror", "Ekran Yansıtma"),
            "kokpit" to AppTile("kokpit", "Özel Kokpit"),
            "settings" to AppTile("settings", "Ayarlar")
        )
        val defaultOrder = defaultMap.keys.joinToString(",")
        val savedOrder = getProfilePrefs().getString("home_grid_order_v2", defaultOrder)!!
        val ids = savedOrder.split(",").filter { defaultMap.containsKey(it) }.toMutableList()
        for (k in defaultMap.keys) if (!ids.contains(k)) ids.add(k)
        appTiles.clear()
        for (id in ids) appTiles.add(defaultMap[id]!!)
    }

    private fun saveAppTilesOrder() {
        getProfilePrefs().edit().putString("home_grid_order_v2", appTiles.joinToString(",") { it.id }).apply()
    }

    private fun updateEditModeUi() {
        val pack = currentPack()
        if (isEditOrderMode) {
            btnToggleEditOrder.text = "✓ Bitti"
            btnToggleEditOrder.background = ThemeEngine.accentButton3D(context, pack, 10f)
            btnToggleEditOrder.setTextColor(0xFFFFFFFF.toInt())
            txtEditHint.visibility = View.VISIBLE
        } else {
            btnToggleEditOrder.text = "⇄ Sırala"
            styleCardBtn(btnToggleEditOrder, pack)
            txtEditHint.visibility = View.GONE
        }
    }

    private fun renderHomeGrid() {
        val pack = currentPack()
        homeGridContainer.removeAllViews()
        val isPortrait = context.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT
        val columns = if (isPortrait) 2 else 5
        val rows = (appTiles.size + columns - 1) / columns
        val density = context.resources.displayMetrics.density
        val cardHeight = ((if (isPortrait) 128 else 132) * density).toInt()
        val marginPx = (6 * density).toInt()

        for (r in 0 until rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, cardHeight).apply {
                    bottomMargin = marginPx * 2
                }
            }
            for (c in 0 until columns) {
                val index = r * columns + c
                if (index < appTiles.size) {
                    val tile = appTiles[index]
                    val cardView = LayoutInflater.from(context).inflate(R.layout.item_home_tile, rowLayout, false)
                    val tileRoot = cardView.findViewById(R.id.tileRoot) as LinearLayout
                    val tileIconImg = cardView.findViewById(R.id.tileIconImg) as ImageView
                    val tileTitle = cardView.findViewById(R.id.tileTitle) as TextView

                    tileIconImg.setImageDrawable(AppIcons.createIcon(context, tile.id))
                    tileTitle.text = tile.title

                    val selected = isEditOrderMode && index == selectedSwapIndex
                    tileRoot.background = ThemeEngine.card3D(context, pack, 16f, selected)
                    tileTitle.setTextColor(if (selected) pack.accent else pack.textPrimary)

                    cardView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                        setMargins(marginPx, 0, marginPx, 0)
                    }
                    cardView.setOnClickListener {
                        if (isEditOrderMode) {
                            if (selectedSwapIndex == -1) { selectedSwapIndex = index; renderHomeGrid() }
                            else if (selectedSwapIndex == index) { selectedSwapIndex = -1; renderHomeGrid() }
                            else {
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

    private fun highlightNav(activeBtn: Button) {
        activeNavBtn = activeBtn
        val pack = currentPack()
        val allNavs = listOf(navYoutube, navYtKids, navTv, navNetflix, navBein, navChrome, navGallery, navMirror, navKokpit, navSettings)
        for (btn in allNavs) {
            if (btn == activeBtn) {
                btn.background = ThemeEngine.accentButton3D(context, pack, 10f)
                btn.setTextColor(0xFFFFFFFF.toInt())
            } else {
                btn.background = ThemeEngine.card3D(context, pack, 10f)
                btn.setTextColor(pack.textPrimary)
            }
        }
    }

    // =========================================================
    // EKRAN YANSITMA
    // =========================================================
    private fun setupMirrorSurface() {
        mirrorSurfaceView.holder.addCallback(object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) {
                if (!isPhoneDevice && ScreenMirrorManager.isRunning()) {
                    ScreenMirrorManager.attachSurface(
                        holder.surface, mirrorSurfaceView.width, mirrorSurfaceView.height,
                        context.resources.displayMetrics.densityDpi
                    )
                }
            }
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
                if (!isPhoneDevice && ScreenMirrorManager.isRunning()) {
                    ScreenMirrorManager.attachSurface(holder.surface, width, height, context.resources.displayMetrics.densityDpi)
                }
            }
            override fun surfaceDestroyed(holder: SurfaceHolder) { ScreenMirrorManager.detachSurface() }
        })
    }

    private fun showMirrorPanel() {
        stopAllBackgroundMedia()
        animateSmoothEntry(panelMirror)
        refreshMirrorUi()
    }

    fun refreshMirrorUi() {
        if (isPhoneDevice) {
            mirrorSurfaceView.visibility = View.GONE
            mirrorPhoneInfoCard.visibility = View.VISIBLE
            txtMirrorStatus.text = if (ScreenMirrorManager.isRunning()) "🟢 Araç Ekranına Yansıtılıyor" else "📲 Ekran Yansıtma Hazır"
        } else {
            mirrorPhoneInfoCard.visibility = View.GONE
            mirrorSurfaceView.visibility = View.VISIBLE
            if (ScreenMirrorManager.isRunning()) {
                txtMirrorStatus.text = "🟢 Canlı Ekran Yansıtma Aktif"
                if (mirrorSurfaceView.holder.surface.isValid) {
                    ScreenMirrorManager.attachSurface(
                        mirrorSurfaceView.holder.surface, mirrorSurfaceView.width, mirrorSurfaceView.height,
                        context.resources.displayMetrics.densityDpi
                    )
                }
            } else {
                txtMirrorStatus.text = "📲 Telefondan 'Yansıtmayı Başlat'a dokunun"
            }
        }
    }

    // =========================================================
    // CANLI TV: TÜM LİSTELER + FAVORİ EN ÜSTTE + SEÇİLİ KANAL VURGUSU
    // =========================================================
    private fun toggleTvFullscreen(full: Boolean) {
        isFullscreen = full
        val vis = if (full) View.GONE else View.VISIBLE
        workspaceTopBar.visibility = vis
        topBarDivider.visibility = vis
        sidebarContainer.visibility = vis
        sidebarDivider.visibility = vis
        tvTopBar.visibility = vis
        channelListPanel.visibility = vis
        playerBottomBar.visibility = vis
        btnExitFullscreen.visibility = if (full) View.VISIBLE else View.GONE
        val pad = if (full) 0 else (8 * context.resources.displayMetrics.density).toInt()
        panelTv.setPadding(pad, pad, pad, pad)
        val lp = tvPlayerColumn.layoutParams as LinearLayout.LayoutParams
        lp.rightMargin = if (full) 0 else pad
        tvPlayerColumn.layoutParams = lp
        if (full) playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
    }

    private fun showTvPanel() {
        stopAllBackgroundMedia()
        animateSmoothEntry(panelTv)
        buildPlaylistChips()
        if (allChannels.isEmpty() && playlists.isNotEmpty()) {
            currentPlaylistIndex = -2
            buildPlaylistChips()
            fetchAllPlaylistsMerged()
        }
    }

    private fun playChannelAt(position: Int) {
        if (position !in filteredChannels.indices) return
        currentChannelIndex = position
        val ch = filteredChannels[position]
        currentPlayingChannel = ch
        txtNowPlaying.text = "🔴 CANLI • ${ch.name}"
        btnPlayPauseTv.text = "⏸"
        updateCurrentFavButton()

        // Seçili kanalın listede anında yanması için listeyi yenile
        (listIptvChannels.adapter as? ArrayAdapter<*>)?.notifyDataSetChanged()

        txtZappingChannel.text = "CANLI YAYIN\n${ch.name}\nYayın akışı hazırlanıyor..."
        tvZappingOverlay.alpha = 0f
        tvZappingOverlay.visibility = View.VISIBLE
        tvZappingOverlay.animate().alpha(1f).setDuration(180).start()

        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY || state == Player.STATE_ENDED) hideZappingOverlay()
                    }
                })
            }
            playerView.player = exoPlayer
        }
        exoPlayer?.setMediaItem(MediaItem.fromUri(ch.url))
        exoPlayer?.prepare()
        exoPlayer?.play()
        mainHandler.postDelayed({ hideZappingOverlay() }, 3500)
    }

    private fun hideZappingOverlay() {
        if (tvZappingOverlay.visibility == View.VISIBLE) {
            tvZappingOverlay.animate().alpha(0f).setDuration(250).withEndAction {
                tvZappingOverlay.visibility = View.GONE
            }.start()
        }
    }

    private fun loadFavorites() {
        val jsonStr = getProfilePrefs().getString("favorite_channels_json", null)
        favoriteChannels.clear()
        if (jsonStr != null) {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                favoriteChannels.add(ChannelItem(o.getString("name"), o.getString("url"), "⭐ Favori"))
            }
        }
    }

    private fun saveFavorites() {
        val arr = JSONArray()
        for (ch in favoriteChannels) {
            val o = JSONObject(); o.put("name", ch.name); o.put("url", ch.url); arr.put(o)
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
            favoriteChannels.add(0, channel.copy(sourceName = "⭐ Favori"))
            Toast.makeText(context, "⭐ ${channel.name} en üste sabitlendi!", Toast.LENGTH_SHORT).show()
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
            btnFavCurrent.text = "☆"; btnFavCurrent.setTextColor(currentPack().textSecondary)
        }
    }

    private fun addDefaultPlaylists() {
        playlists.add(PlaylistItem("1. Türk TV", "https://onureroz.com/indirmeler/turk/index.m3u"))
        playlists.add(PlaylistItem("2. Türk TV", "https://m3u.ch/pl/1d84259d4bf3a9832067b3c4be608cbe_6f37cddc89cc539132a35d2ac0248c89.m3u"))
        playlists.add(PlaylistItem("3. Antensiz TV", "https://antensiztv.com.tr/turktv.m3u"))
    }

    private fun loadPlaylists() {
        val jsonStr = getProfilePrefs().getString("m3u_playlists_json", null)
        playlists.clear()
        if (jsonStr == null) { addDefaultPlaylists(); savePlaylists() }
        else {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                playlists.add(PlaylistItem(o.getString("name"), o.getString("url")))
            }
        }
    }

    private fun savePlaylists() {
        val arr = JSONArray()
        for (item in playlists) {
            val o = JSONObject(); o.put("name", item.name); o.put("url", item.url); arr.put(o)
        }
        getProfilePrefs().edit().putString("m3u_playlists_json", arr.toString()).apply()
    }

    // M3U Listesi: Yanında Sil Butonu + Onay Penceresi
    private fun renderSettingsPlaylists() {
        val pack = currentPack()
        settingsPlaylistsContainer.removeAllViews()
        for (i in playlists.indices) {
            val item = playlists[i]
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(18, 12, 14, 12)
                background = ThemeEngine.roundedBox(context, pack.cardBg, pack.cardBorder, 10f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 10 }
            }
            val tv = TextView(context).apply {
                text = "${item.name}\n${item.url}"
                textSize = 12f
                setTextColor(pack.textPrimary)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val delBtn = Button(context).apply {
                text = "🗑 Sil"
                textSize = 11f
                isAllCaps = false
                setTextColor(0xFFFFFFFF.toInt())
                background = ThemeEngine.roundedBox(context, 0xFFDC2626.toInt(), 0xFF991B1B.toInt(), 8f)
                setPadding(16, 0, 16, 0)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 76)
                setOnClickListener {
                    AlertDialog.Builder(context)
                        .setTitle("Listeyi Sil")
                        .setMessage("'${item.name}' listesini silmek istediğinize emin misiniz?")
                        .setPositiveButton("Evet, Sil") { _, _ ->
                            playlists.removeAt(i)
                            savePlaylists()
                            renderSettingsPlaylists()
                            Toast.makeText(context, "${item.name} silindi.", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("İptal", null)
                        .show()
                }
            }
            row.addView(tv)
            row.addView(delBtn)
            settingsPlaylistsContainer.addView(row)
        }
    }

    private fun buildPlaylistChips() {
        val pack = currentPack()
        playlistChipsContainer.removeAllViews()

        fun addChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
            val btn = Button(context).apply {
                text = label; textSize = 10f; isAllCaps = false; setPadding(18, 0, 18, 0)
                background = if (isSelected) ThemeEngine.accentButton3D(context, pack, 8f) else ThemeEngine.card3D(context, pack, 8f)
                setTextColor(if (isSelected) 0xFFFFFFFF.toInt() else pack.textPrimary)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT
                ).apply { rightMargin = 8 }
                setOnClickListener { onClick() }
            }
            playlistChipsContainer.addView(btn)
        }

        addChip("🌐 Tüm Listeler", currentPlaylistIndex == -2) {
            currentPlaylistIndex = -2; buildPlaylistChips(); fetchAllPlaylistsMerged()
        }
        addChip("⭐ Favoriler (${favoriteChannels.size})", currentPlaylistIndex == -1) {
            currentPlaylistIndex = -1; buildPlaylistChips()
            allChannels.clear(); allChannels.addAll(favoriteChannels)
            filterChannels(editChannelSearch.text.toString())
        }
        for (i in playlists.indices) {
            addChip(playlists[i].name, i == currentPlaylistIndex) {
                currentPlaylistIndex = i; buildPlaylistChips(); fetchSinglePlaylist(i)
            }
        }
    }

    private fun parseM3uFromUrl(urlStr: String, sourceName: String): List<ChannelItem> {
        val list = mutableListOf<ChannelItem>()
        try {
            val conn = URL(urlStr).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000; conn.readTimeout = 10000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0")
            val reader = BufferedReader(InputStreamReader(conn.inputStream))
            var line: String?; var currentName = ""
            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (trimmed.startsWith("#EXTINF")) {
                    val c = trimmed.lastIndexOf(",")
                    currentName = if (c != -1 && c + 1 < trimmed.length) trimmed.substring(c + 1).trim() else "Kanal ${list.size + 1}"
                } else if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                    list.add(ChannelItem(currentName.ifEmpty { "Kanal ${list.size + 1}" }, trimmed, sourceName))
                    currentName = ""
                }
            }
            reader.close()
        } catch (_: Exception) {}
        return list
    }

    private fun fetchAllPlaylistsMerged() {
        val snapshot = playlists.toList()
        txtNowPlaying.text = "⏳ Tüm listeler birleştiriliyor..."
        Thread {
            val merged = mutableListOf<ChannelItem>()
            val seenUrls = HashSet<String>()
            for (pl in snapshot) {
                for (ch in parseM3uFromUrl(pl.url, pl.name)) {
                    if (seenUrls.add(ch.url)) merged.add(ch)
                }
            }
            merged.sortBy { it.name.lowercase(Locale.getDefault()) }
            mainHandler.post {
                allChannels.clear(); allChannels.addAll(merged)
                filterChannels(editChannelSearch.text.toString())
                if (filteredChannels.isNotEmpty()) playChannelAt(0)
                else txtNowPlaying.text = "⚠ Kanal bulunamadı"
            }
        }.start()
    }

    private fun fetchSinglePlaylist(index: Int) {
        if (index !in playlists.indices) return
        val pl = playlists[index]
        txtNowPlaying.text = "⏳ ${pl.name} yükleniyor..."
        Thread {
            val parsed = parseM3uFromUrl(pl.url, pl.name)
            mainHandler.post {
                allChannels.clear(); allChannels.addAll(parsed)
                filterChannels(editChannelSearch.text.toString())
                if (filteredChannels.isNotEmpty()) playChannelAt(0)
                else txtNowPlaying.text = "⚠ Liste yüklenemedi"
            }
        }.start()
    }

    private fun filterChannels(query: String) {
        val pack = currentPack()
        val q = query.trim().lowercase(Locale.getDefault())
        val matched = allChannels.filter { q.isEmpty() || it.name.lowercase(Locale.getDefault()).contains(q) }

        // Favori kanalları otomatik olarak en üste sabitle
        filteredChannels.clear()
        filteredChannels.addAll(matched.sortedByDescending { isFavorite(it.url) })
        currentChannelIndex = filteredChannels.indexOfFirst { it.url == currentPlayingChannel?.url }

        val badgeColors = intArrayOf(0xFF0284C7.toInt(), 0xFFDC2626.toInt(), 0xFF059669.toInt(), 0xFFD97706.toInt(), 0xFF7C3AED.toInt())
        listIptvChannels.adapter = object : ArrayAdapter<ChannelItem>(context, R.layout.item_channel_row, filteredChannels) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_channel_row, parent, false)
                val item = filteredChannels[position]
                val rowRoot = view.findViewById(R.id.channelRowRoot) as LinearLayout
                val txtBadge = view.findViewById(R.id.txtChBadge) as TextView
                val txtName = view.findViewById(R.id.txtChName) as TextView
                val txtSub = view.findViewById(R.id.txtChSub) as TextView
                val btnStar = view.findViewById(R.id.btnFavStar) as TextView

                val isPlaying = currentPlayingChannel?.url == item.url
                if (isPlaying) {
                    rowRoot.background = ThemeEngine.accentButton3D(context, pack, 10f)
                    txtName.setTextColor(0xFFFFFFFF.toInt())
                    txtSub.setTextColor(0xFFE2E8F0.toInt())
                } else {
                    rowRoot.background = ThemeEngine.roundedBox(context, pack.cardBg, pack.cardBorder, 10f)
                    txtName.setTextColor(pack.textPrimary)
                    txtSub.setTextColor(pack.textSecondary)
                }

                val bCol = badgeColors[position % badgeColors.size]
                txtBadge.background = ThemeEngine.roundedBox(context, bCol, bCol, 8f)
                txtBadge.text = item.name.take(2).uppercase(Locale.getDefault())
                txtName.text = if (isPlaying) "▶ ${item.name}" else item.name
                txtSub.text = item.sourceName

                val fav = isFavorite(item.url)
                btnStar.text = if (fav) "★" else "☆"
                btnStar.setTextColor(if (fav) 0xFFF59E0B.toInt() else if (isPlaying) 0xFFFFFFFF.toInt() else pack.textSecondary)
                btnStar.setOnClickListener { toggleFavorite(item) }
                return view
            }
        }
    }

    // =========================================================
    // GALERİ, WEB & AYARLAR
    // =========================================================
    private fun showGalleryPanel() {
        stopAllBackgroundMedia()
        animateSmoothEntry(panelGallery)
        reloadGallery()
    }

    fun reloadGallery() {
        val pack = currentPack()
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
                    galleryFiles.add(MediaFileItem(cursor.getString(nameCol) ?: "Medya", ContentUris.withAppendedId(uri, cursor.getLong(idCol)), currentGalleryType))
                    count++
                }
            }
        } catch (_: Exception) {}

        for ((b, t) in listOf(btnGalVideos to "video", btnGalAudio to "audio", btnGalImages to "image")) {
            if (t == currentGalleryType) {
                b.background = ThemeEngine.accentButton3D(context, pack, 10f); b.setTextColor(0xFFFFFFFF.toInt())
            } else styleCardBtn(b, pack)
        }

        val labels = if (galleryFiles.isEmpty()) listOf("Dosya yok veya izin gerekli") else galleryFiles.map { it.title }
        listGalleryItems.adapter = object : ArrayAdapter<String>(context, android.R.layout.simple_list_item_1, labels) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                v.setTextColor(pack.textPrimary)
                v.background = ThemeEngine.roundedBox(context, pack.cardBg, pack.cardBorder, 8f)
                return v
            }
        }
    }

    private fun playGalleryItem(item: MediaFileItem) {
        if (item.type == "image") {
            galleryPlayer?.stop()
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

    private fun openWeb(url: String, showBar: Boolean, appKey: String) {
        stopAllBackgroundMedia()
        activeWebAppKey = appKey
        btnWebCredentials.visibility = if (appKey == "netflix" || appKey == "bein") View.VISIBLE else View.GONE
        browserBar.visibility = if (showBar) View.VISIBLE else View.GONE
        animateSmoothEntry(panelWeb)
        webView.onResume()
        webView.loadUrl(url)
    }

    private fun showSettingsPanel(initialTab: Int) {
        stopAllBackgroundMedia()
        animateSmoothEntry(panelSettings)
        editKokpitUrl.setText(getProfilePrefs().getString("kokpit_url", "https://veloce-auto.ai.studio"))
        val mail = licenseManager.getLoggedInEmail() ?: ""
        txtAccountEmail.text = "👤 $mail"
        val isAdmin = licenseManager.isAdmin(mail)
        adminPanelBox.visibility = if (isAdmin) View.VISIBLE else View.GONE
        adminKokpitConfigBox.visibility = if (isAdmin) View.VISIBLE else View.GONE
        if (isAdmin) renderAdminKeys()
        renderSettingsPlaylists()
        showSettingsTab(initialTab)
        updateLicenseIndicators()
    }

    private fun showSettingsTab(index: Int) {
        currentSettingsTab = index
        val pack = currentPack()
        secM3u.visibility = if (index == 0) View.VISIBLE else View.GONE
        secXtream.visibility = if (index == 1) View.VISIBLE else View.GONE
        secThemes.visibility = if (index == 2) View.VISIBLE else View.GONE
        secLicense.visibility = if (index == 3) View.VISIBLE else View.GONE
        secGeneral.visibility = if (index == 4) View.VISIBLE else View.GONE

        val tabs = listOf(tabM3u, tabXtream, tabThemes, tabLicense, tabGeneral)
        for (i in tabs.indices) {
            if (i == index) {
                tabs[i].background = ThemeEngine.accentButton3D(context, pack, 10f)
                tabs[i].setTextColor(0xFFFFFFFF.toInt())
            } else styleCardBtn(tabs[i], pack)
        }
    }

    private fun styleAdminPlanButtons() {
        val pack = currentPack()
        for ((b, code) in listOf(btnPlanUnl to "UNL1", btnPlanYr to "YR01", btnPlanMo to "MO01")) {
            if (code == selectedAdminPlan) {
                b.background = ThemeEngine.accentButton3D(context, pack, 8f); b.setTextColor(0xFFFFFFFF.toInt())
            } else styleCardBtn(b, pack)
        }
    }

    private fun renderAdminKeys() {
        val pack = currentPack()
        adminKeysContainer.removeAllViews()
        val list = licenseManager.getAdminGeneratedLicenses()
        if (list.isEmpty()) {
            adminKeysContainer.addView(TextView(context).apply {
                text = "Henüz üretilen lisans anahtarı yok."
                textSize = 12f; setTextColor(pack.textSecondary); setPadding(8, 8, 8, 8)
            })
            return
        }
        for (item in list) {
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(16, 12, 16, 12)
                background = ThemeEngine.roundedBox(context, pack.inputBg, pack.cardBorder, 10f)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 10 }
            }
            val info = TextView(context).apply {
                val st = if (item.status == "REVOKED") "İPTAL" else item.planCode
                text = "${item.key} [$st]\n${item.targetEmail} • ${item.note}"
                textSize = 11f; setTextColor(pack.textPrimary)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val copyBtn = Button(context).apply {
                text = "📋 Kopyala"; textSize = 10f; isAllCaps = false
                background = ThemeEngine.accentButton3D(context, pack, 8f); setTextColor(0xFFFFFFFF.toInt())
                setPadding(14, 0, 14, 0)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 72).apply { rightMargin = 6 }
                setOnClickListener {
                    copyToClipboard(item.key)
                    Toast.makeText(context, "Kopyalandı: ${item.key}", Toast.LENGTH_SHORT).show()
                }
            }
            val delBtn = Button(context).apply {
                text = "🗑"; textSize = 12f
                background = ThemeEngine.card3D(context, pack, 8f); setTextColor(pack.textPrimary)
                layoutParams = LinearLayout.LayoutParams(72, 72)
                setOnClickListener { licenseManager.deleteLicense(item.key); renderAdminKeys() }
            }
            row.addView(info); row.addView(copyBtn); row.addView(delBtn)
            adminKeysContainer.addView(row)
        }
    }

    private fun copyToClipboard(text: String) {
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("Lisans Anahtarı", text))
    }

    fun release() {
        mainHandler.removeCallbacks(tickerRunnable)
        stopAllBackgroundMedia()
        exoPlayer?.release(); exoPlayer = null
        galleryPlayer?.release(); galleryPlayer = null
    }
}
