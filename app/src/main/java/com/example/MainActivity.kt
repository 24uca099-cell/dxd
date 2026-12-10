package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.RacingSection
import com.example.ui.components.RacingLoadingScreen
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.CustomizationScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.RacingGameScreen
import com.example.ui.screens.SupercarsScreen
import com.example.ui.screens.TracksScreen
import com.example.ui.theme.CarRacingTheme
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.viewmodel.CarRacingUiState
import com.example.viewmodel.RacingViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CarRacingTheme {
                CarRacingApp()
            }
        }
    }
}

@Composable
fun CarRacingApp(
    viewModel: RacingViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = uiState.isLoadingSplash,
        animationSpec = tween(450),
        label = "splash_crossfade",
    ) { loading ->
        if (loading) {
            RacingLoadingScreen(progress = uiState.loadingProgress)
        } else {
            CarRacingShell(uiState = uiState, viewModel = viewModel)
        }
    }
}

@Composable
private fun CarRacingShell(
    uiState: CarRacingUiState,
    viewModel: RacingViewModel,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (uiState.currentSection != RacingSection.HOME) {
        BackHandler {
            viewModel.navigateTo(RacingSection.HOME)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = CarbonSurface,
                drawerContentColor = PureWhite,
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "CAR RACING",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Text(
                        text = "SPEED BEYOND LIMITS",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonRed,
                    )
                }
                RacingSection.entries.forEach { section ->
                    val selected = section == uiState.currentSection
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = section.label.uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        selected = selected,
                        onClick = {
                            viewModel.navigateTo(section)
                            scope.launch { drawerState.close() }
                        },
                        icon = {
                            Icon(
                                imageVector = sectionIcon(section),
                                contentDescription = section.label,
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = NeonRed.copy(alpha = 0.22f),
                            selectedIconColor = NeonRed,
                            selectedTextColor = PureWhite,
                            unselectedIconColor = CoolSilver,
                            unselectedTextColor = CoolSilver,
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_nav_${section.name.lowercase()}"),
                    )
                }
            }
        },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid),
        ) {
            val isExpanded = maxWidth >= 720.dp
            val primaryBottomSections = listOf(
                RacingSection.HOME,
                RacingSection.SUPERCARS,
                RacingSection.RACING,
                RacingSection.TRACKS,
                RacingSection.CUSTOMIZATION,
            )

            Scaffold(
                containerColor = ObsidianVoid,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopRacingHeader(
                        currentSection = uiState.currentSection,
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onSelectSection = viewModel::navigateTo,
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = CarbonSurface,
                            contentColor = PureWhite,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            primaryBottomSections.forEach { section ->
                                val selected = section == uiState.currentSection
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(section) },
                                    icon = {
                                        Icon(
                                            imageVector = sectionIcon(section),
                                            contentDescription = section.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = section.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NeonRed,
                                        selectedTextColor = PureWhite,
                                        indicatorColor = NeonRed.copy(alpha = 0.18f),
                                        unselectedIconColor = CoolSilver,
                                        unselectedTextColor = CoolSilver,
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${section.name.lowercase()}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = CarbonSurface,
                            contentColor = PureWhite,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            primaryBottomSections.forEach { section ->
                                val selected = section == uiState.currentSection
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(section) },
                                    icon = {
                                        Icon(
                                            imageVector = sectionIcon(section),
                                            contentDescription = section.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = section.label,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NeonRed,
                                        selectedTextColor = PureWhite,
                                        indicatorColor = NeonRed.copy(alpha = 0.18f),
                                        unselectedIconColor = CoolSilver,
                                        unselectedTextColor = CoolSilver,
                                    ),
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = uiState.currentSection,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                        },
                        modifier = Modifier.weight(1f),
                        label = "section_transition",
                    ) { section ->
                        when (section) {
                            RacingSection.HOME -> HomeScreen(
                                customization = uiState.customization,
                                onStartRacing = { viewModel.navigateTo(RacingSection.RACING) },
                                onExploreCars = { viewModel.navigateTo(RacingSection.SUPERCARS) },
                                onNavigateSection = viewModel::navigateTo,
                            )

                            RacingSection.SUPERCARS -> SupercarsScreen(
                                selectedCategory = uiState.selectedCarCategory,
                                inspectedSupercar = uiState.inspectedSupercar,
                                activeRaceCarId = uiState.activeRaceCar.id,
                                onSelectCategory = viewModel::selectCarCategory,
                                onInspectSupercar = viewModel::inspectSupercar,
                                onSelectForRace = { car ->
                                    viewModel.selectActiveRaceCar(car)
                                    viewModel.navigateTo(RacingSection.RACING)
                                },
                            )

                            RacingSection.RACING -> RacingGameScreen(
                                activeCar = uiState.activeRaceCar,
                                selectedTrack = uiState.selectedTrack,
                                customization = uiState.customization,
                                onSelectTrack = viewModel::selectTrack,
                                onRaceFinished = viewModel::recordRaceScore,
                                onOpenLeaderboard = { viewModel.navigateTo(RacingSection.LEADERBOARD) },
                            )

                            RacingSection.TRACKS -> TracksScreen(
                                selectedTrackId = uiState.selectedTrack.id,
                                onSelectAndRaceTrack = { track ->
                                    viewModel.selectTrack(track)
                                    viewModel.navigateTo(RacingSection.RACING)
                                },
                            )

                            RacingSection.CUSTOMIZATION -> CustomizationScreen(
                                activeCar = uiState.activeRaceCar,
                                customization = uiState.customization,
                                onSelectPaint = viewModel::updatePaint,
                                onSelectWheels = viewModel::updateWheelStyle,
                                onSelectNeon = viewModel::updateNeon,
                                onSelectSpoiler = viewModel::updateSpoiler,
                                onLaunchRaceWithBuild = { viewModel.navigateTo(RacingSection.RACING) },
                            )

                            RacingSection.LEADERBOARD -> LeaderboardScreen(
                                entries = uiState.leaderboard,
                                lastRaceScoreEarned = uiState.lastRaceScoreEarned,
                                onClearScoreBanner = viewModel::clearRaceScoreBanner,
                                onJumpToRace = { viewModel.navigateTo(RacingSection.RACING) },
                            )

                            RacingSection.GALLERY -> GalleryScreen(
                                selectedCategory = uiState.selectedGalleryCategory,
                                lightboxItem = uiState.lightboxItem,
                                onSelectCategory = viewModel::selectGalleryCategory,
                                onOpenLightbox = viewModel::openLightbox,
                            )

                            RacingSection.ABOUT -> AboutScreen(
                                onOpenContact = { viewModel.navigateTo(RacingSection.CONTACT) },
                            )

                            RacingSection.CONTACT -> ContactScreen(
                                formState = uiState.contactForm,
                                onNameChange = viewModel::updateContactName,
                                onEmailChange = viewModel::updateContactEmail,
                                onMessageChange = viewModel::updateContactMessage,
                                onSubmit = viewModel::submitContactForm,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopRacingHeader(
    currentSection: RacingSection,
    onOpenMenu: () -> Unit,
    onSelectSection: (RacingSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CarbonSurface, ObsidianVoid.copy(alpha = 0.96f)),
                ),
            )
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("top_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Open navigation menu",
                        tint = PureWhite,
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "CAR RACING",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "SPEED BEYOND LIMITS",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonRed,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = ElevatedCarbon,
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectSection(RacingSection.LEADERBOARD) }
                    .testTag("header_leaderboard_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Leaderboard",
                        tint = ElectricBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "RANKS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                    )
                }
            }
        }

        // Scrollable Website-Style Navigation Bar across all sections
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RacingSection.entries.forEach { section ->
                val selected = section == currentSection
                Surface(
                    onClick = { onSelectSection(section) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) NeonRed else Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) NeonRed else GlassBorder,
                    ),
                    modifier = Modifier.testTag("top_nav_${section.name.lowercase()}"),
                ) {
                    Text(
                        text = section.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) PureWhite else CoolSilver,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}

private fun sectionIcon(section: RacingSection): ImageVector = when (section) {
    RacingSection.HOME -> Icons.Default.Home
    RacingSection.SUPERCARS -> Icons.Default.DirectionsCar
    RacingSection.RACING -> Icons.Default.Flag
    RacingSection.TRACKS -> Icons.Default.Route
    RacingSection.CUSTOMIZATION -> Icons.Default.Build
    RacingSection.LEADERBOARD -> Icons.Default.EmojiEvents
    RacingSection.GALLERY -> Icons.Default.PhotoLibrary
    RacingSection.ABOUT -> Icons.Default.Info
    RacingSection.CONTACT -> Icons.Default.Mail
}
