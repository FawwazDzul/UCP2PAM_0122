package com.example.ucp2pam_0122.ui.hewan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0122.data.model.HewanDto
import com.example.ucp2pam_0122.ui.components.FeedbackBanner
import com.example.ucp2pam_0122.ui.components.FullScreenLoading
import com.example.ucp2pam_0122.ui.components.TernakKuPrimaryButton
import com.example.ucp2pam_0122.util.FormatUtils
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val JENIS_SUGGESTIONS = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam", "Bebek")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    uiState: HewanUiState,
    onLoadDetail: (Int) -> Unit,
    onSubmitCreate: (nama: String, jenis: String, harga: String, tanggalLahir: String, status: String) -> Unit,
    onSubmitUpdate: (id: Int, nama: String, jenis: String, harga: String, tanggalLahir: String, status: String) -> Unit,
    onBackClick: () -> Unit,
    onOperationCompleted: () -> Unit,
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditMode = hewanId != null
    val focusManager = LocalFocusManager.current

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(HewanDto.STATUS_TERSEDIA) }
    var isInitialized by rememberSaveable(hewanId) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            onLoadDetail(hewanId)
        }
    }

    LaunchedEffect(uiState.selectedHewan, hewanId) {
        val current = uiState.selectedHewan
        if (isEditMode && !isInitialized && current != null && current.id == hewanId) {
            nama = current.nama
            jenis = current.jenis
            harga = current.harga.toString()
            tanggalLahir = current.tanggalLahir?.take(10).orEmpty()
            status = current.status
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.operationCompleted) {
        if (uiState.operationCompleted) {
            onOperationCompleted()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatted = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                            tanggalLahir = formatted
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Data Hewan" else "Tambah Hewan Ternak",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (isEditMode && uiState.isLoadingDetail && !isInitialized) {
            FullScreenLoading(
                message = "Memuat data hewan...",
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            uiState.errorMessage?.let { msg ->
                FeedbackBanner(
                    message = msg,
                    isError = true,
                    onDismiss = onClearMessages
                )
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (isEditMode) "Perbarui Informasi Hewan" else "Informasi Hewan Baru",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Hewan *") },
                        placeholder = { Text("Contoh: Sapi Limosin Jantan") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.Pets, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = jenis,
                            onValueChange = { jenis = it },
                            label = { Text("Jenis Hewan *") },
                            placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Category, contentDescription = null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            JENIS_SUGGESTIONS.forEach { suggestion ->
                                SuggestionChip(
                                    onClick = { jenis = suggestion },
                                    label = { Text(suggestion) },
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }

                    val parsedPreviewPrice = harga.trim().toLongOrNull()
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { input ->
                            harga = input.filter { it.isDigit() }
                        },
                        label = { Text("Harga (Rp) *") },
                        placeholder = { Text("Contoh: 25000000") },
                        supportingText = {
                            if (parsedPreviewPrice != null && parsedPreviewPrice > 0L) {
                                Text(
                                    text = "Pratinjau: ${FormatUtils.formatRupiah(parsedPreviewPrice)}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text("Masukkan angka tanpa titik atau koma")
                            }
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Filled.AttachMoney, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = { Text("Tanggal Lahir (Opsional)") },
                        placeholder = { Text("YYYY-MM-DD (misal 2024-05-10)") },
                        supportingText = {
                            Text("Ketuk ikon kalender untuk memilih tanggal")
                        },
                        leadingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Filled.CalendarMonth,
                                    contentDescription = "Pilih tanggal lahir",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        trailingIcon = {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Hapus tanggal"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Status Ketersediaan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = status == HewanDto.STATUS_TERSEDIA,
                                onClick = { status = HewanDto.STATUS_TERSEDIA },
                                label = { Text("Tersedia") },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            FilterChip(
                                selected = status == HewanDto.STATUS_TERJUAL,
                                onClick = { status = HewanDto.STATUS_TERJUAL },
                                label = { Text("Terjual") },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TernakKuPrimaryButton(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan Hewan",
                        isLoading = uiState.isSubmitting,
                        onClick = {
                            focusManager.clearFocus()
                            if (isEditMode && hewanId != null) {
                                onSubmitUpdate(hewanId, nama, jenis, harga, tanggalLahir, status)
                            } else {
                                onSubmitCreate(nama, jenis, harga, tanggalLahir, status)
                            }
                        }
                    )
                }
            }
        }
    }
}
