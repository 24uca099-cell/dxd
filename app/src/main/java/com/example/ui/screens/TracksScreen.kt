package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.data.RacingCatalog
import com.example.model.RacingTrack
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.components.TrackCircuitCanvas
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite

@Composable
fun TracksScreen(
    selectedTrackId: String,
    onSelectAndRaceTrack: (RacingTrack) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            SectionHeader(
                eyebrow = "World Championship Circuits",
                title = "Racing Tracks",
                subtitle = "Master precision street chicanes, high-speed sweeping curves, and midnight canyon runs.",
                accentColor = ElectricBlue,
            )
        }

        items(RacingCatalog.tracks, key = { it.id }) { track ->
            val isSelected = track.id == selectedTrackId
            GlassmorphicCard(
                accentColor = track.accentColor,
                onClick = { onSelectAndRaceTrack(track) },
                testTag = "track_card_${track.id}",
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp)),
                ) {
                    Image(
                        painter = painterResource(id = track.imageRes),
                        contentDescription = "${track.name} racing circuit",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.88f),
                                        ObsidianVoid.copy(alpha = 0.45f),
                                        ObsidianVoid.copy(alpha = 0.78f),
                                    ),
                                ),
                            ),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianVoid.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, track.accentColor),
                            ) {
                                Text(
                                    text = track.country.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = track.accentColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = track.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = track.difficulty,
                                style = MaterialTheme.typography.labelLarge,
                                color = CoolSilver,
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        TrackCircuitCanvas(
                            points = track.layoutPoints,
                            accentColor = track.accentColor,
                            modifier = Modifier
                                .width(120.dp)
                                .height(120.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = track.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSilver,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TelemetryPill("Length", track.lengthKm, track.accentColor, Modifier.weight(1f))
                    TelemetryPill("Corners", "${track.turns} Turns", ElectricBlue, Modifier.weight(1f))
                    TelemetryPill("Lap Record", track.lapRecord, PureWhite, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(14.dp))

                NeonPrimaryButton(
                    text = if (isSelected) "Race Active Track" else "Race This Track",
                    icon = Icons.Default.Flag,
                    containerColor = track.accentColor,
                    onClick = { onSelectAndRaceTrack(track) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "race_track_${track.id}",
                )
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}
