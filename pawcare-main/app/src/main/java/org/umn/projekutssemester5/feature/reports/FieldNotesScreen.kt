package org.umn.projekutssemester5.feature.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.feature.reports.components.DescriptorChip
import org.umn.projekutssemester5.feature.reports.components.InfoBanner
import org.umn.projekutssemester5.feature.reports.components.ReportCard
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportStepIndicator
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldNotesScreen(
    uiState: ReportUiState,
    descriptors: List<String>,
    onNotesChange: (String) -> Unit,
    onToggleDescriptor: (String) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes = uiState.notes
    val atLimit = notes.length >= ReportValidator.NOTES_MAX

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 20.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        ReportStepIndicator(
            currentStep = ReportFlow.STEP_NOTES,
            totalSteps = ReportFlow.TOTAL_STEPS,
            label = ReportFlow.STEP_LABEL
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Anything else?",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "Share key details to help rescuers approach safely (Optional).",
                fontSize = 13.sp,
                color = PawCareTextSecondary
            )
        }

        ReportCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "Rescue Field Notes",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PawCareTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${notes.length} / ${ReportValidator.NOTES_MAX}",
                    fontSize = 11.sp,
                    fontWeight = if (atLimit) FontWeight.Bold else FontWeight.Medium,
                    color = if (atLimit) PawCareCoralDark else PawCareTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 190.dp),
                textStyle = TextStyle(
                    color = PawCareTextPrimary,
                    fontSize = 13.sp
                ),
                placeholder = {
                    Text(
                        text = "Tell rescuers anything important (e.g., hiding under a blue bench, wears red collar, scared of loud sounds)...",
                        fontSize = 13.sp,
                        color = PawCareTextSecondary.copy(alpha = 0.75f)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Default
                ),
                minLines = 5,
                maxLines = 7,
                isError = uiState.notesError != null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PawCareTextPrimary,
                    unfocusedTextColor = PawCareTextPrimary,
                    cursorColor = PawCareCoral,
                    focusedBorderColor = PawCareCoral,
                    unfocusedBorderColor = Color(0xFFE5E7EB),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorBorderColor = PawCareCoralDark
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SoftGreenText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Helps volunteers pack the right gear (treats, carrier, blankets)",
                    fontSize = 11.sp,
                    color = PawCareTextSecondary
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Tap quick descriptors to append:",
                fontSize = 12.sp,
                color = PawCareTextSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                descriptors.forEach { descriptor ->
                    DescriptorChip(
                        text = descriptor,
                        selected = notes.contains(descriptor, ignoreCase = true),
                        onClick = { onToggleDescriptor(descriptor) }
                    )
                }
            }
        }

        InfoBanner(icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft) {
            Text(
                text = "Rescue teams will review these notes before entering the search area.",
                fontSize = 11.sp,
                color = SoftGreenText,
                lineHeight = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(1.dp))

        ReportPrimaryButton(
            text = "Continue",
            onClick = onContinue,
            enabled = uiState.notesError == null,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
        )

        TextButton(
            onClick = onSkip,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Skip this step",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )
        }
    }
}