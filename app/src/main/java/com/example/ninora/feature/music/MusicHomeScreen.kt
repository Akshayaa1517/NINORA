package com.example.ninora.feature.music

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.ninora.core.components.AppTopBar
import com.example.ninora.core.components.AuroraBackground
import com.example.ninora.core.components.ElderlyFriendlyCard
import com.example.ninora.core.components.SearchTextField
import com.example.ninora.core.components.SecondaryButton
import com.example.ninora.core.designsystem.NinoraRadii
import com.example.ninora.core.designsystem.NinoraTheme
import com.example.ninora.domain.model.MusicOptions
import com.example.ninora.domain.model.RecommendationSource
import com.example.ninora.domain.model.RecommendedSong
import com.example.ninora.domain.model.Song

@Composable
fun MusicHomeScreen(
    uiState: MusicUiState,
    onSearchQueryChange: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onClearFilters: () -> Unit,
    onSongClick: (Song, List<Song>) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onOpenPreferences: () -> Unit,
    onOpenPlayer: () -> Unit,
    onMiniPlayPause: () -> Unit,
    onMiniNext: () -> Unit,
    onDismissStatus: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val languageOptions = listOf("All") + MusicOptions.languages
    val categoryOptions = MusicOptions.browseCategories

    AuroraBackground(modifier = modifier, variant = 0) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = "Music for You",
                subtitle = "Calm songs & devotional music",
                onBackClick = onBackClick,
                actions = {
                    IconButton(
                        onClick = onOpenPreferences,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Music Preferences",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status feedback banner (like / save confirmation)
                uiState.statusMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(NinoraRadii.medium),
                        color = NinoraTheme.colors.successContainer,
                        border = BorderStroke(1.dp, NinoraTheme.colors.success.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NinoraTheme.colors.success,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissStatus) {
                                Text("OK", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Clear, large Search field
                SearchTextField(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    placeholder = "Search songs, artists, language…"
                )

                // Honest recommendation mode & demo audio banner
                RecommendationInfoBanner(
                    source = uiState.recommendationSource,
                    message = uiState.recommendationStatusMessage,
                    hasDemoSongs = uiState.hasDemoSongs
                )

                // Quick Preferences button
                SecondaryButton(
                    text = if (uiState.preferences.hasCompletedSetup) {
                        "Change Music Preferences"
                    } else {
                        "Set Up Your Music Preferences"
                    },
                    leadingIcon = Icons.Rounded.Tune,
                    onClick = onOpenPreferences
                )

                // Language Selection
                SectionHeading(text = "Choose Language")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(languageOptions) { lang ->
                        val selected = uiState.selectedLanguageFilter == lang
                        FilterChip(
                            selected = selected,
                            onClick = { onLanguageSelected(lang) },
                            label = {
                                Text(
                                    text = lang,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                // Category & Devotional Selection
                SectionHeading(text = "Categories & Devotional")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categoryOptions) { cat ->
                        val selected = uiState.selectedCategoryFilter == cat
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelected(cat) },
                            label = {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                if (uiState.hasActiveFilter) {
                    TextButton(onClick = onClearFilters) {
                        Text("Clear Search & Filters", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Recommended for You
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SectionHeading(text = "Recommended for You")
                    Surface(
                        shape = RoundedCornerShape(NinoraRadii.pill),
                        color = if (uiState.recommendationSource == RecommendationSource.NCF_BACKEND) {
                            NinoraTheme.colors.successContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = if (uiState.recommendationSource == RecommendationSource.NCF_BACKEND) {
                                "NCF Model"
                            } else {
                                "Preference Fallback"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (uiState.recommendationSource == RecommendationSource.NCF_BACKEND) {
                                NinoraTheme.colors.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (uiState.recommendedSongs.isEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "No songs match your current search or filter.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onClearFilters) {
                            Text("Show all songs", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    val recQueue = uiState.recommendedSongs.map { it.song }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(uiState.recommendedSongs, key = { "rec_${it.song.songId}" }) { rec ->
                            RecommendedSongCard(
                                recommended = rec,
                                onClick = { onSongClick(rec.song, recQueue) },
                                onToggleFavourite = { onToggleFavourite(rec.song.songId) }
                            )
                        }
                    }
                }

                // Favourite Songs
                SectionHeading(text = "Favourite Songs")
                if (uiState.favouriteSongs.isEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "Tap the heart button on any song to save it to your favourites.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(uiState.favouriteSongs, key = { "fav_${it.songId}" }) { song ->
                            SongCard(
                                song = song,
                                subtitleBadge = "Favourite",
                                onClick = { onSongClick(song, uiState.favouriteSongs) },
                                onToggleFavourite = { onToggleFavourite(song.songId) }
                            )
                        }
                    }
                }

                // Recently Played (strictly from real consented listening history)
                SectionHeading(text = "Recently Played")
                if (uiState.recentlyPlayedSongs.isEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "Songs you listen to will appear here for easy replay.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    uiState.recentlyPlayedSongs.take(5).forEach { song ->
                        SongRowCard(
                            song = song,
                            onClick = { onSongClick(song, uiState.recentlyPlayedSongs) },
                            onToggleFavourite = { onToggleFavourite(song.songId) }
                        )
                    }
                }

                // Browse All Matching Songs
                SectionHeading(text = "All Songs (${uiState.filteredSongs.size})")
                if (uiState.filteredSongs.isEmpty()) {
                    ElderlyFriendlyCard {
                        Text(
                            text = "Try a different language or category to see more music.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    uiState.filteredSongs.forEach { song ->
                        SongRowCard(
                            song = song,
                            onClick = { onSongClick(song, uiState.filteredSongs) },
                            onToggleFavourite = { onToggleFavourite(song.songId) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Persistent Mini Player when a track is loaded
            uiState.playerState.currentSong?.let { activeSong ->
                MiniMusicPlayerBar(
                    song = activeSong,
                    isPlaying = uiState.playerState.isPlaying,
                    onOpenPlayer = onOpenPlayer,
                    onPlayPause = onMiniPlayPause,
                    onNext = onMiniNext
                )
            }
        }
    }
}

@Composable
private fun SectionHeading(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun RecommendationInfoBanner(
    source: RecommendationSource,
    message: String,
    hasDemoSongs: Boolean
) {
    Surface(
        shape = RoundedCornerShape(NinoraRadii.medium),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, NinoraTheme.colors.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (source == RecommendationSource.NCF_BACKEND) {
                    Icons.Rounded.AutoAwesome
                } else {
                    Icons.Rounded.Info
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (hasDemoSongs) {
                    Text(
                        text = "Sample songs use authorised SoundHelix demo audio until your licensed music catalogue is connected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendedSongCard(
    recommended: RecommendedSong,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit
) {
    SongCard(
        song = recommended.song,
        subtitleBadge = recommended.reason,
        onClick = onClick,
        onToggleFavourite = onToggleFavourite
    )
}

@Composable
fun SongCard(
    song: Song,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleBadge: String? = null
) {
    val cardDescription = buildString {
        append("${song.title} by ${song.artist}. ")
        append("${song.language}, ${song.category}. ")
        if (song.isDemoData) append("Demo sample audio. ")
        append("Tap to play.")
    }

    Surface(
        modifier = modifier
            .width(216.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = cardDescription },
        shape = RoundedCornerShape(NinoraRadii.large),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, NinoraTheme.colors.border),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(136.dp)
                    .clip(RoundedCornerShape(NinoraRadii.medium))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!song.albumArtwork.isNullOrBlank()) {
                    AsyncImage(
                        model = song.albumArtwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = song.language,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (song.isDemoData) {
                    Surface(
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(NinoraRadii.small),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "DEMO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                // Large elderly-friendly 48dp favourite button
                IconButton(
                    onClick = onToggleFavourite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (song.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (song.isFavourite) {
                            "Remove ${song.title} from favourites"
                        } else {
                            "Add ${song.title} to favourites"
                        },
                        tint = if (song.isFavourite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = song.artist,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${song.language} • ${song.category}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitleBadge.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(NinoraRadii.small)
                ) {
                    Text(
                        text = subtitleBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SongRowCard(
    song: Song,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit
) {
    ElderlyFriendlyCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(NinoraRadii.medium))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!song.albumArtwork.isNullOrBlank()) {
                    AsyncImage(
                        model = song.albumArtwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append("${song.language} • ${song.category}")
                        if (song.isDemoData) append(" • Demo")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleFavourite,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (song.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (song.isFavourite) "Remove from favourites" else "Add to favourites",
                    tint = if (song.isFavourite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play ${song.title}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun MiniMusicPlayerBar(
    song: Song,
    isPlaying: Boolean,
    onOpenPlayer: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onOpenPlayer),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(NinoraRadii.small))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${song.artist} • Tap to open player",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(30.dp)
                )
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next song",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
