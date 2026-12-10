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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.RacingCatalog
import com.example.model.GalleryCategory
import com.example.model.GalleryItem
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange

@Composable
fun GalleryScreen(
    selectedCategory: GalleryCategory,
    lightboxItem: GalleryItem?,
    onSelectCategory: (GalleryCategory) -> Unit,
    onOpenLightbox: (GalleryItem?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = if (selectedCategory == GalleryCategory.ALL) {
        RacingCatalog.galleryItems
    } else {
        RacingCatalog.galleryItems.filter { it.category == selectedCategory }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        val columns = if (maxWidth > 640.dp) 2 else 1

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader(
                    eyebrow = "Visual Showcase",
                    title = "Racing Gallery",
                    subtitle = "Supercar wallpapers, midnight drift sparks, and wheel-to-wheel track action.",
                    accentColor = RacingOrange,
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GalleryCategory.entries.forEach { category ->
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
                                selectedContainerColor = RacingOrange,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = ElevatedCarbon,
                                labelColor = CoolSilver,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = RacingOrange.copy(alpha = 0.25f),
                                selectedBorderColor = RacingOrange,
                            ),
                            modifier = Modifier.testTag("gallery_filter_${category.name.lowercase()}"),
                        )
                    }
                }
            }

            items(items.chunked(columns)) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    rowItems.forEach { item ->
                        GlassmorphicCard(
                            modifier = Modifier.weight(1f),
                            accentColor = item.accentColor,
                            onClick = { onOpenLightbox(item) },
                            testTag = "gallery_item_${item.id}",
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            ) {
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.title,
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
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ObsidianVoid.copy(alpha = 0.78f),
                                    border = BorderStroke(1.dp, item.accentColor),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp),
                                ) {
                                    Text(
                                        text = item.category.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = item.accentColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CoolSilver,
                                    )
                                }
                            }
                        }
                    }
                    if (columns == 2 && rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (lightboxItem != null) {
        Dialog(
            onDismissRequest = { onOpenLightbox(null) },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.96f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = lightboxItem.category.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = lightboxItem.accentColor,
                        )
                        IconButton(
                            onClick = { onOpenLightbox(null) },
                            modifier = Modifier.testTag("close_gallery_lightbox"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close gallery preview",
                                tint = PureWhite,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Image(
                        painter = painterResource(id = lightboxItem.imageRes),
                        contentDescription = lightboxItem.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                            .clip(RoundedCornerShape(18.dp)),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = lightboxItem.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lightboxItem.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CoolSilver,
                    )
                }
            }
        }
    }
}
