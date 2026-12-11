package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.model.SongCategory
import com.example.ui.MainDestination
import com.example.ui.SonaraViewModel
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NowPlayingScreen
import com.example.ui.screens.SonaraSplashScreen
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.SonaraCoral
import com.example.ui.theme.SonaraTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            SonaraTheme(darkTheme = false) {
                SonaraAppRoot()
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SonaraAppRoot(
    viewModel: SonaraViewModel = viewModel()
) {
    val splashDone by viewModel.splashDone.collectAsStateWithLifecycle()
    val hasAudioPermission by viewModel.hasAudioPermission.collectAsStateWithLifecycle()
    val isScanningDevice by viewModel.isScanningDevice.collectAsStateWithLifecycle()
    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val isNowPlayingOpen by viewModel.isNowPlayingOpen.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val dynamicPalette by viewModel.dynamicPalette.collectAsStateWithLifecycle()
    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle()
    val filteredSongs by viewModel.filteredSongs.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedLibraryTab by viewModel.selectedLibraryTab.collectAsStateWithLifecycle()
    val activeSoundPreset by viewModel.activeSoundPreset.collectAsStateWithLifecycle()

    var isListScrolling by remember { mutableStateOf(false) }
    var showMiniPlayer by remember { mutableStateOf(true) }
    var permissionPromptedOnce by remember { mutableStateOf(false) }

    LaunchedEffect(isListScrolling, isNowPlayingOpen) {
        if (isListScrolling && !isNowPlayingOpen) {
            showMiniPlayer = false
        } else {
            delay(220L)
            showMiniPlayer = true
        }
    }

    LaunchedEffect(currentDestination) {
        isListScrolling = false
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.onAudioPermissionResult(granted)
        }
    )

    LaunchedEffect(splashDone) {
        if (splashDone && !permissionPromptedOnce && !viewModel.checkAudioPermission()) {
            permissionPromptedOnce = true
            audioPermissionLauncher.launch(viewModel.requiredAudioPermission())
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let { viewModel.importLocalAudio(it) }
        }
    )

    BackHandler(enabled = splashDone && !isNowPlayingOpen && currentDestination != MainDestination.HOME) {
        viewModel.selectDestination(MainDestination.HOME)
    }

    val heroBoundsTransform = BoundsTransform { _, _ ->
        spring(
            dampingRatio = 0.86f,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    SharedTransitionLayout {
        AnimatedContent(
            targetState = splashDone,
            transitionSpec = {
                (fadeIn(tween(450, easing = FastOutSlowInEasing)) +
                    slideInVertically(
                        animationSpec = tween(450, easing = FastOutSlowInEasing)
                    ) { it / 18 }) togetherWith
                    fadeOut(tween(300, easing = FastOutSlowInEasing))
            },
            label = "splashToMain"
        ) { ready ->
            val outerScope = this
            if (!ready) {
                SonaraSplashScreen(
                    onPlayChime = { viewModel.playStartupChimeOnce() },
                    onFinished = { viewModel.finishSplash() },
                    logoHeroModifier = Modifier.sharedElement(
                        state = rememberSharedContentState(key = "sonara_brand_emblem"),
                        animatedVisibilityScope = outerScope,
                        boundsTransform = heroBoundsTransform
                    )
                )
            } else {
                val logoModifier = Modifier.sharedElement(
                    state = rememberSharedContentState(key = "sonara_brand_emblem"),
                    animatedVisibilityScope = outerScope,
                    boundsTransform = heroBoundsTransform
                )

                Box(modifier = Modifier.fillMaxSize()) {
                    AtmosphericBackdrop(
                        palette = dynamicPalette,
                        tickerFlow = viewModel.playbackTicker
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isExpandedWidth = maxWidth >= 840.dp
                        val hasMiniPlayer = playbackState.currentSong != null
                        val bottomListPadding = if (isExpandedWidth) {
                            if (hasMiniPlayer) 108.dp else 24.dp
                        } else {
                            if (hasMiniPlayer) 174.dp else 96.dp
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            if (isExpandedWidth) {
                                NavigationRail(
                                    containerColor = Color(0xCCF5F3FF),
                                    contentColor = TextPrimary,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .navigationBarsPadding()
                                ) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    NavigationRailItem(
                                        selected = currentDestination == MainDestination.HOME,
                                        onClick = { viewModel.selectDestination(MainDestination.HOME) },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentDestination == MainDestination.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                                contentDescription = stringResource(R.string.nav_home)
                                            )
                                        },
                                        label = { Text(stringResource(R.string.nav_home)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = SonaraCoral,
                                            selectedTextColor = SonaraCoral,
                                            indicatorColor = Color(0x28FF6D38),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    NavigationRailItem(
                                        selected = currentDestination == MainDestination.LIBRARY,
                                        onClick = { viewModel.selectDestination(MainDestination.LIBRARY) },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentDestination == MainDestination.LIBRARY) Icons.Filled.LibraryMusic else Icons.Outlined.LibraryMusic,
                                                contentDescription = stringResource(R.string.nav_library)
                                            )
                                        },
                                        label = { Text(stringResource(R.string.nav_library)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = SonaraCoral,
                                            selectedTextColor = SonaraCoral,
                                            indicatorColor = Color(0x28FF6D38),
                                            unselectedIconColor = TextSecondary,
                                            unselectedTextColor = TextSecondary
                                        )
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                val displayedHomeSongs = if (searchQuery.isBlank() && selectedCategory == SongCategory.ALL) {
                                    (recentlyPlayed + allSongs).distinctBy { it.id }
                                } else {
                                    filteredSongs
                                }

                                AnimatedContent(
                                    targetState = currentDestination,
                                    transitionSpec = {
                                        val direction = if (targetState == MainDestination.LIBRARY) {
                                            AnimatedContentTransitionScope.SlideDirection.Left
                                        } else {
                                            AnimatedContentTransitionScope.SlideDirection.Right
                                        }
                                        (slideIntoContainer(
                                            towards = direction,
                                            animationSpec = tween(320, easing = FastOutSlowInEasing),
                                            initialOffset = { it / 6 }
                                        ) + fadeIn(tween(260))) togetherWith
                                            (slideOutOfContainer(
                                                towards = direction,
                                                animationSpec = tween(260, easing = FastOutSlowInEasing),
                                                targetOffset = { it / 6 }
                                            ) + fadeOut(tween(200)))
                                    },
                                    label = "destinationTransition"
                                ) { dest ->
                                    when (dest) {
                                        MainDestination.HOME -> HomeScreen(
                                            greeting = viewModel.greetingForTimeOfDay(),
                                            searchQuery = searchQuery,
                                            selectedCategory = selectedCategory,
                                            featuredSongs = allSongs,
                                            songsToDisplay = displayedHomeSongs,
                                            currentPlayingSongId = playbackState.currentSong?.id,
                                            isPlaying = playbackState.isPlaying,
                                            hasAudioPermission = hasAudioPermission,
                                            isScanningDevice = isScanningDevice,
                                            bottomContentPadding = bottomListPadding,
                                            onSearchQueryChange = viewModel::updateSearchQuery,
                                            onSelectCategory = viewModel::selectCategory,
                                            onPlaySong = viewModel::playSong,
                                            onTogglePlayPause = viewModel::togglePlayPause,
                                            onToggleLike = viewModel::toggleLike,
                                            onImportAudioClick = {
                                                audioPickerLauncher.launch(arrayOf("audio/*"))
                                            },
                                            onRequestAudioPermission = {
                                                audioPermissionLauncher.launch(viewModel.requiredAudioPermission())
                                            },
                                            onRescanDeviceMusic = viewModel::rescanDeviceMusic,
                                            onScrollingChanged = { scrolling -> isListScrolling = scrolling },
                                            logoHeroModifier = logoModifier
                                        )

                                        MainDestination.LIBRARY -> LibraryScreen(
                                            selectedTab = selectedLibraryTab,
                                            playlists = playlists,
                                            songs = allSongs,
                                            albums = albums,
                                            artists = artists,
                                            currentPlayingSongId = playbackState.currentSong?.id,
                                            isPlaying = playbackState.isPlaying,
                                            hasAudioPermission = hasAudioPermission,
                                            isScanningDevice = isScanningDevice,
                                            bottomContentPadding = bottomListPadding,
                                            onSelectTab = viewModel::selectLibraryTab,
                                            onPlaySong = viewModel::playSong,
                                            onPlayPlaylist = viewModel::playPlaylist,
                                            onToggleLike = viewModel::toggleLike,
                                            onCreatePlaylist = viewModel::createPlaylist,
                                            onDeletePlaylist = viewModel::deletePlaylist,
                                            onImportAudioClick = {
                                                audioPickerLauncher.launch(arrayOf("audio/*"))
                                            },
                                            onRequestAudioPermission = {
                                                audioPermissionLauncher.launch(viewModel.requiredAudioPermission())
                                            },
                                            onRescanDeviceMusic = viewModel::rescanDeviceMusic,
                                            onScrollingChanged = { scrolling -> isListScrolling = scrolling }
                                        )
                                    }
                                }
                            }
                        }

                        // Docked Mini Player (auto-hides smoothly while scrolling) + Fixed Bottom Navigation
                        AnimatedContent(
                            targetState = isNowPlayingOpen,
                            transitionSpec = {
                                if (targetState) {
                                    (slideInVertically(
                                        animationSpec = spring(
                                            dampingRatio = 0.88f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) { it / 3 } + fadeIn(tween(240))) togetherWith
                                        fadeOut(tween(180))
                                } else {
                                    fadeIn(tween(220)) togetherWith
                                        (slideOutVertically(
                                            animationSpec = spring(
                                                dampingRatio = 0.9f,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ) { it / 3 } + fadeOut(tween(220)))
                                }
                            },
                            label = "miniToNowPlaying"
                        ) { expanded ->
                            val innerVisibilityScope = this
                            if (!expanded) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .padding(
                                            start = if (isExpandedWidth) 96.dp else 16.dp,
                                            end = 16.dp,
                                            bottom = 10.dp
                                        )
                                ) {
                                    val currentSong = playbackState.currentSong
                                    AnimatedVisibility(
                                        visible = currentSong != null && showMiniPlayer,
                                        enter = slideInVertically(
                                            animationSpec = spring(
                                                dampingRatio = 0.84f,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ) { it / 2 } + fadeIn(tween(240)) + scaleIn(initialScale = 0.95f),
                                        exit = slideOutVertically(
                                            animationSpec = tween(200, easing = FastOutSlowInEasing)
                                        ) { it / 2 } + fadeOut(tween(180)) + scaleOut(targetScale = 0.95f),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = if (isExpandedWidth) 0.dp else 76.dp)
                                    ) {
                                        if (currentSong != null) {
                                            MiniPlayerBar(
                                                song = currentSong,
                                                isPlaying = playbackState.isPlaying,
                                                tickerFlow = viewModel.playbackTicker,
                                                palette = dynamicPalette,
                                                onTogglePlay = viewModel::togglePlayPause,
                                                onToggleLike = { viewModel.toggleLike(currentSong) },
                                                onOpenNowPlaying = {
                                                    isListScrolling = false
                                                    viewModel.openNowPlaying()
                                                },
                                                artworkModifier = Modifier.sharedElement(
                                                    state = rememberSharedContentState(
                                                        key = "now_playing_artwork_${currentSong.id}"
                                                    ),
                                                    animatedVisibilityScope = innerVisibilityScope,
                                                    boundsTransform = heroBoundsTransform
                                                )
                                            )
                                        }
                                    }

                                    if (!isExpandedWidth) {
                                        SonaraBottomNavBar(
                                            currentDestination = currentDestination,
                                            onSelectDestination = viewModel::selectDestination,
                                            modifier = Modifier.align(Alignment.BottomCenter)
                                        )
                                    }
                                }
                            } else {
                                val currentSong = playbackState.currentSong
                                val heroArtModifier = if (currentSong != null) {
                                    Modifier.sharedElement(
                                        state = rememberSharedContentState(
                                            key = "now_playing_artwork_${currentSong.id}"
                                        ),
                                        animatedVisibilityScope = innerVisibilityScope,
                                        boundsTransform = heroBoundsTransform
                                    )
                                } else Modifier

                                NowPlayingScreen(
                                    playbackState = playbackState,
                                    tickerFlow = viewModel.playbackTicker,
                                    palette = dynamicPalette,
                                    playlists = playlists,
                                    activeSoundPreset = activeSoundPreset,
                                    onSelectSoundPreset = viewModel::selectSoundPreset,
                                    onClose = viewModel::closeNowPlaying,
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onNext = viewModel::nextTrack,
                                    onPrevious = viewModel::previousTrack,
                                    onSeek = viewModel::seekToFraction,
                                    onToggleShuffle = viewModel::toggleShuffle,
                                    onCycleRepeat = viewModel::cycleRepeatMode,
                                    onToggleLike = viewModel::toggleLike,
                                    onPlaySong = viewModel::playSong,
                                    onAddSongToPlaylist = viewModel::addSongToPlaylist,
                                    artworkHeroModifier = heroArtModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SonaraBottomNavBar(
    currentDestination: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = DeepIndigo.copy(alpha = 0.16f),
                spotColor = DeepIndigo.copy(alpha = 0.18f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xF0FFFFFF), Color(0xE0F3F0FF))
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White, Color(0x99FFFFFF))
                ),
                shape = RoundedCornerShape(26.dp)
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavPillItem(
            selected = currentDestination == MainDestination.HOME,
            label = stringResource(R.string.nav_home),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            onClick = { onSelectDestination(MainDestination.HOME) },
            modifier = Modifier
                .weight(1f)
                .testTag("nav_home_button")
        )
        BottomNavPillItem(
            selected = currentDestination == MainDestination.LIBRARY,
            label = stringResource(R.string.nav_library),
            selectedIcon = Icons.Filled.LibraryMusic,
            unselectedIcon = Icons.Outlined.LibraryMusic,
            onClick = { onSelectDestination(MainDestination.LIBRARY) },
            modifier = Modifier
                .weight(1f)
                .testTag("nav_library_button")
        )
    }
}

@Composable
private fun BottomNavPillItem(
    selected: Boolean,
    label: String,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconTint by animateColorAsState(
        targetValue = if (selected) SonaraCoral else TextSecondary,
        animationSpec = tween(240),
        label = "navIconTint"
    )
    val labelTint by animateColorAsState(
        targetValue = if (selected) SonaraCoral else TextSecondary,
        animationSpec = tween(240),
        label = "navLabelTint"
    )
    val pillScale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "navPillScale"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = pillScale
                scaleY = pillScale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(Color(0x28FF6D38), Color(0x1E7C5CFF)))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = labelTint
            )
        }
    }
}
