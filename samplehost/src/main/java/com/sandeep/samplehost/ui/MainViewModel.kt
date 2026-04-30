package com.sandeep.samplehost.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sandeep.componentanalyzer.model.VulnerableAppInfo
import com.sandeep.componentanalyzer.scanner.ComponentAnalyzer
import com.sandeep.componentanalyzer.scanner.ComponentScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val analyzer: ComponentAnalyzer = ComponentScanner(application)

    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        data class Success(val apps: List<VulnerableAppInfo>) : UiState()
        data class Error(val message: String) : UiState()
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _riskScore = MutableStateFlow(0)
    val riskScore: StateFlow<Int> = _riskScore.asStateFlow()

    fun startScan() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _riskScore.value = 0

            analyzer.scanVulnerableComponents().collect { result ->
                result.onSuccess { apps ->
                    _uiState.value = UiState.Success(apps)
                    _riskScore.value = analyzer.calculateRiskScore(apps)
                }.onFailure { error ->
                    _uiState.value = UiState.Error(error.message ?: "Unknown error")
                }
            }
        }
    }
}
