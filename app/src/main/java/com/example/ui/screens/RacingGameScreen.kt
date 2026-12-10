package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RacingCatalog
import com.example.model.CarCustomization
import com.example.model.NeonOption
import com.example.model.RacingTrack
import com.example.model.SpoilerStyle
import com.example.model.Supercar
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonOutlinedButton
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldApex
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private data class RoadEntity(
    val id: Int,
    val lane: Int,
    val zProgress: Float,
    val isBoostGate: Boolean,
    val color: Color,
)

private data class SpeedParticle(
    val xNorm: Float,
    val yNorm: Float,
    val speedMul: Float,
    val color: Color,
)

@Composable
fun RacingGameScreen(
    activeCar: Supercar,
    selectedTrack: RacingTrack,
    customization: CarCustomization,
    onSelectTrack: (RacingTrack) -> Unit,
    onRaceFinished: (pointsEarned: Int, lapTime: String) -> Unit,
    onOpenLeaderboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isRacing by remember { mutableStateOf(false) }
    var raceComplete by remember { mutableStateOf(false) }
    var playerLane by remember { mutableIntStateOf(1) }
    var smoothLaneX by remember { mutableFloatStateOf(1f) }
    var carLeanAngle by remember { mutableFloatStateOf(0f) }
    var speedKmh by remember { mutableIntStateOf(0) }
    var nitroCharge by remember { mutableFloatStateOf(1f) }
    var nitroActiveTicks by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeRemainingSec by remember { mutableFloatStateOf(25f) }
    var roadPhase by remember { mutableFloatStateOf(0f) }
    var curveOffset by remember { mutableFloatStateOf(0f) }
    var hitFlashTicks by remember { mutableIntStateOf(0) }
    var nextEntityId by remember { mutableIntStateOf(1) }

    val entities = remember { mutableStateListOf<RoadEntity>() }
    val particles = remember {
        List(18) { i ->
            SpeedParticle(
                xNorm = if (i % 2 == 0) Random.nextFloat() * 0.25f else 0.75f + Random.nextFloat() * 0.25f,
                yNorm = Random.nextFloat(),
                speedMul = 0.8f + Random.nextFloat() * 0.9f,
                color = listOf(ElectricBlue, NeonRed, RacingOrange, PureWhite).random(),
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sky_sweep")
    val spotlightPhase by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "spotlight",
    )

    fun startNewRace() {
        entities.clear()
        playerLane = 1
        smoothLaneX = 1f
        carLeanAngle = 0f
        speedKmh = 215
        nitroCharge = 1f
        nitroActiveTicks = 0
        score = 0
        timeRemainingSec = 25f
        hitFlashTicks = 0
        raceComplete = false
        isRacing = true
    }

    LaunchedEffect(isRacing) {
        if (!isRacing) return@LaunchedEffect
        var tickCounter = 0
        while (isRacing && timeRemainingSec > 0f) {
            delay(33L)
            tickCounter++
            timeRemainingSec = (timeRemainingSec - 0.033f).coerceAtLeast(0f)

            val targetMaxSpeed = activeCar.topSpeedKmh +
                customization.spoiler.downforceBonus * 2 +
                if (nitroActiveTicks > 0) 70 else 0

            if (nitroActiveTicks > 0) {
                nitroActiveTicks--
                speedKmh = (speedKmh + 7).coerceAtMost(targetMaxSpeed)
            } else {
                speedKmh = (speedKmh + 2).coerceAtMost(activeCar.topSpeedKmh)
                nitroCharge = (nitroCharge + 0.008f).coerceAtMost(1f)
            }

            if (hitFlashTicks > 0) hitFlashTicks--

            val laneDelta = playerLane.toFloat() - smoothLaneX
            smoothLaneX += laneDelta * 0.24f
            carLeanAngle += (laneDelta * 8.5f - carLeanAngle) * 0.28f
            curveOffset = sin(tickCounter * 0.035f) * 34f

            val speedFactor = (speedKmh / 350f).coerceIn(0.3f, 1.6f)
            roadPhase = (roadPhase + 0.062f * speedFactor) % 1f

            if (tickCounter % 17 == 0) {
                val lane = Random.nextInt(3)
                val isBoost = Random.nextFloat() < 0.36f
                entities.add(
                    RoadEntity(
                        id = nextEntityId++,
                        lane = lane,
                        zProgress = 0.04f,
                        isBoostGate = isBoost,
                        color = if (isBoost) ElectricBlue else listOf(NeonRed, RacingOrange, PureWhite).random(),
                    ),
                )
            }

            val updated = mutableListOf<RoadEntity>()
            for (entity in entities) {
                val newZ = entity.zProgress + 0.025f * speedFactor
                if (newZ in 0.80f..0.94f && abs(entity.lane - smoothLaneX) < 0.45f) {
                    if (entity.isBoostGate) {
                        score += 260
                        nitroCharge = (nitroCharge + 0.35f).coerceAtMost(1f)
                        nitroActiveTicks = 30
                    } else {
                        hitFlashTicks = 8
                        speedKmh = (speedKmh - 95).coerceAtLeast(125)
                        score = (score - 80).coerceAtLeast(0)
                    }
                } else if (newZ < 1.06f) {
                    if (newZ > 0.96f && !entity.isBoostGate) {
                        score += 75
                    }
                    updated.add(entity.copy(zProgress = newZ))
                }
            }
            entities.clear()
            entities.addAll(updated)

            score += (speedKmh / 60)
        }

        if (isRacing && timeRemainingSec <= 0f) {
            isRacing = false
            raceComplete = true
            val sec = 67 + ((440 - speedKmh).coerceAtLeast(0) / 25)
            val lapString = "1:${sec.toString().padStart(2, '0')}.${Random.nextInt(10, 99)}"
            onRaceFinished(score, lapString)
        }
    }

    val cameraShakeX = if (isRacing && (nitroActiveTicks > 0 || hitFlashTicks > 0)) {
        (Random.nextFloat() - 0.5f) * if (hitFlashTicks > 0) 10f else 4f
    } else 0f
    val cameraShakeY = if (isRacing && (nitroActiveTicks > 0 || hitFlashTicks > 0)) {
        (Random.nextFloat() - 0.5f) * if (hitFlashTicks > 0) 8f else 3f
    } else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        SectionHeader(
            eyebrow = "AAA 3D Circuit Graphics Engine",
            title = "Racing Arena",
            subtitle = "Driving ${activeCar.brand} ${activeCar.model} on ${selectedTrack.name}.",
            accentColor = NeonRed,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RacingCatalog.tracks.forEach { track ->
                val selected = track.id == selectedTrack.id
                FilterChip(
                    selected = selected,
                    onClick = { if (!isRacing) onSelectTrack(track) },
                    label = {
                        Text(
                            text = track.name.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = track.accentColor,
                        selectedLabelColor = PureWhite,
                        containerColor = ElevatedCarbon,
                        labelColor = CoolSilver,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = track.accentColor.copy(alpha = 0.25f),
                        selectedBorderColor = track.accentColor,
                    ),
                    modifier = Modifier.testTag("game_track_chip_${track.id}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TelemetryPill("Speed", "$speedKmh km/h", NeonRed, Modifier.weight(1f))
            TelemetryPill("Points", "$score pts", ElectricBlue, Modifier.weight(1f))
            TelemetryPill(
                "Time",
                "${timeRemainingSec.toInt()}s",
                if (timeRemainingSec <= 5f && isRacing) NeonRed else RacingOrange,
                Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // HIGH-GRAPHICS 3D PERSPECTIVE VIEWPORT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(355.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(CarbonSurface)
                .graphicsLayer {
                    translationX = cameraShakeX
                    translationY = cameraShakeY
                },
        ) {
            // Subtle photobacked horizon atmosphere from selected track artwork
            Image(
                painter = painterResource(id = selectedTrack.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .alpha(0.45f),
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val horizonY = h * 0.28f
                val vanishingX = w * 0.5f + if (isRacing) curveOffset else 0f

                // Horizon glow & volumetric sky gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.72f),
                            selectedTrack.accentColor.copy(alpha = 0.28f),
                            ObsidianVoid.copy(alpha = 0.92f),
                        ),
                        startY = 0f,
                        endY = horizonY + 12.dp.toPx(),
                    ),
                    size = Size(w, horizonY + 12.dp.toPx()),
                )

                // Sweeping Stadium Volumetric Floodlights
                val beamLeft = Path().apply {
                    moveTo(w * 0.16f, 0f)
                    lineTo(w * (0.28f + spotlightPhase * 0.16f), horizonY)
                    lineTo(w * (0.42f + spotlightPhase * 0.16f), horizonY)
                    close()
                }
                drawPath(
                    beamLeft,
                    brush = Brush.verticalGradient(
                        listOf(PureWhite.copy(alpha = 0.12f), Color.Transparent),
                        startY = 0f,
                        endY = horizonY,
                    ),
                )
                val beamRight = Path().apply {
                    moveTo(w * 0.84f, 0f)
                    lineTo(w * (0.58f - spotlightPhase * 0.16f), horizonY)
                    lineTo(w * (0.72f - spotlightPhase * 0.16f), horizonY)
                    close()
                }
                drawPath(
                    beamRight,
                    brush = Brush.verticalGradient(
                        listOf(ElectricBlue.copy(alpha = 0.12f), Color.Transparent),
                        startY = 0f,
                        endY = horizonY,
                    ),
                )

                // Sun/Neon horizon bloom orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            selectedTrack.accentColor.copy(alpha = 0.55f),
                            RacingOrange.copy(alpha = 0.20f),
                            Color.Transparent,
                        ),
                        center = Offset(vanishingX, horizonY),
                        radius = w * 0.30f,
                    ),
                    center = Offset(vanishingX, horizonY),
                    radius = w * 0.30f,
                )

                // Ground apron beside road
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF06080E),
                            if (hitFlashTicks > 0) NeonRed.copy(alpha = 0.25f) else Color(0xFF0A0D16),
                        ),
                        startY = horizonY,
                        endY = h,
                    ),
                    topLeft = Offset(0f, horizonY),
                    size = Size(w, h - horizonY),
                )

                // Curved/Banked 3D Road Surface
                val topHalfW = w * 0.085f
                val botHalfW = w * 0.48f
                val topLeftRoad = vanishingX - topHalfW
                val topRightRoad = vanishingX + topHalfW
                val bottomLeftRoad = w * 0.5f - botHalfW
                val bottomRightRoad = w * 0.5f + botHalfW

                val roadPath = Path().apply {
                    moveTo(topLeftRoad, horizonY)
                    lineTo(topRightRoad, horizonY)
                    quadraticTo(w * 0.72f + curveOffset * 0.4f, (horizonY + h) * 0.52f, bottomRightRoad, h)
                    lineTo(bottomLeftRoad, h)
                    quadraticTo(w * 0.28f + curveOffset * 0.4f, (horizonY + h) * 0.52f, topLeftRoad, horizonY)
                    close()
                }
                drawPath(
                    path = roadPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF151B28), Color(0xFF1F273B), Color(0xFF0B0F18)),
                        startY = horizonY,
                        endY = h,
                    ),
                )

                // Wet Asphalt Specular Reflection Glaze down center of track
                val reflectionPath = Path().apply {
                    moveTo(vanishingX - topHalfW * 0.35f, horizonY)
                    lineTo(vanishingX + topHalfW * 0.35f, horizonY)
                    lineTo(w * 0.68f, h)
                    lineTo(w * 0.32f, h)
                    close()
                }
                drawPath(
                    reflectionPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            selectedTrack.accentColor.copy(alpha = 0.18f),
                            ElectricBlue.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        startY = horizonY,
                        endY = h,
                    ),
                )

                // Perspective Painted Rumble Curbs & Neon Barriers
                val curbBands = 10
                for (c in 0 until curbBands) {
                    val t0 = ((c.toFloat() / curbBands) + roadPhase / curbBands) % 1f
                    val t1 = (t0 + 0.08f).coerceAtMost(1f)
                    val z0 = t0 * t0
                    val z1 = t1 * t1
                    val y0 = horizonY + z0 * (h - horizonY)
                    val y1 = horizonY + z1 * (h - horizonY)
                    val lx0 = topLeftRoad + (bottomLeftRoad - topLeftRoad) * z0
                    val lx1 = topLeftRoad + (bottomLeftRoad - topLeftRoad) * z1
                    val rx0 = topRightRoad + (bottomRightRoad - topRightRoad) * z0
                    val rx1 = topRightRoad + (bottomRightRoad - topRightRoad) * z1

                    val curbColorL = if (c % 2 == 0) NeonRed else PureWhite
                    val curbColorR = if (c % 2 == 0) ElectricBlue else PureWhite

                    drawLine(curbColorL, Offset(lx0, y0), Offset(lx1, y1), strokeWidth = (3f + z0 * 6f).dp.toPx())
                    drawLine(curbColorR, Offset(rx0, y0), Offset(rx1, y1), strokeWidth = (3f + z0 * 6f).dp.toPx())
                }

                // Moving Perspective Lane Dashes
                for (s in 0 until 9) {
                    val p0 = ((s.toFloat() / 9f) + roadPhase / 9f) % 1f
                    val p1 = (p0 + 0.052f).coerceAtMost(1f)
                    val z0 = p0 * p0
                    val z1 = p1 * p1
                    val y0 = horizonY + z0 * (h - horizonY)
                    val y1 = horizonY + z1 * (h - horizonY)

                    listOf(0.333f, 0.666f).forEach { laneSplit ->
                        val topX = topLeftRoad + (topRightRoad - topLeftRoad) * laneSplit
                        val botX = bottomLeftRoad + (bottomRightRoad - bottomLeftRoad) * laneSplit
                        val x0 = topX + (botX - topX) * z0
                        val x1 = topX + (botX - topX) * z1
                        drawLine(
                            color = CoolSilver.copy(alpha = 0.55f),
                            start = Offset(x0, y0),
                            end = Offset(x1, y1),
                            strokeWidth = (1.5f + z0 * 3.5f).dp.toPx(),
                        )
                    }
                }

                // Overhead Neon Speed Gantry Arch flying past
                if (isRacing) {
                    val gantryT = (roadPhase * 1.4f) % 1f
                    val gz = gantryT * gantryT
                    val gy = horizonY + gz * (h - horizonY)
                    val glx = topLeftRoad + (bottomLeftRoad - topLeftRoad) * gz
                    val grx = topRightRoad + (bottomRightRoad - topRightRoad) * gz
                    val archH = (12f + gz * 54f).dp.toPx()
                    drawLine(
                        color = ElevatedCarbon,
                        start = Offset(glx, gy),
                        end = Offset(glx, gy - archH),
                        strokeWidth = (2f + gz * 4f).dp.toPx(),
                    )
                    drawLine(
                        color = ElevatedCarbon,
                        start = Offset(grx, gy),
                        end = Offset(grx, gy - archH),
                        strokeWidth = (2f + gz * 4f).dp.toPx(),
                    )
                    drawLine(
                        color = selectedTrack.accentColor.copy(alpha = 0.85f),
                        start = Offset(glx, gy - archH),
                        end = Offset(grx, gy - archH),
                        strokeWidth = (2.5f + gz * 4.5f).dp.toPx(),
                    )
                }

                // Render High-Detail 3D Rival Supercars & Volumetric Nitro Gates
                entities.sortedBy { it.zProgress }.forEach { entity ->
                    val z = entity.zProgress * entity.zProgress
                    val y = horizonY + z * (h - horizonY)
                    val laneRatio = (entity.lane + 0.5f) / 3f
                    val topX = topLeftRoad + (topRightRoad - topLeftRoad) * laneRatio
                    val botX = bottomLeftRoad + (bottomRightRoad - bottomLeftRoad) * laneRatio
                    val cx = topX + (botX - topX) * z

                    val entW = (20f + z * 86f).dp.toPx()
                    val entH = (14f + z * 46f).dp.toPx()

                    if (entity.isBoostGate) {
                        // Holographic Floating Apex Gate
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(ElectricBlue.copy(alpha = 0.65f), Color.Transparent),
                                center = Offset(cx, y - entH * 0.45f),
                                radius = entW * 0.9f,
                            ),
                            topLeft = Offset(cx - entW * 0.7f, y - entH * 1.1f),
                            size = Size(entW * 1.4f, entH * 1.3f),
                        )
                        drawRoundRect(
                            color = ElectricBlue,
                            topLeft = Offset(cx - entW * 0.46f, y - entH * 0.85f),
                            size = Size(entW * 0.92f, entH * 0.65f),
                            cornerRadius = CornerRadius(10.dp.toPx()),
                            style = Stroke(width = (2f + z * 3f).dp.toPx()),
                        )
                    } else {
                        drawRearSupercar3D(
                            cx = cx,
                            cy = y,
                            carW = entW,
                            carH = entH,
                            primaryColor = entity.color,
                            secondaryColor = Color(0xFF101520),
                            neonColor = entity.color,
                            hasSpoiler = true,
                            nitroOn = false,
                        )
                    }
                }

                // High-Graphics Player Supercar with Roll Lean & Plasma Nitro
                val playerRatio = (smoothLaneX + 0.5f) / 3f
                val playerX = bottomLeftRoad + (bottomRightRoad - bottomLeftRoad) * playerRatio
                val playerY = h - 20.dp.toPx()

                rotate(degrees = carLeanAngle, pivot = Offset(playerX, playerY - 22.dp.toPx())) {
                    drawRearSupercar3D(
                        cx = playerX,
                        cy = playerY,
                        carW = 104.dp.toPx(),
                        carH = 48.dp.toPx(),
                        primaryColor = customization.paint.primary,
                        secondaryColor = customization.paint.secondary,
                        neonColor = if (customization.neon == NeonOption.NONE) ElectricBlue else customization.neon.color,
                        hasSpoiler = customization.spoiler != SpoilerStyle.STOCK_LIP,
                        nitroOn = nitroActiveTicks > 0,
                    )
                }

                // Speed Blur Edge Streaks at High Velocity
                if (isRacing && speedKmh > 220) {
                    val streakAlpha = ((speedKmh - 200) / 240f).coerceIn(0.15f, 0.75f)
                    particles.forEach { p ->
                        val py = ((p.yNorm + roadPhase * p.speedMul) % 1f) * h
                        val px = p.xNorm * w
                        drawLine(
                            color = p.color.copy(alpha = streakAlpha),
                            start = Offset(px, py),
                            end = Offset(px + (px - w * 0.5f) * 0.08f, py + 28.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }

            if (!isRacing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianVoid.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp),
                    ) {
                        if (raceComplete) {
                            Text(
                                text = "CHECKERED FLAG!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = EmeraldApex,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "+$score PTS BANKED TO LEADERBOARD",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricBlue,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NeonPrimaryButton(
                                    text = "Race Again",
                                    icon = Icons.Default.Refresh,
                                    onClick = { startNewRace() },
                                    testTag = "restart_race_button",
                                )
                                NeonOutlinedButton(
                                    text = "Rankings",
                                    icon = Icons.Default.EmojiEvents,
                                    onClick = onOpenLeaderboard,
                                    testTag = "view_leaderboard_after_race",
                                )
                            }
                        } else {
                            Text(
                                text = selectedTrack.name.uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Dodge rivals, hit blue Nitro gates, set the fastest sprint!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoolSilver,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            NeonPrimaryButton(
                                text = "Start Race",
                                icon = Icons.Default.Flag,
                                containerColor = NeonRed,
                                onClick = { startNewRace() },
                                testTag = "start_race_game_button",
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassmorphicCard(accentColor = ElectricBlue) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NITRO BOOST",
                    style = MaterialTheme.typography.labelLarge,
                    color = ElectricBlue,
                )
                Text(
                    text = "${(nitroCharge * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = PureWhite,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ObsidianVoid),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(nitroCharge.coerceIn(0.02f, 1f))
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(ElectricBlue, NeonRed))),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { if (isRacing) playerLane = (playerLane - 1).coerceAtLeast(0) },
                    enabled = isRacing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElevatedCarbon,
                        contentColor = PureWhite,
                    ),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("race_steer_left"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Steer Left",
                        modifier = Modifier.size(30.dp),
                    )
                }

                Button(
                    onClick = {
                        if (isRacing && nitroCharge >= 0.35f) {
                            nitroCharge = (nitroCharge - 0.35f).coerceAtLeast(0f)
                            nitroActiveTicks = 32
                        }
                    },
                    enabled = isRacing && nitroCharge >= 0.35f,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nitroActiveTicks > 0) ElectricBlue else NeonRed,
                        contentColor = if (nitroActiveTicks > 0) ObsidianVoid else PureWhite,
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("race_nitro_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Activate Nitro",
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "NITRO",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Button(
                    onClick = { if (isRacing) playerLane = (playerLane + 1).coerceAtMost(2) },
                    enabled = isRacing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElevatedCarbon,
                        contentColor = PureWhite,
                    ),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("race_steer_right"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Steer Right",
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun DrawScope.drawRearSupercar3D(
    cx: Float,
    cy: Float,
    carW: Float,
    carH: Float,
    primaryColor: Color,
    secondaryColor: Color,
    neonColor: Color,
    hasSpoiler: Boolean,
    nitroOn: Boolean,
) {
    // Underglow & Ground Shadow
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(neonColor.copy(alpha = 0.65f), Color.Transparent),
            center = Offset(cx, cy + carH * 0.08f),
            radius = carW * 0.78f,
        ),
        topLeft = Offset(cx - carW * 0.7f, cy - carH * 0.25f),
        size = Size(carW * 1.4f, carH * 0.58f),
    )
    drawOval(
        color = Color.Black.copy(alpha = 0.85f),
        topLeft = Offset(cx - carW * 0.54f, cy - carH * 0.14f),
        size = Size(carW * 1.08f, carH * 0.28f),
    )

    // Wide Rear Tires
    val tireW = carW * 0.18f
    val tireH = carH * 0.34f
    drawRoundRect(
        color = Color(0xFF07090D),
        topLeft = Offset(cx - carW * 0.50f, cy - tireH * 0.85f),
        size = Size(tireW, tireH),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )
    drawRoundRect(
        color = Color(0xFF07090D),
        topLeft = Offset(cx + carW * 0.32f, cy - tireH * 0.85f),
        size = Size(tireW, tireH),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )

    // Lower Carbon Rear Diffuser & Fins
    drawRoundRect(
        color = Color(0xFF10141C),
        topLeft = Offset(cx - carW * 0.45f, cy - carH * 0.34f),
        size = Size(carW * 0.90f, carH * 0.28f),
        cornerRadius = CornerRadius(6.dp.toPx()),
    )

    // Sculpted Widebody Rear Haunches
    val bodyPath = Path().apply {
        moveTo(cx - carW * 0.50f, cy - carH * 0.25f)
        lineTo(cx - carW * 0.46f, cy - carH * 0.78f)
        lineTo(cx - carW * 0.28f, cy - carH * 0.95f)
        lineTo(cx + carW * 0.28f, cy - carH * 0.95f)
        lineTo(cx + carW * 0.46f, cy - carH * 0.78f)
        lineTo(cx + carW * 0.50f, cy - carH * 0.25f)
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.verticalGradient(
            colors = listOf(primaryColor, secondaryColor),
            startY = cy - carH,
            endY = cy,
        ),
    )

    // Roof Canopy & Specular Glass Highlight
    val roofPath = Path().apply {
        moveTo(cx - carW * 0.30f, cy - carH * 0.88f)
        lineTo(cx - carW * 0.20f, cy - carH * 1.24f)
        lineTo(cx + carW * 0.20f, cy - carH * 1.24f)
        lineTo(cx + carW * 0.30f, cy - carH * 0.88f)
        close()
    }
    drawPath(
        path = roofPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF0A0F18), Color(0xFF283C59), Color(0xFF0A0F18)),
        ),
    )

    // Carbon Rear Wing Spoiler
    if (hasSpoiler) {
        drawLine(
            color = Color(0xFF181D27),
            start = Offset(cx - carW * 0.22f, cy - carH * 0.92f),
            end = Offset(cx - carW * 0.24f, cy - carH * 1.32f),
            strokeWidth = (carW * 0.03f).coerceAtLeast(2.dp.toPx()),
        )
        drawLine(
            color = Color(0xFF181D27),
            start = Offset(cx + carW * 0.22f, cy - carH * 0.92f),
            end = Offset(cx + carW * 0.24f, cy - carH * 1.32f),
            strokeWidth = (carW * 0.03f).coerceAtLeast(2.dp.toPx()),
        )
        drawRoundRect(
            color = Color(0xFF141822),
            topLeft = Offset(cx - carW * 0.48f, cy - carH * 1.38f),
            size = Size(carW * 0.96f, (carH * 0.12f).coerceAtLeast(4.dp.toPx())),
            cornerRadius = CornerRadius(3.dp.toPx()),
        )
    }

    // Glowing LED Taillight Signature + Bloom
    drawLine(
        color = NeonRed.copy(alpha = 0.45f),
        start = Offset(cx - carW * 0.44f, cy - carH * 0.62f),
        end = Offset(cx + carW * 0.44f, cy - carH * 0.62f),
        strokeWidth = (carH * 0.18f).coerceAtLeast(5.dp.toPx()),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = NeonRed,
        start = Offset(cx - carW * 0.40f, cy - carH * 0.62f),
        end = Offset(cx + carW * 0.40f, cy - carH * 0.62f),
        strokeWidth = (carH * 0.07f).coerceAtLeast(2.dp.toPx()),
        cap = StrokeCap.Round,
    )

    // Dual Exhaust & Plasma Nitro Flames
    val exLeft = Offset(cx - carW * 0.20f, cy - carH * 0.16f)
    val exRight = Offset(cx + carW * 0.20f, cy - carH * 0.16f)
    drawCircle(color = Color(0xFF334155), radius = (carW * 0.045f).coerceAtLeast(2.dp.toPx()), center = exLeft)
    drawCircle(color = Color(0xFF334155), radius = (carW * 0.045f).coerceAtLeast(2.dp.toPx()), center = exRight)

    if (nitroOn) {
        listOf(exLeft, exRight).forEach { ex ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PureWhite, ElectricBlue, RacingOrange.copy(alpha = 0.5f), Color.Transparent),
                    center = ex,
                    radius = carW * 0.16f,
                ),
                center = ex,
                radius = carW * 0.16f,
            )
        }
    }
}
