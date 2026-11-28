package org.umn.projekutssemester5.feature.adoption

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.ui.theme.GenderFemaleBg
import org.umn.projekutssemester5.ui.theme.GenderFemaleText
import org.umn.projekutssemester5.ui.theme.GenderMaleBg
import org.umn.projekutssemester5.ui.theme.GenderMaleText
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdoptionReviewScreen(
    uiState: AdoptionFormUiState,
    onOwnerNameChange: (String) -> Unit,
    onContactPhoneChange: (String) -> Unit,
    onEditBasicInfo: () -> Unit,
    onEditPhoto: () -> Unit,
    onEditDetails: () -> Unit,
    onSubmit: () -> Unit,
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
        // Header
        Column {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PawCareCoralLight.copy(alpha = 0.4f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "SUBMISSION REVIEW",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Review Details",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Verify all details before submitting your adoption listing.",
                fontSize = 13.sp,
                color = PawCareTextSecondary,
                lineHeight = 19.sp
            )
        }

        // ── Card 1: Basic Information ─────────────────────────────────────
        AdoptionFormCard {
            ReviewSectionHeader(
                icon = Icons.Filled.Pets,
                title = "Pet Information",
                onEdit = onEditBasicInfo
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Photo thumbnail
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF1F3F5))
                        .border(1.dp, PawCareBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.capturedBitmap != null) {
                        Image(
                            bitmap = uiState.capturedBitmap.asImageBitmap(),
                            contentDescription = "Pet photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                        )
                    } else if (uiState.pickedImageUri != null) {
                        AsyncImage(
                            model = uiState.pickedImageUri,
                            contentDescription = "Pet photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Image,
                            contentDescription = null,
                            tint = PawCareTextSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Pet info
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = uiState.petName.ifBlank { "—" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )

                    // Gender pill
                    val isMale = uiState.gender == "Male"
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isMale) GenderMaleBg else GenderFemaleBg
                    ) {
                        Text(
                            text = uiState.gender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMale) GenderMaleText else GenderFemaleText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    ReviewInfoRow("Type", uiState.displayAnimalType)
                    ReviewInfoRow("Age", uiState.age)
                    ReviewInfoRow("Weight", "${uiState.weight} kg")
                    ReviewInfoRow("Color", uiState.color)
                }
            }
        }

        // ── Card 2: Health Status ─────────────────────────────────────────
        AdoptionFormCard {
            ReviewSectionHeader(
                icon = Icons.Outlined.HealthAndSafety,
                title = "Health Status",
                onEdit = onEditDetails
            )

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HealthStatusItem(label = "Vaccination", isChecked = uiState.isVaccinated)
                HealthStatusItem(label = "Sterilization", isChecked = uiState.isSpayedNeutered)
                HealthStatusItem(label = "Dewormed", isChecked = uiState.isDewormed)
            }

            if (uiState.healthNotes.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = PawCareBorder)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.Notes,
                        contentDescription = null,
                        tint = PawCareTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = uiState.healthNotes,
                        fontSize = 13.sp,
                        color = PawCareTextSecondary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // ── Card 3: Personality ──────────────────────────────────────────
        if (uiState.selectedPersonalities.isNotEmpty()) {
            AdoptionFormCard {
                ReviewSectionHeader(
                    icon = Icons.Outlined.FavoriteBorder,
                    title = "Personality",
                    onEdit = onEditDetails
                )

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    uiState.selectedPersonalities.forEach { trait ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PawCareCoral.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = trait,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PawCareCoralDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // ── Card 4: About the Pet ────────────────────────────────────────
        if (uiState.about.isNotBlank()) {
            AdoptionFormCard {
                ReviewSectionHeader(
                    icon = Icons.Outlined.Notes,
                    title = "About the Pet",
                    onEdit = onEditDetails
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = uiState.about,
                    fontSize = 13.sp,
                    color = PawCareTextSecondary,
                    lineHeight = 20.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        // ── Card 5: Owner Contact Information ────────────────────────────
        AdoptionFormCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "OWNER CONTACT INFORMATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Potential adopters will contact you using the details below.",
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                lineHeight = 17.sp
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = uiState.ownerName,
                onValueChange = onOwnerNameChange,
                label = { Text("Owner Name *") },
                placeholder = { Text("Enter your full name") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = PawCareCoral,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                isError = uiState.submitAttempted && uiState.ownerName.isBlank(),
                supportingText = if (uiState.submitAttempted && uiState.ownerName.isBlank()) {
                    { Text("Owner name is required", color = Color(0xFFEF4444)) }
                } else null,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.contactPhone,
                onValueChange = onContactPhoneChange,
                label = { Text("Phone Number / WhatsApp *") },
                placeholder = { Text("Example: 081234567890") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = PawCareCoral,
                        modifier = Modifier.size(20.dp)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = uiState.submitAttempted && !uiState.isContactValid && uiState.contactPhone.isNotBlank()
                        || uiState.submitAttempted && uiState.contactPhone.isBlank(),
                supportingText = when {
                    uiState.submitAttempted && uiState.contactPhone.isBlank() ->
                        { { Text("Phone number is required", color = Color(0xFFEF4444)) } }
                    uiState.submitAttempted && uiState.contactPhone.length < 9 ->
                        { { Text("Minimum 9 digits required", color = Color(0xFFEF4444)) } }
                    else -> null
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PawCareCoral,
                    focusedLabelColor = PawCareCoral,
                    unfocusedBorderColor = PawCareBorder
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = "Submit Adoption Listing",
                onClick = onSubmit,
                isLoading = uiState.isSubmitting,
                enabled = !uiState.isSubmitting,
                containerColor = PawCareCoralDark,
                leadingIcon = Icons.Filled.Check
            )

            ReportSecondaryButton(
                text = "Back",
                onClick = onBack,
                enabled = !uiState.isSubmitting
            )
        }
    }
}

@Composable
private fun ReviewSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PawCareCoral,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = title.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoral,
                letterSpacing = 0.5.sp
            )
        }

        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(PawCareCoral.copy(alpha = 0.08f))
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Edit",
                tint = PawCareCoral,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun ReviewInfoRow(
    label: String,
    value: String
) {
    Row {
        Text(
            text = "$label: ",
            fontSize = 12.sp,
            color = PawCareTextSecondary,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value.ifBlank { "—" },
            fontSize = 12.sp,
            color = PawCareTextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun HealthStatusItem(
    label: String,
    isChecked: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isChecked) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isChecked) MintGreenText else PawCareTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = if (isChecked) MintGreenText else PawCareTextSecondary,
            fontWeight = if (isChecked) FontWeight.SemiBold else FontWeight.Normal
        )
        if (isChecked) {
            Spacer(Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MintGreenBg
            ) {
                Text(
                    text = "✓ Yes",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MintGreenText,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        } else {
            Spacer(Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFF1F3F5)
            ) {
                Text(
                    text = "No",
                    fontSize = 10.sp,
                    color = PawCareTextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
