package com.example.ninora.feature.music

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.PrimaryButton
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.domain.model.MusicOptions
import com.example.ninora.domain.model.Song
import com.example.ninora.domain.model.UserMusicPreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicPreferencesScreen(
    preferences: UserMusicPreference,
    availableArtists: List<String>,
    availableSongs: List<Song>,
    onSavePreferences: (UserMusicPreference) -> Unit,
    onClearHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLanguages by remember(preferences) { mutableStateOf(preferences.preferredLanguages) }
    var selectedGenres by remember(preferences) { mutableStateOf(preferences.favouriteGenres) }
    var selectedDevotionals by remember(preferences) { mutableStateOf(preferences.devotionalPreferences) }
    var selectedArtists by remember(preferences) { mutableStateOf(preferences.favouriteArtists) }
    var selectedSongs by remember(preferences) { mutableStateOf(preferences.favouriteSongs) }
    var consentToTrack by remember(preferences) { mutableStateOf(preferences.consentToTrackHistory) }

    val artistChoices = remember(availableArtists, selectedArtists) {
        (availableArtists + selectedArtists).distinct().sorted()
    }

    AuroraBackground(modifier = modifier, variant = 1) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "Music Preferences",
                subtitle = "Choose what you enjoy listening to",
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ElderlyFriendlyCard {
                    Text(
                        text = "Make Music Personal",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select as many options as you like. You can change them anytime.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // 1. Preferred Languages
                PreferenceChipCard(
                    title = "1. Preferred Languages",
                    helper = "Choose the languages you enjoy hearing.",
                    options = MusicOptions.languages,
                    selected = selectedLanguages,
                    onToggle = { lang ->
                        selectedLanguages = if (lang in selectedLanguages) {
                            selectedLanguages - lang
                        } else {
                            selectedLanguages + lang
                        }
                    }
                )

                // 2. Favourite Genres
                PreferenceChipCard(
                    title = "2. Favourite Music Genres",
                    helper = "Pick the styles of music you prefer.",
                    options = MusicOptions.genres,
                    selected = selectedGenres,
                    onToggle = { genre ->
                        selectedGenres = if (genre in selectedGenres) {
                            selectedGenres - genre
                        } else {
                            selectedGenres + genre
                        }
                    }
                )

                // 3. Optional Devotional Preferences
                PreferenceChipCard(
                    title = "3. Devotional Music (Optional)",
                    helper = "Leave empty if you prefer non-devotional music.",
                    options = MusicOptions.devotionalCategories,
                    selected = selectedDevotionals,
                    onToggle = { dev ->
                        selectedDevotionals = if (dev in selectedDevotionals) {
                            selectedDevotionals - dev
                        } else {
                            selectedDevotionals + dev
                        }
                    }
                )

                // 4. Favourite Artists
                if (artistChoices.isNotEmpty()) {
                    PreferenceChipCard(
                        title = "4. Favourite Artists",
                        helper = "Select artists or ensembles you enjoy.",
                        options = artistChoices,
                        selected = selectedArtists,
                        onToggle = { artist ->
                            selectedArtists = if (artist in selectedArtists) {
                                selectedArtists - artist
                            } else {
                                selectedArtists + artist
                            }
                        }
                    )
                }

                // 5. Favourite Songs
                if (availableSongs.isNotEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "5. Favourite Songs",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.semantics { heading() }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap any songs you already love.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableSongs.forEach { song ->
                                val isSelected = song.songId in selectedSongs
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedSongs = if (isSelected) {
                                            selectedSongs - song.songId
                                        } else {
                                            selectedSongs + song.songId
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = "${song.title} (${song.language})",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    leadingIcon = if (isSelected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }

                // 6. Consent & Privacy Control
                ElderlyFriendlyCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Save Listening History",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Only saves song plays, likes, replays, and neutral skips to improve song order. Never used to guess mood or health.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = consentToTrack,
                            onCheckedChange = { consentToTrack = it }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(
                        text = "Clear Saved Listening History",
                        onClick = onClearHistory
                    )
                }

                PrimaryButton(
                    text = "Save Music Preferences",
                    leadingIcon = Icons.Rounded.Save,
                    onClick = {
                        onSavePreferences(
                            preferences.copy(
                                preferredLanguages = selectedLanguages,
                                favouriteGenres = selectedGenres,
                                devotionalPreferences = selectedDevotionals,
                                favouriteArtists = selectedArtists,
                                favouriteSongs = selectedSongs,
                                consentToTrackHistory = consentToTrack,
                                hasCompletedSetup = true
                            )
                        )
                    }
                )

                SecondaryButton(
                    text = if (preferences.hasCompletedSetup) "Back to Music" else "Skip for Now",
                    onClick = {
                        if (!preferences.hasCompletedSetup) {
                            onSavePreferences(
                                preferences.copy(
                                    preferredLanguages = selectedLanguages,
                                    favouriteGenres = selectedGenres,
                                    devotionalPreferences = selectedDevotionals,
                                    favouriteArtists = selectedArtists,
                                    favouriteSongs = selectedSongs,
                                    consentToTrackHistory = consentToTrack,
                                    hasCompletedSetup = true
                                )
                            )
                        } else {
                            onBackClick()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferenceChipCard(
    title: String,
    helper: String,
    options: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    ElderlyFriendlyCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.semantics { heading() }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = helper,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option in selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggle(option) },
                    label = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
        }
    }
}
