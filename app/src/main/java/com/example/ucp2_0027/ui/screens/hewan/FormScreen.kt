package com.example.ucp2_0027.ui.screens.hewan

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2_0027.data.model.HewanDto
import com.example.ucp2_0027.ui.components.formatDisplayDate
import com.example.ucp2_0027.ui.components.formatRupiah
import com.example.ucp2_0027.ui.components.isoDateToMillis
import com.example.ucp2_0027.ui.components.millisToIsoDate
import com.example.ucp2_0027.ui.navigation.Screen
import com.example.ucp2_0027.ui.viewmodel.DetailUiState
import com.example.ucp2_0027.ui.viewmodel.MutationUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    hewanId: Int,
    detailState: DetailUiState,
    mutationState: MutationUiState,
    onLoadDetail: (Int) -> Unit,
    onSubmitCreate: (
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) -> Unit,
    onSubmitUpdate: (
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) -> Unit,
    onSaveSuccess: (String) -> Unit,
    onClearError: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != Screen.Form.DEFAULT_HEWAN_ID
    val focusManager = LocalFocusManager.current

    var nama by rememberSaveable(hewanId) { mutableStateOf("") }
    var jenis by rememberSaveable(hewanId) { mutableStateOf("") }
    var tanggalLahir by rememberSaveable(hewanId) { mutableStateOf("") }
    var hargaText by rememberSaveable(hewanId) { mutableStateOf("") }
    var status by rememberSaveable(hewanId) { mutableStateOf(HewanDto.STATUS_TERSEDIA) }
    var hasPrefilled by rememberSaveable(hewanId) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        if (isEditMode && !hasPrefilled) {
            onLoadDetail(hewanId)
        }
    }

    LaunchedEffect(detailState.hewan, isEditMode) {
        val loaded = detailState.hewan
        if (isEditMode && !hasPrefilled && loaded != null && loaded.id == hewanId) {
            nama = loaded.nama
            jenis = loaded.jenis
            tanggalLahir = loaded.tanggalLahir.orEmpty()
            hargaText = loaded.harga.toString()
            status = loaded.status.ifBlank { HewanDto.STATUS_TERSEDIA }
            hasPrefilled = true
        }
    }

    LaunchedEffect(mutationState.savedHewan) {
        if (mutationState.savedHewan != null) {
            onSaveSuccess(
                mutationState.successMessage ?: if (isEditMode) {
                    "Data ternak berhasil diperbarui!"
                } else {
                    "Data ternak berhasil ditambahkan!"
                }
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(tanggalLahir)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalLahir = millisToIsoDate(millis)
                            if (mutationState.errorMessage != null) onClearError()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Ternak" else "Tambah Ternak",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isEditMode && detailState.isLoading && !hasPrefilled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Memuat data ternak...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = if (isEditMode) "Perbarui Data Hewan" else "Informasi Hewan Ternak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedVisibility(visible = !mutationState.errorMessage.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = mutationState.errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nama,
                        onValueChange = {
                            nama = it
                            if (mutationState.errorMessage != null) onClearError()
                        },
                        label = { Text("Nama Hewan") },
                        placeholder = { Text("Contoh: Sapi Limousin Super") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Pets, contentDescription = null)
                        },
                        singleLine = true,
                        enabled = !mutationState.isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = jenis,
                        onValueChange = {
                            jenis = it
                            if (mutationState.errorMessage != null) onClearError()
                        },
                        label = { Text("Jenis Hewan") },
                        placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Category, contentDescription = null)
                        },
                        singleLine = true,
                        enabled = !mutationState.isLoading,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickTypes = listOf("Sapi", "Kambing", "Domba", "Ayam", "Bebek")
                        quickTypes.forEach { item ->
                            SuggestionChip(
                                onClick = {
                                    jenis = item
                                    if (mutationState.errorMessage != null) onClearError()
                                },
                                enabled = !mutationState.isLoading,
                                label = { Text(item) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                            placeholder = { Text("Pilih tanggal lahir") },
                            supportingText = if (tanggalLahir.isNotBlank()) {
                                { Text("Tampilan: ${formatDisplayDate(tanggalLahir)}") }
                            } else {
                                null
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarToday,
                                    contentDescription = null
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        focusManager.clearFocus()
                                        showDatePicker = true
                                    },
                                    enabled = !mutationState.isLoading
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarToday,
                                        contentDescription = "Pilih Tanggal"
                                    )
                                }
                            },
                            enabled = !mutationState.isLoading,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(
                                    enabled = !mutationState.isLoading,
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    focusManager.clearFocus()
                                    showDatePicker = true
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val parsedPreviewHarga = hargaText.toIntOrNull()
                    OutlinedTextField(
                        value = hargaText,
                        onValueChange = { input ->
                            hargaText = input.filter { it.isDigit() }
                            if (mutationState.errorMessage != null) onClearError()
                        },
                        label = { Text("Harga (Rp)") },
                        placeholder = { Text("Contoh: 15500000") },
                        supportingText = if (parsedPreviewHarga != null && parsedPreviewHarga > 0) {
                            { Text(formatRupiah(parsedPreviewHarga)) }
                        } else {
                            null
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Payments, contentDescription = null)
                        },
                        singleLine = true,
                        enabled = !mutationState.isLoading,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Status Ketersediaan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val statuses = listOf(
                            HewanDto.STATUS_TERSEDIA to "Tersedia",
                            HewanDto.STATUS_TERJUAL to "Terjual"
                        )
                        statuses.forEach { (value, label) ->
                            FilterChip(
                                selected = status.equals(value, ignoreCase = true),
                                onClick = {
                                    status = value
                                    if (mutationState.errorMessage != null) onClearError()
                                },
                                enabled = !mutationState.isLoading,
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            if (isEditMode) {
                                onSubmitUpdate(
                                    hewanId,
                                    nama,
                                    jenis,
                                    tanggalLahir,
                                    hargaText,
                                    status
                                )
                            } else {
                                onSubmitCreate(
                                    nama,
                                    jenis,
                                    tanggalLahir,
                                    hargaText,
                                    status
                                )
                            }
                        },
                        enabled = !mutationState.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (mutationState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Menyimpan...",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Ternak",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
