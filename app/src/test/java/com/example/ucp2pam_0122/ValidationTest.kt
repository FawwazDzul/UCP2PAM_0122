package com.example.ucp2pam_0122

import com.example.ucp2pam_0122.data.model.HewanDto
import com.example.ucp2pam_0122.ui.auth.AuthViewModel
import com.example.ucp2pam_0122.ui.hewan.HewanViewModel
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidationTest {

    @Test
    fun loginValidation_acceptsValidCredentials() {
        val error = AuthViewModel.validateLoginInput("admin@ternakku.com", "password123")
        assertNull(error)
    }

    @Test
    fun loginValidation_rejectsInvalidEmailOrBlankPassword() {
        assertNotNull(AuthViewModel.validateLoginInput("", "password123"))
        assertNotNull(AuthViewModel.validateLoginInput("bukan-email", "password123"))
        assertNotNull(AuthViewModel.validateLoginInput("admin@ternakku.com", ""))
    }

    @Test
    fun registerValidation_enforcesBackendRules() {
        assertNull(
            AuthViewModel.validateRegisterInput(
                username = "peternak01",
                email = "peternak01@ternakku.com",
                password = "password123",
                confirmPassword = "password123"
            )
        )
        // Username terlalu pendek / ada spasi
        assertNotNull(
            AuthViewModel.validateRegisterInput("ab", "a@b.com", "password123", "password123")
        )
        assertNotNull(
            AuthViewModel.validateRegisterInput("user satu", "a@b.com", "password123", "password123")
        )
        // Password kurang dari 8 karakter atau konfirmasi tidak cocok
        assertNotNull(
            AuthViewModel.validateRegisterInput("user01", "a@b.com", "1234567", "1234567")
        )
        assertNotNull(
            AuthViewModel.validateRegisterInput("user01", "a@b.com", "password123", "berbeda123")
        )
    }

    @Test
    fun hewanValidation_enforcesRequiredFieldsAndFormats() {
        assertNull(
            HewanViewModel.validateHewanInput(
                nama = "Sapi Limosin",
                jenis = "Sapi",
                hargaText = "25000000",
                tanggalLahir = "2024-05-10",
                status = HewanDto.STATUS_TERSEDIA
            )
        )
        // Tanggal lahir opsional
        assertNull(
            HewanViewModel.validateHewanInput(
                nama = "Kambing Etawa",
                jenis = "Kambing",
                hargaText = "4500000",
                tanggalLahir = "",
                status = HewanDto.STATUS_TERJUAL
            )
        )
        // Invalid inputs
        assertNotNull(HewanViewModel.validateHewanInput("", "Sapi", "1000000", "", "tersedia"))
        assertNotNull(HewanViewModel.validateHewanInput("Sapi", "", "1000000", "", "tersedia"))
        assertNotNull(HewanViewModel.validateHewanInput("Sapi", "Sapi", "0", "", "tersedia"))
        assertNotNull(HewanViewModel.validateHewanInput("Sapi", "Sapi", "1000000", "10-05-2024", "tersedia"))
        assertNotNull(HewanViewModel.validateHewanInput("Sapi", "Sapi", "1000000", "", "status_lain"))
    }
}
