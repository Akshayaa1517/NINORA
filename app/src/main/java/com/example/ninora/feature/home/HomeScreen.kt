package com.example.ninora.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.EmergencyButton
import com.example.ninora.core.components.GlassCard
import com.example.ninora.core.components.HeroTalkToNinoraCard
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.MedicationStatus
import com.example.ninora.domain.model.UserRole

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    onNavigateAssistant: () -> Unit,
    onNavigateVoiceAssistant: () -> Unit,
    onNavigateFamily: () -> Unit,
    onNavigateJournal: () -> Unit,
    onNavigatePersonalJournal: () -> Unit,
    onNavigatePhotoUnderstanding: () -> Unit,
    onNavigateRoutine: () -> Unit,
    onNavigateActivities: () -> Unit,
    onNavigateMedications: () -> Unit,
    onNavigateEmergency: () -> Unit,
    onNavigateMusic: () -> Unit = {},
    onNavigateCaregiverHub: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AuroraBackground(modifier = modifier, variant = 0) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row with Glass styling
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = uiState.dateLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    modifier = Modifier.clickable(role = Role.Button) {
                        onEvent(HomeUiEvent.ToggleCaregiverMode)
                    },
                    shape = RoundedCornerShape(NinoraRadii.pill),
                    color = if (uiState.userRole == UserRole.CAREGIVER) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    },
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = if (uiState.userRole == UserRole.CAREGIVER) Color.White
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.userRole == UserRole.CAREGIVER) {
                                stringResource(R.string.caregiver_mode)
                            } else {
                                "Caregiver"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (uiState.userRole == UserRole.CAREGIVER) Color.White
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Greeting block
            Column {
                Text(
                    text = stringResource(R.string.good_morning, uiState.userName),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.family_thinking),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.feedbackMessage != null) {
                StatusBadge(
                    text = uiState.feedbackMessage,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            }

            if (uiState.userRole == UserRole.CAREGIVER) {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    onClick = onNavigateCaregiverHub
                ) {
                    Text(
                        text = "Open Caregiver Management Hub →",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Manage medications, routines, reports, alerts & backups",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Prominent Talk to NINORA CTA card -> full-screen Voice Assistant
            HeroTalkToNinoraCard(
                title = stringResource(R.string.talk_to_ninora),
                subtitle = "Voice mode • English & தமிழ்",
                onClick = onNavigateVoiceAssistant
            )

            // Upcoming Medication Card
            val med = uiState.upcomingMedication
            GlassCard(onClick = onNavigateMedications) {
                Text(
                    text = stringResource(R.string.upcoming_medication),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NinoraTheme.colors.warningContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Medication,
                            contentDescription = null,
                            tint = NinoraTheme.colors.warning
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = med?.name ?: "No medication scheduled",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (med != null) {
                                val statusText = when (med.status) {
                                    MedicationStatus.COMPLETED -> "Taken"
                                    MedicationStatus.PENDING -> "Pending"
                                    MedicationStatus.UPCOMING -> "Upcoming"
                                }
                                "${med.scheduledTime} • $statusText"
                            } else "Tap to view reminders",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (med?.status == MedicationStatus.COMPLETED) {
                                NinoraTheme.colors.success
                            } else {
                                NinoraTheme.colors.warning
                            }
                        )
                    }
                }
            }

            // Today's Schedule Card -> Daily Routine Manager
            val routine = uiState.nextRoutine
            GlassCard(onClick = onNavigateRoutine) {
                Text(
                    text = stringResource(R.string.todays_schedule),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(NinoraTheme.colors.successContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = NinoraTheme.colors.success
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = routine?.title ?: "Daily Routine",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = routine?.timeText ?: "Tap to manage routine",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick-access 2x2 grid covering modules
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickAccessTile(
                    title = stringResource(R.string.family_and_memories),
                    icon = Icons.Rounded.Groups,
                    onClick = onNavigateFamily,
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Activities",
                    icon = Icons.Rounded.Extension,
                    onClick = onNavigateActivities,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickAccessTile(
                    title = stringResource(R.string.memory_journal),
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = onNavigateJournal,
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Photo AI",
                    icon = Icons.Rounded.PhotoCamera,
                    onClick = onNavigatePhotoUnderstanding,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickAccessTile(
                    title = "Ask Assistant",
                    icon = Icons.Rounded.RecordVoiceOver,
                    onClick = onNavigateAssistant,
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Personal Notes",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = onNavigatePersonalJournal,
                    modifier = Modifier.weight(1f)
                )
            }

            // Music for You quick access tile (preserves all existing tiles)
            QuickAccessTile(
                title = stringResource(R.string.music_for_you),
                icon = Icons.Rounded.MusicNote,
                onClick = onNavigateMusic,
                modifier = Modifier.fillMaxWidth()
            )

            // Emergency Assistance Bar
            EmergencyButton(
                text = stringResource(R.string.emergency_call_family),
                onClick = onNavigateEmergency
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(NinoraRadii.medium))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
