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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.ActivityCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.LanguageSelector
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun TamilInterfaceScreen(
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    onSpeakTamilSample: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenMedications: () -> Unit,
    onOpenRoutine: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenEmergency: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isTamil = languageCode == "ta"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = if (isTamil) "தமிழ் முகப்பு" else "Tamil Language Interface",
            subtitle = "நினோரா — உங்கள் அன்பான நினைவுத் துணை",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElderlyFriendlyCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isTamil) "தமிழ் செயல்படுகிறது" else "Switch App Language",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StatusBadge(
                        text = if (isTamil) "தமிழ்" else "English",
                        containerColor = if (isTamil) NinoraTheme.colors.successContainer else MaterialTheme.colorScheme.surface,
                        contentColor = if (isTamil) NinoraTheme.colors.success else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LanguageSelector(selectedCode = languageCode, onSelect = onLanguageChange)
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryButton(
                    text = if (isTamil) "தமிழில் பேசிக் கேளுங்கள்" else "Listen in Tamil (தமிழ் குரல்)",
                    leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = onSpeakTamilSample,
                    height = 48.dp
                )
            }

            Text(
                text = if (isTamil) "விரைவு அணுகல் (Quick Access)" else "Quick Access in Tamil",
                style = MaterialTheme.typography.titleSmall
            )

            ActivityCard(
                title = "AI நினைவு உதவியாளர்",
                description = "குடும்பம், அட்டவணை மற்றும் நினைவுகள் பற்றி தமிழில் கேளுங்கள்.",
                icon = Icons.Rounded.AutoAwesome,
                onClick = onOpenAssistant
            )
            ActivityCard(
                title = "குடும்ப நினைவுப் புத்தகம்",
                description = "பராமரிப்பாளர் சரிபார்த்த குடும்ப விவரங்கள்.",
                icon = Icons.Rounded.Groups,
                onClick = onOpenFamily
            )
            ActivityCard(
                title = "மருந்து நினைவூட்டல்கள்",
                description = "இன்றைய மாத்திரை நேரங்கள் மற்றும் உறுதிப்படுத்தல்.",
                icon = Icons.Rounded.Medication,
                onClick = onOpenMedications
            )
            ActivityCard(
                title = "தினசரி அட்டவணை",
                description = "காலை, மதியம் மற்றும் மாலை நடவடிக்கைகள்.",
                icon = Icons.Rounded.Schedule,
                onClick = onOpenRoutine
            )
            ActivityCard(
                title = "மூளை விளையாட்டுகள்",
                description = "நேரக் கட்டுப்பாடு இல்லாத எளிய விளையாட்டுகள்.",
                icon = Icons.Rounded.Extension,
                onClick = onOpenGames
            )
            SecondaryButton(
                text = "அவசர அழைப்பு — குடும்பத்தினர்",
                leadingIcon = Icons.Rounded.Emergency,
                borderColor = NinoraTheme.colors.emergency,
                contentColor = NinoraTheme.colors.emergency,
                onClick = onOpenEmergency
            )

            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
