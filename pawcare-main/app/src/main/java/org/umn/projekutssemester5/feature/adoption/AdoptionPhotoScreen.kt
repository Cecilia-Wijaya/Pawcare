package org.umn.projekutssemester5.feature.adoption

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.feature.reports.CameraPreview
import org.umn.projekutssemester5.feature.reports.capturePhoto
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun AdoptionPhotoScreen(
    uiState: AdoptionFormUiState,
    onPhotoCaptured: (android.graphics.Bitmap) -> Unit,
    onPhotoPicked: (android.net.Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasPhoto = uiState.hasPhoto

    var hasCameraPermission by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(context, "Camera permission is required to take photos", Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        val result = context.checkSelfPermission(Manifest.permission.CAMERA)
        hasCameraPermission = result == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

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
            currentStep = 2,
            totalSteps = 3,
            label = "PET PHOTO"
        )

        // Header
        Column {
            Text(
                text = "Pet Photo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Add a photo of the pet to be adopted so potential adopters can view it.",
                fontSize = 13.sp,
                color = PawCareTextSecondary,
                lineHeight = 19.sp
            )
        }

        // Photo Preview Area
        AdoptionPhotoPreviewCard(
            uiState = uiState,
            imageCapture = imageCapture,
            hasCameraPermission = hasCameraPermission,
            flashOn = flashOn
        )

        // Controls: Gallery, Capture, Flash
        if (!hasPhoto) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, PawCareBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Gallery
                        AdoptionPhotoControl(
                            icon = Icons.Filled.PhotoLibrary,
                            label = "Gallery",
                            onClick = { galleryLauncher.launch("image/*") }
                        )

                        // Capture button
                        AdoptionCaptureButton(
                            isCaptured = false,
                            onClick = {
                                if (!hasCameraPermission) {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                    return@AdoptionCaptureButton
                                }
                                capturePhoto(
                                    context = context,
                                    imageCapture = imageCapture,
                                    onPhotoCaptured = onPhotoCaptured,
                                    onError = { e ->
                                        Toast.makeText(
                                            context,
                                            "Failed to capture photo: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        )

                        // Flash toggle
                        AdoptionPhotoControl(
                            icon = if (flashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            label = if (flashOn) "Flash On" else "Flash Off",
                            onClick = { flashOn = !flashOn }
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Tip row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF9FAFB))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = PawCareCoral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Point your camera at the pet and tap Take Photo.",
                            fontSize = 12.sp,
                            color = PawCareTextSecondary,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        } else {
            // Photo already taken — show Change / Remove options
            AdoptionFormCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Change Photo
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PawCareCoral)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = PawCareCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Change Photo",
                            color = PawCareCoral,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Remove Photo
                    OutlinedButton(
                        onClick = onRemovePhoto,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFEF4444))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Remove Photo",
                            color = Color(0xFFEF4444),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Tips after photo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF0FDF4))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF16A34A),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Photo added successfully! You can change or remove it.",
                        fontSize = 12.sp,
                        color = Color(0xFF15803D),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Action Buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = "Continue to Health & Traits",
                onClick = onContinue,
                enabled = hasPhoto,
                containerColor = PawCareCoralDark,
                leadingIcon = Icons.Filled.Check
            )

            if (!hasPhoto) {
                Text(
                    text = "Add a photo to continue",
                    fontSize = 12.sp,
                    color = PawCareTextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            ReportSecondaryButton(
                text = "Back",
                onClick = onBack
            )
        }
    }
}

@Composable
private fun AdoptionPhotoPreviewCard(
    uiState: AdoptionFormUiState,
    imageCapture: ImageCapture,
    hasCameraPermission: Boolean,
    flashOn: Boolean,
    modifier: Modifier = Modifier
) {
    val hasPhoto = uiState.hasPhoto

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(PawCareCoral, PawCareCoralDark))
            )
    ) {
        if (hasPhoto) {
            val imageModel: Any? = uiState.capturedBitmap ?: uiState.pickedImageUri
            if (imageModel != null) {
                if (uiState.capturedBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = uiState.capturedBitmap.asImageBitmap(),
                        contentDescription = "Pet photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = uiState.pickedImageUri,
                        contentDescription = "Pet photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else if (hasCameraPermission) {
            CameraPreview(
                imageCapture = imageCapture,
                lensFacing = CameraSelector.LENS_FACING_BACK,
                torchEnabled = flashOn,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Camera permission required",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        }
    }
}

@Composable
private fun AdoptionPhotoControl(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF1F3F5),
        modifier = Modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PawCareTextPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(text = label, fontSize = 11.sp, color = PawCareTextSecondary)
        }
    }
}

@Composable
private fun AdoptionCaptureButton(
    isCaptured: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = PawCareCoralDark,
        modifier = Modifier.size(68.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = if (isCaptured) Icons.Filled.Close else Icons.Filled.CameraAlt,
                contentDescription = if (isCaptured) "Retake" else "Take Photo",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
