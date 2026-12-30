package com.example.ninora.feature.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AccessibilitySettingsCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.LanguageSelector
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.constants.NinoraConstants
import com.example.ninora.domain.model.AppPreferences

@Composable
fun UserProfileScreen(
    preferences: AppPreferences,
    onLanguageChange: (String) -> Unit,
    onFontScaleChange: (Float) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onOpenEmergencyContacts: () -> Unit,
    onOpenCaregiverLinks: () -> Unit,
    onOpenCaregiverHub: () -> Unit = {},
    onOpenLanguageAudio: () -> Unit = {},
    onOpenTamilInterface: () -> Unit = {},
    onOpenLinkedAccounts: () -> Unit = {},
    onOpenHelpGuide: () -> Unit = {},
    onOpenBackupSync: () -> Unit = {},
    onLogout: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayName = preferences.userName.ifBlank { "Rajesh Kumar" }
    val languageLabel = if (preferences.languageCode == "ta") "தமிழ்" else "English"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Profile & Settings",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Header Card matching Figma Screen 18
            ElderlyFriendlyCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.take(2).uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Role: ${preferences.userRole.name.lowercase().replaceFirstChar { it.uppercase() }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Language: $languageLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ElderlyFriendlyCard {
                Text("Preferred Language", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                LanguageSelector(
                    selectedCode = preferences.languageCode,
                    onSelect = onLanguageChange
                )
            }

            ElderlyFriendlyCard {
                Text("Font Size", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Normal" to NinoraConstants.DEFAULT_FONT_SCALE,
                        "Large" to NinoraConstants.LARGE_FONT_SCALE,
                        "XL" to NinoraConstants.EXTRA_LARGE_FONT_SCALE
                    ).forEach { (label, scale) ->
                        FilterChip(
                            selected = preferences.fontScaleMultiplier == scale,
                            onClick = { onFontScaleChange(scale) },
                            label = { Text(label) }
                        )
                    }
                }
            }

            AccessibilitySettingsCard(
                title = "Dark Theme",
                subtitle = "High-contrast night appearance",
                icon = Icons.Rounded.DarkMode,
                checked = preferences.darkThemeEnabled,
                onCheckedChange = onDarkThemeChange
            )

            AccessibilitySettingsCard(
                title = "Reduced Motion",
                subtitle = "Minimize animations and pulsing rings",
                icon = Icons.Rounded.MotionPhotosOff,
                checked = preferences.reducedMotion,
                onCheckedChange = onReducedMotionChange
            )

            AccessibilitySettingsCard(
                title = "Spoken Reminders (Read Aloud)",
                subtitle = "Voice guidance active in English & Tamil",
                icon = Icons.Rounded.RecordVoiceOver,
                checked = preferences.voiceGuidanceEnabled,
                onCheckedChange = null
            )

            AccessibilitySettingsCard(
                title = "Emergency Contact Settings",
                subtitle = "View & dial trusted family contacts",
                icon = Icons.Rounded.Emergency,
                onClick = onOpenEmergencyContacts
            )

            AccessibilitySettingsCard(
                title = "Caregiver Account Link",
                subtitle = "Manage caregiver permissions & sharing",
                icon = Icons.Rounded.GroupAdd,
                onClick = onOpenCaregiverLinks
            )

            AccessibilitySettingsCard(
                title = "Caregiver Management Hub",
                subtitle = "Medications, routines, reports & alerts",
                icon = Icons.Rounded.AdminPanelSettings,
                onClick = onOpenCaregiverHub
            )

            AccessibilitySettingsCard(
                title = "Language & Audio Settings",
                subtitle = "Voice speed, tone & English / தமிழ் preview",
                icon = Icons.Rounded.Language,
                onClick = onOpenLanguageAudio
            )

            AccessibilitySettingsCard(
                title = "Complete Tamil Interface (தமிழ்)",
                subtitle = "Quick-access screens in Tamil",
                icon = Icons.Rounded.Language,
                onClick = onOpenTamilInterface
            )

            AccessibilitySettingsCard(
                title = "Linked Accounts & Invite Code",
                subtitle = "Share invite codes & data consent settings",
                icon = Icons.Rounded.Link,
                onClick = onOpenLinkedAccounts
            )

            AccessibilitySettingsCard(
                title = "Backup, Sync & Privacy",
                subtitle = "Local JSON backup, Firebase status & data reset",
                icon = Icons.Rounded.CloudSync,
                onClick = onOpenBackupSync
            )

            AccessibilitySettingsCard(
                title = "Help & Accessibility Guide",
                subtitle = "Spoken guide, tips & safety disclaimers",
                icon = Icons.AutoMirrored.Rounded.HelpOutline,
                onClick = onOpenHelpGuide
            )

            Spacer(modifier = Modifier.height(4.dp))
            SecondaryButton(
                text = "Log Out",
                leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                borderColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.error,
                onClick = onLogout
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
