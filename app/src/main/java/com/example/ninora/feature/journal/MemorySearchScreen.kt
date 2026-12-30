package com.example.ninora.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.MemoryCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SearchTextField
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.domain.model.FamilyMember
import com.example.ninora.domain.model.MemoryCategory

@Composable
fun MemorySearchScreen(
    uiState: MemoryJournalUiState,
    familyMembers: List<FamilyMember>,
    onEvent: (MemoryJournalUiEvent) -> Unit,
    onAskAssistant: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val q = uiState.searchQuery.trim()
    val matchingFamily = if (q.isEmpty()) familyMembers else familyMembers.filter {
        it.name.contains(q, ignoreCase = true) ||
            it.relationship.contains(q, ignoreCase = true) ||
            it.description.contains(q, ignoreCase = true) ||
            it.location.contains(q, ignoreCase = true)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Search Memories",
            onBackClick = onBackClick
        )
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SearchTextField(
                query = uiState.searchQuery,
                onQueryChange = { onEvent(MemoryJournalUiEvent.SearchChanged(it)) },
                placeholder = "Search people, events, or places…"
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MemoryCategory.entries) { cat ->
                FilterChip(
                    selected = uiState.selectedCategory == cat,
                    onClick = { onEvent(MemoryJournalUiEvent.CategorySelected(cat)) },
                    label = { Text(cat.label) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (matchingFamily.isNotEmpty()) {
                item { Text("Family Matches", style = MaterialTheme.typography.titleSmall) }
                items(matchingFamily, key = { "fm_${it.id}" }) { m ->
                    ElderlyFriendlyCard {
                        StatusBadge(
                            text = m.relationship,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                        Text(m.name, style = MaterialTheme.typography.titleMedium)
                        Text(m.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (uiState.memories.isNotEmpty()) {
                item { Text("Memory Journal Matches", style = MaterialTheme.typography.titleSmall) }
                items(uiState.memories, key = { "mj_${it.id}" }) { memory ->
                    MemoryCard(
                        title = memory.title,
                        dateText = memory.dateLabel,
                        description = memory.description,
                        tags = memory.tags,
                        photoUri = memory.photoUri,
                        hasAudio = true,
                        onPlayAudio = { onEvent(MemoryJournalUiEvent.PlayAudioDescription(memory)) }
                    )
                }
            }
            if (matchingFamily.isEmpty() && uiState.memories.isEmpty()) {
                item {
                    EmptyState(
                        title = "No matching memories",
                        message = "Try another keyword or ask the AI Memory Assistant."
                    )
                }
            }
        }
        PrimaryButton(
            text = if (q.isNotBlank()) "Ask AI Assistant about \"$q\"" else "Ask AI Memory Assistant",
            leadingIcon = Icons.Rounded.AutoAwesome,
            onClick = onAskAssistant,
            modifier = Modifier.padding(16.dp)
        )
    }
}
