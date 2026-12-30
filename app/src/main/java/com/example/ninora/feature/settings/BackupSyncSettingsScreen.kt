package com.example.ninora.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ninora.core.common.NinoraResult
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.data.local.AudioSettings
import com.example.ninora.data.local.AudioSettingsStore
import com.example.ninora.data.sync.CloudSyncService
import com.example.ninora.data.sync.LocalBackupManager
import com.example.ninora.domain.model.SyncStatus
import com.example.ninora.feature.notifications.NinoraReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class BackupSyncUiState(
    val syncStatus: SyncStatus = SyncStatus(
        isFirebaseConfigured = false,
        modeLabel = "Offline-First Local Mode",
        detailMessage = "Checking configuration…"
    ),
    val audioSettings: AudioSettings = AudioSettings(),
    val lastBackupJson: String? = null,
    val statusBanner: String? = null,
    val isBusy: Boolean = false,
    val dataWiped: Boolean = false
)

@HiltViewModel
class BackupSyncViewModel @Inject constructor(
    private val backupManager: LocalBackupManager,
    private val cloudSyncService: CloudSyncService,
    private val audioSettingsStore: AudioSettingsStore,
    private val reminderScheduler: NinoraReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupSyncUiState())
    val uiState: StateFlow<BackupSyncUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            audioSettingsStore.settings.collect { settings ->
                val lastBackup = settings.lastLocalBackupMillis.takeIf { it > 0L }
                _uiState.update {
                    it.copy(
                        audioSettings = settings,
                        syncStatus = cloudSyncService.getSyncStatus(lastBackup)
                    )
                }
            }
        }
    }

    fun updateSettings(transform: (AudioSettings) -> AudioSettings) {
        viewModelScope.launch {
            audioSettingsStore.save(transform(_uiState.value.audioSettings))
        }
    }

    fun createBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusBanner = null) }
            when (val res = backupManager.createLocalBackup()) {
                is NinoraResult.Success -> {
                    val (timestamp, json) = res.data
                    audioSettingsStore.save(_uiState.value.audioSettings.copy(lastLocalBackupMillis = timestamp))
                    _uiState.update {
                        it.copy(
                            isBusy = false,
                            lastBackupJson = json,
                            statusBanner = "Local JSON backup created securely on device."
                        )
                    }
                }
                is NinoraResult.Error -> _uiState.update { it.copy(isBusy = false, statusBanner = res.message) }
            }
        }
    }

    fun restoreBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, statusBanner = null) }
            val msg = when (val res = backupManager.restoreFromLatestLocalBackup()) {
                is NinoraResult.Success -> res.data
                is NinoraResult.Error -> res.message
            }
            _uiState.update { it.copy(isBusy = false, statusBanner = msg) }
        }
    }

    fun triggerCloudSync() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val msg = when (val res = cloudSyncService.syncNow()) {
                is NinoraResult.Success -> res.data
                is NinoraResult.Error -> res.message
            }
            _uiState.update { it.copy(isBusy = false, statusBanner = msg) }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            reminderScheduler.cancelAllReminders()
            when (val res = backupManager.deleteAllLocalData()) {
                is NinoraResult.Success -> _uiState.update {
                    it.copy(
                        isBusy = false,
                        lastBackupJson = null,
                        statusBanner = "All local data has been deleted.",
                        dataWiped = true
                    )
                }
                is NinoraResult.Error -> _uiState.update { it.copy(isBusy = false, statusBanner = res.message) }
            }
        }
    }

    fun consumeDataWiped() {
        _uiState.update { it.copy(dataWiped = false) }
    }
}

@Composable
fun BackupSyncSettingsScreen(
    uiState: BackupSyncUiState,
    onUpdateSettings: ((AudioSettings) -> AudioSettings) -> Unit,
    onCreateBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onShareBackupJson: (String) -> Unit,
    onCloudSync: () -> Unit,
    onDeleteAllData: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy hh:mm a", Locale.getDefault()) }

    if (showDeleteConfirm) {
        ConfirmationDialog(
            title = "Delete All Local Data?",
            message = "This permanently erases all local memories, family profiles, medications, routines, game history, notifications, and backup files on this device, and signs you out.",
            confirmText = "Delete Everything",
            onConfirm = {
                showDeleteConfirm = false
                onDeleteAllData()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.backup_sync_title),
            subtitle = "Offline backup, Firebase readiness & privacy",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.statusBanner != null) {
                StatusBadge(
                    text = uiState.statusBanner,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            ElderlyFriendlyCard(
                containerColor = if (uiState.syncStatus.isFirebaseConfigured) {
                    NinoraTheme.colors.successContainer
                } else {
                    NinoraTheme.colors.infoContainer
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cloud Sync Status", style = MaterialTheme.typography.titleSmall)
                    StatusBadge(
                        text = uiState.syncStatus.modeLabel,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(uiState.syncStatus.detailMessage, style = MaterialTheme.typography.bodySmall)
                uiState.syncStatus.lastLocalBackupMillis?.let { ts ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Last local backup: ${dateFmt.format(Date(ts))}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            AccessibilitySettingsCard(
                title = "Offline-First Mode",
                subtitle = "Keep all features usable without internet",
                icon = Icons.Rounded.WifiOff,
                checked = uiState.audioSettings.offlineSyncEnabled,
                onCheckedChange = { c -> onUpdateSettings { it.copy(offlineSyncEnabled = c) } }
            )

            AccessibilitySettingsCard(
                title = "Auto Cloud Backup (When Firebase Linked)",
                subtitle = "Requires google-services.json and Firestore rules",
                icon = Icons.Rounded.CloudSync,
                checked = uiState.audioSettings.autoCloudBackup,
                onCheckedChange = { c -> onUpdateSettings { it.copy(autoCloudBackup = c) } }
            )

            PrimaryButton(
                text = "Create Local Backup Now",
                leadingIcon = Icons.Rounded.Backup,
                loading = uiState.isBusy,
                onClick = onCreateBackup
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = "Restore Backup",
                    leadingIcon = Icons.Rounded.Restore,
                    onClick = onRestoreBackup,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Check Cloud Sync",
                    leadingIcon = Icons.Rounded.CloudSync,
                    onClick = onCloudSync,
                    height = 48.dp,
                    modifier = Modifier.weight(1f)
                )
            }

            uiState.lastBackupJson?.let { json ->
                SecondaryButton(
                    text = "Export / Share Backup JSON",
                    leadingIcon = Icons.Rounded.Share,
                    onClick = { onShareBackupJson(json) }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            ElderlyFriendlyCard(
                containerColor = NinoraTheme.colors.emergencyContainer.copy(alpha = 0.65f),
                borderColor = NinoraTheme.colors.emergency.copy(alpha = 0.4f)
            ) {
                Text(
                    text = "Privacy & Data Deletion",
                    style = MaterialTheme.typography.titleSmall,
                    color = NinoraTheme.colors.emergency
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You can permanently delete all personal records and reset NINORA on this device at any time.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = "Delete All Local Data & Reset",
                    leadingIcon = Icons.Rounded.DeleteForever,
                    borderColor = NinoraTheme.colors.emergency,
                    contentColor = NinoraTheme.colors.emergency,
                    onClick = { showDeleteConfirm = true }
                )
            }
        }
    }
}
