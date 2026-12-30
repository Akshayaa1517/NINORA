package com.example.ninora.feature.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.repository.FamilyRepository
import com.example.ninora.domain.usecase.ObserveFamilyMembersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FamilyMemoryBookViewModel @Inject constructor(
    private val observeFamilyMembers: ObserveFamilyMembersUseCase,
    private val familyRepository: FamilyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FamilyMemoryBookUiState())
    val uiState: StateFlow<FamilyMemoryBookUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState
                .map { it.searchQuery }
                .distinctUntilChanged()
                .flatMapLatest { query -> observeFamilyMembers(query) }
                .collect { members ->
                    _uiState.update { it.copy(members = members) }
                }
        }
    }

    fun onEvent(event: FamilyMemoryBookUiEvent) {
        when (event) {
            is FamilyMemoryBookUiEvent.SearchChanged -> _uiState.update { it.copy(searchQuery = event.query) }
            is FamilyMemoryBookUiEvent.SelectMember -> _uiState.update { it.copy(selectedMember = event.member) }
            FamilyMemoryBookUiEvent.DismissMemberDetail -> _uiState.update { it.copy(selectedMember = null) }
            FamilyMemoryBookUiEvent.OpenAddDialog -> _uiState.update {
                it.copy(showAddDialog = true, addError = null)
            }
            FamilyMemoryBookUiEvent.DismissAddDialog -> _uiState.update {
                it.copy(showAddDialog = false, addError = null)
            }
            is FamilyMemoryBookUiEvent.NewNameChanged -> _uiState.update { it.copy(newName = event.value, addError = null) }
            is FamilyMemoryBookUiEvent.NewRelationshipChanged -> _uiState.update { it.copy(newRelationship = event.value, addError = null) }
            is FamilyMemoryBookUiEvent.NewPhoneChanged -> _uiState.update { it.copy(newPhone = event.value) }
            is FamilyMemoryBookUiEvent.NewDescriptionChanged -> _uiState.update { it.copy(newDescription = event.value, addError = null) }
            FamilyMemoryBookUiEvent.SaveNewMember -> saveNewMember()
        }
    }

    private fun saveNewMember() {
        val state = _uiState.value
        if (state.newName.isBlank() || state.newRelationship.isBlank()) {
            _uiState.update { it.copy(addError = "Please enter both name and relationship.") }
            return
        }
        viewModelScope.launch {
            familyRepository.addFamilyMember(
                FamilyMember(
                    id = "fam_${UUID.randomUUID()}",
                    name = state.newName.trim(),
                    relationship = state.newRelationship.trim(),
                    description = state.newDescription.trim()
                        .ifEmpty { "Caregiver-added family member." },
                    phoneNumber = state.newPhone.trim(),
                    isCaregiverApproved = true
                )
            )
            _uiState.update {
                it.copy(
                    showAddDialog = false,
                    newName = "",
                    newRelationship = "",
                    newPhone = "",
                    newDescription = "",
                    addError = null
                )
            }
        }
    }
}
