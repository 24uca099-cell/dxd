package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LeaderboardEntry
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldApex
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange
import kotlinx.coroutines.delay

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    lastRaceScoreEarned: Int?,
    onClearScoreBanner: () -> Unit,
    onJumpToRace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var revealRows by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(80L)
        revealRows = true
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                eyebrow = "Global Championship Standings",
                title = "Leaderboard",
                subtitle = "Top apex racers ranked by cumulative circuit points and qualifying pace.",
                accentColor = ChampionshipGold,
            )
        }

        if (lastRaceScoreEarned != null) {
            item {
                GlassmorphicCard(
                    accentColor = EmeraldApex,
                    onClick = onClearScoreBanner,
                    testTag = "leaderboard_recent_score_banner",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NEW RACE POINTS RECORDED!",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldApex,
                            )
                            Text(
                                text = "+$lastRaceScoreEarned pts added to your driver standing.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite,
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Trophy earned",
                            tint = EmeraldApex,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }

        // PODIUM SPOTLIGHT TOP 3
        item {
            val podium = entries.take(3)
            if (podium.size == 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    PodiumCard(podium[1], ChampionshipSilverColor(), 116.dp, Modifier.weight(1f))
                    PodiumCard(podium[0], ChampionshipGold, 138.dp, Modifier.weight(1.1f))
                    PodiumCard(podium[2], RacingOrange, 108.dp, Modifier.weight(1f))
                }
            }
        }

        itemsIndexed(entries, key = { _, e -> "${e.rank}_${e.driverName}" }) { index, entry ->
            AnimatedVisibility(
                visible = revealRows,
                enter = fadeIn(tween(260, delayMillis = index * 55)) +
                    slideInVertically(tween(260, delayMillis = index * 55)) { it / 3 },
            ) {
                val rankColor = when (entry.rank) {
                    1 -> ChampionshipGold
                    2 -> ElectricBlue
                    3 -> RacingOrange
                    else -> if (entry.isUser) EmeraldApex else CoolSilver
                }

                GlassmorphicCard(
                    accentColor = if (entry.isUser) EmeraldApex else rankColor,
                    testTag = "leaderboard_row_${entry.rank}",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(rankColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "#${entry.rank}",
                                style = MaterialTheme.typography.titleMedium,
                                color = rankColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = entry.driverName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (entry.isUser) EmeraldApex else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ElevatedCarbon,
                                    border = BorderStroke(1.dp, rankColor.copy(alpha = 0.4f)),
                                ) {
                                    Text(
                                        text = entry.teamTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = rankColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${entry.carName} • ${entry.trackName}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoolSilver,
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${entry.points} PTS",
                                style = MaterialTheme.typography.titleMedium,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "LAP ${entry.bestLap}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolSilver,
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            NeonPrimaryButton(
                text = "Race to Climb Ranks",
                icon = Icons.Default.Flag,
                containerColor = NeonRed,
                onClick = onJumpToRace,
                modifier = Modifier.fillMaxWidth(),
                testTag = "leaderboard_race_now_button",
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ChampionshipSilverColor(): Color = CoolSilver

@Composable
private fun PodiumCard(
    entry: LeaderboardEntry,
    accent: Color,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.height(height),
        shape = RoundedCornerShape(16.dp),
        color = ElevatedCarbon,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(accent.copy(alpha = 0.2f), ObsidianVoid),
                    ),
                )
                .padding(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "P${entry.rank}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                )
                Text(
                    text = entry.driverName,
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                    maxLines = 1,
                )
                Text(
                    text = "${entry.points} PTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlue,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
