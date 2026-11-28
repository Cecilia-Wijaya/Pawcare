package org.umn.projekutssemester5.feature.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun ProfileScreenPlaceholder(
    onReportsClick: () -> Unit = {},
    onAdoptionClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onAccountSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    val preferences = context.getSharedPreferences("pawcare_profile_settings", 0)
    var avatarUri by rememberSaveable {
        mutableStateOf(preferences.getString("avatar_uri", null))
    }

    LaunchedEffect(Unit) {
        val user = SupabaseConfig.client.auth.currentUserOrNull()
        email = user?.email.orEmpty()
        name = user?.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?.let(::formatUsername)
            ?: usernameFromEmail(email)
        phone = user?.userMetadata?.get("phone_number")?.jsonPrimitive?.contentOrNull.orEmpty()
        avatarUri = preferences.getString("avatar_uri", null)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = PawCareBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileHeroCard(
                name = name,
                phone = phone,
                avatarUri = avatarUri,
                onEdit = onEditProfileClick,
                onShare = {
                    Toast.makeText(context, "Profile sharing is not available yet.", Toast.LENGTH_SHORT)
                        .show()
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileStat(
                    value = "3",
                    label = "Reports\nSubmitted",
                    valueColor = PawCareCoral,
                    modifier = Modifier.weight(1f)
                )
                ProfileStat(
                    value = "1",
                    label = "Animal\nAdopted",
                    valueColor = MintGreenText,
                    modifier = Modifier.weight(1f)
                )
                ProfileStat(
                    value = "12",
                    label = "Rescues\nSupported",
                    valueColor = Color(0xFF69549A),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text(
                    text = "RESCUE ACTIVITY",
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = PawCareTextSecondary
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ProfileActivityRow(
                            title = "My Reports",
                            description = "Field submissions & tracking",
                            status = "2 active",
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            iconTint = PawCareCoral,
                            iconBackground = Color(0xFFFFE5DF),
                            onClick = onReportsClick
                        )
                        ProfileActivityRow(
                            title = "Adoption Application",
                            description = "Status of your pet request",
                            status = "1 under review",
                            icon = Icons.Filled.Favorite,
                            iconTint = Color(0xFF087856),
                            iconBackground = Color(0xFFB5F0D8),
                            onClick = onAdoptionClick
                        )
                        ProfileActivityRow(
                            title = "Saved Animals",
                            description = "Bookmarked pets awaiting a home",
                            status = "4 saved",
                            icon = Icons.Outlined.BookmarkBorder,
                            iconTint = Color(0xFF6946A0),
                            iconBackground = Color(0xFFE9DDF7),
                            onClick = onAdoptionClick
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text(
                    text = "PREFERENCES",
                    modifier = Modifier.padding(start = 4.dp, top = 1.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = PawCareTextSecondary
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        ProfileSettingRow(
                            title = "Notification Preferences",
                            icon = Icons.Outlined.Notifications,
                            onClick = onNotificationsClick
                        )
                        ProfileSettingRow(
                            title = "Account Settings",
                            icon = Icons.Outlined.Tune,
                            onClick = onAccountSettingsClick
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfileHeroCard(
    name: String,
    phone: String,
    avatarUri: String?,
    onEdit: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xFFF0FBF6), Color(0xFFFFF5F1))
                    )
                )
                .padding(horizontal = 22.dp, vertical = 21.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                Surface(
                    modifier = Modifier.size(96.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Box(modifier = Modifier.padding(3.dp)) {
                        ProfileAvatar(
                            uri = avatarUri,
                            name = name,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(MintGreenText),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = "Verified rescuer",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = name,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(5.dp))
            Surface(shape = CircleShape, color = MintGreenBg) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = null,
                        tint = MintGreenText,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Active Community Rescuer",
                        fontSize = 12.sp,
                        color = MintGreenText
                    )
                }
            }
            if (phone.isNotBlank()) {
                Spacer(modifier = Modifier.height(7.dp))
                Text(text = phone, fontSize = 12.sp, color = PawCareTextSecondary)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE9EBF0),
                        contentColor = PawCareTextPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Edit Profile", fontSize = 13.sp)
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE9EBF0))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Share profile",
                        tint = PawCareTextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(88.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Text(
                text = label,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                color = PawCareTextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileActivityRow(
    title: String,
    description: String,
    status: String,
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 10.sp,
                color = PawCareTextSecondary
            )
        }
        Surface(shape = CircleShape, color = iconBackground.copy(alpha = 0.7f)) {
            Text(
                text = status,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                fontSize = 9.sp,
                color = iconTint
            )
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = PawCareCoralLight,
            modifier = Modifier
                .padding(start = 3.dp)
                .size(20.dp)
        )
    }
}

@Composable
private fun ProfileSettingRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PawCareCoral,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.width(13.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = PawCareTextPrimary
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = PawCareTextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }

}

private fun usernameFromEmail(email: String): String =
    formatUsername(email.substringBefore("@"))

private fun formatUsername(username: String): String {
    val words = username.trim().replace(Regex("[._-]+"), " ").trim()
        .split(Regex("\\s+"))
        .filter(String::isNotBlank)
    return words.joinToString(" ") { word ->
        word.replaceFirstChar { character ->
            if (character.isLowerCase()) character.titlecase() else character.toString()
        }
    }
}
