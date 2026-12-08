package com.example.ucp2pam_0122.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = STATUS_TERSEDIA,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    val isTersedia: Boolean
        get() = status.equals(STATUS_TERSEDIA, ignoreCase = true)

    companion object {
        const val STATUS_TERSEDIA = "tersedia"
        const val STATUS_TERJUAL = "terjual"
    }
}

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: String = HewanDto.STATUS_TERSEDIA
)

data class HewanListResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = true,
    val message: String? = null,
    val data: HewanDto? = null
)

data class DeleteHewanResponse(
    val success: Boolean = true,
    val message: String? = null
)
