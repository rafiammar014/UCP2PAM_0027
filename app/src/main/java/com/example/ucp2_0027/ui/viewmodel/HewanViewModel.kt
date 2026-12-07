package com.example.ucp2_0027.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2_0027.data.model.HewanDto
import com.example.ucp2_0027.data.model.HewanRequest
import com.example.ucp2_0027.data.remote.RetrofitClient
import com.example.ucp2_0027.data.repository.HewanRepository
import com.example.ucp2_0027.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

data class CatalogUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)

data class DetailUiState(
    val isLoading: Boolean = false,
    val hewan: HewanDto? = null,
    val errorMessage: String? = null
)

data class MutationUiState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val savedHewan: HewanDto? = null,
    val isDeleted: Boolean = false
)

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    companion object {
        const val FILTER_SEMUA = "Semua"
        const val FILTER_TERSEDIA = HewanDto.STATUS_TERSEDIA
        const val FILTER_TERJUAL = HewanDto.STATUS_TERJUAL

        private val STRICT_DATE_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT)
    }

    private val _hewanList = MutableStateFlow<List<HewanDto>>(emptyList())
    val hewanList: StateFlow<List<HewanDto>> = _hewanList.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow(FILTER_SEMUA)
    val statusFilter: StateFlow<String> = _statusFilter.asStateFlow()

    val filteredHewanList: StateFlow<List<HewanDto>> = combine(
        _hewanList,
        _searchQuery,
        _statusFilter
    ) { list, query, status ->
        val trimmedQuery = query.trim().lowercase()
        list.filter { hewan ->
            val matchesStatus = status == FILTER_SEMUA ||
                hewan.status.equals(status, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                hewan.nama.lowercase().contains(trimmedQuery) ||
                hewan.jenis.lowercase().contains(trimmedQuery)
            matchesStatus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _catalogUiState = MutableStateFlow(CatalogUiState())
    val catalogUiState: StateFlow<CatalogUiState> = _catalogUiState.asStateFlow()

    private val _detailState = MutableStateFlow(DetailUiState())
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _mutationState = MutableStateFlow(MutationUiState())
    val mutationState: StateFlow<MutationUiState> = _mutationState.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    fun loadAllHewan(isRefresh: Boolean = false) {
        viewModelScope.launch {
            _catalogUiState.update {
                it.copy(
                    isLoading = !isRefresh && _hewanList.value.isEmpty(),
                    isRefreshing = isRefresh || _hewanList.value.isNotEmpty(),
                    errorMessage = null
                )
            }

            when (val result = repository.getAllHewan()) {
                is Resource.Success -> {
                    _hewanList.value = result.data
                    _catalogUiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _sessionExpired.value = true
                    }
                    _catalogUiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _detailState.update { current ->
                current.copy(
                    isLoading = true,
                    hewan = if (current.hewan?.id == id) current.hewan else null,
                    errorMessage = null
                )
            }

            when (val result = repository.getHewanById(id)) {
                is Resource.Success -> {
                    _detailState.update {
                        it.copy(
                            isLoading = false,
                            hewan = result.data,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _sessionExpired.value = true
                    }
                    _detailState.update {
                        it.copy(
                            isLoading = false,
                            hewan = null,
                            errorMessage = result.message
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText, status)
        if (validation.errorMessage != null || validation.request == null) {
            _mutationState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = validation.errorMessage,
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _mutationState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    savedHewan = null,
                    isDeleted = false
                )
            }

            when (val result = repository.createHewan(validation.request)) {
                is Resource.Success -> {
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Data ternak berhasil ditambahkan!",
                            errorMessage = null,
                            savedHewan = result.data,
                            isDeleted = false
                        )
                    }
                    loadAllHewan()
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _sessionExpired.value = true
                    }
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val validation = validateHewanForm(nama, jenis, tanggalLahir, hargaText, status)
        if (validation.errorMessage != null || validation.request == null) {
            _mutationState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = validation.errorMessage,
                    successMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _mutationState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    savedHewan = null,
                    isDeleted = false
                )
            }

            when (val result = repository.updateHewan(id, validation.request)) {
                is Resource.Success -> {
                    _detailState.update { current ->
                        if (current.hewan?.id == id) {
                            current.copy(hewan = result.data)
                        } else {
                            current
                        }
                    }
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Data ternak berhasil diperbarui!",
                            errorMessage = null,
                            savedHewan = result.data,
                            isDeleted = false
                        )
                    }
                    loadAllHewan()
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _sessionExpired.value = true
                    }
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _mutationState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null,
                    isDeleted = false
                )
            }

            when (val result = repository.deleteHewan(id)) {
                is Resource.Success -> {
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = result.data,
                            errorMessage = null,
                            isDeleted = true
                        )
                    }
                    loadAllHewan()
                }
                is Resource.Error -> {
                    if (result.isUnauthorized) {
                        _sessionExpired.value = true
                    }
                    _mutationState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            successMessage = null,
                            isDeleted = false
                        )
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateStatusFilter(status: String) {
        _statusFilter.value = status
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _statusFilter.value = FILTER_SEMUA
    }

    fun clearDetailState() {
        _detailState.value = DetailUiState()
    }

    fun resetMutationState() {
        _mutationState.value = MutationUiState()
    }

    fun clearMutationError() {
        _mutationState.update { it.copy(errorMessage = null) }
    }

    fun consumeSessionExpired() {
        _sessionExpired.value = false
    }

    private data class FormValidationResult(
        val request: HewanRequest? = null,
        val errorMessage: String? = null
    )

    private fun validateHewanForm(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ): FormValidationResult {
        val trimmedNama = nama.trim()
        val trimmedJenis = jenis.trim()
        val trimmedTanggal = tanggalLahir.trim()
        val parsedHarga = hargaText.trim().toIntOrNull()
        val normalizedStatus = status.trim().lowercase()

        val error = when {
            trimmedNama.isEmpty() -> "Nama hewan wajib diisi"
            trimmedJenis.isEmpty() -> "Jenis hewan wajib diisi"
            trimmedTanggal.isEmpty() -> "Tanggal lahir wajib diisi"
            !isValidIsoDate(trimmedTanggal) -> "Format tanggal lahir harus YYYY-MM-DD"
            parsedHarga == null -> "Harga harus berupa angka bulat yang valid"
            parsedHarga <= 0 -> "Harga harus lebih dari 0"
            normalizedStatus != HewanDto.STATUS_TERSEDIA &&
                normalizedStatus != HewanDto.STATUS_TERJUAL ->
                "Status harus bernilai 'tersedia' atau 'terjual'"
            else -> null
        }

        if (error != null) {
            return FormValidationResult(errorMessage = error)
        }

        return FormValidationResult(
            request = HewanRequest(
                nama = trimmedNama,
                jenis = trimmedJenis,
                tanggalLahir = trimmedTanggal,
                harga = parsedHarga!!,
                status = normalizedStatus
            )
        )
    }

    private fun isValidIsoDate(value: String): Boolean {
        return try {
            LocalDate.parse(value, STRICT_DATE_FORMATTER)
            true
        } catch (_: Exception) {
            false
        }
    }

    class Factory(private val repository: HewanRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
                return HewanViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }

        companion object {
            fun provide(context: Context): Factory {
                val apiService = RetrofitClient.getApiService(context.applicationContext)
                val repository = HewanRepository(apiService)
                return Factory(repository)
            }
        }
    }
}
