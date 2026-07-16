package com.dexextend.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Armazena todas as configurações do DexExtend em SharedPreferences.
 * Centralizado aqui para que o Tile, o MainActivity, o SettingsActivity
 * e o DisplayMonitorService leiam/escrevam sempre da mesma fonte.
 */
enum class DisplayMode { ESPELHADO, ESTENDIDO }

enum class ImageQuality { BAIXA, MEDIA, ALTA }

enum class OutputResolution { AUTO, HD_720P, FULL_HD_1080P, QHD_1440P }

object Prefs {

    private const val FILE_NAME = "dexextend_prefs"

    private const val KEY_ACTIVE = "key_active"
    private const val KEY_AUTO_HDMI = "key_auto_hdmi"
    private const val KEY_KEEP_RUNNING = "key_keep_running"
    private const val KEY_MODE = "key_mode"
    private const val KEY_QUALITY = "key_quality"
    private const val KEY_RESOLUTION = "key_resolution"
    private const val KEY_LOW_LATENCY = "key_low_latency"
    private const val KEY_HIGH_REFRESH = "key_high_refresh"

    // Valores padrão de fábrica, usados também pelo botão "Restaurar"
    private const val DEFAULT_ACTIVE = false
    private const val DEFAULT_AUTO_HDMI = true
    private const val DEFAULT_KEEP_RUNNING = true
    private val DEFAULT_MODE = DisplayMode.ESTENDIDO
    private val DEFAULT_QUALITY = ImageQuality.MEDIA
    private val DEFAULT_RESOLUTION = OutputResolution.AUTO
    private const val DEFAULT_LOW_LATENCY = true
    private const val DEFAULT_HIGH_REFRESH = true

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var Context.isActive: Boolean
        get() = prefs(this).getBoolean(KEY_ACTIVE, DEFAULT_ACTIVE)
        set(value) = prefs(this).edit().putBoolean(KEY_ACTIVE, value).apply()

    var Context.autoActivateOnHdmi: Boolean
        get() = prefs(this).getBoolean(KEY_AUTO_HDMI, DEFAULT_AUTO_HDMI)
        set(value) = prefs(this).edit().putBoolean(KEY_AUTO_HDMI, value).apply()

    var Context.keepRunningInBackground: Boolean
        get() = prefs(this).getBoolean(KEY_KEEP_RUNNING, DEFAULT_KEEP_RUNNING)
        set(value) = prefs(this).edit().putBoolean(KEY_KEEP_RUNNING, value).apply()

    var Context.displayMode: DisplayMode
        get() = DisplayMode.valueOf(
            prefs(this).getString(KEY_MODE, DEFAULT_MODE.name) ?: DEFAULT_MODE.name
        )
        set(value) = prefs(this).edit().putString(KEY_MODE, value.name).apply()

    var Context.imageQuality: ImageQuality
        get() = ImageQuality.valueOf(
            prefs(this).getString(KEY_QUALITY, DEFAULT_QUALITY.name) ?: DEFAULT_QUALITY.name
        )
        set(value) = prefs(this).edit().putString(KEY_QUALITY, value.name).apply()

    var Context.outputResolution: OutputResolution
        get() = OutputResolution.valueOf(
            prefs(this).getString(KEY_RESOLUTION, DEFAULT_RESOLUTION.name) ?: DEFAULT_RESOLUTION.name
        )
        set(value) = prefs(this).edit().putString(KEY_RESOLUTION, value.name).apply()

    var Context.lowLatencyPriority: Boolean
        get() = prefs(this).getBoolean(KEY_LOW_LATENCY, DEFAULT_LOW_LATENCY)
        set(value) = prefs(this).edit().putBoolean(KEY_LOW_LATENCY, value).apply()

    var Context.useHighestRefreshRate: Boolean
        get() = prefs(this).getBoolean(KEY_HIGH_REFRESH, DEFAULT_HIGH_REFRESH)
        set(value) = prefs(this).edit().putBoolean(KEY_HIGH_REFRESH, value).apply()

    fun restoreDefaults(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, DEFAULT_ACTIVE)
            .putBoolean(KEY_AUTO_HDMI, DEFAULT_AUTO_HDMI)
            .putBoolean(KEY_KEEP_RUNNING, DEFAULT_KEEP_RUNNING)
            .putString(KEY_MODE, DEFAULT_MODE.name)
            .putString(KEY_QUALITY, DEFAULT_QUALITY.name)
            .putString(KEY_RESOLUTION, DEFAULT_RESOLUTION.name)
            .putBoolean(KEY_LOW_LATENCY, DEFAULT_LOW_LATENCY)
            .putBoolean(KEY_HIGH_REFRESH, DEFAULT_HIGH_REFRESH)
            .apply()
    }
}
