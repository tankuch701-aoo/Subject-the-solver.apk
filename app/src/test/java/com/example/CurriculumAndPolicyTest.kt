package com.example

import com.example.data.curriculum.AppStrings
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.KhmerOutputSanitizer
import com.example.data.curriculum.RegionPolicy
import com.example.data.curriculum.SubjectCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CurriculumAndPolicyTest {

    @Test
    fun thailandAndThaiAreStrictlyDisallowed() {
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("Thailand"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("thai"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("th"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("ប្រទេសថៃ"))
        assertTrue(RegionPolicy.isDisallowedQueryOrCode("ประเทศไทย"))

        assertFalse(RegionPolicy.isDisallowedQueryOrCode("Cambodia"))
        assertFalse(RegionPolicy.isDisallowedQueryOrCode("km"))
        assertFalse(RegionPolicy.isDisallowedQueryOrCode("Japan"))
    }

    @Test
    fun catalogExcludesThailandAndSupportsGlobalCountries() {
        assertNull(CurriculumCatalog.findCountryByCode("TH"))
        assertNull(CurriculumCatalog.findLanguageByCode("th"))
        assertTrue(CurriculumCatalog.filterCountries("Thailand").isEmpty())
        assertTrue(CurriculumCatalog.filterLanguages("Thai").isEmpty())
        assertTrue(CurriculumCatalog.countries.size >= 15)
        assertTrue(CurriculumCatalog.globalLanguages.size >= 15)
    }

    @Test
    fun restrictedDeviceLocaleFallsBackSafely() {
        val thLocale = Locale.Builder().setLanguage("th").setRegion("TH").build()
        assertTrue(RegionPolicy.isDeviceLocaleRestricted(thLocale))
        assertEquals("KH", RegionPolicy.resolveSafeDefaultCountryCode(thLocale))
        assertEquals("km", RegionPolicy.resolveSafeDefaultLanguageCode(thLocale))
    }

    @Test
    fun cambodiaCurriculumPrioritizesStemAndKhmerLiterature() {
        val kh = CurriculumCatalog.findCountryByCode("KH")!!
        val sorted = CurriculumCatalog.sortedSubjectsForCountry(kh)
        assertEquals(SubjectCategory.ALL, sorted[0])
        assertEquals(SubjectCategory.MATHEMATICS, sorted[1])
        assertEquals(SubjectCategory.LITERATURE, sorted[2])
        assertEquals(SubjectCategory.PHYSICS, sorted[3])
    }

    @Test
    fun appStringsProvideLocalizedTitles() {
        assertEquals("ដោះស្រាយលំហាត់", AppStrings.forLanguage("km").appTitle)
        assertEquals("ដោះស្រាយលំហាត់", AppStrings.forLanguage("en").appTitle)
        assertTrue(AppStrings.forLanguage("fr").takePhoto.contains("photo", ignoreCase = true))
    }

    @Test
    fun khmerSanitizerRemovesDisallowedSigns() {
        val raw = """
            ### **រូបមន្តគណិតវិទ្យា**
            * ចម្លើយ៖ \frac{a}{b} និង 2 * 3 = 6 {តម្លៃ}
        """.trimIndent()
        val cleaned = KhmerOutputSanitizer.sanitizeIfKhmer(raw, "KH", "km")
        assertFalse(KhmerOutputSanitizer.containsDisallowedSigns(cleaned))
        assertFalse(cleaned.contains('*'))
        assertFalse(cleaned.contains('#'))
        assertFalse(cleaned.contains('{'))
        assertFalse(cleaned.contains('}'))
        assertTrue(cleaned.contains("2 × 3"))
        assertTrue(cleaned.contains("(a)/(b)"))
    }
}
