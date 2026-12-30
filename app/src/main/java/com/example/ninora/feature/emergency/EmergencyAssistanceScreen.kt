package com.example.ninora.feature.emergency

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ConfirmationDialog
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EmergencyAssistanceScreen(
    uiState: EmergencyAssistanceUiState,
    onEvent: (EmergencyAssistanceUiEvent) -> Unit,
    onBackClick: () -> Unit,
    onCallPhone: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    uiState.pendingCallContact?.let { contact ->
        ConfirmationDialog(
            title = "Call ${contact.name}?",
            message = "This will open your phone dialer to call ${contact.name} (${contact.relationship}) at ${contact.phoneNumber}.",
            confirmText = "Open Dialer",
            onConfirm = {
                onEvent(EmergencyAssistanceUiEvent.DismissConfirmDialog)
                onCallPhone(contact.phoneNumber)
            },
            onDismiss = { onEvent(EmergencyAssistanceUiEvent.DismissConfirmDialog) }
        )
    }

    var holdProgress by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Emergency Assistance",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent press-and-hold crimson Emergency Call card matching Figma Screen 12
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(uiState.primaryContact) {
                            detectTapGestures(
                                onPress = {
                                    val job = scope.launch {
                                        val steps = 20
                                        for (i in 1..steps) {
                                            holdProgress = i / steps.toFloat()
                                            delay(100)
                                        }
                                        holdProgress = 0f
                                        onEvent(EmergencyAssistanceUiEvent.RequestPrimaryEmergencyCall)
                                    }
                                    tryAwaitRelease()
                                    job.cancel()
                                    holdProgress = 0f
                                }
                            )
                        },
                    shape = RoundedCornerShape(NinoraRadii.large),
                    color = NinoraTheme.colors.emergency,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "EMERGENCY CALL",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "PRESS & HOLD FOR 2 SECONDS",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = uiState.primaryContact?.let { "Calls ${it.name} via phone dialer" }
                                ?: "Add a primary emergency contact first",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        if (holdProgress > 0f) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { holdProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(NinoraRadii.pill)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }

            items(uiState.contacts, key = { it.id }) { contact ->
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.name.take(2).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = contact.relationship,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = contact.phoneNumber,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    PrimaryButton(
                        text = "CALL ${contact.name.uppercase()}",
                        leadingIcon = Icons.Rounded.Call,
                        height = 48.dp,
                        onClick = { onEvent(EmergencyAssistanceUiEvent.RequestCall(contact)) }
                    )
                }
            }

            item {
                Text(
                    text = "Authorized caregivers can update these contacts in settings. NINORA opens your device dialer and is not an automated medical emergency service.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
        }
    }
}
