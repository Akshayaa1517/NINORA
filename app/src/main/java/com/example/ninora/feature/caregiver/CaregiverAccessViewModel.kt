package com.example.ninora.feature.caregiver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.model.CaregiverPermissions
import com.example.ninora.domain.repository.CaregiverPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CaregiverAccessUiState(
    val permissions: CaregiverPermissions = CaregiverPermissions(),
    val showInviteDialog: Boolean = false,
    val inviteInput: String = "",
    val showRevokeConfirm: Boolean = false,
    val statusBanner: String? = null
)

@HiltViewModel
class CaregiverAccessViewModel @Inject constructor(
    private val repository: CaregiverPermissionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CaregiverAccessUiState())
    val uiState: StateFlow<CaregiverAccessUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observePermissions().collect { perms ->
                _uiState.update { it.copy(permissions = perms) }
            }
        }
    }

    fun updatePermissions(transform: (CaregiverPermissions) -> CaregiverPermissions) {
        val next = transform(_uiState.value.permissions)
        _uiState.update { it.copy(permissions = next) }
        viewModelScope.launch { repository.savePermissions(next) }
    }

    fun setInviteDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showInviteDialog = visible, inviteInput = "") }
    }

    fun onInviteInputChanged(value: String) {
        _uiState.update { it.copy(inviteInput = value) }
    }

    fun sendInvite() {
        val contact = _uiState.value.inviteInput.trim()
        if (contact.isBlank()) return
        _uiState.update {
            it.copy(
                showInviteDialog = false,
                inviteInput = "",
                statusBanner = "Invite saved for $contact (cloud delivery activates with Firebase)."
            )
        }
    }

    fun setRevokeDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showRevokeConfirm = visible) }
    }

    fun confirmRevoke() {
        viewModelScope.launch {
            repository.revokeAccess()
            _uiState.update {
                it.copy(
                    showRevokeConfirm = false,
                    statusBanner = "Local caregiver permissions reset to defaults."
                )
            }
        }
    }
}
