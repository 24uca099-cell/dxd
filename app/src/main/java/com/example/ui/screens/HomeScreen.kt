package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.RacingCatalog
import com.example.model.CarCustomization
import com.example.model.RacingSection
import com.example.ui.components.CustomSupercarCanvas
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldApex
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    customization: CarCustomization,
    onStartRacing: () -> Unit,
    onExploreCars: () -> Unit,
    onNavigateSection: (RacingSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val parallaxOffset = (scrollState.value * 0.35f)

    val infiniteTransition = rememberInfiniteTransition(label = "hero_speed_lines")
    val streakShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "streak_shift",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(ObsidianVoid),
    ) {
        // FULL-BLEED CINEMATIC HERO BANNER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_supercar_1796881886926),
                contentDescription = "Futuristic Formula 1 hypercar racing at night",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = parallaxOffset.coerceAtMost(140f)
                        scaleX = 1.08f
                        scaleY = 1.08f
                    },
            )

            // Animated Neon Speed Streaks, Volumetric Spotlights & HUD Grid
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Volumetric top spotlight glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricBlue.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.14f),
                        radius = size.width * 0.55f,
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.14f),
                    radius = size.width * 0.55f,
                )

                val laneCount = 7
                for (i in 0 until laneCount) {
                    val y = size.height * (0.24f + i * 0.10f)
                    val xStart = ((streakShift + i * 0.16f) % 1f) * size.width * 1.35f - size.width * 0.35f
                    val color = when (i % 3) {
                        0 -> NeonRed
                        1 -> ElectricBlue
                        else -> RacingOrange
                    }
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, color.copy(alpha = 0.72f), Color.Transparent),
                            startX = xStart,
                            endX = xStart + 200.dp.toPx(),
                        ),
                        start = Offset(xStart, y),
                        end = Offset(xStart + 200.dp.toPx(), y),
                        strokeWidth = 2.5.dp.toPx(),
                    )
                }
            }

            // Atmospheric dark vignette gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.45f),
                                ObsidianVoid.copy(alpha = 0.35f),
                                ObsidianVoid.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NeonRed.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonRed),
                ) {
                    Text(
                        text = "APEX CHAMPIONSHIP SERIES // 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SPEED\nBEYOND LIMITS",
                    style = MaterialTheme.typography.displayLarge,
                    color = PureWhite,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Experience 440 km/h hypercar engineering, neon-drenched night circuits, and real-time garage telemetry built for purists.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CoolSilver,
                )

                Spacer(modifier = Modifier.height(20.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NeonPrimaryButton(
                        text = "Start Racing",
                        icon = Icons.Default.Flag,
                        onClick = onStartRacing,
                        testTag = "hero_start_racing_button",
                    )
                    NeonOutlinedButton(
                        text = "Explore Cars",
                        icon = Icons.Default.DirectionsCar,
                        onClick = onExploreCars,
                        testTag = "hero_explore_cars_button",
                    )
                }
            }
        }

        // ANIMATED SPORTS CAR GARAGE PREVIEW STRIP
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
            SectionHeader(
                eyebrow = "Live Garage Telemetry",
                title = "Your Active Machine",
                subtitle = "Customized live with ${customization.paint.name} finish & ${customization.spoiler.label}.",
                accentColor = ElectricBlue,
            )

            Spacer(modifier = Modifier.height(14.dp))

            GlassmorphicCard(
                accentColor = customization.neon.color.takeIf { it != Color.Transparent } ?: ElectricBlue,
                onClick = { onNavigateSection(RacingSection.CUSTOMIZATION) },
                testTag = "home_customizer_preview_card",
            ) {
                CustomSupercarCanvas(
                    customization = customization,
                    animateWheels = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = customization.paint.name.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                        )
                        Text(
                            text = "${customization.wheelStyle.label} • ${customization.neon.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolSilver,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "TUNE",
                            style = MaterialTheme.typography.labelLarge,
                            color = ElectricBlue,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Car Customizer",
                            tint = ElectricBlue,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // TELEMETRY HIGHLIGHTS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryPill(
                    label = "Peak V-Max",
                    value = "440 km/h",
                    accentColor = NeonRed,
                    modifier = Modifier.weight(1f),
                )
                TelemetryPill(
                    label = "Pro Circuits",
                    value = "${RacingCatalog.tracks.size} Tracks",
                    accentColor = ElectricBlue,
                    modifier = Modifier.weight(1f),
                )
                TelemetryPill(
                    label = "Hypercars",
                    value = "${RacingCatalog.supercars.size} Models",
                    accentColor = RacingOrange,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            SectionHeader(
                eyebrow = "Command Deck",
                title = "Explore Every Arena",
                accentColor = RacingOrange,
            )

            Spacer(modifier = Modifier.height(14.dp))

            val quickCards = listOf(
                Triple(RacingSection.TRACKS, "5 Iconic Circuits", Icons.Default.Speed to NeonRed),
                Triple(RacingSection.CUSTOMIZATION, "3D Car Customizer", Icons.Default.Build to ElectricBlue),
                Triple(RacingSection.LEADERBOARD, "Global Rankings", Icons.Default.EmojiEvents to RacingOrange),
                Triple(RacingSection.GALLERY, "4K Racing Gallery", Icons.Default.DirectionsCar to EmeraldApex),
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                quickCards.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEach { (section, desc, iconPair) ->
                            GlassmorphicCard(
                                modifier = Modifier.weight(1f),
                                accentColor = iconPair.second,
                                onClick = { onNavigateSection(section) },
                                testTag = "home_quick_${section.name.lowercase()}",
                            ) {
                                Icon(
                                    imageVector = iconPair.first,
                                    contentDescription = section.label,
                                    tint = iconPair.second,
                                    modifier = Modifier.size(28.dp),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = section.label.uppercase(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoolSilver,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
