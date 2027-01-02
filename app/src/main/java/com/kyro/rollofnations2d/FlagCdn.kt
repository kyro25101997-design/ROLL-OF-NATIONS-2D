package com.kyro.rollofnations2d

/**
 * Builds FlagCDN image URLs from ISO 3166-1 alpha-2 country codes.
 * Country.flag (Unicode emoji) remains the offline/error fallback.
 */
object FlagCdn {
    private val supportedWidths = setOf(20, 40, 80, 160, 320, 640, 1280, 2560)

    fun url(iso2: String, width: Int = 80): String? {
        val code = iso2.trim().lowercase()
        if (code.length != 2 || !code.all { it in 'a'..'z' }) return null
        if (width !in supportedWidths) return null
        return "https://flagcdn.com/w$width/$code.png"
    }
}
