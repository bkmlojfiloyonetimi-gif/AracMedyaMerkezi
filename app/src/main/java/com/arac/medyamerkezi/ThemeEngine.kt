package com.arac.medyamerkezi

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable

object ThemeEngine {

    data class ThemePack(
        val id: String,
        val name: String,
        val isDark: Boolean,
        val bgMain: Int,
        val topBarBg: Int,
        val sidebarBg: Int,
        val cardBg: Int,
        val cardShadow: Int,
        val cardBorder: Int,
        val inputBg: Int,
        val accent: Int,
        val accentDark: Int,
        val textPrimary: Int,
        val textSecondary: Int
    )

    val themes = listOf(
        ThemePack(
            id = "tvbox_dark",
            name = "🌌 TV Box Gece (Premium)",
            isDark = true,
            bgMain = 0xFF090D16.toInt(),
            topBarBg = 0xFF111827.toInt(),
            sidebarBg = 0xFF0E1422.toInt(),
            cardBg = 0xFF151E30.toInt(),
            cardShadow = 0xFF05080F.toInt(),
            cardBorder = 0xFF26344E.toInt(),
            inputBg = 0xFF0F172A.toInt(),
            accent = 0xFF38BDF8.toInt(),
            accentDark = 0xFF0284C7.toInt(),
            textPrimary = 0xFFF8FAFC.toInt(),
            textSecondary = 0xFF94A3B8.toInt()
        ),
        ThemePack(
            id = "emerald_light",
            name = "🌿 Zümrüt Modern (Gündüz)",
            isDark = false,
            bgMain = 0xFFF2F6F5.toInt(),
            topBarBg = 0xFFFFFFFF.toInt(),
            sidebarBg = 0xFFFFFFFF.toInt(),
            cardBg = 0xFFFFFFFF.toInt(),
            cardShadow = 0xFFD5E2DE.toInt(),
            cardBorder = 0xFFDCE7E4.toInt(),
            inputBg = 0xFFF7FAF9.toInt(),
            accent = 0xFF0D9468.toInt(),
            accentDark = 0xFF086B4B.toInt(),
            textPrimary = 0xFF0F172A.toInt(),
            textSecondary = 0xFF64748B.toInt()
        ),
        ThemePack(
            id = "tesla",
            name = "⚡ Tesla Karbon",
            isDark = true,
            bgMain = 0xFF0A0A0C.toInt(),
            topBarBg = 0xFF141418.toInt(),
            sidebarBg = 0xFF111115.toInt(),
            cardBg = 0xFF1A1A20.toInt(),
            cardShadow = 0xFF040406.toInt(),
            cardBorder = 0xFF2D2D36.toInt(),
            inputBg = 0xFF121216.toInt(),
            accent = 0xFFE31937.toInt(),
            accentDark = 0xFF9E1025.toInt(),
            textPrimary = 0xFFFAFAFA.toInt(),
            textSecondary = 0xFFA1A1AA.toInt()
        ),
        ThemePack(
            id = "mercedes",
            name = "✦ Mercedes-Benz MBUX",
            isDark = true,
            bgMain = 0xFF060B17.toInt(),
            topBarBg = 0xFF0D162B.toInt(),
            sidebarBg = 0xFF0A1224.toInt(),
            cardBg = 0xFF121E38.toInt(),
            cardShadow = 0xFF03060E.toInt(),
            cardBorder = 0xFF1E3A68.toInt(),
            inputBg = 0xFF0B1325.toInt(),
            accent = 0xFF00ADEF.toInt(),
            accentDark = 0xFF0077A8.toInt(),
            textPrimary = 0xFFF1F5F9.toInt(),
            textSecondary = 0xFF93C5FD.toInt()
        ),
        ThemePack(
            id = "bmw",
            name = "🏁 BMW M-Sport",
            isDark = true,
            bgMain = 0xFF070D19.toInt(),
            topBarBg = 0xFF0F192E.toInt(),
            sidebarBg = 0xFF0B1426.toInt(),
            cardBg = 0xFF13223D.toInt(),
            cardShadow = 0xFF03070F.toInt(),
            cardBorder = 0xFF253B63.toInt(),
            inputBg = 0xFF0B1426.toInt(),
            accent = 0xFF1C69D4.toInt(),
            accentDark = 0xFF11448C.toInt(),
            textPrimary = 0xFFF8FAFC.toInt(),
            textSecondary = 0xFF94A3B8.toInt()
        ),
        ThemePack(
            id = "audi",
            name = "🔴 Audi Sport",
            isDark = true,
            bgMain = 0xFF0F0F12.toInt(),
            topBarBg = 0xFF18181D.toInt(),
            sidebarBg = 0xFF141418.toInt(),
            cardBg = 0xFF1F1F26.toInt(),
            cardShadow = 0xFF060608.toInt(),
            cardBorder = 0xFF33333E.toInt(),
            inputBg = 0xFF16161B.toInt(),
            accent = 0xFFBB0A30.toInt(),
            accentDark = 0xFF820721.toInt(),
            textPrimary = 0xFFFFFFFF.toInt(),
            textSecondary = 0xFFA1A1AA.toInt()
        ),
        ThemePack(
            id = "porsche",
            name = "🏆 Porsche Altın",
            isDark = true,
            bgMain = 0xFF12100E.toInt(),
            topBarBg = 0xFF1C1916.toInt(),
            sidebarBg = 0xFF171412.toInt(),
            cardBg = 0xFF24201C.toInt(),
            cardShadow = 0xFF080706.toInt(),
            cardBorder = 0xFF3D342C.toInt(),
            inputBg = 0xFF181512.toInt(),
            accent = 0xFFD97706.toInt(),
            accentDark = 0xFF9A5204.toInt(),
            textPrimary = 0xFFFAF8F5.toInt(),
            textSecondary = 0xFFD6C7B2.toInt()
        ),
        ThemePack(
            id = "volvo",
            name = "❄ Volvo Nordic (Açık)",
            isDark = false,
            bgMain = 0xFFEEF2F6.toInt(),
            topBarBg = 0xFFFFFFFF.toInt(),
            sidebarBg = 0xFFF8FAFC.toInt(),
            cardBg = 0xFFFFFFFF.toInt(),
            cardShadow = 0xFFCBD5E1.toInt(),
            cardBorder = 0xFFDCE4EE.toInt(),
            inputBg = 0xFFF8FAFC.toInt(),
            accent = 0xFF0F3A5D.toInt(),
            accentDark = 0xFF09253C.toInt(),
            textPrimary = 0xFF0F172A.toInt(),
            textSecondary = 0xFF64748B.toInt()
        )
    )

    fun byId(id: String?): ThemePack = themes.firstOrNull { it.id == id } ?: themes[0]

    private fun dp(context: Context, value: Float): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun card3D(context: Context, pack: ThemePack, radiusDp: Float = 14f, highlightBorder: Boolean = false): StateListDrawable {
        val r = dp(context, radiusDp).toFloat()
        val shadowOffset = dp(context, 4f)
        val strokeW = dp(context, if (highlightBorder) 2f else 1f)
        val borderCol = if (highlightBorder) pack.accent else pack.cardBorder

        val shadowShape = GradientDrawable().apply {
            setColor(pack.cardShadow)
            cornerRadius = r
        }
        val faceShape = GradientDrawable().apply {
            setColor(pack.cardBg)
            cornerRadius = r
            setStroke(strokeW, borderCol)
        }
        val normalLayer = LayerDrawable(arrayOf(shadowShape, faceShape)).apply {
            setLayerInset(0, 0, shadowOffset, 0, 0)
            setLayerInset(1, 0, 0, 0, shadowOffset)
        }

        val pressedFace = GradientDrawable().apply {
            setColor(pack.cardShadow)
            cornerRadius = r
            setStroke(strokeW, pack.accent)
        }
        val pressedLayer = LayerDrawable(arrayOf(pressedFace)).apply {
            setLayerInset(0, 0, shadowOffset, 0, 0)
        }

        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedLayer)
            addState(intArrayOf(), normalLayer)
        }
    }

    fun accentButton3D(context: Context, pack: ThemePack, radiusDp: Float = 12f): StateListDrawable {
        val r = dp(context, radiusDp).toFloat()
        val off = dp(context, 3f)

        val shadow = GradientDrawable().apply {
            setColor(pack.accentDark)
            cornerRadius = r
        }
        val face = GradientDrawable().apply {
            setColor(pack.accent)
            cornerRadius = r
        }
        val normal = LayerDrawable(arrayOf(shadow, face)).apply {
            setLayerInset(0, 0, off, 0, 0)
            setLayerInset(1, 0, 0, 0, off)
        }
        val pressed = LayerDrawable(arrayOf(shadow)).apply {
            setLayerInset(0, 0, off, 0, 0)
        }
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressed)
            addState(intArrayOf(), normal)
        }
    }

    fun roundedBox(context: Context, fillColor: Int, borderColor: Int, radiusDp: Float = 10f): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fillColor)
            cornerRadius = dp(context, radiusDp).toFloat()
            setStroke(dp(context, 1f), borderColor)
        }
    }
}
