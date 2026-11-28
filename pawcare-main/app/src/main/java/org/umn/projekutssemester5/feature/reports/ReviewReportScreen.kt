package org.umn.projekutssemester5.feature.reports

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.feature.reports.components.AnimalPhotoPlaceholder
import org.umn.projekutssemester5.feature.reports.components.InfoBanner
import org.umn.projekutssemester5.feature.reports.components.ReportCard
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.feature.reports.components.RescueLocationMap
import org.umn.projekutssemester5.feature.reports.components.SectionLabel
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenText

@Composable
fun ReviewReportScreen(
    uiState: ReportUiState,
    onEditPhoto: () -> Unit,
    onEditCondition: () -> Unit,
    onEditNotes: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onLocationChange: (Double, Double, String?, String?) -> Unit = { _, _, _, _ -> },
    onSubmit: () -> Unit,
    onSaveDraft: () -> Unit,
    onReportSubmitted: (String) -> Unit,
    onSubmissionHandled: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    var phoneFocused by remember { mutableStateOf(false) }
    var phoneTouched by remember { mutableStateOf(false) }
    var emailFocused by remember { mutableStateOf(false) }
    var emailTouched by remember { mutableStateOf(false) }

    val showPhoneError = (phoneTouched || uiState.submitAttempted) && uiState.phoneError != null
    val showEmailError = (emailTouched || uiState.submitAttempted) && uiState.emailError != null

    LaunchedEffect(uiState.submittedReportId) {
        uiState.submittedReportId?.let { reportId ->
            onReportSubmitted(reportId)
            onSubmissionHandled()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Review Report",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Verify details before dispatching rescuers.",
                fontSize = 13.sp,
                color = PawCareTextSecondary
            )
        }

        ReportCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReportAnimalPhoto(
                    uiState = uiState,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.animalLabel,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PawCareTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = null,
                            tint = PawCareTextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (uiState.photoStatus == PhotoStatus.CAPTURED) {
                                "1 Photo attached"
                            } else {
                                "No photo attached"
                            },
                            fontSize = 11.sp,
                            color = PawCareTextSecondary
                        )
                    }
                }

                EditAction(onClick = onEditPhoto)
            }

            SectionDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(
                    text = "CONDITION STATUS",
                    modifier = Modifier.weight(1f)
                )
                EditAction(onClick = onEditCondition)
            }

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "✱  ${uiState.conditionLabel}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoralDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PawCareCoralLight)
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            )

            SectionDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(
                    text = "RESCUE LOCATION",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = uiState.locationTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                    Text(
                        text = uiState.locationSubtitle,
                        fontSize = 11.sp,
                        color = PawCareTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            RescueLocationMap(
                latitude = uiState.latitude,
                longitude = uiState.longitude,
                locationTitle = uiState.locationTitle,
                locationSubtitle = uiState.locationSubtitle,
                locationAccuracy = uiState.locationAccuracy,
                onLocationChanged = { lat, lon, title, sub ->
                    onLocationChange(lat, lon, title, sub)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )

            SectionDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionLabel(
                    text = "FIELD NOTE",
                    modifier = Modifier.weight(1f)
                )
                EditAction(onClick = onEditNotes)
            }

            Spacer(modifier = Modifier.height(7.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.ChatBubbleOutline,
                    contentDescription = null,
                    tint = SoftGreenText,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = if (uiState.notes.isBlank()) {
                        "No additional notes"
                    } else {
                        "“${uiState.notes}”"
                    },
                    fontSize = 12.sp,
                    fontStyle = if (uiState.notes.isBlank()) {
                        FontStyle.Italic
                    } else {
                        FontStyle.Normal
                    },
                    color = if (uiState.notes.isBlank()) {
                        PawCareTextSecondary
                    } else {
                        PawCareTextPrimary
                    }
                )
            }
        }

        ReportCard {
            SectionLabel(text = "REPORTER CONTACT")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Volunteers may contact you if they need more details.",
                fontSize = 11.sp,
                color = PawCareTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.contactPhone,
                onValueChange = onPhoneChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focus ->
                        if (phoneFocused && !focus.isFocused) {
                            phoneTouched = true
                        }
                        phoneFocused = focus.isFocused
                    },
                label = { Text("Phone number *") },
                placeholder = { Text("e.g. 081234567890") },
                leadingIcon = {
                    Icon(Icons.Outlined.Phone, contentDescription = null)
                },
                singleLine = true,
                isError = showPhoneError,
                supportingText = {
                    Text(
                        if (showPhoneError) {
                            uiState.phoneError.orEmpty()
                        } else {
                            "Digits only (${ReportValidator.PHONE_MIN}–${ReportValidator.PHONE_MAX})"
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(13.dp)
            )

            Spacer(modifier = Modifier.height(3.dp))

            OutlinedTextField(
                value = uiState.contactEmail,
                onValueChange = onEmailChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focus ->
                        if (emailFocused && !focus.isFocused) {
                            emailTouched = true
                        }
                        emailFocused = focus.isFocused
                    },
                label = { Text("Email (optional)") },
                placeholder = { Text("name@example.com") },
                leadingIcon = {
                    Icon(Icons.Outlined.Email, contentDescription = null)
                },
                singleLine = true,
                isError = showEmailError,
                supportingText = {
                    Text(
                        if (showEmailError) {
                            uiState.emailError.orEmpty()
                        } else {
                            "For report updates"
                        }
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                shape = RoundedCornerShape(13.dp)
            )
        }

        val unit = ReportRepository.nearestUnit

        InfoBanner(icon = Icons.Filled.NearMe) {
            Text(
                text = unit.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Text(
                text = "${unit.teamsNearby} • Est. response ${unit.responseTime}",
                fontSize = 11.sp,
                color = SoftGreenText
            )
        }

        if (uiState.submitAttempted && !uiState.isFormValid) {
            Text(
                text = "Please complete the required fields above before submitting.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = PawCareCoralDark
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = if (uiState.isSubmitting) {
                    "Submitting…"
                } else {
                    "Submit Emergency Report"
                },
                onClick = {
                    focusManager.clearFocus()
                    onSubmit()
                },
                isLoading = uiState.isSubmitting,
                leadingIcon = Icons.Outlined.CheckCircle
            )

            ReportSecondaryButton(
                text = "Save as Draft",
                onClick = onSaveDraft,
                enabled = !uiState.isSubmitting,
                leadingIcon = Icons.Outlined.BookmarkBorder
            )
        }
    }
}

@Composable
private fun ReportAnimalPhoto(
    uiState: ReportUiState,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        when {
            uiState.capturedBitmap != null -> {
                Image(
                    bitmap = uiState.capturedBitmap.asImageBitmap(),
                    contentDescription = "Report animal photo",
                    modifier = Modifier.fillMaxSize()
                )
            }

            uiState.pickedImageUri != null -> {
                AsyncImage(
                    model = uiState.pickedImageUri,
                    contentDescription = "Report animal photo",
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                AnimalPhotoPlaceholder(
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 28.dp
                )
            }
        }
    }
}

@Composable
private fun SectionDivider() {
    Spacer(modifier = Modifier.height(12.dp))
    HorizontalDivider(color = PawCareBorder)
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun EditAction(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Edit",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareCoral
        )
        Spacer(modifier = Modifier.width(3.dp))
        Icon(
            imageVector = Icons.Filled.Edit,
            contentDescription = "Edit",
            tint = PawCareCoral,
            modifier = Modifier.size(11.dp)
        )
    }
}