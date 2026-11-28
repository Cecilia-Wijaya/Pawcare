package org.umn.projekutssemester5.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

/**
 * Shared global header component for PawCare application.
 *
 * The white background Surface fills the full top edge (including status bar area),
 * while statusBarsPadding() is applied to inner content Row so logo, title, and buttons stay in position.
 *
 * @param title Primary title displayed in header. Defaults to "PawCare".
 * @param subtitle Secondary subtitle text (e.g., "Adoption Feed").
 * @param showBackButton True if screen requires a back button (e.g., Animal Detail).
 * @param modifier Composable modifier.
 * @param onBackClick Action triggered when clicking the back button.
 * @param onNotificationClick Action triggered when clicking the notification bell icon.
 * @param onProfileClick Action triggered when clicking the profile picture avatar.
 */
@Composable
fun PawCareHeader(
    title: String = "PawCare",
    subtitle: String? = "Adoption Feed",
    showBackButton: Boolean = false,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    hasUnreadNotification: Boolean = true
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PawCareTextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                }
            } else {
                // Paw icon logo
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PawCareCoralLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = "PawCare Logo",
                        tint = PawCareCoral,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PawCareTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Right side: Notification Bell & Profile Avatar
            IconButton(onClick = onNotificationClick) {
                BadgedBox(
                    badge = {
                        if (hasUnreadNotification) {
                            Badge(
                                containerColor = PawCareCoral,
                                modifier = Modifier.size(8.dp)
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = PawCareTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Profile Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PawCareBorder)
                    .clickable(onClick = onProfileClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "User Profile",
                    tint = PawCareTextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PawCareHeaderFeedPreview() {
    PawCareHeader(
        title = "PawCare",
        subtitle = "Adoption Feed",
        showBackButton = false
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PawCareHeaderDetailPreview() {
    PawCareHeader(
        title = "Animal Detail",
        subtitle = "Animal Detail",
        showBackButton = true
    )
}
