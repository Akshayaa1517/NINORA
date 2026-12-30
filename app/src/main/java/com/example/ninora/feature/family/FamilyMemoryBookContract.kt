package com.example.ninora.feature.family

import com.example.ninora.domain.model.FamilyMember

data class FamilyMemoryBookUiState(
    val searchQuery: String = "",
    val members: List<FamilyMember> = emptyList(),
    val selectedMember: FamilyMember? = null,
    val showAddDialog: Boolean = false,
    val newName: String = "",
    val newRelationship: String = "",
    val newPhone: String = "",
    val newDescription: String = "",
    val addError: String? = null
)

sealed interface FamilyMemoryBookUiEvent {
    data class SearchChanged(val query: String) : FamilyMemoryBookUiEvent
    data class SelectMember(val member: FamilyMember) : FamilyMemoryBookUiEvent
    data object DismissMemberDetail : FamilyMemoryBookUiEvent
    data object OpenAddDialog : FamilyMemoryBookUiEvent
    data object DismissAddDialog : FamilyMemoryBookUiEvent
    data class NewNameChanged(val value: String) : FamilyMemoryBookUiEvent
    data class NewRelationshipChanged(val value: String) : FamilyMemoryBookUiEvent
    data class NewPhoneChanged(val value: String) : FamilyMemoryBookUiEvent
    data class NewDescriptionChanged(val value: String) : FamilyMemoryBookUiEvent
    data object SaveNewMember : FamilyMemoryBookUiEvent
}
