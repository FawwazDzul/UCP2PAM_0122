package com.example.ucp2pam_0122

import com.example.ucp2pam_0122.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    @Test
    fun formatRupiah_formatsIndonesianCurrencyCleanly() {
        val formatted = FormatUtils.formatRupiah(28500000L)
        assertTrue(formatted.startsWith("Rp"))
        assertTrue(formatted.contains("28.500.000"))
    }

    @Test
    fun formatDateDisplay_formatsIsoDateToIndonesianMonth() {
        val formatted = FormatUtils.formatDateDisplay("2024-05-10")
        assertTrue(formatted.contains("2024"))
        assertTrue(formatted.contains("10"))
    }

    @Test
    fun formatDateDisplay_returnsFallbackWhenBlankOrNull() {
        assertEquals("Belum diisi", FormatUtils.formatDateDisplay(null))
        assertEquals("Belum diisi", FormatUtils.formatDateDisplay(""))
    }

    @Test
    fun isValidIsoDate_acceptsValidAndBlankDates_rejectsInvalid() {
        assertTrue(FormatUtils.isValidIsoDate(""))
        assertTrue(FormatUtils.isValidIsoDate("2024-05-10"))
        assertFalse(FormatUtils.isValidIsoDate("10-05-2024"))
        assertFalse(FormatUtils.isValidIsoDate("2024/05/10"))
        assertFalse(FormatUtils.isValidIsoDate("bukan-tanggal"))
    }
}
