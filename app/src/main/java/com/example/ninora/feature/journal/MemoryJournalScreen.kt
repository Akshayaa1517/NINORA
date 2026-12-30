package com.example.ninora.feature.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.MemoryCard
import com.example.ninora.core.components.SearchTextField
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.MemoryCategory

@Composable
fun MemoryJournalScreen(
    uiState: MemoryJournalUiState,
    onEvent: (MemoryJournalUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenManageTags: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (uiState.showAddDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(MemoryJournalUiEvent.DismissAddDialog) },
            title = { Text("Add Personal Memory", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        value = uiState.newTitle,
                        onValueChange = { onEvent(MemoryJournalUiEvent.NewTitleChanged(it)) },
                        label = "Memory Title"
                    )
                    AppTextField(
                        value = uiState.newDescription,
                        onValueChange = { onEvent(MemoryJournalUiEvent.NewDescriptionChanged(it)) },
                        label = "Description",
                        singleLine = false,
                        maxLines = 4
                    )
                    AppTextField(
                        value = uiState.newTags,
                        onValueChange = { onEvent(MemoryJournalUiEvent.NewTagsChanged(it)) },
                        label = "Tags (comma-separated)"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MemoryCategory.entries.filter { it != MemoryCategory.ALL }) { cat ->
                            FilterChip(
                                selected = uiState.newCategory == cat,
                                onClick = { onEvent(MemoryJournalUiEvent.NewCategoryChanged(cat)) },
                                label = { Text(if (uiState.languageCode == "ta") cat.tamilLabel else cat.label) }
                            )
                        }
                    }
                    if (uiState.addError != null) {
                        Text(
                            text = uiState.addError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onEvent(MemoryJournalUiEvent.SaveMemory) }) {
                    Text("Save", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(MemoryJournalUiEvent.DismissAddDialog) }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.memory_journal),
            onBackClick = onBackClick,
            actions = {
                IconButton(onClick = onOpenSearch) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search memories",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = onOpenManageTags) {
                    Icon(
                        imageVector = Icons.Rounded.Label,
                        contentDescription = "Manage tags",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MemoryCategory.entries) { category ->
                val selected = category == uiState.selectedCategory
                FilterChip(
                    selected = selected,
                    onClick = { onEvent(MemoryJournalUiEvent.CategorySelected(category)) },
                    label = {
                        Text(
                            text = if (uiState.languageCode == "ta") category.tamilLabel else category.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SearchTextField(
                query = uiState.searchQuery,
                onQueryChange = { onEvent(MemoryJournalUiEvent.SearchChanged(it)) },
                placeholder = "Search memories or tags…"
            )
            Spacer(modifier = Modifier.height(10.dp))
            // "+ Record a New Memory" CTA matching Figma Screen 05
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onEvent(MemoryJournalUiEvent.OpenAddDialog) },
                shape = RoundedCornerShape(NinoraRadii.medium),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, NinoraTheme.colors.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.record_new_memory),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.memories.isEmpty()) {
            EmptyState(
                title = "No memories found",
                message = "Add a family event, birthday, or everyday moment to build your memory book.",
                icon = Icons.Rounded.AutoStories,
                actionLabel = "Add Memory",
                onAction = { onEvent(MemoryJournalUiEvent.OpenAddDialog) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.memories, key = { it.id }) { memory ->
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
        }
    }
}
