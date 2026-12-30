package com.example.ninora.feature.memories

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.R
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.SegmentedToggle
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.data.local.dao.MemoryDao
import com.example.ninora.data.local.dao.PhotoDao
import com.example.ninora.data.mapper.toDomain
import com.example.ninora.domain.model.MemoryItem
import com.example.ninora.domain.model.PhotoRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ManageMemoriesUiState(
    val memories: List<MemoryItem> = emptyList(),
    val photos: List<PhotoRecord> = emptyList(),
    val statusMessage: String? = null
)

@HiltViewModel
class ManageMemoriesViewModel @Inject constructor(
    private val memoryDao: MemoryDao,
    private val photoDao: PhotoDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManageMemoriesUiState())
    val uiState: StateFlow<ManageMemoriesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(memoryDao.observeAll(), photoDao.observeAll()) { mems, photos ->
                mems.map { it.toDomain() } to photos.map { it.toDomain() }
            }.collect { (mems, photos) ->
                _uiState.update { it.copy(memories = mems, photos = photos) }
            }
        }
    }

    fun updateMemoryTags(id: String, tagsCsv: String, approved: Boolean) {
        viewModelScope.launch {
            val cleaned = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.joinToString(",")
            memoryDao.updateTagsAndApproval(id, cleaned, approved)
            _uiState.update { it.copy(statusMessage = "Updated memory tags and approval.") }
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            memoryDao.deleteById(id)
            _uiState.update { it.copy(statusMessage = "Memory removed.") }
        }
    }

    fun updatePhotoMetadata(id: String, objectsCsv: String, description: String, approved: Boolean) {
        viewModelScope.launch {
            val cleaned = objectsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.joinToString(",")
            photoDao.updateMetadata(id, cleaned, description.trim(), approved)
            _uiState.update { it.copy(statusMessage = "Updated photo tags and description.") }
        }
    }

    fun deletePhoto(id: String) {
        viewModelScope.launch {
            photoDao.deleteById(id)
            _uiState.update { it.copy(statusMessage = "Photo record removed.") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageMemoriesTagsScreen(
    uiState: ManageMemoriesUiState,
    onUpdateMemory: (id: String, tagsCsv: String, approved: Boolean) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onUpdatePhoto: (id: String, objectsCsv: String, description: String, approved: Boolean) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingMemory by remember { mutableStateOf<MemoryItem?>(null) }
    var editingPhoto by remember { mutableStateOf<PhotoRecord?>(null) }
    var pendingDeleteMemoryId by remember { mutableStateOf<String?>(null) }
    var pendingDeletePhotoId by remember { mutableStateOf<String?>(null) }

    editingMemory?.let { memory ->
        var tagsText by remember(memory.id) { mutableStateOf(memory.tags.joinToString(", ")) }
        var approved by remember(memory.id) { mutableStateOf(memory.isCaregiverApproved) }
        AlertDialog(
            onDismissRequest = { editingMemory = null },
            title = { Text("Edit Memory Tags", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(memory.title, style = MaterialTheme.typography.titleSmall)
                    AppTextField(
                        value = tagsText,
                        onValueChange = { tagsText = it },
                        label = "Tags (comma-separated)"
                    )
                    TextButton(onClick = { approved = !approved }) {
                        Text(if (approved) "Status: Caregiver Approved (tap to pause)" else "Status: Pending Approval (tap to approve)")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateMemory(memory.id, tagsText, approved)
                        editingMemory = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingMemory = null }) { Text("Cancel") }
            }
        )
    }

    editingPhoto?.let { photo ->
        var objectsText by remember(photo.id) { mutableStateOf(photo.detectedObjects.joinToString(", ")) }
        var descText by remember(photo.id) { mutableStateOf(photo.description) }
        var approved by remember(photo.id) { mutableStateOf(photo.isCaregiverApproved) }
        AlertDialog(
            onDismissRequest = { editingPhoto = null },
            title = { Text("Edit Photo Tags", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(photo.title, style = MaterialTheme.typography.titleSmall)
                    AppTextField(
                        value = objectsText,
                        onValueChange = { objectsText = it },
                        label = "Generic Object Tags (comma-separated)"
                    )
                    AppTextField(
                        value = descText,
                        onValueChange = { descText = it },
                        label = "Caregiver Description",
                        singleLine = false,
                        maxLines = 3
                    )
                    TextButton(onClick = { approved = !approved }) {
                        Text(if (approved) "Caregiver Approved" else "Pending Approval")
                    }
                    Text(
                        text = "Reminder: Do not use automatic face identification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdatePhoto(photo.id, objectsText, descText, approved)
                        editingPhoto = null
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingPhoto = null }) { Text("Cancel") }
            }
        )
    }

    pendingDeleteMemoryId?.let { id ->
        ConfirmationDialog(
            title = "Delete Memory?",
            message = "This permanently removes this memory entry from this device.",
            confirmText = "Delete",
            onConfirm = {
                onDeleteMemory(id)
                pendingDeleteMemoryId = null
            },
            onDismiss = { pendingDeleteMemoryId = null }
        )
    }

    pendingDeletePhotoId?.let { id ->
        ConfirmationDialog(
            title = "Delete Photo Record?",
            message = "This removes the saved photo metadata and tags from this device.",
            confirmText = "Delete",
            onConfirm = {
                onDeletePhoto(id)
                pendingDeletePhotoId = null
            },
            onDismiss = { pendingDeletePhotoId = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.manage_memories_title),
            subtitle = "Approve descriptions & organize generic tags",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        Column(modifier = Modifier.padding(16.dp)) {
            SegmentedToggle(
                options = listOf("Memories (${uiState.memories.size})", "Photos (${uiState.photos.size})"),
                selectedIndex = selectedTab,
                onOptionSelected = { selectedTab = it }
            )
            if (uiState.statusMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                StatusBadge(
                    text = uiState.statusMessage,
                    containerColor = NinoraTheme.colors.successContainer,
                    contentColor = NinoraTheme.colors.success
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                if (uiState.memories.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No memories yet",
                            message = "Add personal memories in the journal to tag and verify them here.",
                            icon = Icons.Rounded.Label
                        )
                    }
                } else {
                    items(uiState.memories, key = { it.id }) { mem ->
                        ElderlyFriendlyCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mem.title, style = MaterialTheme.typography.titleMedium)
                                    Text(mem.dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (mem.isCaregiverApproved) {
                                    Icon(Icons.Rounded.Verified, contentDescription = "Approved", tint = NinoraTheme.colors.success)
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                IconButton(onClick = { editingMemory = mem }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit tags", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { pendingDeleteMemoryId = mem.id }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete memory", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                mem.tags.forEach { tag ->
                                    StatusBadge(
                                        text = tag,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                if (uiState.photos.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No saved photo records",
                            message = "Analyze a photo in AI Photo Understanding to manage its generic object tags here.",
                            icon = Icons.Rounded.PhotoLibrary
                        )
                    }
                } else {
                    items(uiState.photos, key = { it.id }) { photo ->
                        ElderlyFriendlyCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(photo.title, style = MaterialTheme.typography.titleMedium)
                                    Text(photo.sceneLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { editingPhoto = photo }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit photo tags", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { pendingDeletePhotoId = photo.id }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete photo", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                photo.detectedObjects.forEach { tag ->
                                    StatusBadge(
                                        text = tag,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.primary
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
