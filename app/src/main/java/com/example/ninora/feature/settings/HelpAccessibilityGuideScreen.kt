package com.example.ninora.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.ninora.R
import com.example.ninora.core.components.ActivityCard
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun HelpAccessibilityGuideScreen(
    onReadGuideAloud: (String) -> Unit,
    onOpenLanguageAudio: () -> Unit,
    onOpenEmergency: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spokenGuide = "Welcome to the Ninora help guide. Tap the large microphone button to speak in English or Tamil. " +
        "Your Memory Assistant only answers from caregiver-approved family information. " +
        "You can adjust text size, dark theme, and reduced motion in Profile and Settings. " +
        "For emergencies, always call your family or local emergency services directly."

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = stringResource(R.string.help_guide_title),
            subtitle = "Simple tips, accessibility & safety",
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
            PrimaryButton(
                text = "Read This Guide Aloud",
                leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                onClick = { onReadGuideAloud(spokenGuide) }
            )

            ActivityCard(
                title = "Using Voice (English & தமிழ்)",
                description = "Tap the center microphone button and speak clearly. Answers are read aloud calmly.",
                icon = Icons.Rounded.Mic,
                onClick = onOpenLanguageAudio
            )
            ActivityCard(
                title = "Verified Personal Answers",
                description = "NINORA only uses caregiver-approved memories. It never invents names, relationships, or dates.",
                icon = Icons.Rounded.Verified
            )
            ActivityCard(
                title = "Easy Viewing & Motion",
                description = "Open Profile & Settings to choose Large or XL font sizes, Dark Theme, or Reduced Motion.",
                icon = Icons.Rounded.AccessibilityNew
            )
            ActivityCard(
                title = "Language & Speech Speed",
                description = "Switch between English and Tamil or slow down speech rate inside Language & Audio Settings.",
                icon = Icons.Rounded.Language,
                onClick = onOpenLanguageAudio
            )
            ActivityCard(
                title = "Privacy & Photo Safety",
                description = "AI Photo Understanding identifies generic objects only. Automatic face identification is disabled.",
                icon = Icons.Rounded.Lock
            )

            ElderlyFriendlyCard(
                containerColor = NinoraTheme.colors.emergencyContainer,
                borderColor = NinoraTheme.colors.emergency.copy(alpha = 0.35f)
            ) {
                Text(
                    text = "Important Safety Disclaimer",
                    style = MaterialTheme.typography.titleSmall,
                    color = NinoraTheme.colors.emergency
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "NINORA is a supportive memory and daily routine companion. It is NOT a medical diagnosis tool, cognitive test, or automated emergency monitoring service. Missing a tap in the app does not confirm a missed dose or emergency.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            SecondaryButton(
                text = "Open Emergency Contacts",
                leadingIcon = Icons.Rounded.Emergency,
                onClick = onOpenEmergency
            )
        }
    }
}
