package org.umn.projekutssemester5.feature.adoption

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

private val PERSONALITY_OPTIONS = listOf(
    "Friendly", "Active", "Affectionate", "Calm",
    "Smart", "Playful", "Loving", "Independent"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdoptionDetailsScreen(
    uiState: AdoptionFormUiState,
    onToggleVaccinated: () -> Unit,
    onToggleSpayedNeutered: () -> Unit,
    onToggleDewormed: () -> Unit,
    onHealthNotesChange: (String) -> Unit,
    onTogglePersonality: (String) -> Unit,
    onAboutChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PawCareBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(top = 16.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Step Indicator
        AdoptionStepIndicator(
            currentStep = 3,
            totalSteps = 3,
            label = "HEALTH & DESCRIPTION"
        )

        // Header
        Column {
            Text(
                text = "Health & Personality",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tell us about your pet's health condition, personality, and background story.",
                fontSize = 13.sp,
                color = PawCareTextSecondary,
                lineHeight = 19.sp
            )
        }

        // ── Card 1: Health Status ─────────────────────────────────────────
        AdoptionFormCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "HEALTH STATUS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            HealthToggleRow(
                label = "Vaccinated",
                subtitle = "Pet has been vaccinated",
                isChecked = uiState.isVaccinated,
                onToggle = onToggleVaccinated
            )

            Spacer(Modifier.height(12.dp))

            HealthToggleRow(
                label = "Spayed / Neutered",
                subtitle = "Pet is spayed or neutered",
                isChecked = uiState.isSpayedNeutered,
                onToggle = onToggleSpayedNeutered
            )

            Spacer(Modifier.height(12.dp))

            HealthToggleRow(
                label = "Dewormed",
                subtitle = "Pet has been dewormed",
                isChecked = uiState.isDewormed,
                onToggle = onToggleDewormed
            )

            Spacer(Modifier.height(16.dp))

            // Health Notes
            OutlinedTextField(
                value = uiState.healthNotes,
                onValueChange = onHealthNotesChange,
                label = { Text("Health Notes (optional)") },
                placeholder = { Text("Example: Has food allergies, good dental health, etc.") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Notes,
                        contentDescription = null,
                        tint = PawCareCoral,
                        modifier = Modifier.size(20.dp)
                    )
                },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ── Card 2: Personality ──────────────────────────────────────────
        AdoptionFormCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "PERSONALITY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Select traits that best match your pet (you can select more than one).",
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PERSONALITY_OPTIONS.forEach { trait ->
                    val isSelected = uiState.selectedPersonalities.contains(trait)
                    AdoptionSelectablePill(
                        text = trait,
                        isSelected = isSelected,
                        onClick = { onTogglePersonality(trait) }
                    )
                }
            }
        }

        // ── Card 3: About ────────────────────────────────────────────────
        AdoptionFormCard {
            Text(
                text = "ABOUT THE PET",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoral,
                letterSpacing = 0.5.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Share the background, habits, or special details about your pet.",
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = uiState.about,
                onValueChange = onAboutChange,
                label = { Text("Pet Description *") },
                placeholder = { Text("Example: Mochi is a very affectionate cat who loves sitting on laps. Great with kids...") },
                minLines = 4,
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.about.isBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "* Description is required to continue",
                    fontSize = 11.sp,
                    color = Color(0xFFEF4444)
                )
            }
        }

        // Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = "Continue to Review",
                onClick = onContinue,
                enabled = uiState.isStep3Valid,
                containerColor = PawCareCoralDark
            )

            ReportSecondaryButton(
                text = "Back",
                onClick = onBack
            )
        }
    }
}

@Composable
private fun HealthToggleRow(
    label: String,
    subtitle: String,
    isChecked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isChecked) MintGreenBg.copy(alpha = 0.5f) else Color(0xFFF9FAFB)
    val borderColor = if (isChecked) MintGreenText.copy(alpha = 0.4f) else PawCareBorder

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onToggle() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = if (isChecked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isChecked) MintGreenText else PawCareTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isChecked) MintGreenText else PawCareTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = PawCareTextSecondary,
                    lineHeight = 15.sp
                )
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MintGreenText,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = PawCareBorder
            )
        )
    }
}
