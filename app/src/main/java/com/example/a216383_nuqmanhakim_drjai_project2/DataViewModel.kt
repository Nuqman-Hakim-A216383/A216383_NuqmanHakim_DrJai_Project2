package com.example.a216383_nuqmanhakim_drjai_project2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a216383_nuqmanhakim_drjai_project2.data.remote.IndicatorPoint
import com.example.a216383_nuqmanhakim_drjai_project2.data.remote.IndicatorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ================================================================
// PROJECT 2 - ViewModel for the API screen (Data Integriti)
// The screen is always in ONE of three states:
//   Loading -> waiting for the internet
//   Success -> data arrived
//   Error   -> no internet / server problem
// ================================================================
sealed interface DataUiState {
    data object Loading : DataUiState
    data class Success(val points: List<IndicatorPoint>) : DataUiState
    data class Error(val message: String) : DataUiState
}

// Countries the user can compare (World Bank 2-letter codes)
val CountryOptions = listOf(
    "MY" to "Malaysia",
    "SG" to "Singapura",
    "ID" to "Indonesia",
    "TH" to "Thailand"
)

class DataViewModel(
    private val repository: IndicatorRepository = IndicatorRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<DataUiState>(DataUiState.Loading)
    val state: StateFlow<DataUiState> = _state.asStateFlow()

    private val _country = MutableStateFlow("MY")
    val country: StateFlow<String> = _country.asStateFlow()

    init {
        load()          // fetch Malaysia when the screen opens
    }

    fun selectCountry(code: String) {
        _country.value = code
        load()
    }

    fun load() {
        _state.value = DataUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                val points = repository.getCorruptionScores(_country.value)
                if (points.isEmpty()) DataUiState.Error("Tiada data untuk negara ini.")
                else DataUiState.Success(points)
            } catch (e: Exception) {
                DataUiState.Error("Gagal memuat data. Semak sambungan internet.")
            }
        }
    }
}
