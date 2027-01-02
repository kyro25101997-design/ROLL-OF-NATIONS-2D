package com.kyro.rollofnations2d

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MyanmarFormatterTest {
    @Test fun convertsAsciiDigitsWithoutChangingOtherCharacters() {
        assertEquals("၂၀၂၆ • ၃.၅%", MyanmarFormatter.toMyanmarDigits("2026 • 3.5%"))
    }

    @Test fun formatsIsoDateInBurmese() {
        val value = MyanmarFormatter.formatIsoDateToMyanmar("2027-09-11")
        assertEquals("၂၀၂၇ ခုနှစ်၊ စက်တင်ဘာ ၁၁ ရက်", value)
        assertFalse(value.any { it in '0'..'9' })
        assertFalse(value.any { it in 'A'..'Z' || it in 'a'..'z' })
    }

    @Test fun formatsNumbersAndPercentagesUsingStableUsGrouping() {
        assertEquals("၁,၂၃၄,၅၆၇", MyanmarFormatter.formatNumber(1234567L))
        assertEquals("၃.၅%", MyanmarFormatter.formatPercent(3.5))
    }

    @Test fun localizesCommonStatusPhrases() {
        assertEquals("အချက်အလက် မရရှိပါ", MyanmarFormatter.formatText("Data unavailable", "my"))
        assertEquals("မသိရှိရပါ", MyanmarFormatter.formatText("Unknown", "my"))
        assertEquals("ပုံမှန်စစ်တပ် ဖွဲ့စည်းထားခြင်း မရှိပါ",
            MyanmarFormatter.formatText("No regular military forces", "my"))
    }

    @Test fun convertsUsDateEmbeddedInPoliticalText() {
        val value = MyanmarFormatter.formatText("Election held 8/24/2022", "my")
        assertTrue(value.contains("၂၀၂၂ ခုနှစ်၊ ဩဂုတ် ၂၄ ရက်"))
        assertFalse(value.any { it in '0'..'9' })
    }

    @Test fun englishOutputIsUnchanged() {
        assertEquals("Year 2027", MyanmarFormatter.formatText("Year 2027", "en"))
    }

    @Test fun formatsIsoDatesEmbeddedInText() {
        assertTrue(MyanmarFormatter.formatText("Election: 2027-09-11", "my")
            .contains("၂၀၂၇ ခုနှစ်၊ စက်တင်ဘာ ၁၁ ရက်"))
    }
}
