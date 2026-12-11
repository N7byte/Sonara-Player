package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.domain.model.Song
import com.example.domain.model.SongCategory
import com.example.ui.components.EqualizerMiniBars
import com.example.ui.components.FrostedGlassCard
import com.example.ui.components.SongArtworkImage
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.CoralGlow
import com.example.ui.theme.ElectricLavender
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.absoluteValue

@Composable
fun HomeScreen(
    greeting: String,
    searchQuery: String,
    selectedCategory: SongCategory,
    featuredSongs: List<Song>,
    songsToDisplay: List<Song>,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    hasAudioPermission: Boolean,
    isScanningDevice: Boolean,
    bottomContentPadding: Dp,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (SongCategory) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLike: (Song) -> Unit,
    onImportAudioClick: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onRescanDeviceMusic: () -> Unit,
    onScrollingChanged: (Boolean) -> Unit,
    logoHeroModifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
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
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Greeting Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = logoHeroModifier
                                .size(48.dp)
                                .shadow(10.dp, CircleShape, ambientColor = SonaraCoral, spotColor = SonaraCoral)
                                .clip(CircleShape)
                                .background(Color(0xFF1E1B48))
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sonara_logo),
                                contentDescription = "Sonara emblem",
                                modifier = Modifier.size(46.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "Feel Every Beat",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (hasAudioPermission) {
                            FrostedGlassCard(
                                shape = CircleShape,
                                onClick = onRescanDeviceMusic,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("home_rescan_button")
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = stringResource(R.string.rescan_music),
                                        tint = ElectricLavender,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        FrostedGlassCard(
                            shape = CircleShape,
                            onClick = onImportAudioClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_import_audio_button")
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AudioFile,
                                    contentDescription = stringResource(R.string.import_audio),
                                    tint = SonaraCoral,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Frosted Search Bar
            item(key = "search_bar") {
                FrostedSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChange
                )
            }

            // Swipeable Today's Pick Hero Carousel (when device MP3s exist)
            if (featuredSongs.isNotEmpty() && searchQuery.isBlank() && selectedCategory == SongCategory.ALL) {
                item(key = "todays_pick_carousel") {
                    TodaysPickCarousel(
                        featuredSongs = featuredSongs.take(4),
                        currentPlayingSongId = currentPlayingSongId,
                        isPlaying = isPlaying,
                        onPlayOrToggle = { song ->
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (currentPlayingSongId == song.id) {
                                onTogglePlayPause()
                            } else {
                                onPlaySong(song, featuredSongs)
                            }
                        },
                        onToggleLike = { song ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLike(song)
                        }
                    )
                }
            }

            // Luminous Categories Row
            item(key = "categories") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.categories),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(SongCategory.entries, key = { it.name }) { category ->
                            CategoryChipItem(
                                category = category,
                                selected = category == selectedCategory,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectCategory(category)
                                }
                            )
                        }
                    }
                }
            }

            // Section Title
            item(key = "section_header") {
                val sectionTitle = when {
                    searchQuery.isNotBlank() || selectedCategory != SongCategory.ALL ->
                        "Matching Tracks (${songsToDisplay.size})"
                    songsToDisplay.isNotEmpty() ->
                        "${stringResource(R.string.recently_played)} (${songsToDisplay.size})"
                    else ->
                        stringResource(R.string.recently_played)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    if (selectedCategory != SongCategory.ALL || searchQuery.isNotBlank()) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = SonaraCoral,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSearchQueryChange("")
                                    onSelectCategory(SongCategory.ALL)
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Songs List or Permission / Empty State
            if (songsToDisplay.isEmpty()) {
                item(key = "empty_state") {
                    DeviceMusicEmptyCard(
                        hasAudioPermission = hasAudioPermission,
                        isScanning = isScanningDevice,
                        isFiltering = searchQuery.isNotBlank() || selectedCategory != SongCategory.ALL,
                        onRequestAudioPermission = onRequestAudioPermission,
                        onRescanDeviceMusic = onRescanDeviceMusic,
                        onImportAudioClick = onImportAudioClick
                    )
                }
            } else {
                items(songsToDisplay, key = { it.id }) { song ->
                    val isCurrent = currentPlayingSongId == song.id
                    TrackGlassRow(
                        song = song,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && isPlaying,
                        onPlayClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (isCurrent) {
                                onTogglePlayPause()
                            } else {
                                onPlaySong(song, songsToDisplay)
                            }
                        },
                        onToggleLike = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleLike(song)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceMusicEmptyCard(
    hasAudioPermission: Boolean,
    isScanning: Boolean,
    isFiltering: Boolean,
    onRequestAudioPermission: () -> Unit,
    onRescanDeviceMusic: () -> Unit,
    onImportAudioClick: () -> Unit
) {
    FrostedGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(SonaraCoral.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (!hasAudioPermission) Icons.Filled.FolderOpen else Icons.Filled.LibraryMusic,
                    contentDescription = null,
                    tint = SonaraCoral,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when {
                    isFiltering -> "No matching tracks found"
                    !hasAudioPermission -> "Access Your Phone Music"
                    isScanning -> "Scanning Phone MP3s…"
                    else -> "No MP3 Files Found Yet"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = when {
                    isFiltering -> "Try another category chip or search term"
                    !hasAudioPermission -> "Allow audio access so Sonara can automatically load all MP3 and music files from your phone."
                    isScanning -> "Looking through your device audio folders…"
                    else -> "No MP3 files detected on device storage yet. You can rescan or pick an audio file manually."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (!isFiltering && !isScanning) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasAudioPermission) {
                        Button(
                            onClick = onRequestAudioPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = SonaraCoral),
                            modifier = Modifier.testTag("grant_audio_permission_button")
                        ) {
                            Text(stringResource(R.string.grant_audio_access))
                        }
                    } else {
                        Button(
                            onClick = onRescanDeviceMusic,
                            colors = ButtonDefaults.buttonColors(containerColor = SonaraCoral),
                            modifier = Modifier.testTag("rescan_music_button")
                        ) {
                            Text("Rescan")
                        }
                    }
                    OutlinedButton(
                        onClick = onImportAudioClick,
                        border = BorderStroke(1.dp, GlassBorderSubtle)
                    ) {
                        Text("Pick File", color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun FrostedSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    FrostedGlassCard(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = SonaraCoral,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary),
                    cursorBrush = SolidColor(SonaraCoral),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Clear,
                        contentDescription = "Clear search",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TodaysPickCarousel(
    featuredSongs: List<Song>,
    currentPlayingSongId: String?,
    isPlaying: Boolean,
    onPlayOrToggle: (Song) -> Unit,
    onToggleLike: (Song) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { featuredSongs.size })

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = 26.dp),
            pageSpacing = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val song = featuredSongs[page]
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val cardScale = lerp(0.94f, 1f, (1f - pageOffset).coerceIn(0f, 1f))
            val isThisPlaying = currentPlayingSongId == song.id && isPlaying

            FrostedGlassCard(
                shape = RoundedCornerShape(30.dp),
                glowColor = SonaraCoral,
                onClick = { onPlayOrToggle(song) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .testTag(if (page == 0) "todays_pick_card" else "featured_pick_$page")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SongArtworkImage(
                        artworkResId = song.artworkResId,
                        artworkUri = song.artworkUri,
                        contentDescription = "${song.title} featured artwork",
                        cornerRadius = 30.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xD617143A),
                                        Color(0x88241E5C),
                                        Color(0x3DFF6D38)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x42FFFFFF),
                                border = BorderStroke(1.dp, Color(0x66FFFFFF))
                            ) {
                                Text(
                                    text = if (page == 0) stringResource(R.string.todays_pick).uppercase() else "${song.category.label.uppercase()} MIX",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = { onToggleLike(song) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Like ${song.title}",
                                    tint = if (song.isLiked) SonaraCoral else Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${song.artist} • ${formatDurationMs(song.durationMs)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Surface(
                                onClick = { onPlayOrToggle(song) },
                                shape = CircleShape,
                                color = SonaraCoral,
                                shadowElevation = 14.dp,
                                modifier = Modifier
                                    .size(54.dp)
                                    .testTag(if (page == 0) "todays_pick_play_button" else "featured_play_$page")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.linearGradient(listOf(CoralGlow, SonaraCoral))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isThisPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isThisPlaying) "Pause" else "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(featuredSongs.size) { index ->
                val active = pagerState.currentPage == index
                val dotWidth by animateDpAsState(
                    targetValue = if (active) 22.dp else 6.dp,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                    label = "pagerDotWidth_$index"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (active) SonaraCoral else Color(0x381E1B4B),
                    animationSpec = tween(250),
                    label = "pagerDotColor_$index"
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

@Composable
private fun CategoryChipItem(
    category: SongCategory,
    selected: Boolean,
    onClick: () -> Unit
) {
    val icon: ImageVector = when (category) {
        SongCategory.ALL -> Icons.Filled.GraphicEq
        SongCategory.POP -> Icons.Filled.MusicNote
        SongCategory.CHILL -> Icons.Filled.Spa
        SongCategory.WORKOUT -> Icons.Filled.Bolt
        SongCategory.PARTY -> Icons.Filled.Celebration
        SongCategory.FOCUS -> Icons.Filled.CenterFocusStrong
    }

    val chipScale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "chipScale"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color.White else TextSecondary,
        animationSpec = tween(220),
        label = "chipIconTint"
    )
    val labelTint by animateColorAsState(
        targetValue = if (selected) SonaraCoral else TextSecondary,
        animationSpec = tween(220),
        label = "chipLabelTint"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = chipScale
                scaleY = chipScale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("category_chip_${category.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .size(62.dp)
                .shadow(
                    elevation = if (selected) 12.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = if (selected) SonaraCoral else Color(0x241E1B4B),
                    spotColor = if (selected) SonaraCoral else Color(0x241E1B4B)
                )
                .clip(CircleShape)
                .background(
                    if (selected) {
                        Brush.linearGradient(listOf(CoralGlow, SonaraCoral))
                    } else {
                        Brush.linearGradient(listOf(Color(0xEAFFFFFF), Color(0xCCEAE4FF)))
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (selected) Color.White else GlassBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.label,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelSmall,
            color = labelTint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun TrackGlassRow(
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleTint by animateColorAsState(
        targetValue = if (isCurrent) SonaraCoral else TextPrimary,
        animationSpec = tween(220),
        label = "rowTitleTint"
    )
    val likeTint by animateColorAsState(
        targetValue = if (song.isLiked) SonaraCoral else TextMuted,
        animationSpec = tween(220),
        label = "rowLikeTint"
    )
    val playBgTint by animateColorAsState(
        targetValue = if (isCurrent) SonaraCoral else Color(0x181E1B4B),
        animationSpec = tween(240),
        label = "rowPlayBgTint"
    )
    val playIconTint by animateColorAsState(
        targetValue = if (isCurrent) Color.White else TextPrimary,
        animationSpec = tween(240),
        label = "rowPlayIconTint"
    )

    FrostedGlassCard(
        shape = RoundedCornerShape(22.dp),
        glowColor = if (isCurrent) SonaraCoral else null,
        tintAlpha = if (isCurrent) 0.30f else 0.20f,
        onClick = onPlayClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_row_${song.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SongArtworkImage(
                artworkResId = song.artworkResId,
                artworkUri = song.artworkUri,
                contentDescription = "${song.title} cover",
                modifier = Modifier
                    .size(56.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp)),
                cornerRadius = 16.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isCurrent) {
                        EqualizerMiniBars(
                            isPlaying = isPlaying,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = titleTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${song.artist} • ${formatDurationMs(song.durationMs)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("track_like_${song.id}")
            ) {
                Icon(
                    imageVector = if (song.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (song.isLiked) "Unlike ${song.title}" else "Like ${song.title}",
                    tint = likeTint
                )
            }
            Surface(
                onClick = onPlayClick,
                shape = CircleShape,
                color = playBgTint,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("track_play_${song.id}")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCurrent && isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isCurrent && isPlaying) "Pause" else "Play",
                        tint = playIconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
