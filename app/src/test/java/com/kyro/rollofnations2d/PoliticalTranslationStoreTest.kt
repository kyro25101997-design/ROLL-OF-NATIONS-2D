package com.kyro.rollofnations2d

import org.junit.Assert.assertEquals
import org.junit.Test

class PoliticalTranslationStoreTest {
    @Test
    fun usesPretranslatedFullFieldWhenBurmeseIsSelected() {
        val data = mapOf("RUS" to mapOf("militaryBranches" to "ရုရှားဖက်ဒရေးရှင်း လက်နက်ကိုင်တပ်ဖွဲ့များ"))
        assertEquals(
            "ရုရှားဖက်ဒရေးရှင်း လက်နက်ကိုင်တပ်ဖွဲ့များ",
            PoliticalTranslationStore.text(data, "RUS", "militaryBranches", "Russian Armed Forces", "my")
        )
    }

    @Test
    fun preservesEnglishSourceWhenEnglishIsSelected() {
        val data = mapOf("RUS" to mapOf("militaryBranches" to "ရုရှားလက်နက်ကိုင်တပ်ဖွဲ့များ"))
        assertEquals(
            "Russian Armed Forces",
            PoliticalTranslationStore.text(data, "RUS", "militaryBranches", "Russian Armed Forces", "en")
        )
    }

    @Test
    fun missingTranslationUsesExistingMyanmarFallback() {
        val data = emptyMap<String, Map<String, String>>()
        assertEquals(
            "မူရင်းရင်းမြစ်တွင် အချက်အလက် မရရှိပါ",
            PoliticalTranslationStore.text(data, "RUS", "militaryExpenditures", "Not available in source", "my")
        )
    }
}
