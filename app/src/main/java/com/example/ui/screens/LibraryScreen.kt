package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Album
import com.example.domain.model.Artist
import com.example.domain.model.Playlist
import com.example.domain.model.Song
import com.example.ui.LibraryTab
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.SongArtworkImage
import com.example.ui.theme.CoralGlow
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.LightSheetSurface
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    selectedTab: LibraryTab,
    playlists: List<Playlist>,
    songs: List<Song>,
    albums: List<Album>,
    artists: List<Artist>,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    hasAudioPermission: Boolean,
    isScanningDevice: Boolean,
    bottomContentPadding: Dp,
    onSelectTab: (LibraryTab) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onToggleLike: (Song) -> Unit,
    onCreatePlaylist: (String, String, List<String>) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onImportAudioClick: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onRescanDeviceMusic: () -> Unit,
    onScrollingChanged: (Boolean) -> Unit
) {
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var inspectedPlaylist by remember { mutableStateOf<Playlist?>(null) }

    val playlistsState = rememberLazyListState()
    val songsState = rememberLazyListState()
    val albumsState = rememberLazyGridState()
    val artistsState = rememberLazyListState()

    LaunchedEffect(selectedTab, playlistsState, songsState, albumsState, artistsState) {
        snapshotFlow {
            when (selectedTab) {
                LibraryTab.PLAYLISTS -> playlistsState.isScrollInProgress
                LibraryTab.SONGS -> songsState.isScrollInProgress
                LibraryTab.ALBUMS -> albumsState.isScrollInProgress
                LibraryTab.ARTISTS -> artistsState.isScrollInProgress
            }
        }
            .distinctUntilChanged()
            .collect { scrolling -> onScrollingChanged(scrolling) }
    }
    DisposableEffect(Unit) {
        onDispose { onScrollingChanged(false) }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            // Library Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.my_library),
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FrostedGlassCard(
                        shape = CircleShape,
                        onClick = onImportAudioClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("library_import_audio_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AudioFile,
                                contentDescription = stringResource(R.string.import_audio),
                                tint = SonaraCoral
                            )
                        }
                    }
                    FrostedGlassCard(
                        shape = CircleShape,
                        onClick = { showCreatePlaylistDialog = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("library_add_playlist_icon")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.create_playlist),
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4 Frosted Tabs: Playlists, Songs, Albums, Artists
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(LibraryTab.entries, key = { it.name }) { tab ->
                    val active = tab == selectedTab
                    val pillScale by animateFloatAsState(
                        targetValue = if (active) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
                        label = "tabScale_${tab.name}"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (active) Color.White else GlassBorder,
                        animationSpec = tween(220),
                        label = "tabBorder_${tab.name}"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (active) Color.White else TextSecondary,
                        animationSpec = tween(220),
                        label = "tabText_${tab.name}"
                    )
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) {
                                    Brush.horizontalGradient(listOf(SonaraCoral, CoralGlow))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xD8FFFFFF), Color(0xBAEAE4FF)))
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("library_tab_${tab.name.lowercase()}")
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = textColor,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val direction = if (targetState.ordinal >= initialState.ordinal) {
                        AnimatedContentTransitionScope.SlideDirection.Left
                    } else {
                        AnimatedContentTransitionScope.SlideDirection.Right
                    }
                    (slideIntoContainer(
                        towards = direction,
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        initialOffset = { it / 4 }
                    ) + fadeIn(tween(240))) togetherWith
                        (slideOutOfContainer(
                            towards = direction,
                            animationSpec = tween(240, easing = FastOutSlowInEasing),
                            targetOffset = { it / 4 }
                        ) + fadeOut(tween(180)))
                },
                label = "libraryTabTransition",
                modifier = Modifier.fillMaxSize()
            ) { currentTab ->
                when (currentTab) {
                    LibraryTab.PLAYLISTS -> {
                        LazyColumn(
                            state = playlistsState,
                            contentPadding = PaddingValues(bottom = bottomContentPadding),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(key = "create_playlist_card") {
                                FrostedGlassCard(
                                    shape = RoundedCornerShape(22.dp),
                                    glowColor = SonaraCoral,
                                    onClick = { showCreatePlaylistDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_playlist_card")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    Brush.linearGradient(listOf(SonaraCoral, CoralGlow))
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = stringResource(R.string.create_playlist),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = stringResource(R.string.create_playlist_subtitle),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            items(playlists, key = { it.id }) { playlist ->
                                PlaylistGlassRow(
                                    playlist = playlist,
                                    onOpen = { inspectedPlaylist = playlist },
                                    onPlay = { onPlayPlaylist(playlist) },
                                    onDelete = { onDeletePlaylist(playlist.id) }
                                )
                            }
                        }
                    }

                    LibraryTab.SONGS -> {
                        if (songs.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                DeviceMusicEmptyCard(
                                    hasAudioPermission = hasAudioPermission,
                                    isScanning = isScanningDevice,
                                    isFiltering = false,
                                    onRequestAudioPermission = onRequestAudioPermission,
                                    onRescanDeviceMusic = onRescanDeviceMusic,
                                    onImportAudioClick = onImportAudioClick
                                )
                            }
                        } else {
                            LazyColumn(
                                state = songsState,
                                contentPadding = PaddingValues(bottom = bottomContentPadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(songs, key = { it.id }) { song ->
                                    val isCurrent = currentPlayingSongId == song.id
                                    TrackGlassRow(
                                        song = song,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && isPlaying,
                                        onPlayClick = { onPlaySong(song, songs) },
                                        onToggleLike = { onToggleLike(song) }
                                    )
                                }
                            }
                        }
                    }

                    LibraryTab.ALBUMS -> {
                        if (albums.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                DeviceMusicEmptyCard(
                                    hasAudioPermission = hasAudioPermission,
                                    isScanning = isScanningDevice,
                                    isFiltering = false,
                                    onRequestAudioPermission = onRequestAudioPermission,
                                    onRescanDeviceMusic = onRescanDeviceMusic,
                                    onImportAudioClick = onImportAudioClick
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                state = albumsState,
                                columns = GridCells.Adaptive(minSize = 152.dp),
                                contentPadding = PaddingValues(bottom = bottomContentPadding),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(albums, key = { it.name }) { album ->
                                    FrostedGlassCard(
                                        shape = RoundedCornerShape(22.dp),
                                        onClick = {
                                            album.songs.firstOrNull()?.let { first ->
                                                onPlaySong(first, album.songs)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            SongArtworkImage(
                                                artworkResId = album.artworkResId,
                                                artworkUri = album.artworkUri,
                                                contentDescription = "${album.name} album art",
                                                cornerRadius = 16.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(132.dp)
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = album.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "${album.artist} • ${album.songs.size}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.Album,
                                                    contentDescription = null,
                                                    tint = SonaraCoral,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    LibraryTab.ARTISTS -> {
                        if (artists.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                DeviceMusicEmptyCard(
                                    hasAudioPermission = hasAudioPermission,
                                    isScanning = isScanningDevice,
                                    isFiltering = false,
                                    onRequestAudioPermission = onRequestAudioPermission,
                                    onRescanDeviceMusic = onRescanDeviceMusic,
                                    onImportAudioClick = onImportAudioClick
                                )
                            }
                        } else {
                            LazyColumn(
                                state = artistsState,
                                contentPadding = PaddingValues(bottom = bottomContentPadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(artists, key = { it.name }) { artist ->
                                    FrostedGlassCard(
                                        shape = RoundedCornerShape(22.dp),
                                        onClick = {
                                            artist.songs.firstOrNull()?.let { first ->
                                                onPlaySong(first, artist.songs)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(CircleShape)
                                                    .border(1.5.dp, SonaraCoral, CircleShape)
                                            ) {
                                                SongArtworkImage(
                                                    artworkResId = artist.artworkResId,
                                                    artworkUri = artist.artworkUri,
                                                    contentDescription = "${artist.name} photo",
                                                    cornerRadius = 28.dp,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = artist.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Person,
                                                        contentDescription = null,
                                                        tint = ElectricLavender,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "${artist.songCount} tracks",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    artist.songs.firstOrNull()?.let { first ->
                                                        onPlaySong(first, artist.songs)
                                                    }
                                                },
                                                shape = CircleShape,
                                                color = Color(0x181E1B4B),
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = "Play ${artist.name}",
                                                        tint = TextPrimary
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
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            availableSongs = songs,
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, desc, selectedIds ->
                onCreatePlaylist(name, desc, selectedIds)
                showCreatePlaylistDialog = false
            }
        )
    }

    inspectedPlaylist?.let { playlist ->
        val songMap = songs.associateBy { it.id }
        val playlistSongs = playlist.songIds.mapNotNull { songMap[it] }
        ModalBottomSheet(
            onDismissRequest = { inspectedPlaylist = null },
            containerColor = LightSheetSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = playlist.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = playlist.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    if (playlistSongs.isNotEmpty()) {
                        Button(
                            onClick = {
                                onPlayPlaylist(playlist)
                                inspectedPlaylist = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SonaraCoral)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Play All")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                if (playlistSongs.isEmpty()) {
                    Text(
                        text = "No tracks in this playlist yet. Tap + on any song in Now Playing to add.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(playlistSongs, key = { it.id }) { song ->
                            val isCurrent = currentPlayingSongId == song.id
                            TrackGlassRow(
                                song = song,
                                isCurrent = isCurrent,
                                isPlaying = isCurrent && isPlaying,
                                onPlayClick = {
                                    onPlaySong(song, playlistSongs)
                                    inspectedPlaylist = null
                                },
                                onToggleLike = { onToggleLike(song) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun PlaylistGlassRow(
    playlist: Playlist,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    FrostedGlassCard(
        shape = RoundedCornerShape(22.dp),
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("playlist_row_${playlist.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SongArtworkImage(
                artworkResId = playlist.coverResId ?: R.drawable.img_cover_velvet_orbit_1796965740442,
                artworkUri = playlist.coverUri,
                contentDescription = "${playlist.name} cover",
                cornerRadius = 16.dp,
                modifier = Modifier.size(58.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.QueueMusic,
                        contentDescription = null,
                        tint = SonaraCoral,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${playlist.songIds.size} songs",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete ${playlist.name}",
                    tint = TextMuted
                )
            }
            Surface(
                onClick = onPlay,
                shape = CircleShape,
                color = Color(0x181E1B4B),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play ${playlist.name}",
                        tint = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun CreatePlaylistDialog(
    availableSongs: List<Song>,
    onDismiss: () -> Unit,
    onCreate: (String, String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightSheetSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.create_playlist),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonaraCoral,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = SonaraCoral,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("playlist_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Mood or description (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SonaraCoral,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = SonaraCoral,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Select tracks (${selectedIds.size} selected)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                LazyColumn(
                    modifier = Modifier.height(170.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(availableSongs, key = { it.id }) { song ->
                        val checked = song.id in selectedIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (checked) Color(0x28FF6D38) else Color(0x0E1E1B4B))
                                .clickable {
                                    if (checked) selectedIds.remove(song.id) else selectedIds.add(song.id)
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = song.artist,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = SonaraCoral
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, description, selectedIds.toList()) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SonaraCoral),
                modifier = Modifier.testTag("confirm_create_playlist_button")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
