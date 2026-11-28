package org.umn.projekutssemester5.feature.adoption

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.feature.reports.components.ReportPrimaryButton
import org.umn.projekutssemester5.feature.reports.components.ReportSecondaryButton
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import org.umn.projekutssemester5.ui.theme.SoftGreenText

@Composable
fun AdoptionSuccessScreen(
    petName: String,
    ownerName: String,
    onBackToHome: () -> Unit,
    onViewAdoptionFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Back press goes to home, not back into the form
    BackHandler(onBack = onBackToHome)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FA))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 32.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Success Badge ────────────────────────────────────────────────
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(140.dp)
        ) {
            // Outer glow ring
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(MintGreenBg.copy(alpha = 0.4f))
            )
            // Middle ring
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .background(MintGreenBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Pets,
                    contentDescription = null,
                    tint = SoftGreenText,
                    modifier = Modifier.size(50.dp)
                )
            }
            // Check badge
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MintGreenText),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // ── Celebration Text ─────────────────────────────────────────────
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Listing Submitted!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary,
                textAlign = TextAlign.Center
            )

            Text(
                text = if (petName.isNotBlank()) {
                    "Thank you, ${ownerName.ifBlank { "You" }}! The adoption listing for $petName has been successfully submitted and is currently under review."
                } else {
                    "Thank you! Your adoption listing has been successfully submitted and is currently under review."
                },
                fontSize = 14.sp,
                color = PawCareTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 21.sp
            )
        }

        // ── Info Card: What Happens Next ─────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, PawCareBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "WHAT HAPPENS NEXT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareCoral,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(14.dp))

                SuccessStepItem(
                    icon = Icons.Outlined.CheckCircle,
                    iconTint = MintGreenText,
                    title = "Listing Received",
                    subtitle = "Your adoption listing has been successfully recorded in our system."
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = PawCareBorder
                )

                SuccessStepItem(
                    icon = Icons.Outlined.People,
                    iconTint = Color(0xFF0284C7),
                    title = "Potential Adopters",
                    subtitle = "Interested adopters will contact you directly via the phone number provided."
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = PawCareBorder
                )

                SuccessStepItem(
                    icon = Icons.Outlined.Schedule,
                    iconTint = Color(0xFFD97706),
                    title = "Adoption Process",
                    subtitle = "Keep your WhatsApp or phone active so you don't miss messages from potential adopters."
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = PawCareBorder
                )

                SuccessStepItem(
                    icon = Icons.Filled.Favorite,
                    iconTint = PawCareCoral,
                    title = "Pet Finds a New Home",
                    subtitle = "We hope ${petName.ifBlank { "your pet" }} finds a loving forever family soon! 🐾"
                )
            }
        }

        // ── Tip Banner ───────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PawCareCoralLight.copy(alpha = 0.35f))
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = PawCareCoralDark,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "You can view listed pets in the Adoption Feed menu.",
                fontSize = 13.sp,
                color = PawCareCoralDark,
                lineHeight = 19.sp
            )
        }

        // ── Action Buttons ───────────────────────────────────────────────
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReportPrimaryButton(
                text = "View Adoption Feed",
                onClick = onViewAdoptionFeed,
                containerColor = PawCareCoralDark,
                leadingIcon = Icons.Filled.Pets
            )

            ReportSecondaryButton(
                text = "Back to Home",
                onClick = onBackToHome
            )
        }
    }
}

@Composable
private fun SuccessStepItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = PawCareTextSecondary,
                lineHeight = 17.sp
            )
        }
    }
}
