package com.example.ninora.feature.authentication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.core.common.NinoraResult
import com.example.ninora.domain.usecase.ValidateAndLoginUseCase
import com.example.ninora.domain.usecase.VoiceLoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val validateAndLoginUseCase: ValidateAndLoginUseCase,
    private val voiceLoginUseCase: VoiceLoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.RoleChanged -> _uiState.update {
                it.copy(selectedRole = event.role, generalError = null)
            }
            is LoginUiEvent.IdentifierChanged -> _uiState.update {
                it.copy(identifier = event.value, identifierError = null, generalError = null)
            }
            is LoginUiEvent.PasswordChanged -> _uiState.update {
                it.copy(password = event.value, passwordError = null, generalError = null)
            }
            LoginUiEvent.SubmitLogin -> submitLogin()
            LoginUiEvent.StartVoiceLogin -> performVoiceLogin()
            LoginUiEvent.ShowForgotPasswordInfo -> _uiState.update {
                it.copy(
                    infoDialogTitle = "Password Reset",
                    infoDialogMessage = "In offline Phase 1 mode, ask your caregiver or use Voice Login to enter. Firebase password-reset emails will activate once Firebase is configured."
                )
            }
            LoginUiEvent.ShowRegisterInfo -> _uiState.update {
                it.copy(
                    infoDialogTitle = "New Account Registration",
                    infoDialogMessage = "Enter any valid email (e.g., user@example.com) or 10-digit phone number with a 4+ character password to create your local offline session right now."
                )
            }
            LoginUiEvent.ShowCaregiverLinkInfo -> _uiState.update {
                it.copy(
                    infoDialogTitle = "Caregiver Setup & Account Linking",
                    infoDialogMessage = "Switch to 'Caregiver Log In' above to manage family memories and medications. Secure multi-device caregiver linking arrives with Firebase in a later phase."
                )
            }
            LoginUiEvent.DismissInfoDialog -> _uiState.update {
                it.copy(infoDialogTitle = null, infoDialogMessage = null)
            }
            LoginUiEvent.ClearLoginSuccess -> _uiState.update {
                it.copy(loginSucceeded = false)
            }
        }
    }

    private fun submitLogin() {
        val current = _uiState.value
        val trimmed = current.identifier.trim()
        val idError = if (trimmed.isEmpty()) "Please enter your email or phone number." else null
        val pwError = if (current.password.length < 4) "Password must be at least 4 characters." else null
        if (idError != null || pwError != null) {
            _uiState.update { it.copy(identifierError = idError, passwordError = pwError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val result = validateAndLoginUseCase(trimmed, current.password, current.selectedRole)) {
                is NinoraResult.Success -> _uiState.update {
                    it.copy(isLoading = false, loginSucceeded = true)
                }
                is NinoraResult.Error -> _uiState.update {
                    it.copy(isLoading = false, generalError = result.message)
                }
            }
        }
    }

    private fun performVoiceLogin() {
        val role = _uiState.value.selectedRole
        viewModelScope.launch {
            _uiState.update { it.copy(isVoiceListening = true, isLoading = true, generalError = null) }
            when (val result = voiceLoginUseCase(role)) {
                is NinoraResult.Success -> _uiState.update {
                    it.copy(isVoiceListening = false, isLoading = false, loginSucceeded = true)
                }
                is NinoraResult.Error -> _uiState.update {
                    it.copy(isVoiceListening = false, isLoading = false, generalError = result.message)
                }
            }
        }
    }
}
