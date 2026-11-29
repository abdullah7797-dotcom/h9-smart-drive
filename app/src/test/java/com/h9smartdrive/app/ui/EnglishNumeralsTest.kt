package com.h9smartdrive.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class EnglishNumeralsTest {
    @Test
    fun convertsArabicIndicDigitsAndSeparators() {
        assertEquals("12,345.67", "١٢٬٣٤٥٫٦٧".toEnglishNumerals())
    }

    @Test
    fun convertsEasternArabicDigits() {
        assertEquals("2025", "۲۰۲۵".toEnglishNumerals())
    }

    @Test
    fun preservesArabicCopyAndLatinDigits() {
        assertEquals("موعد الصلاة 4:57 ص", "موعد الصلاة 4:57 ص".toEnglishNumerals())
    }
}
