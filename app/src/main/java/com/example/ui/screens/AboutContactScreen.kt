package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ContactFormState
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryPill
import com.example.ui.theme.CoolSilver
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedCarbon
import com.example.ui.theme.EmeraldApex
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonRed
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingOrange

@Composable
fun AboutScreen(
    onOpenContact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        SectionHeader(
            eyebrow = "Engineering & Philosophy",
            title = "About Car Racing",
            subtitle = "Where Formula 1 aerodynamics, midnight street culture, and next-gen telemetry collide.",
            accentColor = ElectricBlue,
        )

        Spacer(modifier = Modifier.height(16.dp))

        GlassmorphicCard(accentColor = NeonRed) {
            Text(
                text = "SPEED BEYOND LIMITS",
                style = MaterialTheme.typography.titleLarge,
                color = NeonRed,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Car Racing was forged to celebrate raw mechanical velocity and futuristic motorsport design. From quad-turbo hypercars exceeding 440 km/h to razor-tight street apexes in Monaco and Shibuya, every detail is engineered for pure adrenaline.",
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TelemetryPill("Aero Downforce", "Up to 860 kg", ElectricBlue, Modifier.weight(1f))
            TelemetryPill("Telemetry Rate", "120 Hz Live", RacingOrange, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        val pillars = listOf(
            Triple(
                "Active Aerodynamics",
                "Variable DRS rear wings, ground-effect venturi tunnels, and carbon splitters calibrated for high-speed stability.",
                Icons.Default.Speed to ElectricBlue,
            ),
            Triple(
                "Hybrid Powertrains",
                "Instantaneous tri-motor electric torque paired with high-revving naturally aspirated V12 and twin-turbo V8 engines.",
                Icons.Default.Bolt to RacingOrange,
            ),
            Triple(
                "Precision Chassis",
                "Monocoque carbon tubs engineered for sub-1,300 kg agility and millimeter-accurate steering feedback.",
                Icons.Default.Engineering to NeonRed,
            ),
        )

        pillars.forEach { (title, desc, iconPair) ->
            GlassmorphicCard(
                modifier = Modifier.padding(bottom = 12.dp),
                accentColor = iconPair.second,
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = iconPair.first,
                        contentDescription = title,
                        tint = iconPair.second,
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CoolSilver,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        NeonPrimaryButton(
            text = "Contact Pit Crew",
            icon = Icons.AutoMirrored.Filled.Send,
            containerColor = ElectricBlue,
            onClick = onOpenContact,
            modifier = Modifier.fillMaxWidth(),
            testTag = "about_to_contact_button",
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactScreen(
    formState: ContactFormState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSocial by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        SectionHeader(
            eyebrow = "Pit Wall Communications",
            title = "Contact Us",
            subtitle = "Send race telemetry inquiries, event requests, or garage feedback directly to our paddock team.",
            accentColor = NeonRed,
        )

        Spacer(modifier = Modifier.height(16.dp))

        GlassmorphicCard(accentColor = ElectricBlue) {
            if (formState.submitted) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Message delivered",
                        tint = EmeraldApex,
                        modifier = Modifier.size(30.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "TRANSMISSION RECEIVED",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldApex,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Our race engineers will respond shortly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = GlassBorder,
                focusedLabelColor = ElectricBlue,
                unfocusedLabelColor = CoolSilver,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                cursorColor = NeonRed,
            )

            OutlinedTextField(
                value = formState.name,
                onValueChange = onNameChange,
                label = { Text("Driver Name") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_name_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formState.email,
                onValueChange = onEmailChange,
                label = { Text("Email Address") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_email_input"),
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = formState.message,
                onValueChange = onMessageChange,
                label = { Text("Message") },
                minLines = 4,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_message_input"),
            )

            if (formState.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = formState.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonRed,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            NeonPrimaryButton(
                text = "Send Transmission",
                icon = Icons.AutoMirrored.Filled.Send,
                containerColor = NeonRed,
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                testTag = "contact_submit_button",
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "CONNECT ON THE GRID",
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(
                "YouTube Racing" to NeonRed,
                "Instagram Paddock" to RacingOrange,
                "X Telemetry" to ElectricBlue,
                "Discord League" to EmeraldApex,
            ).forEach { (channel, color) ->
                Surface(
                    onClick = { selectedSocial = channel },
                    shape = RoundedCornerShape(12.dp),
                    color = ElevatedCarbon,
                    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("social_${channel.lowercase().replace(" ", "_")}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (channel.contains("X")) Icons.Default.Public else Icons.Default.Share,
                            contentDescription = channel,
                            tint = color,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = channel,
                            style = MaterialTheme.typography.labelLarge,
                            color = PureWhite,
                        )
                    }
                }
            }
        }

        if (selectedSocial != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Following official $selectedSocial paddock feed (@CarRacingApex).",
                style = MaterialTheme.typography.bodyMedium,
                color = ElectricBlue,
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
