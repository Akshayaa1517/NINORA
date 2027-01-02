package com.example.ninora.feature.profile

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ninora.core.components.AppTextField
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.domain.model.AppPreferences
import java.io.File
import java.io.FileOutputStream

@Composable
fun UserProfileScreen(
    preferences: AppPreferences,
    onUpdateProfile: (String, String, String, Int?, String?) -> Unit,
    onOpenSettings: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showPhotoDialog by remember { mutableStateOf(false) }

    var editName by remember(preferences) { mutableStateOf(preferences.userName.ifBlank { "Rajesh Kumar" }) }
    var editEmail by remember(preferences) { mutableStateOf(preferences.userEmail) }
    var editPhone by remember(preferences) { mutableStateOf(preferences.userPhone) }
    var editAgeStr by remember(preferences) { mutableStateOf(preferences.userAge?.toString() ?: "72") }
    var currentPhotoUri by remember(preferences) { mutableStateOf(preferences.userPhotoUri) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = saveUriToCache(context, it)
            if (savedPath != null) {
                currentPhotoUri = savedPath
                onUpdateProfile(editName, editEmail, editPhone, editAgeStr.toIntOrNull(), savedPath)
                successMessage = "Profile photo updated successfully!"
            } else {
                errorMessage = "Failed to load selected photo."
            }
        }
        showPhotoDialog = false
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val savedPath = saveBitmapToCache(context, it)
            currentPhotoUri = savedPath
            onUpdateProfile(editName, editEmail, editPhone, editAgeStr.toIntOrNull(), savedPath)
            successMessage = "Profile photo captured & updated!"
        }
        showPhotoDialog = false
    }

    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Profile Photo", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = "Choose from Gallery",
                        leadingIcon = Icons.Rounded.PhotoLibrary,
                        onClick = {
                            galleryLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    )
                    PrimaryButton(
                        text = "Take Photo with Camera",
                        leadingIcon = Icons.Rounded.CameraAlt,
                        onClick = { cameraLauncher.launch(null) }
                    )
                    if (!currentPhotoUri.isNullOrBlank()) {
                        SecondaryButton(
                            text = "Remove Profile Photo",
                            leadingIcon = Icons.Rounded.Delete,
                            borderColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.error,
                            onClick = {
                                currentPhotoUri = null
                                onUpdateProfile(editName, editEmail, editPhone, editAgeStr.toIntOrNull(), null)
                                successMessage = "Profile photo removed."
                                showPhotoDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoDialog = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile Information", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = "Full Name"
                    )
                    AppTextField(
                        value = editEmail,
                        onValueChange = { editEmail = it },
                        label = "Email Address"
                    )
                    AppTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = "Phone Number"
                    )
                    AppTextField(
                        value = editAgeStr,
                        onValueChange = { editAgeStr = it },
                        label = "Age"
                    )
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editName.isBlank()) {
                            errorMessage = "Name cannot be empty."
                            return@TextButton
                        }
                        val ageInt = editAgeStr.toIntOrNull()
                        onUpdateProfile(editName, editEmail, editPhone, ageInt, currentPhotoUri)
                        successMessage = "Profile updated successfully!"
                        errorMessage = null
                        showEditDialog = false
                    }
                ) {
                    Text("Save Changes", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }

    val displayName = preferences.userName.ifBlank { "Rajesh Kumar" }
    val displayEmail = preferences.userEmail
    val displayPhone = preferences.userPhone
    val displayAge = preferences.userAge ?: 72
    val languageLabel = if (preferences.languageCode == "ta") "தமிழ்" else "English"

    AuroraBackground(modifier = modifier, variant = 0) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            AppTopBar(
                title = "User Profile",
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (successMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = successMessage!!,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Profile Header Card with Photo & Edit Overlay
                ElderlyFriendlyCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable { showPhotoDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            if (!preferences.userPhotoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = preferences.userPhotoUri,
                                    contentDescription = displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = displayName.take(2).uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            // Camera Overlay Icon
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Change Photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Role: ${preferences.userRole.name.lowercase().replaceFirstChar { it.uppercase() }} • Age: $displayAge",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Preferred Language: $languageLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Personal Details Card
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Personal Information", style = MaterialTheme.typography.titleMedium)
                        PrimaryButton(
                            text = "Edit Profile",
                            leadingIcon = Icons.Rounded.Edit,
                            onClick = {
                                editName = preferences.userName
                                editEmail = preferences.userEmail
                                editPhone = preferences.userPhone
                                editAgeStr = (preferences.userAge ?: 72).toString()
                                showEditDialog = true
                            },
                            height = 42.dp,
                            modifier = Modifier.width(150.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Senior Companion ID: #NINORA-9082", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(displayPhone, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(displayEmail, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                PrimaryButton(
                    text = "Open Settings & Preferences",
                    leadingIcon = Icons.Rounded.Settings,
                    onClick = onOpenSettings
                )
            }
        }
    }
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap): String {
    val file = File(context.cacheDir, "profile_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    return file.absolutePath
}

private fun saveUriToCache(context: Context, uri: Uri): String? {
    return runCatching {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, "profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { outputStream ->
            inputStream?.copyTo(outputStream)
        }
        file.absolutePath
    }.getOrNull()
}
