package com.example.a216383_nuqmanhakim_drjai_project2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a216383_nuqmanhakim_drjai_project2.data.AduanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Aduan(
    val id: Int = 0,
    val officer: String = "",
    val badge: String = "",
    val location: String = "",
    val amount: String = "",
    val agency: String = ""
)

data class AduanUiState(
    val draft: Aduan = Aduan(),
    val reports: List<Aduan> = emptyList(),
    val lastSent: Aduan? = null,
    val error: String = "",
    val nickname: String = "",
    val anonymous: Boolean = false,
    val darkTheme: Boolean = false,
    val shareToCommunity: Boolean = false     // Project 2: Firestore opt-in
) {
    val totalAmount: Long
        get() = reports.sumOf { it.amount.toLongOrNull() ?: 0L }

    val averageAmount: Long
        get() = if (reports.isEmpty()) 0L else totalAmount / reports.size

    fun countFor(agency: String): Int = reports.count { it.agency == agency }

    val displayName: String
        get() = if (anonymous) "Pengguna anonim" else nickname.ifBlank { "Pengguna" }
}

class AduanViewModel(
    private val repository: AduanRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(AduanUiState())
    val uiState: StateFlow<AduanUiState> = _uiState.asStateFlow()

    init {
        repository?.let { repo ->
            viewModelScope.launch {
                repo.allReports.collect { reportsList ->
                    _uiState.update { state ->
                        state.copy(
                            reports = reportsList,
                            lastSent = reportsList.firstOrNull() ?: state.lastSent
                        )
                    }
                }
            }
        }
    }

    fun updateDraft(draft: Aduan) {
        _uiState.update { it.copy(draft = draft, error = "") }
    }

    fun submitDraft(): Boolean {
        val d = _uiState.value.draft
        val numericAmount = d.amount.toLongOrNull() ?: 0L

        val message = when {
            d.officer.isBlank() || d.badge.isBlank() ||
                    d.location.isBlank() || d.amount.isBlank() -> "Sila isi semua ruangan."
            numericAmount <= 0L -> "Jumlah rasuah mesti lebih daripada RM 0."
            d.agency.isEmpty() -> "Sila pilih agensi."
            else -> ""
        }
        if (message.isNotEmpty()) {
            _uiState.update { it.copy(error = message) }
            return false
        }

        val saved = d.copy(
            officer = d.officer.trim(),
            badge = d.badge.trim(),
            location = d.location.trim(),
            amount = numericAmount.toString()
        )

        if (repository != null) {
            viewModelScope.launch {
                repository.insert(saved)
            }
        } else {
            _uiState.update { state ->
                val nextId = (state.reports.maxOfOrNull { it.id } ?: 0) + 1
                val mockSaved = saved.copy(id = nextId)
                state.copy(
                    reports = state.reports + mockSaved,
                    lastSent = mockSaved
                )
            }
        }

        _uiState.update { it.copy(draft = Aduan(), error = "", shareToCommunity = false) }
        return true
    }

    // ---------- Project 2 ----------
    // GPS result goes into the location field
    fun setLocation(address: String) {
        _uiState.update { it.copy(draft = it.draft.copy(location = address), error = "") }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(error = message) }
    }

    fun setShareToCommunity(value: Boolean) {
        _uiState.update { it.copy(shareToCommunity = value) }
    }

    fun setNickname(name: String) {
        _uiState.update { it.copy(nickname = name) }
    }

    fun setAnonymous(value: Boolean) {
        _uiState.update { it.copy(anonymous = value) }
    }

    fun setDarkTheme(value: Boolean) {
        _uiState.update { it.copy(darkTheme = value) }
    }

    fun clearAll() {
        if (repository != null) {
            viewModelScope.launch {
                repository.deleteAll()
            }
        }
        _uiState.update { it.copy(reports = emptyList(), lastSent = null) }
    }

    companion object {
        fun Factory(repository: AduanRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AduanViewModel(repository) as T
                }
            }
    }
}
