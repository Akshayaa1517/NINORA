package com.example.ninora.feature.journal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SearchTextField
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.domain.model.MemoryCategory

/**
 * Screen 07 — Personal Memory Journal (compact horizontal thumbnail layout matching Figma Row 2, Screen 07).
 * Reuses MemoryJournalViewModel so both Screens 05 & 07 share a single source of truth in Room.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalJournalScreen(
    uiState: MemoryJournalUiState,
    onEvent: (MemoryJournalUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onOpenPhotoUnderstanding: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showAddDialog) {
        AlertDialog(
            onDismissRequest = { onEvent(MemoryJournalUiEvent.DismissAddDialog) },
            title = { Text("Add New Memory", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(
                        value = uiState.newTitle,
                        onValueChange = { onEvent(MemoryJournalUiEvent.NewTitleChanged(it)) },
                        label = "Title"
                    )
                    AppTextField(
                        value = uiState.newDescription,
                        onValueChange = { onEvent(MemoryJournalUiEvent.NewDescriptionChanged(it)) },
                        label = "Story or Note",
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
            title = "Memory Journal",
            subtitle = "Date-organized personal memories",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick,
            actions = {
                TextButton(onClick = onOpenPhotoUnderstanding) {
                    Text("Photo AI", style = MaterialTheme.typography.labelMedium)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SearchTextField(
                query = uiState.searchQuery,
                onQueryChange = { onEvent(MemoryJournalUiEvent.SearchChanged(it)) },
                placeholder = "Search personal memories…"
            )
            PrimaryButton(
                text = "+ Add New Memory",
                leadingIcon = Icons.Rounded.Add,
                onClick = { onEvent(MemoryJournalUiEvent.OpenAddDialog) },
                height = 48.dp
            )
        }

        if (uiState.memories.isEmpty()) {
            EmptyState(
                title = "No personal memories yet",
                message = "Tap Add New Memory to save a meaningful event or voice-readable note.",
                icon = Icons.Rounded.AutoStories,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.memories, key = { it.id }) { memory ->
                    ElderlyFriendlyCard {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(NinoraRadii.medium))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!memory.photoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = memory.photoUri,
                                        contentDescription = memory.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = memory.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = memory.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    memory.tags.take(3).forEach { tag ->
                                        StatusBadge(
                                            text = tag,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = memory.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                modifier = Modifier.clickable(role = Role.Button) {
                                    onEvent(MemoryJournalUiEvent.PlayAudioDescription(memory))
                                },
                                shape = RoundedCornerShape(NinoraRadii.pill),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Voice audio",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
