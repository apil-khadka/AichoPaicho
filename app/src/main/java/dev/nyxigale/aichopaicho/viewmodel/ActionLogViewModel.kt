package dev.nyxigale.aichopaicho.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.nyxigale.aichopaicho.data.entity.ActionLog
import dev.nyxigale.aichopaicho.data.repository.ActionLogRepository
import dev.nyxigale.aichopaicho.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActionLogUiState(
    val logs: List<ActionLog> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

@HiltViewModel
class ActionLogViewModel @Inject constructor(
    private val actionLogRepository: ActionLogRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActionLogUiState())
    val uiState: StateFlow<ActionLogUiState> = _uiState.asStateFlow()

    init {
        loadLogs()
    }

    private fun loadLogs() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            actionLogRepository.getAllLogs()
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to load logs"
                    )
                }
                .collect { logs ->
                    _uiState.value = _uiState.value.copy(
                        logs = logs,
                        isLoading = false
                    )
                }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            actionLogRepository.deleteOldLogs(0) // Delete all
        }
    }
}
