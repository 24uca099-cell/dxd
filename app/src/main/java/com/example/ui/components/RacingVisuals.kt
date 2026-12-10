package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CarCustomization
import com.example.model.NeonOption
import com.example.model.SpoilerStyle
import com.example.model.TrackPoint
import com.example.model.WheelStyle
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RacingLoadingScreen(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading_pulse")
    val sweepRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "rpm_sweep",
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_alpha",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(ElevatedCarbon, ObsidianVoid),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Box(
                modifier = Modifier.size(156.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Outer ambient bloom
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(NeonRed.copy(alpha = 0.18f * glowAlpha), Color.Transparent),
                        ),
                        radius = size.minDimension * 0.6f,
                    )
                    drawArc(
                        color = GlassBorder,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 9.dp.toPx()),
                    )
                    rotate(sweepRotation) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, NeonRed, RacingOrange, ElectricBlue),
                            ),
                            startAngle = 0f,
                            sweepAngle = 255f,
                            useCenter = false,
                            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    // Inner precision ticks
                    for (t in 0 until 24) {
                        val a = (t * 15f) * (PI / 180f)
                        val rOuter = size.minDimension * 0.39f
                        val rInner = size.minDimension * 0.35f
                        drawLine(
                            color = if (t % 3 == 0) ElectricBlue.copy(alpha = 0.7f) else GlassBorder,
                            start = Offset(center.x + (rInner * cos(a)).toFloat(), center.y + (rInner * sin(a)).toFloat()),
                            end = Offset(center.x + (rOuter * cos(a)).toFloat(), center.y + (rOuter * sin(a)).toFloat()),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(progress * 420).toInt()}",
                        style = MaterialTheme.typography.displaySmall,
                        color = PureWhite,
                    )
                    Text(
                        text = "KM/H",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlue,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "CAR RACING",
                style = MaterialTheme.typography.displaySmall,
                color = PureWhite,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SPEED BEYOND LIMITS",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricBlue.copy(alpha = glowAlpha),
            )

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(ElevatedCarbon),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(NeonRed, RacingOrange, ElectricBlue)),
                        ),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "IGNITING TELEMETRY ${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = CoolSilver,
            )
        }
    }
}

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    accentColor: Color = ElectricBlue,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
        label = "card_3d_scale",
    )
    val tiltX by animateFloatAsState(
        targetValue = if (isPressed) 3f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 350f),
        label = "card_3d_tilt",
    )

    val cardModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = tiltX
            cameraDistance = 12f * density
        }
        .drawBehind {
            // Soft outer neon aura behind high-graphics glass cards
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.25f),
                    radius = size.maxDimension * 0.75f,
                ),
                cornerRadius = CornerRadius(22.dp.toPx()),
            )
        }
        .clip(RoundedCornerShape(18.dp))
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    ElevatedCarbon.copy(alpha = 0.92f),
                    CarbonSurface.copy(alpha = 0.96f),
                ),
            ),
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.65f),
                    GlassBorder,
                    accentColor.copy(alpha = 0.25f),
                ),
            ),
            shape = RoundedCornerShape(18.dp),
        )
        .let { base ->
            if (onClick != null) {
                base.clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(color = accentColor),
                    onClick = onClick,
                )
            } else {
                base
            }
        }
        .let { base ->
            if (testTag != null) base.testTag(testTag) else base
        }

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content,
    )
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    accentColor: Color = NeonRed,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(26.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(listOf(accentColor, ElectricBlue)),
                    ),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = eyebrow.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.displaySmall,
            color = PureWhite,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = CoolSilver,
            )
        }
    }
}

@Composable
fun NeonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = NeonRed,
    testTag: String,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .drawBehind {
                drawRoundRect(
                    brush = Brush.radialGradient(
                        colors = listOf(containerColor.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = size.width * 0.65f,
                    ),
                    cornerRadius = CornerRadius(14.dp.toPx()),
                )
            }
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = PureWhite,
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun NeonOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = ElectricBlue,
    testTag: String,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, accentColor),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = accentColor,
            containerColor = accentColor.copy(alpha = 0.10f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun TelemetryPill(
    label: String,
    value: String,
    accentColor: Color = ElectricBlue,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ObsidianVoid.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.38f)),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = CoolSilver,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun TrackCircuitCanvas(
    points: List<TrackPoint>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "track_dot")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "circuit_runner",
    )

    Canvas(modifier = modifier) {
        if (points.size < 3) return@Canvas
        val pad = 16.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2

        val mapped = points.map { Offset(pad + it.x * w, pad + it.y * h) }
        val path = Path().apply {
            val firstMid = Offset(
                (mapped.last().x + mapped.first().x) / 2f,
                (mapped.last().y + mapped.first().y) / 2f,
            )
            moveTo(firstMid.x, firstMid.y)
            for (i in mapped.indices) {
                val curr = mapped[i]
                val next = mapped[(i + 1) % mapped.size]
                val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
                quadraticTo(curr.x, curr.y, mid.x, mid.y)
            }
            close()
        }

        drawPath(
            path = path,
            color = accentColor.copy(alpha = 0.30f),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path = path,
            color = ElevatedCarbon,
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawPath(
            path = path,
            color = accentColor,
            style = Stroke(
                width = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), -progress * 140f),
            ),
        )

        val start = mapped.first()
        drawCircle(color = PureWhite, radius = 5.dp.toPx(), center = start)
        drawCircle(color = NeonRed, radius = 2.5.dp.toPx(), center = start)

        val exactIndex = progress * mapped.size
        val segIndex = exactIndex.toInt() % mapped.size
        val nextIndex = (segIndex + 1) % mapped.size
        val localT = exactIndex - exactIndex.toInt()
        val p0 = mapped[segIndex]
        val p1 = mapped[nextIndex]
        val runnerPos = Offset(p0.x + (p1.x - p0.x) * localT, p0.y + (p1.y - p0.y) * localT)
        drawCircle(color = ElectricBlue.copy(alpha = 0.42f), radius = 11.dp.toPx(), center = runnerPos)
        drawCircle(color = PureWhite, radius = 4.dp.toPx(), center = runnerPos)
    }
}

@Composable
fun CustomSupercarCanvas(
    customization: CarCustomization,
    animateWheels: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "showroom_fx")
    val wheelRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (animateWheels) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wheel_angle",
    )
    val studioSweep by infiniteTransition.animateFloat(
        initialValue = -0.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "studio_sweep",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.72f

        // 1. Volumetric overhead studio softbox light cones
        val beamCenter = w * (0.25f + studioSweep * 0.5f)
        val beamPath = Path().apply {
            moveTo(beamCenter - w * 0.14f, 0f)
            lineTo(beamCenter + w * 0.14f, 0f)
            lineTo(beamCenter + w * 0.36f, groundY)
            lineTo(beamCenter - w * 0.36f, groundY)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhite.copy(alpha = 0.08f),
                    ElectricBlue.copy(alpha = 0.04f),
                    Color.Transparent,
                ),
                startY = 0f,
                endY = groundY,
            ),
        )

        // 2. Perspective dark studio floor grid
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF0A0E16), ElevatedCarbon.copy(alpha = 0.75f), ObsidianVoid),
                startY = groundY - 8.dp.toPx(),
                endY = h,
            ),
            topLeft = Offset(0f, groundY - 8.dp.toPx()),
            size = Size(w, h - groundY + 8.dp.toPx()),
        )
        for (g in 1..4) {
            val gy = groundY + (h - groundY) * (g / 5f)
            drawLine(
                color = ElectricBlue.copy(alpha = 0.09f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1.dp.toPx(),
            )
        }

        // 3. Projected LED Headlight Beam on the wet floor
        val headlightBeam = Path().apply {
            moveTo(w * 0.87f, groundY - 12.dp.toPx())
            lineTo(w * 1.02f, groundY - 4.dp.toPx())
            lineTo(w * 1.02f, groundY + 34.dp.toPx())
            lineTo(w * 0.82f, groundY + 8.dp.toPx())
            close()
        }
        drawPath(
            path = headlightBeam,
            brush = Brush.horizontalGradient(
                colors = listOf(ElectricBlue.copy(alpha = 0.35f), Color.Transparent),
                startX = w * 0.82f,
                endX = w * 1.02f,
            ),
        )

        // 4. Mirror reflection of the hypercar on wet obsidian floor
        scale(scaleX = 1f, scaleY = -0.38f, pivot = Offset(w * 0.5f, groundY)) {
            drawHypercarBody(
                w = w,
                groundY = groundY,
                customization = customization,
                wheelRotation = -wheelRotation,
                isReflection = true,
                studioSweep = studioSweep,
            )
        }

        // Floor shadow & 2-stage Neon Underglow Bloom
        if (customization.neon != NeonOption.NONE) {
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        customization.neon.color.copy(alpha = 0.78f),
                        customization.neon.color.copy(alpha = 0.24f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, groundY + 4.dp.toPx()),
                    radius = w * 0.44f,
                ),
                topLeft = Offset(w * 0.08f, groundY - 10.dp.toPx()),
                size = Size(w * 0.84f, 44.dp.toPx()),
            )
        }
        drawOval(
            color = Color.Black.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.13f, groundY - 5.dp.toPx()),
            size = Size(w * 0.74f, 18.dp.toPx()),
        )

        // 5. Primary Hypercar CGI Render
        drawHypercarBody(
            w = w,
            groundY = groundY,
            customization = customization,
            wheelRotation = wheelRotation,
            isReflection = false,
            studioSweep = studioSweep,
        )
    }
}

private fun DrawScope.drawHypercarBody(
    w: Float,
    groundY: Float,
    customization: CarCustomization,
    wheelRotation: Float,
    isReflection: Boolean,
    studioSweep: Float,
) {
    val alphaMul = if (isReflection) 0.22f else 1f
    val leftWheelX = w * 0.27f
    val rightWheelX = w * 0.73f
    val wheelY = groundY - 12.dp.toPx()
    val wheelRadius = (w * 0.085f).coerceAtLeast(22.dp.toPx())
    val carbonDark = Color(0xFF141923).copy(alpha = alphaMul)

    // Rear Spoiler
    when (customization.spoiler) {
        SpoilerStyle.STOCK_LIP -> {
            val lip = Path().apply {
                moveTo(w * 0.14f, groundY - wheelRadius * 1.45f)
                lineTo(w * 0.09f, groundY - wheelRadius * 1.68f)
                lineTo(w * 0.19f, groundY - wheelRadius * 1.62f)
                close()
            }
            drawPath(lip, color = customization.paint.primary.copy(alpha = alphaMul))
        }

        SpoilerStyle.DUCKTAIL_AERO -> {
            val duck = Path().apply {
                moveTo(w * 0.13f, groundY - wheelRadius * 1.40f)
                lineTo(w * 0.07f, groundY - wheelRadius * 1.98f)
                lineTo(w * 0.20f, groundY - wheelRadius * 1.72f)
                close()
            }
            drawPath(duck, color = customization.paint.primary.copy(alpha = alphaMul))
        }

        SpoilerStyle.GT_CARBON_WING -> {
            drawLine(
                color = carbonDark,
                start = Offset(w * 0.16f, groundY - wheelRadius * 1.4f),
                end = Offset(w * 0.13f, groundY - wheelRadius * 2.38f),
                strokeWidth = 4.5.dp.toPx(),
            )
            drawRoundRect(
                color = carbonDark,
                topLeft = Offset(w * 0.05f, groundY - wheelRadius * 2.52f),
                size = Size(w * 0.17f, 7.5.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )
            drawLine(
                color = customization.paint.primary.copy(alpha = alphaMul),
                start = Offset(w * 0.05f, groundY - wheelRadius * 2.46f),
                end = Offset(w * 0.22f, groundY - wheelRadius * 2.46f),
                strokeWidth = 2.dp.toPx(),
            )
        }

        SpoilerStyle.SWAN_NECK_DRS -> {
            drawLine(
                color = ElectricBlue.copy(alpha = alphaMul),
                start = Offset(w * 0.17f, groundY - wheelRadius * 1.4f),
                end = Offset(w * 0.12f, groundY - wheelRadius * 2.68f),
                strokeWidth = 4.dp.toPx(),
            )
            drawRoundRect(
                color = carbonDark,
                topLeft = Offset(w * 0.03f, groundY - wheelRadius * 2.80f),
                size = Size(w * 0.19f, 8.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )
            drawLine(
                color = NeonRed.copy(alpha = alphaMul),
                start = Offset(w * 0.03f, groundY - wheelRadius * 2.72f),
                end = Offset(w * 0.22f, groundY - wheelRadius * 2.72f),
                strokeWidth = 2.5.dp.toPx(),
            )
        }
    }

    // Sculpted Hypercar Silhouette
    val bodyPath = Path().apply {
        moveTo(w * 0.12f, groundY - wheelRadius * 0.35f)
        lineTo(w * 0.10f, groundY - wheelRadius * 1.35f)
        lineTo(w * 0.20f, groundY - wheelRadius * 1.60f)
        quadraticTo(w * 0.34f, groundY - wheelRadius * 2.48f, w * 0.50f, groundY - wheelRadius * 2.42f)
        quadraticTo(w * 0.64f, groundY - wheelRadius * 2.36f, w * 0.74f, groundY - wheelRadius * 1.56f)
        quadraticTo(w * 0.88f, groundY - wheelRadius * 1.30f, w * 0.91f, groundY - wheelRadius * 0.72f)
        lineTo(w * 0.92f, groundY - wheelRadius * 0.30f)
        lineTo(w * 0.12f, groundY - wheelRadius * 0.30f)
        close()
    }

    // Metallic multi-stop clearcoat gradient
    drawPath(
        path = bodyPath,
        brush = Brush.linearGradient(
            colors = listOf(
                customization.paint.secondary.copy(alpha = alphaMul),
                customization.paint.primary.copy(alpha = alphaMul),
                PureWhite.copy(alpha = if (isReflection) 0.05f else 0.28f),
                customization.paint.primary.copy(alpha = alphaMul),
                customization.paint.secondary.copy(alpha = alphaMul),
            ),
            start = Offset(w * (0.1f + studioSweep * 0.25f), groundY - wheelRadius * 2.6f),
            end = Offset(w * 0.92f, groundY),
        ),
    )

    // Upper specular body ridge line
    if (!isReflection) {
        val ridgePath = Path().apply {
            moveTo(w * 0.16f, groundY - wheelRadius * 1.44f)
            quadraticTo(w * 0.45f, groundY - wheelRadius * 1.78f, w * 0.86f, groundY - wheelRadius * 1.05f)
        }
        drawPath(
            path = ridgePath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, PureWhite.copy(alpha = 0.55f), Color.Transparent),
            ),
            style = Stroke(width = 1.8.dp.toPx()),
        )
    }

    // Forged Carbon Splitter & Diffuser Fins
    drawRoundRect(
        color = Color(0xFF0C1018).copy(alpha = alphaMul),
        topLeft = Offset(w * 0.10f, groundY - wheelRadius * 0.36f),
        size = Size(w * 0.83f, 6.5.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx()),
    )

    // Tinted Cockpit Glass with Specular Reflection Streak
    val canopyPath = Path().apply {
        moveTo(w * 0.31f, groundY - wheelRadius * 1.62f)
        quadraticTo(w * 0.44f, groundY - wheelRadius * 2.28f, w * 0.56f, groundY - wheelRadius * 2.20f)
        lineTo(w * 0.69f, groundY - wheelRadius * 1.58f)
        close()
    }
    drawPath(
        path = canopyPath,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF070B12).copy(alpha = alphaMul),
                Color(0xFF2B4162).copy(alpha = alphaMul),
                Color(0xFF0C121D).copy(alpha = alphaMul),
            ),
        ),
    )
    if (!isReflection) {
        drawLine(
            color = PureWhite.copy(alpha = 0.42f),
            start = Offset(w * 0.43f, groundY - wheelRadius * 2.16f),
            end = Offset(w * 0.54f, groundY - wheelRadius * 1.66f),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }

    // Deep Side Aero Intake
    val intakePath = Path().apply {
        moveTo(w * 0.38f, groundY - wheelRadius * 0.96f)
        lineTo(w * 0.55f, groundY - wheelRadius * 1.28f)
        lineTo(w * 0.51f, groundY - wheelRadius * 0.58f)
        close()
    }
    drawPath(intakePath, color = ObsidianVoid.copy(alpha = 0.88f * alphaMul))

    // LED DRL Headlight & Neon Taillight with additive halo
    drawLine(
        color = ElectricBlue.copy(alpha = 0.35f * alphaMul),
        start = Offset(w * 0.80f, groundY - wheelRadius * 1.16f),
        end = Offset(w * 0.90f, groundY - wheelRadius * 0.94f),
        strokeWidth = 8.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = PureWhite.copy(alpha = alphaMul),
        start = Offset(w * 0.81f, groundY - wheelRadius * 1.15f),
        end = Offset(w * 0.89f, groundY - wheelRadius * 0.95f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = NeonRed.copy(alpha = 0.42f * alphaMul),
        start = Offset(w * 0.09f, groundY - wheelRadius * 1.26f),
        end = Offset(w * 0.17f, groundY - wheelRadius * 1.26f),
        strokeWidth = 9.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color = NeonRed.copy(alpha = alphaMul),
        start = Offset(w * 0.10f, groundY - wheelRadius * 1.26f),
        end = Offset(w * 0.16f, groundY - wheelRadius * 1.26f),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round,
    )

    // Render Forged Wheels + Carbon Ceramic Brake Calipers
    listOf(leftWheelX, rightWheelX).forEach { cx ->
        val center = Offset(cx, wheelY)
        // Wheel well shadow
        drawCircle(color = Color(0xFF04060A).copy(alpha = alphaMul), radius = wheelRadius * 1.12f, center = center)
        // Tire sidewall
        drawCircle(color = Color(0xFF0B0E14).copy(alpha = alphaMul), radius = wheelRadius, center = center)
        drawCircle(
            color = Color(0xFF1F2735).copy(alpha = alphaMul),
            radius = wheelRadius * 0.86f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx()),
        )
        // Outer Alloy / Carbon Rim Lip
        drawCircle(
            color = if (customization.wheelStyle == WheelStyle.CARBON_AERO) {
                Color(0xFF475569).copy(alpha = alphaMul)
            } else {
                Color(0xFFE2E8F0).copy(alpha = alphaMul)
            },
            radius = wheelRadius * 0.72f,
            center = center,
            style = Stroke(width = 3.dp.toPx()),
        )
        // Carbon-Ceramic Rotor + Glowing Orange Caliper
        drawCircle(
            color = Color(0xFF3B4252).copy(alpha = alphaMul),
            radius = wheelRadius * 0.52f,
            center = center,
        )
        drawArc(
            color = RacingOrange.copy(alpha = 0.9f * alphaMul),
            startAngle = -35f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(cx - wheelRadius * 0.56f, wheelY - wheelRadius * 0.56f),
            size = Size(wheelRadius * 1.12f, wheelRadius * 1.12f),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
        )

        rotate(wheelRotation, pivot = center) {
            val spokeCount = when (customization.wheelStyle) {
                WheelStyle.TURBINE_FORGED -> 6
                WheelStyle.CARBON_AERO -> 4
                WheelStyle.SPLIT_TEN_SPOKE -> 10
                WheelStyle.DEEP_DISH_TRACK -> 5
            }
            val spokeColor = when (customization.wheelStyle) {
                WheelStyle.TURBINE_FORGED -> ElectricBlue
                WheelStyle.CARBON_AERO -> Color(0xFF64748B)
                WheelStyle.SPLIT_TEN_SPOKE -> PureWhite
                WheelStyle.DEEP_DISH_TRACK -> RacingOrange
            }.copy(alpha = alphaMul)

            for (s in 0 until spokeCount) {
                val angle = (s * 360f / spokeCount) * (PI / 180f)
                val endX = cx + (wheelRadius * 0.69f * cos(angle)).toFloat()
                val endY = wheelY + (wheelRadius * 0.69f * sin(angle)).toFloat()
                drawLine(
                    color = spokeColor,
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = if (customization.wheelStyle == WheelStyle.CARBON_AERO) 4.5.dp.toPx() else 2.2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        drawCircle(color = NeonRed.copy(alpha = alphaMul), radius = wheelRadius * 0.16f, center = center)
    }
}
