package com.kyro.rollofnations2d

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Deterministic Burmese display formatting. Raw model values remain unchanged. */
object MyanmarFormatter {
    private val digits = charArrayOf('၀','၁','၂','၃','၄','၅','၆','၇','၈','၉')
    private val months = mapOf(
        1 to "ဇန်နဝါရီ", 2 to "ဖေဖော်ဝါရီ", 3 to "မတ်", 4 to "ဧပြီ",
        5 to "မေ", 6 to "ဇွန်", 7 to "ဇူလိုင်", 8 to "ဩဂုတ်",
        9 to "စက်တင်ဘာ", 10 to "အောက်တိုဘာ", 11 to "နိုဝင်ဘာ", 12 to "ဒီဇင်ဘာ"
    )
    private val knownPhrases = mapOf(
        "data unavailable" to "အချက်အလက် မရရှိပါ",
        "unavailable" to "မရရှိပါ",
        "data pending" to "အချက်အလက် မရရှိသေးပါ",
        "unknown" to "မသိရှိရပါ",
        "no regular military forces" to "ပုံမှန်စစ်တပ် ဖွဲ့စည်းထားခြင်း မရှိပါ",
        "no conventional military" to "သမားရိုးကျ စစ်တပ်ဖွဲ့စည်းပုံ မရှိပါ",
        "no military forces" to "စစ်တပ်ဖွဲ့စည်းထားခြင်း မရှိပါ",
        "not available in source" to "မူရင်းရင်းမြစ်တွင် အချက်အလက် မရရှိပါ",
        "not applicable" to "သက်ဆိုင်မှု မရှိပါ"
    )

    fun toMyanmarDigits(input: Any?): String {
        if (input == null) return ""
        return input.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    fun formatIsoDateToMyanmar(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "အချက်အလက် မရရှိပါ"
        val date = runCatching { LocalDate.parse(isoDate.trim()) }.getOrNull()
            ?: return toMyanmarDigits(isoDate)
        return formatDate(date)
    }

    fun formatNumber(number: Number?): String {
        if (number == null) return "မရရှိပါ"
        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = if (number.toDouble() % 1.0 == 0.0) "#,##0" else "#,##0.##"
        val formatted = DecimalFormat(pattern, symbols).format(number)
        return toMyanmarDigits(formatted)
    }

    fun formatPercent(value: Number?): String =
        if (value == null) "မရရှိပါ" else "${formatNumber(value)}%"

    /** Formats dates and digits in a Burmese UI string without changing stored source data. */
    fun formatText(input: String?, language: String): String {
        if (input.isNullOrEmpty() || language != "my") return input.orEmpty()
        var output = input
        val isoDatePattern = Regex("\\b\\d{4}-\\d{2}-\\d{2}\\b")
        output = isoDatePattern.replace(output) { match -> formatIsoDateToMyanmar(match.value) }
        val usDatePattern = Regex("\\b(\\d{1,2})/(\\d{1,2})/(\\d{4})\\b")
        output = usDatePattern.replace(output) { match ->
            val month = match.groupValues[1].toIntOrNull()
            val day = match.groupValues[2].toIntOrNull()
            val year = match.groupValues[3].toIntOrNull()
            if (month != null && month in 1..12 && day != null && day in 1..31 && year != null) {
                "${toMyanmarDigits(year)} ခုနှစ်၊ ${months[month]} ${toMyanmarDigits(day)} ရက်"
            } else match.value
        }
        knownPhrases.entries.sortedByDescending { it.key.length }.forEach { (english, burmese) ->
            output = Regex(Regex.escape(english), RegexOption.IGNORE_CASE).replace(output, burmese)
        }
        return toMyanmarDigits(output)
    }

    private fun formatDate(date: LocalDate): String {
        val month = months[date.monthValue] ?: date.monthValue.toString()
        return "${toMyanmarDigits(date.year)} ခုနှစ်၊ $month ${toMyanmarDigits(date.dayOfMonth)} ရက်"
    }
}
