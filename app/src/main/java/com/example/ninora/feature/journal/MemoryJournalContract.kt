package com.example.ninora.feature.journal

import com.example.ninora.domain.model.MemoryCategory
import com.example.ninora.domain.model.MemoryItem

data class MemoryJournalUiState(
    val searchQuery: String = "",
    val selectedCategory: MemoryCategory = MemoryCategory.ALL,
    val memories: List<MemoryItem> = emptyList(),
    val showAddDialog: Boolean = false,
    val newTitle: String = "",
    val newDescription: String = "",
    val newTags: String = "",
    val newCategory: MemoryCategory = MemoryCategory.FAMILY_EVENTS,
    val addError: String? = null,
    val languageCode: String = "en"
)

sealed interface MemoryJournalUiEvent {
    data class SearchChanged(val query: String) : MemoryJournalUiEvent
    data class CategorySelected(val category: MemoryCategory) : MemoryJournalUiEvent
    data class PlayAudioDescription(val memory: MemoryItem) : MemoryJournalUiEvent
    data object OpenAddDialog : MemoryJournalUiEvent
    data object DismissAddDialog : MemoryJournalUiEvent
    data class NewTitleChanged(val value: String) : MemoryJournalUiEvent
    data class NewDescriptionChanged(val value: String) : MemoryJournalUiEvent
    data class NewTagsChanged(val value: String) : MemoryJournalUiEvent
    data class NewCategoryChanged(val category: MemoryCategory) : MemoryJournalUiEvent
    data object SaveMemory : MemoryJournalUiEvent
}
