package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RacingCatalog
import com.example.model.Supercar
import com.example.model.SupercarCategory
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupercarsScreen(
    selectedCategory: SupercarCategory,
    inspectedSupercar: Supercar?,
    activeRaceCarId: String,
    onSelectCategory: (SupercarCategory) -> Unit,
    onInspectSupercar: (Supercar?) -> Unit,
    onSelectForRace: (Supercar) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cars = if (selectedCategory == SupercarCategory.ALL) {
        RacingCatalog.supercars
    } else {
        RacingCatalog.supercars.filter { it.category == selectedCategory }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        val columns = if (maxWidth > 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader(
                    eyebrow = "Paddock Lineup",
                    title = "Elite Supercars",
                    subtitle = "Six iconic engineering marvels tuned for triple-digit cornering and relentless top speed.",
                    accentColor = NeonRed,
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SupercarCategory.entries.forEach { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.label.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonRed,
                                selectedLabelColor = PureWhite,
                                containerColor = ElevatedCarbon,
                                labelColor = CoolSilver,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ElectricBlue.copy(alpha = 0.25f),
                                selectedBorderColor = NeonRed,
                            ),
                            modifier = Modifier.testTag("car_filter_${category.name.lowercase()}"),
                        )
                    }
                }
            }

            items(cars.chunked(columns)) { rowCars ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    rowCars.forEach { car ->
                        SupercarCard(
                            car = car,
                            isActive = car.id == activeRaceCarId,
                            onViewDetails = { onInspectSupercar(car) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (columns == 2 && rowCars.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (inspectedSupercar != null) {
        ModalBottomSheet(
            onDismissRequest = { onInspectSupercar(null) },
            containerColor = CarbonSurface,
            contentColor = PureWhite,
        ) {
            SupercarDetailSheet(
                car = inspectedSupercar,
                onClose = { onInspectSupercar(null) },
                onRaceCar = { onSelectForRace(inspectedSupercar) },
            )
        }
    }
}

@Composable
private fun SupercarCard(
    car: Supercar,
    isActive: Boolean,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassmorphicCard(
        modifier = modifier,
        accentColor = car.accentColor,
        onClick = onViewDetails,
        testTag = "supercar_card_${car.id}",
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(14.dp)),
        ) {
            Image(
                painter = painterResource(id = car.imageRes),
                contentDescription = "${car.brand} ${car.model}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.1f),
                                ObsidianVoid.copy(alpha = 0.85f),
                            ),
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, car.accentColor),
                ) {
                    Text(
                        text = car.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = car.accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                if (isActive) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ElectricBlue.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, ElectricBlue),
                    ) {
                        Text(
                            text = "SELECTED",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            ) {
                Text(
                    text = car.brand.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = car.accentColor,
                )
                Text(
                    text = car.model,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryPill(
                label = "Top Speed",
                value = "${car.topSpeedKmh} km/h",
                accentColor = car.accentColor,
                modifier = Modifier.weight(1f),
            )
            TelemetryPill(
                label = "Power",
                value = "${car.horsepower} HP",
                accentColor = ElectricBlue,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = car.accentColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = car.engine,
                style = MaterialTheme.typography.bodyMedium,
                color = CoolSilver,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        NeonOutlinedButton(
            text = "View Details",
            icon = Icons.Default.Speed,
            accentColor = car.accentColor,
            onClick = onViewDetails,
            modifier = Modifier.fillMaxWidth(),
            testTag = "view_details_${car.id}",
        )
    }
}

@Composable
private fun SupercarDetailSheet(
    car: Supercar,
    onClose: () -> Unit,
    onRaceCar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = car.brand.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = car.accentColor,
                )
                Text(
                    text = car.model,
                    style = MaterialTheme.typography.displaySmall,
                    color = PureWhite,
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("close_supercar_detail"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close details",
                    tint = CoolSilver,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Image(
            painter = painterResource(id = car.imageRes),
            contentDescription = "${car.brand} ${car.model} detail view",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(16.dp)),
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = car.tagline,
            style = MaterialTheme.typography.titleMedium,
            color = car.accentColor,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = car.description,
            style = MaterialTheme.typography.bodyLarge,
            color = CoolSilver,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryPill("Top Speed", "${car.topSpeedKmh} km/h", car.accentColor, Modifier.weight(1f))
            TelemetryPill("0-100 km/h", car.zeroToHundredSec, ElectricBlue, Modifier.weight(1f))
            TelemetryPill("Weight", "${car.weightKg} kg", PureWhite, Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryPill("Engine", car.engine, car.accentColor, Modifier.weight(1f))
            TelemetryPill("Drivetrain", car.drivetrain, ElectricBlue, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        NeonPrimaryButton(
            text = "Drive This Supercar",
            icon = Icons.Default.Flag,
            containerColor = NeonRed,
            onClick = onRaceCar,
            modifier = Modifier.fillMaxWidth(),
            testTag = "drive_supercar_button",
        )
    }
}
