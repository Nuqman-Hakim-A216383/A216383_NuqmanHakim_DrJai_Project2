package com.example.a216383_nuqmanhakim_drjai_project2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216383_nuqmanhakim_drjai_project2.data.cloud.CommunityAlert
import com.example.a216383_nuqmanhakim_drjai_project2.data.cloud.KomunitiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ================================================================
// PROJECT 2 - ViewModel for the Komuniti screen (Firestore)
// ================================================================
data class KomunitiUiState(
    val alerts: List<CommunityAlert> = emptyList(),
    val loading: Boolean = true,
    val error: String = "",
    val filter: String = "Semua",           // "Semua" or one agency
    val message: String = ""                // e.g. "Amaran dikongsi"
) {
    val visibleAlerts: List<CommunityAlert>
        get() = if (filter == "Semua") alerts else alerts.filter { it.agency == filter }
}

class KomunitiViewModel(
    private val repository: KomunitiRepository = KomunitiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(KomunitiUiState())
    val uiState: StateFlow<KomunitiUiState> = _uiState.asStateFlow()

    private var listening = false

    // Called when the Komuniti screen opens (not in init, so the
    // Android Studio Preview never tries to connect to Firebase)
    fun startListening() {
        if (listening) return
        listening = true
        viewModelScope.launch {
            repository.listenAlerts()
                .catch {
                    _uiState.update {
                        it.copy(loading = false, error = "Gagal menyambung ke Firestore.")
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(alerts = list, loading = false, error = "") }
                }
        }
    }

    fun setFilter(value: String) {
        _uiState.update { it.copy(filter = value) }
    }

    // Called after a report is saved in Room, ONLY if the user switched
    // "Kongsi ke Komuniti" on. Note: no officer name, no badge number.
    fun shareAnonymously(aduan: Aduan) {
        val alert = CommunityAlert(
            agency = aduan.agency,
            location = aduan.location.trim(),
            amount = aduan.amount.toLongOrNull() ?: 0L,
            timestamp = System.currentTimeMillis()
        )
        repository.share(alert) { ok ->
            _uiState.update {
                it.copy(message = if (ok) "Amaran dikongsi ke Komuniti." else "Gagal berkongsi ke Komuniti.")
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = "") }
    }
}
