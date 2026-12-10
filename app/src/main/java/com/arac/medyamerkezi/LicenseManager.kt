package com.arac.medyamerkezi

import android.content.Context
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class LicenseManager(private val context: Context) {

    companion object {
        const val ADMIN_EMAIL = "bkmlojfiloyonetimi@gmail.com"
        private const val SECRET_KEY = "BKM_ARAC_MEDYA_2026_HMAC_SECRET_9941"
        private const val TRIAL_DURATION_MS = 24L * 60L * 60L * 1000L // 24 Saat
        const val DEFAULT_REMOTE_CONFIG_URL =
            "https://raw.githubusercontent.com/bkmlojfiloyonetimi-gif/AracMedyaMerkezi/main/remote_config.json"
    }

    data class GeneratedLicense(
        val key: String,
        val targetEmail: String,
        val planCode: String,
        val note: String,
        val createdAt: Long,
        val expiresAt: Long,
        var status: String // "UNUSED", "ACTIVE", "REVOKED"
    )

    data class AccessStatus(
        val isAllowed: Boolean,
        val isAdmin: Boolean,
        val isLicensed: Boolean,
        val remainingTrialMs: Long,
        val planLabel: String,
        val deviceId: String
    )

    private fun globalPrefs() = context.getSharedPreferences("AracMedya_SecureGlobal", Context.MODE_PRIVATE)

    private fun userPrefs(email: String) = context.getSharedPreferences(
        "AracMedya_Lic_${email.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "_")}",
        Context.MODE_PRIVATE
    )

    fun getDeviceId(): String {
        val raw = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN"
        val hash = hmacHex(raw, "DEV").uppercase(Locale.ROOT)
        return "CAR-${hash.substring(0, 4)}-${hash.substring(4, 8)}"
    }

    fun getLoggedInEmail(): String? {
        val mail = globalPrefs().getString("logged_in_email", null)?.trim()
        return if (mail.isNullOrEmpty()) null else mail
    }

    fun setLoggedInEmail(email: String) {
        val clean = email.trim().lowercase(Locale.ROOT)
        globalPrefs().edit().putString("logged_in_email", clean).apply()
        ensureTrialStarted(clean)
    }

    fun logout() {
        globalPrefs().edit().remove("logged_in_email").apply()
    }

    fun isAdmin(email: String?): Boolean {
        return email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true
    }

    private fun requireAdmin(): Boolean = isAdmin(getLoggedInEmail())

    // =========================================================
    // MERKEZİ UYGULAMA ADI (YÖNETİCİ YETKİLİ + BULUT SENKRON)
    // =========================================================
    fun getAppName(): String {
        return globalPrefs().getString("global_app_name", "MEDIA CAR")?.takeIf { it.isNotBlank() } ?: "MEDIA CAR"
    }

    fun setAppName(newName: String): Boolean {
        if (!requireAdmin()) return false
        val clean = newName.trim()
        if (clean.isEmpty()) return false
        globalPrefs().edit().putString("global_app_name", clean).apply()
        return true
    }

    fun getRemoteConfigUrl(): String {
        return globalPrefs().getString("remote_config_url", DEFAULT_REMOTE_CONFIG_URL)
            ?.takeIf { it.isNotBlank() } ?: DEFAULT_REMOTE_CONFIG_URL
    }

    fun setRemoteConfigUrl(url: String): Boolean {
        if (!requireAdmin()) return false
        val clean = url.trim()
        globalPrefs().edit().putString("remote_config_url", clean.ifEmpty { DEFAULT_REMOTE_CONFIG_URL }).apply()
        return true
    }

    fun syncRemoteAppName(onUpdated: (String) -> Unit) {
        val targetUrl = getRemoteConfigUrl()
        Thread {
            try {
                val conn = URL(targetUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                conn.setRequestProperty("Cache-Control", "no-cache")
                if (conn.responseCode == 200) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    val json = JSONObject(body)
                    val remoteName = json.optString("appName", "").trim()
                    if (remoteName.isNotEmpty() && remoteName != getAppName()) {
                        globalPrefs().edit().putString("global_app_name", remoteName).apply()
                        onUpdated(remoteName)
                    }
                }
            } catch (_: Exception) {}
        }.start()
    }

    fun pushAppNameToCloud(newName: String, onDone: (Boolean, String) -> Unit) {
        if (!requireAdmin()) {
            onDone(false, "Bu işlem için yönetici yetkisi gereklidir.")
            return
        }
        val urlStr = getRemoteConfigUrl()
        if (!urlStr.contains("script.google.com")) {
            onDone(true, "Yerel ad güncellendi. Tüm telefonlarda otomatik değişmesi için GitHub'daki remote_config.json dosyasını veya Apps Script bağlantısını güncelleyin.")
            return
        }
        Thread {
            try {
                val conn = URL(urlStr).openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                val payload = JSONObject().apply {
                    put("appName", newName)
                    put("adminEmail", ADMIN_EMAIL)
                    put("sig", hmacHex("$ADMIN_EMAIL|$newName", "APPNAME"))
                }
                OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
                val ok = conn.responseCode in 200..302
                onDone(ok, if (ok) "Uygulama adı buluta yayınlandı! Tüm cihazlarda güncellenecek." else "Bulut güncellemesi başarısız (Kod: ${conn.responseCode})")
            } catch (e: Exception) {
                onDone(false, "Bulut bağlantısı kurulamadı; sadece bu cihazda güncellendi.")
            }
        }.start()
    }

    // =========================================================
    // LİSANS & DENEME KONTROLÜ
    // =========================================================
    private fun ensureTrialStarted(email: String) {
        if (isAdmin(email)) return
        val prefs = userPrefs(email)
        if (!prefs.contains("trial_start")) {
            val now = System.currentTimeMillis()
            val sig = hmacHex("$email|$now|${getDeviceId()}", "TRIAL")
            prefs.edit()
                .putLong("trial_start", now)
                .putString("trial_sig", sig)
                .apply()
        }
    }

    fun checkAccess(email: String?): AccessStatus {
        val devId = getDeviceId()
        if (email.isNullOrBlank()) {
            return AccessStatus(false, false, false, 0L, "Giriş Gerekli", devId)
        }
        val clean = email.trim().lowercase(Locale.ROOT)
        if (isAdmin(clean)) {
            return AccessStatus(true, true, true, 0L, "Yönetici (Sınırsız)", devId)
        }

        val prefs = userPrefs(clean)

        val savedKey = prefs.getString("active_license_key", null)
        val savedExp = prefs.getLong("active_license_exp", 0L)
        val savedSig = prefs.getString("active_license_sig", null)
        if (!savedKey.isNullOrEmpty() && savedSig != null) {
            val expectedSig = hmacHex("$clean|$savedKey|$savedExp|$devId", "ACT")
            val validKey = verifyKeyForEmail(savedKey, clean)
            if (savedSig == expectedSig && validKey != null) {
                if (savedExp == 0L || System.currentTimeMillis() < savedExp) {
                    val label = when (validKey) {
                        "UNL1" -> "Sınırsız Lisans"
                        "YR01" -> "Senelik Lisans"
                        else -> "Aylık Lisans"
                    }
                    return AccessStatus(true, false, true, 0L, label, devId)
                }
            }
        }

        ensureTrialStarted(clean)
        val trialStart = prefs.getLong("trial_start", 0L)
        val trialSig = prefs.getString("trial_sig", "")
        val expectedTrialSig = hmacHex("$clean|$trialStart|$devId", "TRIAL")
        if (trialSig != expectedTrialSig || trialStart <= 0L) {
            return AccessStatus(false, false, false, 0L, "Deneme Doğrulanamadı", devId)
        }

        val elapsed = System.currentTimeMillis() - trialStart
        val remaining = TRIAL_DURATION_MS - elapsed
        return if (remaining > 0L && elapsed >= 0L) {
            AccessStatus(true, false, false, remaining, "24 Saat Ücretsiz Deneme", devId)
        } else {
            AccessStatus(false, false, false, 0L, "Deneme Süresi Doldu", devId)
        }
    }

    fun getEffectiveStatus(item: GeneratedLicense): String {
        if (item.status == "REVOKED") return "REVOKED"
        if (item.expiresAt > 0L && System.currentTimeMillis() > item.expiresAt) return "EXPIRED"
        if (item.status == "ACTIVE") return "ACTIVE"
        return "UNUSED"
    }

    fun formatDate(ms: Long): String {
        if (ms <= 0L) return "-"
        return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(ms))
    }

    fun formatExpiry(item: GeneratedLicense): String {
        return if (item.expiresAt <= 0L) "Sınırsız" else formatDate(item.expiresAt)
    }

    fun generateLicenseKey(targetEmail: String, planCode: String, note: String): GeneratedLicense? {
        if (!requireAdmin()) return null
        val cleanMail = targetEmail.trim().lowercase(Locale.ROOT)
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val rnd = Random()
        val nonce = (1..4).map { chars[rnd.nextInt(chars.length)] }.joinToString("")
        val sig = hmacHex("$cleanMail|$planCode|$nonce", "LIC").uppercase(Locale.ROOT)
        val key = "ABOX-$planCode-$nonce-${sig.substring(0, 4)}-${sig.substring(4, 8)}"

        val now = System.currentTimeMillis()
        val exp = when (planCode) {
            "MO01" -> now + 30L * 24 * 60 * 60 * 1000
            "YR01" -> now + 365L * 24 * 60 * 60 * 1000
            else -> 0L
        }

        val item = GeneratedLicense(key, cleanMail, planCode, note.trim(), now, exp, "UNUSED")
        val list = getAdminGeneratedLicenses().toMutableList()
        list.add(0, item)
        saveAdminGeneratedLicenses(list)
        return item
    }

    fun verifyKeyForEmail(rawKey: String, email: String): String? {
        val key = rawKey.trim().uppercase(Locale.ROOT)
        val parts = key.split("-")
        if (parts.size != 5 || parts[0] != "ABOX") return null
        val planCode = parts[1]
        if (planCode != "UNL1" && planCode != "YR01" && planCode != "MO01") return null
        val nonce = parts[2]
        val providedSig = parts[3] + parts[4]
        val cleanMail = email.trim().lowercase(Locale.ROOT)
        val expectedSig = hmacHex("$cleanMail|$planCode|$nonce", "LIC").uppercase(Locale.ROOT).substring(0, 8)
        return if (providedSig == expectedSig) planCode else null
    }

    fun activateLicense(rawKey: String, email: String): Pair<Boolean, String> {
        val cleanMail = email.trim().lowercase(Locale.ROOT)
        val key = rawKey.trim().uppercase(Locale.ROOT)

        val adminList = getAdminGeneratedLicenses().toMutableList()
        val found = adminList.firstOrNull { it.key == key }
        if (found != null && found.status == "REVOKED") {
            return Pair(false, "Bu lisans anahtarı yönetici tarafından iptal edilmiş.")
        }

        val planCode = verifyKeyForEmail(key, cleanMail)
            ?: return Pair(false, "Geçersiz anahtar veya bu Gmail ($cleanMail) ile uyuşmuyor.")

        val now = System.currentTimeMillis()
        val exp = when (planCode) {
            "MO01" -> now + 30L * 24 * 60 * 60 * 1000
            "YR01" -> now + 365L * 24 * 60 * 60 * 1000
            else -> 0L
        }
        val devId = getDeviceId()
        val sig = hmacHex("$cleanMail|$key|$exp|$devId", "ACT")

        userPrefs(cleanMail).edit()
            .putString("active_license_key", key)
            .putLong("active_license_exp", exp)
            .putString("active_license_sig", sig)
            .apply()

        if (found != null) {
            found.status = "ACTIVE"
            saveAdminGeneratedLicenses(adminList)
        }

        val label = when (planCode) {
            "UNL1" -> "Sınırsız"
            "YR01" -> "Senelik (365 Gün)"
            else -> "Aylık (30 Gün)"
        }
        return Pair(true, "$label lisans başarıyla etkinleştirildi!")
    }

    fun getAdminGeneratedLicenses(): List<GeneratedLicense> {
        val jsonStr = globalPrefs().getString("admin_licenses_json", null) ?: return emptyList()
        val result = mutableListOf<GeneratedLicense>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                result.add(
                    GeneratedLicense(
                        o.getString("key"),
                        o.getString("email"),
                        o.getString("plan"),
                        o.optString("note", ""),
                        o.optLong("created", 0L),
                        o.optLong("exp", 0L),
                        o.optString("status", "UNUSED")
                    )
                )
            }
        } catch (_: Exception) {}
        return result
    }

    private fun saveAdminGeneratedLicenses(list: List<GeneratedLicense>) {
        val arr = JSONArray()
        for (it in list) {
            val o = JSONObject()
            o.put("key", it.key)
            o.put("email", it.targetEmail)
            o.put("plan", it.planCode)
            o.put("note", it.note)
            o.put("created", it.createdAt)
            o.put("exp", it.expiresAt)
            o.put("status", it.status)
            arr.put(o)
        }
        globalPrefs().edit().putString("admin_licenses_json", arr.toString()).apply()
    }

    fun revokeLicense(key: String): Boolean {
        if (!requireAdmin()) return false
        val list = getAdminGeneratedLicenses().toMutableList()
        list.firstOrNull { it.key == key }?.status = "REVOKED"
        saveAdminGeneratedLicenses(list)
        return true
    }

    fun deleteLicense(key: String): Boolean {
        if (!requireAdmin()) return false
        val list = getAdminGeneratedLicenses().filter { it.key != key }
        saveAdminGeneratedLicenses(list)
        return true
    }

    fun formatCountdown(ms: Long): String {
        if (ms <= 0L) return "00:00:00"
        val totalSec = ms / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.ROOT, "%02d:%02d:%02d", h, m, s)
    }

    private fun hmacHex(data: String, purpose: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec("$SECRET_KEY|$purpose".toByteArray(), "HmacSHA256"))
        return mac.doFinal(data.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
