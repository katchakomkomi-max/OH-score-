package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ApiError
import com.example.data.ApiKeyPreferences
import com.example.data.CompetitionPredictionBundle
import com.example.data.FootballRepository
import com.example.data.NetworkModule
import com.example.model.AnalyzedMatch
import com.example.model.Competition
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MatchesContentState {
  data object Loading : MatchesContentState
  data object MissingApiKey : MatchesContentState
  data class Error(val message: String, val isAuthError: Boolean = false) : MatchesContentState
  data class Success(val bundle: CompetitionPredictionBundle) : MatchesContentState
}

data class MainUiState(
  val selectedCompetition: Competition = Competition.LIGUE_1,
  val customApiKey: String = "",
  val effectiveApiKey: String = "",
  val hasBuildConfigKey: Boolean = false,
  val contentState: MatchesContentState = MatchesContentState.Loading,
  val isRefreshing: Boolean = false,
  val isSettingsOpen: Boolean = false,
  val selectedMatchForDetail: AnalyzedMatch? = null,
  val searchQuery: String = "",
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val apiKeyPreferences = ApiKeyPreferences(application.applicationContext)
  private val repository = FootballRepository(NetworkModule.createFootballDataApi())

  private val _uiState =
    MutableStateFlow(
      MainUiState(
        effectiveApiKey = ApiKeyPreferences.buildConfigApiKey(),
        hasBuildConfigKey = ApiKeyPreferences.buildConfigApiKey().isNotEmpty(),
      )
    )
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var loadJob: Job? = null

  init {
    observeApiKey()
  }

  private fun observeApiKey() {
    viewModelScope.launch {
      apiKeyPreferences.customApiKeyFlow.collect { customKey ->
        val effective = ApiKeyPreferences.resolveEffectiveKey(customKey)
        val previousEffective = _uiState.value.effectiveApiKey
        _uiState.update {
          it.copy(
            customApiKey = customKey,
            effectiveApiKey = effective,
            hasBuildConfigKey = ApiKeyPreferences.buildConfigApiKey().isNotEmpty(),
          )
        }
        if (effective.isEmpty()) {
          _uiState.update {
            it.copy(
              contentState = MatchesContentState.MissingApiKey,
              isRefreshing = false,
            )
          }
        } else if (
          effective != previousEffective ||
            _uiState.value.contentState is MatchesContentState.MissingApiKey ||
            _uiState.value.contentState is MatchesContentState.Loading
        ) {
          loadCompetition(_uiState.value.selectedCompetition, forceRefresh = false)
        }
      }
    }
  }

  fun selectCompetition(competition: Competition) {
    if (_uiState.value.selectedCompetition == competition &&
      _uiState.value.contentState is MatchesContentState.Success
    ) {
      return
    }
    _uiState.update { it.copy(selectedCompetition = competition, searchQuery = "") }
    loadCompetition(competition, forceRefresh = false)
  }

  fun refresh() {
    loadCompetition(_uiState.value.selectedCompetition, forceRefresh = true)
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun openSettings() {
    _uiState.update { it.copy(isSettingsOpen = true) }
  }

  fun closeSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
  }

  fun saveCustomApiKey(newKey: String) {
    viewModelScope.launch {
      repository.clearCache()
      apiKeyPreferences.saveCustomApiKey(newKey)
      _uiState.update { it.copy(isSettingsOpen = false) }
      val resolved = ApiKeyPreferences.resolveEffectiveKey(newKey)
      if (resolved.isNotEmpty()) {
        loadCompetition(_uiState.value.selectedCompetition, forceRefresh = true)
      }
    }
  }

  fun resetCustomApiKey() {
    viewModelScope.launch {
      repository.clearCache()
      apiKeyPreferences.clearCustomApiKey()
      val fallback = ApiKeyPreferences.buildConfigApiKey()
      if (fallback.isNotEmpty()) {
        _uiState.update { it.copy(isSettingsOpen = false) }
        loadCompetition(_uiState.value.selectedCompetition, forceRefresh = true)
      }
    }
  }

  fun openMatchDetail(match: AnalyzedMatch) {
    _uiState.update { it.copy(selectedMatchForDetail = match) }
  }

  fun closeMatchDetail() {
    _uiState.update { it.copy(selectedMatchForDetail = null) }
  }

  private fun loadCompetition(competition: Competition, forceRefresh: Boolean) {
    val key = _uiState.value.effectiveApiKey
    if (key.isBlank()) {
      _uiState.update {
        it.copy(
          contentState = MatchesContentState.MissingApiKey,
          isRefreshing = false,
        )
      }
      return
    }

    loadJob?.cancel()
    loadJob =
      viewModelScope.launch {
        _uiState.update { state ->
          if (forceRefresh && state.contentState is MatchesContentState.Success) {
            state.copy(isRefreshing = true)
          } else {
            state.copy(contentState = MatchesContentState.Loading, isRefreshing = forceRefresh)
          }
        }

        val result = repository.getCompetitionAnalysis(competition, key, forceRefresh = forceRefresh)
        result
          .onSuccess { bundle ->
            _uiState.update {
              it.copy(
                contentState = MatchesContentState.Success(bundle),
                isRefreshing = false,
              )
            }
          }
          .onFailure { error ->
            val mappedState =
              when (error) {
                is ApiError.MissingApiKey -> MatchesContentState.MissingApiKey
                is ApiError.InvalidApiKey ->
                  MatchesContentState.Error(
                    message =
                      "Clé API Football-Data.org refusée (401/403). Vérifiez ou collez une clé valide dans les paramètres.",
                    isAuthError = true,
                  )
                is ApiError.RateLimited ->
                  MatchesContentState.Error(
                    message =
                      "Quota gratuit atteint (10 requêtes/minute). Patientez quelques instants puis actualisez.",
                    isAuthError = false,
                  )
                else ->
                  MatchesContentState.Error(
                    message = error.message
                      ?: "Impossible de charger les données de Football-Data.org.",
                    isAuthError = false,
                  )
              }
            _uiState.update {
              it.copy(
                contentState = mappedState,
                isRefreshing = false,
              )
            }
          }
      }
  }
}
