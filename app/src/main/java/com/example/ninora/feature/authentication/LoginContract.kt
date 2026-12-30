package com.example.ninora.feature.authentication

import com.example.ninora.domain.model.UserRole

data class LoginUiState(
    val selectedRole: UserRole = UserRole.ELDERLY,
    val identifier: String = "",
    val password: String = "",
    val identifierError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isVoiceListening: Boolean = false,
    val infoDialogTitle: String? = null,
    val infoDialogMessage: String? = null,
    val loginSucceeded: Boolean = false
)

sealed interface LoginUiEvent {
    data class RoleChanged(val role: UserRole) : LoginUiEvent
    data class IdentifierChanged(val value: String) : LoginUiEvent
    data class PasswordChanged(val value: String) : LoginUiEvent
    data object SubmitLogin : LoginUiEvent
    data object StartVoiceLogin : LoginUiEvent
    data object ShowForgotPasswordInfo : LoginUiEvent
    data object ShowRegisterInfo : LoginUiEvent
    data object ShowCaregiverLinkInfo : LoginUiEvent
    data object DismissInfoDialog : LoginUiEvent
    data object ClearLoginSuccess : LoginUiEvent
}
