package org.umn.projekutssemester5.feature.reports

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import org.umn.projekutssemester5.feature.reports.components.AnimalPhotoPlaceholder
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportStepIndicator
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun TakePhotoScreen(
    uiState: ReportUiState,
    onCapturePhoto: (android.graphics.Bitmap) -> Unit,
    onPickPhoto: (android.net.Uri) -> Unit,
    onRetake: () -> Unit,
    onUsePhoto: () -> Unit,
    onToggleFlash: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCaptured = uiState.photoStatus == PhotoStatus.CAPTURED

    //Permission state
    var hasCameraPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(context, "Camera permission is required to take photos", Toast.LENGTH_LONG).show()
        }
    }

    // Check permission on first composition
    LaunchedEffect(Unit) {
        val result = context.checkSelfPermission(Manifest.permission.CAMERA)
        if (result == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            hasCameraPermission = true
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    //CameraX ImageCapture instance
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    // Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onPickPhoto(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ReportStepIndicator(
            currentStep = ReportFlow.STEP_PHOTO,
            totalSteps = ReportFlow.TOTAL_STEPS,
            label = ReportFlow.STEP_LABEL
        )

        Column {
            Text(
                text = "Take a clear photo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (hasCameraPermission) {
                    "Tap Capture to take a photo of the animal."
                } else {
                    "Camera permission is needed. Tap the button below to grant access."
                },
                fontSize = 14.sp,
                color = PawCareTextSecondary
            )
        }

        // Camera preview / captured photo area
        PhotoPreview(
            uiState = uiState,
            imageCapture = imageCapture,
            hasCameraPermission = hasCameraPermission,
            modifier = Modifier.fillMaxWidth()
        )

        //Controls: Gallery, Capture, Flash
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
                    // Gallery button - aktif, buka galeri
                    PhotoControl(
                        icon = Icons.Filled.PhotoLibrary,
                        label = "Gallery",
                        onClick = {
                            galleryLauncher.launch("image/*")
                        }
                    )

                    // Capture / Retake button
                    CaptureButton(
                        isCaptured = isCaptured,
                        onClick = {
                            if (isCaptured) {
                                onRetake()
                            } else {
                                if (!hasCameraPermission) {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                    return@CaptureButton
                                }
                                capturePhoto(
                                    context = context,
                                    imageCapture = imageCapture,
                                    onPhotoCaptured = onCapturePhoto,
                                    onError = { e ->
                                        Toast.makeText(
                                            context,
                                            "Capture failed: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        }
                    )

                    // Flash toggle - aktif
                    PhotoControl(
                        icon = if (uiState.flashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        label = "Flash",
                        onClick = onToggleFlash
                    )
                }

                Spacer(Modifier.height(14.dp))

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
                        text = if (isCaptured) {
                            "Photo captured! You can retake or continue."
                        } else {
                            "Point your camera at the animal and tap Capture."
                        },
                        fontSize = 12.sp,
                        color = PawCareTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Action buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = "Continue",
                onClick = onUsePhoto,
                enabled = isCaptured,
                containerColor = PawCareCoralDark,
                leadingIcon = Icons.Filled.Check
            )

            Text(
                text = if (isCaptured) {
                    "Photo attached successfully"
                } else {
                    "Take a photo to continue"
                },
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


// Private composables — tampilan tetap sama, hanya isi yang berubah

@Composable
private fun PhotoPreview(
    uiState: ReportUiState,
    imageCapture: ImageCapture,
    hasCameraPermission: Boolean,
    modifier: Modifier = Modifier
) {
    val isCaptured = uiState.photoStatus == PhotoStatus.CAPTURED

    Box(
        modifier = modifier
            .height(380.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(PawCareCoral, PawCareCoralDark)
                )
            )
    ) {
        if (isCaptured) {
            // Tampilkan foto yang sudah diambil
            val imageModel: Any? =
                uiState.capturedBitmap ?: uiState.pickedImageUri

            if (imageModel != null) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "Animal photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AnimalPhotoPlaceholder(
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 96.dp
                )
            }
        } else if (hasCameraPermission) {
            // Live camera preview
            CameraPreview(
                imageCapture = imageCapture,
                lensFacing = CameraSelector.LENS_FACING_BACK,
                torchEnabled = uiState.flashOn,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            //  Belum ada izin kamera
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Camera permission needed",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Grant camera access to take photos",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Sudut frame bidik putih (viewfinder corners)
        if (!isCaptured) {
            ViewfinderCorners(
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxSize()
            )
        }

        // Pill status di pojok kiri atas
        ViewfinderPill(
            text = when {
                isCaptured -> "Photo captured"
                hasCameraPermission -> "Camera ready"
                else -> "Camera not enabled"
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
    }
}

@Composable
private fun ViewfinderPill(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

@Composable
private fun ViewfinderCorners(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val length = 28.dp.toPx()
        val stroke = 3.dp.toPx()
        val inset = 44.dp.toPx()
        val right = size.width - inset
        val bottom = size.height - inset

        drawLine(color, Offset(inset, inset), Offset(inset + length, inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(inset, inset), Offset(inset, inset + length), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, inset), Offset(right - length, inset), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, inset), Offset(right, inset + length), stroke, StrokeCap.Round)
        drawLine(color, Offset(inset, bottom), Offset(inset + length, bottom), stroke, StrokeCap.Round)
        drawLine(color, Offset(inset, bottom), Offset(inset, bottom - length), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right - length, bottom), stroke, StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right, bottom - length), stroke, StrokeCap.Round)
    }
}


// Tombol kontrol foto (Gallery / Flash) — AKTIF, bisa diklik.

@Composable
private fun PhotoControl(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFF3F4F6)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = PawCareTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = PawCareTextSecondary
        )
    }
}

@Composable
private fun CaptureButton(
    isCaptured: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isCaptured) Color(0xFFDC2626) else PawCareCoralDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isCaptured) Icons.Filled.Close else Icons.Filled.CameraAlt,
                contentDescription = if (isCaptured) "Retake photo" else "Capture photo",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (isCaptured) "Retake" else "Capture",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )
    }
}
