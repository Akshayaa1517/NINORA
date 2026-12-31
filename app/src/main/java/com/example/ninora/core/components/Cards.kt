package com.example.ninora.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme

@Composable
fun ElderlyFriendlyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = NinoraTheme.colors.border,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier
            ),
        shape = RoundedCornerShape(NinoraRadii.large),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = NinoraTheme.spacing.cardElevation
    ) {
        Column(
            modifier = Modifier.padding(NinoraTheme.spacing.cardPadding),
            content = content
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryCard(
    title: String,
    dateText: String,
    description: String,
    tags: List<String>,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    hasAudio: Boolean = false,
    onPlayAudio: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    ElderlyFriendlyCard(modifier = modifier, onClick = onClick) {
        if (!photoUri.isNullOrBlank()) {
            AsyncImage(
                model = photoUri,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(NinoraRadii.medium))
            )
            Spacer(modifier = Modifier.height(12.dp))
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(NinoraRadii.medium))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = dateText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { tag ->
                    StatusBadge(
                        text = tag,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        if (hasAudio && onPlayAudio != null) {
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = "Play Audio Description",
                onClick = onPlayAudio,
                leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                height = NinoraTheme.spacing.compactButtonHeight
            )
        }
    }
}

@Composable
fun FamilyMemberCard(
    name: String,
    relationship: String,
    description: String,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
    isCaregiverApproved: Boolean = true,
    onViewPhotos: () -> Unit = {},
    onCall: (() -> Unit)? = null
) {
    ElderlyFriendlyCard(
        modifier = modifier,
        onClick = onViewPhotos
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(NinoraRadii.medium))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "$name, $relationship",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(116.dp)
                )
            } else {
                Text(
                    text = name.take(2).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isCaregiverApproved) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = "Caregiver approved",
                    tint = NinoraTheme.colors.success,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = relationship,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "View Photos",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary
            )
            if (onCall != null) {
                IconButton(
                    onClick = onCall,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call $name",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

enum class MedicationCardStatus { COMPLETED, PENDING, UPCOMING }

@Composable
fun MedicationCard(
    name: String,
    dosage: String,
    scheduledTime: String,
    status: MedicationCardStatus,
    modifier: Modifier = Modifier,
    instructions: String? = null,
    statusNote: String? = null,
    onMarkTaken: (() -> Unit)? = null,
    onSnooze: (() -> Unit)? = null
) {
    val bgColor = when (status) {
        MedicationCardStatus.COMPLETED -> NinoraTheme.colors.successContainer
        MedicationCardStatus.PENDING -> NinoraTheme.colors.warningContainer
        MedicationCardStatus.UPCOMING -> NinoraTheme.colors.infoContainer
    }
    val accentColor = when (status) {
        MedicationCardStatus.COMPLETED -> NinoraTheme.colors.success
        MedicationCardStatus.PENDING -> NinoraTheme.colors.warning
        MedicationCardStatus.UPCOMING -> NinoraTheme.colors.info
    }
    val badgeLabel = when (status) {
        MedicationCardStatus.COMPLETED -> "Completed"
        MedicationCardStatus.PENDING -> "Pending"
        MedicationCardStatus.UPCOMING -> "Upcoming"
    }

    ElderlyFriendlyCard(
        modifier = modifier,
        containerColor = bgColor,
        borderColor = accentColor.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusBadge(
                text = badgeLabel,
                containerColor = accentColor.copy(alpha = 0.14f),
                contentColor = accentColor
            )
            Icon(
                imageVector = if (status == MedicationCardStatus.COMPLETED) {
                    Icons.Rounded.CheckCircle
                } else {
                    Icons.Rounded.Medication
                },
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "$scheduledTime — $name",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = dosage + (if (!instructions.isNullOrBlank()) " • $instructions" else ""),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!statusNote.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusNote,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
        if (status == MedicationCardStatus.PENDING && onMarkTaken != null) {
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(
                text = "Mark as Taken",
                onClick = onMarkTaken,
                height = NinoraTheme.spacing.compactButtonHeight
            )
            if (onSnooze != null) {
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryButton(
                    text = "Snooze 15 min",
                    onClick = onSnooze,
                    height = 44.dp
                )
            }
        }
    }
}

@Composable
fun RoutineCard(
    timeText: String,
    title: String,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onMarkCompleted: (() -> Unit)? = null
) {
    ElderlyFriendlyCard(
        modifier = modifier,
        borderColor = if (isCompleted) NinoraTheme.colors.success.copy(alpha = 0.4f) else NinoraTheme.colors.border
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) NinoraTheme.colors.successContainer
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (isCompleted) NinoraTheme.colors.success else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (!isCompleted && onMarkCompleted != null) {
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = "Mark as Completed",
                onClick = onMarkCompleted,
                height = NinoraTheme.spacing.compactButtonHeight
            )
        }
    }
}

@Composable
fun ActivityCard(
    title: String,
    description: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    badge: String? = null,
    actionLabel: String? = null,
    onClick: () -> Unit = {}
) {
    ElderlyFriendlyCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (badge != null) {
                    StatusBadge(
                        text = badge,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null) {
            Spacer(modifier = Modifier.height(12.dp))
            PrimaryButton(text = actionLabel, onClick = onClick, height = 46.dp)
        }
    }
}

@Composable
fun GameCard(
    title: String,
    subtitle: String,
    difficulty: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElderlyFriendlyCard(modifier = modifier, onClick = onClick) {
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
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        StatusBadge(
            text = difficulty,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun AccessibilitySettingsCard(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.GraphicEq,
    checked: Boolean? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    ElderlyFriendlyCard(
        modifier = modifier,
        onClick = onClick ?: onCheckedChange?.let { cb -> { cb(!(checked ?: false)) } }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (checked != null && onCheckedChange != null) {
                GlassToggleSwitch(checked = checked, onCheckedChange = onCheckedChange)
            }
        }
    }
}
