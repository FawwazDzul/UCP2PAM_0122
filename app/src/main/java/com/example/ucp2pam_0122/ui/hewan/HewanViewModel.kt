package com.example.ucp2pam_0122.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0122.data.model.HewanDto
import com.example.ucp2pam_0122.data.model.HewanRequest
import com.example.ucp2pam_0122.data.repository.HewanRepository
import com.example.ucp2pam_0122.util.ApiResult
import com.example.ucp2pam_0122.util.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanUiState(
    val hewanList: List<HewanDto> = emptyList(),
    val selectedHewan: HewanDto? = null,
    val searchQuery: String = "",
    val selectedStatusFilter: String? = null,
    val isLoadingList: Boolean = false,
    val isLoadingDetail: Boolean = false,
    val isSubmitting: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val operationCompleted: Boolean = false,
    val unauthorizedError: String? = null
) {
    val totalCount: Int get() = hewanList.size
    val availableCount: Int get() = hewanList.count { it.isTersedia }
    val soldCount: Int get() = hewanList.count { !it.isTersedia }
}

class HewanViewModel(
    private val hewanRepository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    private var searchDebounceJob: Job? = null

    fun loadHewanList(
        search: String = _uiState.value.searchQuery,
        status: String? = _uiState.value.selectedStatusFilter
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingList = true, errorMessage = null) }
            when (val result = hewanRepository.getHewanList(search = search, status = status)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            hewanList = result.data,
                            isLoadingList = false,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    handleApiError(result) {
                        it.copy(isLoadingList = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(350L)
            loadHewanList(search = query, status = _uiState.value.selectedStatusFilter)
        }
    }

    fun onStatusFilterChange(status: String?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
        searchDebounceJob?.cancel()
        loadHewanList(search = _uiState.value.searchQuery, status = status)
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            // Tampilkan data cache lebih dulu bila tersedia agar transisi cepat, lalu sinkronisasi dari backend
            val cached = _uiState.value.hewanList.find { it.id == id }
            _uiState.update {
                it.copy(
                    selectedHewan = cached,
                    isLoadingDetail = true,
                    errorMessage = null
                )
            }
            when (val result = hewanRepository.getHewanById(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedHewan = result.data,
                            isLoadingDetail = false,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    handleApiError(result) {
                        it.copy(isLoadingDetail = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        hargaText: String,
        tanggalLahir: String,
        status: String
    ) {
        val validationError = validateHewanInput(nama, jenis, hargaText, tanggalLahir, status)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            harga = hargaText.trim().toLong(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            status = status
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, operationCompleted = false)
            }
            when (val result = hewanRepository.createHewan(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = result.data,
                            successMessage = result.message ?: "Hewan berhasil ditambahkan!",
                            operationCompleted = true,
                            errorMessage = null
                        )
                    }
                    loadHewanList()
                }
                is ApiResult.Error -> {
                    handleApiError(result) {
                        it.copy(isSubmitting = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        hargaText: String,
        tanggalLahir: String,
        status: String
    ) {
        val validationError = validateHewanInput(nama, jenis, hargaText, tanggalLahir, status)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            harga = hargaText.trim().toLong(),
            tanggalLahir = tanggalLahir.trim().ifBlank { null },
            status = status
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmitting = true, errorMessage = null, operationCompleted = false)
            }
            when (val result = hewanRepository.updateHewan(id, request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedHewan = result.data,
                            successMessage = result.message ?: "Data hewan berhasil diperbarui!",
                            operationCompleted = true,
                            errorMessage = null
                        )
                    }
                    loadHewanList()
                }
                is ApiResult.Error -> {
                    handleApiError(result) {
                        it.copy(isSubmitting = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isDeleting = true, errorMessage = null, operationCompleted = false)
            }
            when (val result = hewanRepository.deleteHewan(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            selectedHewan = null,
                            hewanList = it.hewanList.filterNot { item -> item.id == id },
                            successMessage = result.message ?: "Data hewan berhasil dihapus",
                            operationCompleted = true,
                            errorMessage = null
                        )
                    }
                    loadHewanList()
                }
                is ApiResult.Error -> {
                    handleApiError(result) {
                        it.copy(isDeleting = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun clearSelectedHewan() {
        _uiState.update { it.copy(selectedHewan = null) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun consumeOperationCompleted() {
        _uiState.update { it.copy(operationCompleted = false) }
    }

    fun consumeUnauthorizedError() {
        _uiState.update { it.copy(unauthorizedError = null) }
    }

    fun resetState() {
        searchDebounceJob?.cancel()
        _uiState.value = HewanUiState()
    }

    private fun handleApiError(
        error: ApiResult.Error,
        fallbackUpdate: (HewanUiState) -> HewanUiState
    ) {
        if (error.isUnauthorized) {
            _uiState.update {
                fallbackUpdate(it).copy(unauthorizedError = error.message)
            }
        } else {
            _uiState.update(fallbackUpdate)
        }
    }

    companion object {
        fun validateHewanInput(
            nama: String,
            jenis: String,
            hargaText: String,
            tanggalLahir: String,
            status: String
        ): String? {
            if (nama.trim().isEmpty()) return "Nama hewan wajib diisi."
            if (nama.trim().length > 100) return "Nama hewan maksimal 100 karakter."
            if (jenis.trim().isEmpty()) return "Jenis hewan wajib diisi."
            val parsedPrice = hargaText.trim().toLongOrNull()
            if (parsedPrice == null || parsedPrice <= 0L) {
                return "Harga wajib berupa angka lebih dari 0."
            }
            if (tanggalLahir.isNotBlank() && !FormatUtils.isValidIsoDate(tanggalLahir)) {
                return "Format tanggal lahir harus YYYY-MM-DD (contoh: 2024-05-10)."
            }
            if (status != HewanDto.STATUS_TERSEDIA && status != HewanDto.STATUS_TERJUAL) {
                return "Status hewan tidak valid."
            }
            return null
        }

        fun provideFactory(hewanRepository: HewanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HewanViewModel(hewanRepository) as T
                }
            }
    }
}
