package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RacingCatalog
import com.example.model.CarCustomization
import com.example.model.NeonOption
import com.example.model.PaintFinish
import com.example.model.SpoilerStyle
import com.example.model.Supercar
import com.example.model.WheelStyle
import com.example.ui.components.CustomSupercarCanvas
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizationScreen(
    activeCar: Supercar,
    customization: CarCustomization,
    onSelectPaint: (PaintFinish) -> Unit,
    onSelectWheels: (WheelStyle) -> Unit,
    onSelectNeon: (NeonOption) -> Unit,
    onSelectSpoiler: (SpoilerStyle) -> Unit,
    onLaunchRaceWithBuild: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tunedTopSpeed = activeCar.topSpeedKmh + customization.spoiler.downforceBonus * 2
    val gripRating = 86 + customization.wheelStyle.gripBonus
    val downforceRating = 80 + customization.spoiler.downforceBonus * 2

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        SectionHeader(
            eyebrow = "Aero & Paint Studio",
            title = "Car Customization",
            subtitle = "Live-tune your ${activeCar.brand} ${activeCar.model} before hitting the grid.",
            accentColor = ElectricBlue,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // LIVE PREVIEW STAGE
        GlassmorphicCard(
            accentColor = customization.neon.color.takeIf { it != Color.Transparent } ?: ElectricBlue,
            testTag = "customizer_live_preview",
        ) {
            CustomSupercarCanvas(
                customization = customization,
                animateWheels = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TelemetryPill("V-Max", "$tunedTopSpeed km/h", NeonRed, Modifier.weight(1f))
                TelemetryPill("Grip", "$gripRating / 100", ElectricBlue, Modifier.weight(1f))
                TelemetryPill("Aero", "$downforceRating / 100", RacingOrange, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 1. PAINT COLOR SELECTION
        Text(
            text = "1. METALLIC PAINT FINISH",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RacingCatalog.paintFinishes.forEach { paint ->
                val selected = paint.name == customization.paint.name
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(paint.primary)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) PureWhite else GlassBorder,
                            shape = CircleShape,
                        )
                        .clickable { onSelectPaint(paint) }
                        .testTag("paint_swatch_${paint.name.lowercase().replace(" ", "_")}"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "${paint.name} selected",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Active Finish: ${customization.paint.name}",
            style = MaterialTheme.typography.bodyMedium,
            color = CoolSilver,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 2. WHEEL STYLE OPTIONS
        Text(
            text = "2. FORGED WHEEL STYLE",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WheelStyle.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { wheel ->
                        val selected = wheel == customization.wheelStyle
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectWheels(wheel) }
                                .testTag("wheel_option_${wheel.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) ElectricBlue.copy(alpha = 0.16f) else ElevatedCarbon,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) ElectricBlue else GlassBorder,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = wheel.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) ElectricBlue else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "+${wheel.gripBonus} Corner Grip",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoolSilver,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. NEON UNDERGLOW LIGHTING
        Text(
            text = "3. NEON UNDERGLOW LIGHTING",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NeonOption.entries.forEach { neon ->
                val selected = neon == customization.neon
                val borderTint = if (neon == NeonOption.NONE) CoolSilver else neon.color
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelectNeon(neon) }
                        .testTag("neon_option_${neon.name.lowercase()}"),
                    shape = RoundedCornerShape(50),
                    color = if (selected) borderTint.copy(alpha = 0.22f) else ElevatedCarbon,
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderTint.copy(alpha = if (selected) 1f else 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (neon == NeonOption.NONE) CoolSilver.copy(alpha = 0.35f) else neon.color),
                        )
                        Text(
                            text = neon.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureWhite else CoolSilver,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. SPOILER SELECTION
        Text(
            text = "4. REAR AERO SPOILER",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SpoilerStyle.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { spoiler ->
                        val selected = spoiler == customization.spoiler
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectSpoiler(spoiler) }
                                .testTag("spoiler_option_${spoiler.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) NeonRed.copy(alpha = 0.16f) else ElevatedCarbon,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) NeonRed else GlassBorder,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = spoiler.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) NeonRed else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "+${spoiler.downforceBonus} Aero Downforce",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoolSilver,
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        NeonPrimaryButton(
            text = "Race This Build",
            icon = Icons.Default.Flag,
            containerColor = NeonRed,
            onClick = onLaunchRaceWithBuild,
            modifier = Modifier.fillMaxWidth(),
            testTag = "launch_race_with_custom_build",
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}
