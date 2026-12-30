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
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ninora.R
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.data.local.AudioSettings
import com.example.ninora.data.local.AudioSettingsStore
import com.example.ninora.domain.model.CaregiverPermissions
import com.example.ninora.domain.repository.CaregiverPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import javax.inject.Inject

data class LinkedAccountsUiState(
    val shareCode: String = "NIN-4829",
    val permissions: CaregiverPermissions = CaregiverPermissions(),
    val statusBanner: String? = null
)

@HiltViewModel
class LinkedAccountsViewModel @Inject constructor(
    private val audioSettingsStore: AudioSettingsStore,
    private val permissionRepository: CaregiverPermissionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LinkedAccountsUiState())
    val uiState: StateFlow<LinkedAccountsUiState> = _uiState.asStateFlow()
    private var latestSettings: AudioSettings = AudioSettings()

    init {
        viewModelScope.launch {
            combine(
                audioSettingsStore.settings,
                permissionRepository.observePermissions()
            ) { settings, perms ->
                latestSettings = settings
                settings.shareCode to perms
            }.collect { (code, perms) ->
                _uiState.update { it.copy(shareCode = code, permissions = perms) }
            }
        }
    }

    fun regenerateCode() {
        val next = "NIN-${Random.nextInt(1000, 9999)}"
        viewModelScope.launch {
            audioSettingsStore.save(latestSettings.copy(shareCode = next))
            _uiState.update { it.copy(statusBanner = "Generated new family invite code: $next") }
        }
    }

    fun updatePermissions(transform: (CaregiverPermissions) -> CaregiverPermissions) {
        viewModelScope.launch {
            val updated = transform(_uiState.value.permissions)
            permissionRepository.savePermissions(updated)
            _uiState.update { it.copy(statusBanner = "Sharing preferences saved locally.") }
        }
    }
}

@Composable
fun LinkedAccountsSharingScreen(
    uiState: LinkedAccountsUiState,
    onRegenerateCode: () -> Unit,
    onShareCode: (String) -> Unit,
    onUpdatePermissions: ((CaregiverPermissions) -> CaregiverPermissions) -> Unit,
    onOpenCaregiverPermissions: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val perms = uiState.permissions
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.linked_accounts_title),
            subtitle = "Secure caregiver linking & consent controls",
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
                    containerColor = NinoraTheme.colors.successContainer,
                    contentColor = NinoraTheme.colors.success
                )
            }

            ElderlyFriendlyCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            ) {
                Text("Family Invite Code", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.shareCode,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Share this code only with trusted caregivers. Cloud linking activates after Firebase configuration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryButton(
                        text = "Share Code",
                        leadingIcon = Icons.Rounded.Share,
                        onClick = {
                            onShareCode("Join me on NINORA as a trusted caregiver using invite code: ${uiState.shareCode}")
                        },
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "New Code",
                        leadingIcon = Icons.Rounded.Refresh,
                        onClick = onRegenerateCode,
                        height = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ElderlyFriendlyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(perms.caregiverName, style = MaterialTheme.typography.titleMedium)
                        Text(perms.caregiverRelation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(
                        text = if (perms.isVerified) "Linked" else "Paused",
                        containerColor = if (perms.isVerified) NinoraTheme.colors.successContainer else NinoraTheme.colors.warningContainer,
                        contentColor = if (perms.isVerified) NinoraTheme.colors.success else NinoraTheme.colors.warning
                    )
                }
            }

            Text("Data Sharing Permissions", style = MaterialTheme.typography.titleSmall)
            AccessibilitySettingsCard(
                title = "Share Daily Routine Status",
                subtitle = "Allow caregiver to view completed routine steps",
                icon = Icons.Rounded.Schedule,
                checked = perms.canViewRoutineLogs,
                onCheckedChange = { c -> onUpdatePermissions { it.copy(canViewRoutineLogs = c) } }
            )
            AccessibilitySettingsCard(
                title = "Allow Medication Schedule Edits",
                subtitle = "Caregiver can update reminder times",
                icon = Icons.Rounded.Medication,
                checked = perms.canEditMedications,
                onCheckedChange = { c -> onUpdatePermissions { it.copy(canEditMedications = c) } }
            )
            AccessibilitySettingsCard(
                title = "Allow Family Memory Edits",
                subtitle = "Caregiver can add and approve photos & stories",
                icon = Icons.Rounded.EditNote,
                checked = perms.canEditMemories,
                onCheckedChange = { c -> onUpdatePermissions { it.copy(canEditMemories = c) } }
            )
            AccessibilitySettingsCard(
                title = "Send Gentle Check-In Alerts",
                subtitle = "Optional reminders when confirmations are quiet",
                icon = Icons.Rounded.NotificationsActive,
                checked = perms.receiveMissedAlerts,
                onCheckedChange = { c -> onUpdatePermissions { it.copy(receiveMissedAlerts = c) } }
            )

            SecondaryButton(
                text = "Manage Full Caregiver Access",
                leadingIcon = Icons.Rounded.Shield,
                onClick = onOpenCaregiverPermissions
            )
        }
    }
}
