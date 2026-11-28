package org.umn.projekutssemester5.feature.reports

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.feature.reports.components.ReportCard
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenText

/**
 * Step 7 - Report Sent!
 * Data laporan diambil berdasarkan reportId yang dikirim lewat argumen navigasi.
 */
@Composable
fun ReportSentScreen(
    report: SubmittedReport,
    onTrackReport: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Tombol back sistem diarahkan ke Home supaya tidak kembali ke form
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 16.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Badge sukses
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(124.dp)) {
            Box(
                modifier = Modifier
                    .size(124.dp)
                    .clip(CircleShape)
                    .background(MintGreenBg.copy(alpha = 0.45f))
            )
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(MintGreenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = null,
                    tint = SoftGreenText,
                    modifier = Modifier.size(44.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 10.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MintGreenText),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Text(
            text = "Report Sent!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )
        Text(
            text = "Rescuers nearby have been notified and will verify the report shortly.",
            fontSize = 14.sp,
            color = PawCareTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        ReportCard {
            // Nomor laporan + status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Description,
                    contentDescription = null,
                    tint = PawCareTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Report #${report.id}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = report.statusLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MintGreenText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MintGreenBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = PawCareBorder)
            Spacer(modifier = Modifier.height(14.dp))

            // ETA
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircleIcon(icon = Icons.Outlined.Schedule)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Shelter Volunteer Response",
                        fontSize = 12.sp,
                        color = PawCareTextSecondary
                    )
                    Text(
                        text = report.etaText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lokasi + prioritas
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = PawCareCoral,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = report.locationShort,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PawCareTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = report.priorityLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = PawCareBorder)
            Spacer(modifier = Modifier.height(14.dp))

            // Relawan terdekat
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PawCareCoralLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = report.volunteerName.first().toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareCoral
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.volunteerName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                    Text(
                        text = report.volunteerUnit,
                        fontSize = 12.sp,
                        color = PawCareTextSecondary
                    )
                }
                Text(
                    text = report.volunteerDistance,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGreenText
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = SoftGreenText,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Keep your phone nearby. You may receive a direct SMS or call if volunteers need gate access.",
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                lineHeight = 16.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReportPrimaryButton(
                text = "Track Report",
                onClick = onTrackReport,
                leadingIcon = Icons.Filled.MyLocation
            )
            ReportSecondaryButton(
                text = "Back to Home",
                onClick = onBackToHome,
                leadingIcon = Icons.Outlined.Home
            )
        }
    }
}

@Composable
private fun CircleIcon(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PawCareTextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}
