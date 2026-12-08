package com.example.ucp2pam_0122

import com.example.ucp2pam_0122.data.model.DeleteHewanResponse
import com.example.ucp2pam_0122.data.model.HewanDetailResponse
import com.example.ucp2pam_0122.data.model.HewanDto
import com.example.ucp2pam_0122.data.model.HewanListResponse
import com.example.ucp2pam_0122.data.model.HewanRequest
import com.example.ucp2pam_0122.data.model.LoginRequest
import com.example.ucp2pam_0122.data.model.LoginResponse
import com.example.ucp2pam_0122.data.model.ProfileResponse
import com.example.ucp2pam_0122.data.model.RegisterRequest
import com.example.ucp2pam_0122.data.model.RegisterResponse
import com.example.ucp2pam_0122.data.remote.ApiService
import com.example.ucp2pam_0122.data.repository.HewanRepository
import com.example.ucp2pam_0122.ui.hewan.HewanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class HewanViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadHewanList_populatesListAndSummaryStats() = runTest {
        val fakeApi = FakeApiService()
        val viewModel = HewanViewModel(HewanRepository(fakeApi))

        viewModel.loadHewanList()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.totalCount)
        assertEquals(1, state.availableCount)
        assertEquals(1, state.soldCount)
    }

    @Test
    fun createAndDeleteHewan_updatesStateAndFlagsOperationCompleted() = runTest {
        val fakeApi = FakeApiService()
        val viewModel = HewanViewModel(HewanRepository(fakeApi))

        viewModel.createHewan(
            nama = "Domba Garut Super",
            jenis = "Domba",
            hargaText = "5500000",
            tanggalLahir = "2024-08-01",
            status = HewanDto.STATUS_TERSEDIA
        )
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.operationCompleted)
        assertEquals(3, viewModel.uiState.value.hewanList.size)

        viewModel.consumeOperationCompleted()
        viewModel.deleteHewan(1)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.operationCompleted)
        assertEquals(2, viewModel.uiState.value.hewanList.size)
    }

    @Test
    fun unauthorizedApiResponse_setsUnauthorizedErrorForAutoLogout() = runTest {
        val fakeApi = FakeApiService(forceUnauthorized = true)
        val viewModel = HewanViewModel(HewanRepository(fakeApi))

        viewModel.loadHewanList()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.unauthorizedError)
    }

    private class FakeApiService(
        private val forceUnauthorized: Boolean = false
    ) : ApiService {
        private val items = mutableListOf(
            HewanDto(1, "Sapi Limosin", "Sapi", "2024-05-10", 28500000, "tersedia"),
            HewanDto(2, "Kambing Etawa", "Kambing", "2024-03-20", 4500000, "terjual")
        )
        private var nextId = 3

        override suspend fun register(request: RegisterRequest): Response<RegisterResponse> =
            Response.success(RegisterResponse(true, "Registrasi Berhasil", null))

        override suspend fun login(request: LoginRequest): Response<LoginResponse> =
            Response.success(LoginResponse(true, "Login Berhasil", "fake-jwt", null))

        override suspend fun getProfile(): Response<ProfileResponse> =
            Response.success(ProfileResponse(true, "OK", null))

        override suspend fun getHewanList(search: String?, status: String?): Response<HewanListResponse> {
            if (forceUnauthorized) {
                return Response.error(
                    401,
                    """{"success":false,"message":"Akses ditolak, token tidak ada"}"""
                        .toResponseBody("application/json".toMediaType())
                )
            }
            val filtered = items.filter { item ->
                val matchesSearch = search.isNullOrBlank() ||
                    item.nama.contains(search, ignoreCase = true) ||
                    item.jenis.contains(search, ignoreCase = true)
                val matchesStatus = status.isNullOrBlank() || item.status == status
                matchesSearch && matchesStatus
            }
            return Response.success(HewanListResponse(true, "OK", filtered))
        }

        override suspend fun getHewanById(id: Int): Response<HewanDetailResponse> {
            val found = items.find { it.id == id }
            return if (found != null) {
                Response.success(HewanDetailResponse(true, "OK", found))
            } else {
                Response.error(
                    404,
                    """{"success":false,"message":"Hewan tidak ditemukan"}"""
                        .toResponseBody("application/json".toMediaType())
                )
            }
        }

        override suspend fun createHewan(request: HewanRequest): Response<HewanDetailResponse> {
            val created = HewanDto(
                id = nextId++,
                nama = request.nama,
                jenis = request.jenis,
                tanggalLahir = request.tanggalLahir,
                harga = request.harga,
                status = request.status
            )
            items.add(0, created)
            return Response.success(201, HewanDetailResponse(true, "Data berhasil ditambahkan!", created))
        }

        override suspend fun updateHewan(id: Int, request: HewanRequest): Response<HewanDetailResponse> {
            val idx = items.indexOfFirst { it.id == id }
            val updated = HewanDto(id, request.nama, request.jenis, request.tanggalLahir, request.harga, request.status)
            if (idx >= 0) items[idx] = updated
            return Response.success(HewanDetailResponse(true, "Update berhasil", updated))
        }

        override suspend fun deleteHewan(id: Int): Response<DeleteHewanResponse> {
            items.removeAll { it.id == id }
            return Response.success(DeleteHewanResponse(true, "Data hewan berhasil dihapus"))
        }
    }
}
