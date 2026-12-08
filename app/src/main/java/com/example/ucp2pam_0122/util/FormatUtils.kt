package com.example.ucp2pam_0122.util

import com.example.ucp2pam_0122.data.model.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object FormatUtils {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")
    private val rupiahFormatter = NumberFormat.getCurrencyInstance(indonesiaLocale).apply {
        maximumFractionDigits = 0
    }
    private val inputDateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.US)
    private val displayDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", indonesiaLocale)
    private val gson = Gson()

    fun formatRupiah(amount: Long): String {
        return rupiahFormatter.format(amount).replace("Rp", "Rp ")
            .replace("  ", " ")
            .trim()
    }

    fun formatDateDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Belum diisi"
        return try {
            val clean = isoDate.take(10)
            val parsed = LocalDate.parse(clean, inputDateFormatter)
            parsed.format(displayDateFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun isValidIsoDate(input: String): Boolean {
        if (input.isBlank()) return true
        return try {
            LocalDate.parse(input.trim(), inputDateFormatter)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun <T> extractErrorMessage(response: Response<T>, fallback: String = "Terjadi kesalahan"): String {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!rawBody.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(rawBody, ApiErrorResponse::class.java)
                val firstValidation = parsed.errors?.firstOrNull()?.msg
                if (!firstValidation.isNullOrBlank()) return firstValidation
                if (!parsed.message.isNullOrBlank()) return parsed.message
            } catch (_: Exception) {
                // Ignore JSON parse fallback
            }
        }
        return when (response.code()) {
            401 -> "Sesi tidak ditemukan. Silakan login terlebih dahulu."
            403 -> "Sesi kadaluarsa atau tidak valid. Silakan login ulang."
            404 -> "Data tidak ditemukan."
            in 500..599 -> "Server sedang bermasalah (${response.code()})."
            else -> fallback
        }
    }

    fun mapExceptionMessage(e: Throwable): String {
        return when (e) {
            is IOException -> "Gagal terhubung ke server. Pastikan XAMPP MySQL & Backend Node.js berjalan."
            else -> e.localizedMessage ?: "Terjadi kesalahan tak terduga."
        }
    }
}
