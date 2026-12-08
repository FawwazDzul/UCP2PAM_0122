package com.example.ucp2pam_0122.data.repository

import com.example.ucp2pam_0122.data.model.HewanDto
import com.example.ucp2pam_0122.data.model.HewanRequest
import com.example.ucp2pam_0122.data.remote.ApiService
import com.example.ucp2pam_0122.util.ApiResult
import com.example.ucp2pam_0122.util.FormatUtils

class HewanRepository(
    private val apiService: ApiService
) {

    suspend fun getHewanList(
        search: String? = null,
        status: String? = null
    ): ApiResult<List<HewanDto>> {
        return try {
            val cleanSearch = search?.trim()?.ifBlank { null }
            val cleanStatus = status?.trim()?.ifBlank { null }
            val response = apiService.getHewanList(search = cleanSearch, status = cleanStatus)
            if (response.isSuccessful) {
                val items = response.body()?.data.orEmpty()
                ApiResult.Success(data = items, message = response.body()?.message)
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Gagal mengambil data ternak"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            if (response.isSuccessful) {
                val item = response.body()?.data
                if (item != null) {
                    ApiResult.Success(data = item, message = response.body()?.message)
                } else {
                    ApiResult.Error(message = "Detail hewan tidak ditemukan", code = 404)
                }
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Gagal memuat detail hewan"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful) {
                val created = response.body()?.data
                if (created != null) {
                    ApiResult.Success(
                        data = created,
                        message = response.body()?.message ?: "Data hewan berhasil ditambahkan!"
                    )
                } else {
                    ApiResult.Error(message = "Respon penambahan data kosong", code = response.code())
                }
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Gagal menambah data hewan"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful) {
                val updated = response.body()?.data
                if (updated != null) {
                    ApiResult.Success(
                        data = updated,
                        message = response.body()?.message ?: "Data hewan berhasil diperbarui!"
                    )
                } else {
                    ApiResult.Error(message = "Respon pembaruan data kosong", code = response.code())
                }
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Gagal memperbarui data hewan"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data hewan berhasil dihapus"
                ApiResult.Success(data = msg, message = msg)
            } else {
                ApiResult.Error(
                    message = FormatUtils.extractErrorMessage(response, "Gagal menghapus data hewan"),
                    code = response.code(),
                    isUnauthorized = response.code() == 401 || response.code() == 403
                )
            }
        } catch (e: Exception) {
            ApiResult.Error(message = FormatUtils.mapExceptionMessage(e))
        }
    }
}
