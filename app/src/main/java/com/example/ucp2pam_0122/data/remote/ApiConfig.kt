package com.example.ucp2pam_0122.data.remote

object ApiConfig {
    // 10.0.2.2 mengarah ke localhost (127.0.0.1) komputer host dari Android Emulator.
    // Jika demo menggunakan HP fisik via Wi-Fi yang sama, ganti dengan IP LAN laptop (misal: http://192.168.1.10:3000/api/v1/)
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 15L
    const val WRITE_TIMEOUT_SECONDS = 15L
}
