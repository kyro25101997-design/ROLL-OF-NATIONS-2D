package com.kyro.rollofnations2d

import android.content.Context
import org.json.JSONObject

/**
 * Optional, pre-translated offline political data. The original English model is never
 * modified; missing translations use a clear Burmese placeholder instead of mixed-language output.
 */
object PoliticalTranslationStore {
    private const val ASSET_NAME = "world_political_my.json"
    @Volatile private var cached: Map<String, Map<String, String>>? = null

    fun load(context: Context): Map<String, Map<String, String>> {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return@synchronized it }
            val parsed = runCatching {
                val raw = context.assets.open(ASSET_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = JSONObject(raw)
                buildMap {
                    val countryKeys = root.keys()
                    while (countryKeys.hasNext()) {
                        val iso = countryKeys.next()
                        val fields = root.optJSONObject(iso) ?: continue
                        val values = buildMap {
                            val keys = fields.keys()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val value = fields.optString(key, "").trim()
                                if (value.isNotEmpty()) put(key, value)
                            }
                        }
                        put(iso, values)
                    }
                }
            }.getOrDefault(emptyMap())
            cached = parsed
            parsed
        }
    }

    fun text(
        translations: Map<String, Map<String, String>>,
        iso3: String,
        field: String,
        source: String,
        language: String
    ): String {
        if (language != "my") return source
        return translations[iso3]?.get(field)?.takeIf { it.isNotBlank() }
            ?: if (source.isBlank()) "" else "မြန်မာဘာသာပြန် အချက်အလက် မရရှိသေးပါ"
    }
}
