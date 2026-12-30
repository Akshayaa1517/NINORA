package com.example.ninora.feature.photomemory

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AppTopBarStyle
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.EmptyState
import com.example.ninora.core.components.LoadingIndicator
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.components.SegmentedToggle
import com.example.ninora.core.components.StatusBadge
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoUnderstandingScreen(
    uiState: PhotoUnderstandingUiState,
    onEvent: (PhotoUnderstandingUiEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onEvent(PhotoUnderstandingUiEvent.PhotoSelected(uri.toString()))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "AI Photo Understanding",
            style = AppTopBarStyle.LIGHT,
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SegmentedToggle(
                options = listOf("Caregiver Upload", "Explore Mode"),
                selectedIndex = if (uiState.mode == PhotoMode.CAREGIVER_UPLOAD) 0 else 1,
                onOptionSelected = { idx ->
                    onEvent(
                        PhotoUnderstandingUiEvent.ModeChanged(
                            if (idx == 0) PhotoMode.CAREGIVER_UPLOAD else PhotoMode.EXPLORE
                        )
                    )
                }
            )

            // Safety / Privacy Notice Banner
            ElderlyFriendlyCard(
                containerColor = NinoraTheme.colors.infoContainer,
                borderColor = NinoraTheme.colors.info.copy(alpha = 0.25f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = null,
                    tint = NinoraTheme.colors.info
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = uiState.safetyNotice,
                    style = MaterialTheme.typography.bodySmall,
                    color = NinoraTheme.colors.info
                )
            }

            if (uiState.savedBanner != null) {
                StatusBadge(
                    text = uiState.savedBanner,
                    containerColor = NinoraTheme.colors.successContainer,
                    contentColor = NinoraTheme.colors.success
                )
            }

            if (uiState.mode == PhotoMode.CAREGIVER_UPLOAD) {
                // Image preview box matching Figma Screen 08
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(NinoraRadii.large))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.selectedPhotoUri.isNotBlank()) {
                        AsyncImage(
                            model = uiState.selectedPhotoUri,
                            contentDescription = "Selected photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Select a photo to detect objects & scene",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                SecondaryButton(
                    text = "Choose Photo from Device",
                    leadingIcon = Icons.Rounded.PhotoCamera,
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )

                AppTextField(
                    value = uiState.titleInput,
                    onValueChange = { onEvent(PhotoUnderstandingUiEvent.TitleChanged(it)) },
                    label = "Memory Title (e.g., Garden Walk)",
                    errorMessage = uiState.errorMessage
                )

                SecondaryButton(
                    text = "Detect Objects & Scene",
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    onClick = { onEvent(PhotoUnderstandingUiEvent.AnalyzePhoto) }
                )

                if (uiState.isAnalyzing) {
                    LoadingIndicator(message = "Analyzing generic objects and scene…")
                }

                if (uiState.detectedObjects.isNotEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "Detected Objects (Generic Only)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Scene: ${uiState.sceneLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.detectedObjects.forEach { label ->
                                StatusBadge(
                                    text = label,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                AppTextField(
                    value = uiState.descriptionInput,
                    onValueChange = { onEvent(PhotoUnderstandingUiEvent.DescriptionChanged(it)) },
                    label = "Caregiver-Approved Description",
                    singleLine = false,
                    maxLines = 4
                )

                PrimaryButton(
                    text = "Save to Memory Book",
                    onClick = { onEvent(PhotoUnderstandingUiEvent.SaveToMemoryBook) }
                )
            } else {
                // Explore Mode: saved analyzed photos
                if (uiState.savedPhotos.isEmpty()) {
                    EmptyState(
                        title = "No analyzed photos yet",
                        message = "Switch to Caregiver Upload to select a photo and link it with a verified memory description."
                    )
                } else {
                    uiState.savedPhotos.forEach { photo ->
                        ElderlyFriendlyCard {
                            Text(photo.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = photo.sceneLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(photo.description, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                photo.detectedObjects.forEach { obj ->
                                    StatusBadge(
                                        text = obj,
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
