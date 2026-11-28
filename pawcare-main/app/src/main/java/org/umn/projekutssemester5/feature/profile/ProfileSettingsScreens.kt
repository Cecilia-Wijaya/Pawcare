package org.umn.projekutssemester5.feature.profile

import android.graphics.Bitmap
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.PawCareBackground
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary
import java.io.File
import java.io.FileOutputStream

private const val PROFILE_PREFS = "pawcare_profile_settings"

@Composable
fun EditProfileScreen(onSaved: (String, String, String?) -> Unit) {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences(PROFILE_PREFS, 0) }
    val scope = rememberCoroutineScope()
    var username by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var avatarUri by rememberSaveable {
        mutableStateOf(preferences.getString("avatar_uri", null))
    }
    var isSaving by remember { mutableStateOf(false) }
    var isPhotoOptionsOpen by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            avatarUri = uri.toString()
        }
    }
    val cameraPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            try {
                val imageFile = File(context.filesDir, "profile-avatar.jpg")
                FileOutputStream(imageFile).use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                        error("Could not save the camera photo.")
                    }
                }
                avatarUri = Uri.fromFile(imageFile).toString()
            } catch (error: Exception) {
                Toast.makeText(
                    context,
                    error.message ?: "Could not save the camera photo.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    val cameraPermissionRequest = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            runCatching { cameraPicker.launch(null) }
                .onFailure { error ->
                    Toast.makeText(
                        context,
                        error.message ?: "Could not open the camera.",
                        Toast.LENGTH_LONG
                    ).show()
                }
        } else {
            Toast.makeText(
                context,
                "Camera permission is needed to take a profile photo.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        val user = SupabaseConfig.client.auth.currentUserOrNull()
        email = user?.email.orEmpty()
        username = user?.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
            ?.takeIf(String::isNotBlank)
            ?: email.substringBefore("@")
        phone = user?.userMetadata?.get("phone_number")?.jsonPrimitive?.contentOrNull.orEmpty()
        avatarUri = preferences.getString("avatar_uri", null)
    }

    if (isPhotoOptionsOpen) {
        AlertDialog(
            onDismissRequest = { isPhotoOptionsOpen = false },
            title = {
                Text(
                    text = "Profile photo",
                    fontWeight = FontWeight.Bold,
                    color = PawCareTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingsActionRow(
                        title = "Take a photo",
                        icon = Icons.Outlined.CameraAlt
                    ) {
                        isPhotoOptionsOpen = false
                        when {
                            !context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) -> {
                                Toast.makeText(
                                    context,
                                    "No camera is available on this device.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED -> {
                                runCatching { cameraPicker.launch(null) }
                                    .onFailure { error ->
                                        Toast.makeText(
                                            context,
                                            error.message ?: "Could not open the camera.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                            else -> cameraPermissionRequest.launch(Manifest.permission.CAMERA)
                        }
                    }
                    SettingsActionRow(
                        title = "Choose from gallery",
                        icon = Icons.Outlined.Collections
                    ) {
                        isPhotoOptionsOpen = false
                        galleryPicker.launch(arrayOf("image/*"))
                    }
                    SettingsActionRow(
                        title = "Delete profile photo",
                        icon = Icons.Outlined.Delete,
                        enabled = !avatarUri.isNullOrBlank(),
                        destructive = true
                    ) {
                        avatarUri
                            ?.takeIf { it.startsWith("file:") }
                            ?.let(Uri::parse)
                            ?.path
                            ?.let(::File)
                            ?.takeIf { it.parentFile?.canonicalFile == context.filesDir.canonicalFile }
                            ?.delete()
                        avatarUri = null
                        preferences.edit().remove("avatar_uri").apply()
                        isPhotoOptionsOpen = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isPhotoOptionsOpen = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    SettingsPage {
        Text(
            text = "Edit your profile",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )
        Text(
            text = "Update your PawCare name and profile photo.",
            fontSize = 13.sp,
            color = PawCareTextSecondary
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(PawCareCoralLight),
                contentAlignment = Alignment.Center
            ) {
                ProfileAvatar(
                    uri = avatarUri,
                    name = username,
                    modifier = Modifier.size(112.dp)
                )
            }
            TextButton(onClick = { isPhotoOptionsOpen = true }) {
                Text("Change photo", color = PawCareCoral)
            }
        }

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Username") },
            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
            singleLine = true,
            colors = profileFieldColors()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Phone number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            colors = profileFieldColors()
        )
        OutlinedTextField(
            value = email,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Registered email") },
            readOnly = true,
            singleLine = true,
            colors = profileFieldColors()
        )
        Button(
            onClick = {
                if (username.isBlank()) {
                    Toast.makeText(context, "Username cannot be empty.", Toast.LENGTH_SHORT).show()
                } else {
                    scope.launch {
                        isSaving = true
                        try {
                            SupabaseConfig.client.auth.updateUser {
                                data = buildJsonObject {
                                    put("username", JsonPrimitive(username.trim()))
                                    put("phone_number", JsonPrimitive(phone.trim()))
                                }
                            }
                            preferences.edit().putString("avatar_uri", avatarUri).apply()
                            onSaved(username.trim(), phone.trim(), avatarUri)
                        } catch (error: Exception) {
                            Toast.makeText(
                                context,
                                error.message ?: "Could not save your profile.",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            isSaving = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isSaving,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Save profile")
            }
        }
    }
}

@Composable
fun NotificationPreferencesScreen() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences(PROFILE_PREFS, 0) }
    var rescueUpdates by rememberSaveable {
        mutableStateOf(preferences.getBoolean("notify_rescue", true))
    }
    var adoptionUpdates by rememberSaveable {
        mutableStateOf(preferences.getBoolean("notify_adoption", true))
    }
    var nearbyRescues by rememberSaveable {
        mutableStateOf(preferences.getBoolean("notify_nearby", false))
    }
    var communityNews by rememberSaveable {
        mutableStateOf(preferences.getBoolean("notify_news", false))
    }

    SettingsPage {
        Text(
            text = "Notification preferences",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )
        Text(
            text = "Choose which PawCare updates you want to receive.",
            fontSize = 13.sp,
            color = PawCareTextSecondary
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MintGreenBg
        ) {
            Text(
                text = "Rescue and adoption updates are on by default. You can turn each category on or off anytime.",
                modifier = Modifier.padding(14.dp),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = PawCareTextPrimary
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PreferenceSwitch(
                title = "Rescue report updates",
                description = "Status changes for reports you submitted.",
                checked = rescueUpdates,
                onCheckedChange = {
                    rescueUpdates = it
                    preferences.edit().putBoolean("notify_rescue", it).apply()
                }
            )
            PreferenceSwitch(
                title = "Adoption updates",
                description = "Updates about applications and saved animals.",
                checked = adoptionUpdates,
                onCheckedChange = {
                    adoptionUpdates = it
                    preferences.edit().putBoolean("notify_adoption", it).apply()
                }
            )
            PreferenceSwitch(
                title = "Nearby rescues",
                description = "Rescue requests and animal updates near you.",
                checked = nearbyRescues,
                onCheckedChange = {
                    nearbyRescues = it
                    preferences.edit().putBoolean("notify_nearby", it).apply()
                }
            )
            PreferenceSwitch(
                title = "Community news",
                description = "PawCare announcements and occasional tips.",
                checked = communityNews,
                onCheckedChange = {
                    communityNews = it
                    preferences.edit().putBoolean("notify_news", it).apply()
                }
            )
        }
        Text(
            text = "These preferences are saved on this device. Push notifications will require notification service setup.",
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = PawCareTextSecondary
        )
    }
}

@Composable
fun AccountSettingsScreen(
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var currentEmail by rememberSaveable { mutableStateOf("") }
    var newEmail by rememberSaveable { mutableStateOf("") }
    var currentPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var currentPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var newPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }
    var isChangingEmail by remember { mutableStateOf(false) }
    var isChangingPassword by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        currentEmail = SupabaseConfig.client.auth.currentUserOrNull()?.email.orEmpty()
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            title = { Text("Log out?", fontWeight = FontWeight.Bold) },
            text = { Text("You will need to sign in again to use PawCare.") },
            confirmButton = {
                TextButton(
                    enabled = !isLoggingOut,
                    onClick = {
                        scope.launch {
                            isLoggingOut = true
                            try {
                                SupabaseConfig.client.auth.signOut()
                                onLoggedOut()
                            } catch (error: Exception) {
                                Toast.makeText(
                                    context,
                                    error.message ?: "Could not log out.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isLoggingOut = false
                            }
                        }
                    }
                ) {
                    Text(if (isLoggingOut) "Logging out..." else "Log out", color = PawCareCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    SettingsPage {
        Text(
            text = "Account settings",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = PawCareTextPrimary
        )
        Text(
            text = "Manage your sign-in details and account.",
            fontSize = 13.sp,
            color = PawCareTextSecondary
        )

        SettingsSection(title = "Change email") {
            OutlinedTextField(
                value = currentEmail,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Current email") },
                readOnly = true,
                singleLine = true,
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = newEmail,
                onValueChange = { newEmail = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("New email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = profileFieldColors()
            )
            Button(
                onClick = {
                    if (newEmail.isBlank() || newEmail == currentEmail) {
                        Toast.makeText(context, "Enter a different valid email.", Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        scope.launch {
                            isChangingEmail = true
                            try {
                                SupabaseConfig.client.auth.updateUser {
                                    email = newEmail.trim()
                                }
                                Toast.makeText(
                                    context,
                                    "Check your email to confirm the address change.",
                                    Toast.LENGTH_LONG
                                ).show()
                                newEmail = ""
                            } catch (error: Exception) {
                                Toast.makeText(
                                    context,
                                    error.message ?: "Could not change your email.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isChangingEmail = false
                            }
                        }
                    }
                },
                enabled = !isChangingEmail,
                colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
            ) {
                Text(if (isChangingEmail) "Updating..." else "Update email")
            }
        }

        SettingsSection(title = "Change password") {
            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Current password") },
                visualTransformation = if (currentPasswordVisible) {
                    androidx.compose.ui.text.input.VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    PasswordVisibilityButton(currentPasswordVisible) {
                        currentPasswordVisible = !currentPasswordVisible
                    }
                },
                singleLine = true,
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("New password") },
                visualTransformation = if (newPasswordVisible) {
                    androidx.compose.ui.text.input.VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    PasswordVisibilityButton(newPasswordVisible) {
                        newPasswordVisible = !newPasswordVisible
                    }
                },
                singleLine = true,
                colors = profileFieldColors()
            )
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Confirm new password") },
                visualTransformation = if (confirmPasswordVisible) {
                    androidx.compose.ui.text.input.VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    PasswordVisibilityButton(confirmPasswordVisible) {
                        confirmPasswordVisible = !confirmPasswordVisible
                    }
                },
                singleLine = true,
                colors = profileFieldColors()
            )
            Button(
                onClick = {
                    when {
                        currentPassword.isBlank() || newPassword.isBlank() ->
                            Toast.makeText(
                                context,
                                "Enter your current and new password.",
                                Toast.LENGTH_SHORT
                            ).show()
                        newPassword != confirmPassword ->
                            Toast.makeText(
                                context,
                                "New passwords do not match.",
                                Toast.LENGTH_SHORT
                            ).show()
                        newPassword.length < 6 ->
                            Toast.makeText(
                                context,
                                "New password must be at least 6 characters.",
                                Toast.LENGTH_SHORT
                            ).show()
                        else -> scope.launch {
                            isChangingPassword = true
                            try {
                                val email = SupabaseConfig.client.auth.currentUserOrNull()?.email
                                    ?: error("No signed-in email was found.")
                                SupabaseConfig.client.auth.signInWith(Email) {
                                    this.email = email
                                    password = currentPassword
                                }
                                SupabaseConfig.client.auth.updateUser {
                                    password = newPassword
                                }
                                currentPassword = ""
                                newPassword = ""
                                confirmPassword = ""
                                Toast.makeText(
                                    context,
                                    "Password updated successfully.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (error: Exception) {
                                Toast.makeText(
                                    context,
                                    error.message ?: "Could not verify or update your password.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isChangingPassword = false
                            }
                        }
                    }
                },
                enabled = !isChangingPassword,
                colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
            ) {
                Text(if (isChangingPassword) "Updating..." else "Update password")
            }
            Text(
                text = "Your current password is checked before it is changed.",
                fontSize = 11.sp,
                color = PawCareTextSecondary
            )
        }

        Button(
            onClick = { showLogoutConfirmation = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFE7E2),
                contentColor = PawCareCoral
            )
        ) {
            Icon(Icons.Outlined.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log out")
        }
    }
}

@Composable
private fun SettingsPage(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawCareBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = { content() }
    )
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PawCareTextPrimary
                )
                content()
            }
        )
    }
}

@Composable
private fun PreferenceSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PawCareTextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = PawCareTextSecondary
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean = true,
    destructive: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (destructive) Color(0xFFFFE7E2) else Color(0xFFF2F3F6),
            contentColor = if (destructive) PawCareCoral else PawCareTextPrimary,
            disabledContainerColor = Color(0xFFF5F5F5),
            disabledContentColor = PawCareTextSecondary
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled && !destructive) PawCareCoral else PawCareTextSecondary
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            color = if (enabled && destructive) PawCareCoral else PawCareTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ProfileAvatar(
    uri: String?,
    name: String,
    modifier: Modifier = Modifier
) {
    if (!uri.isNullOrBlank()) {
        AsyncImage(
            model = uri,
            contentDescription = "Profile photo",
            modifier = modifier
                .clip(CircleShape)
                .background(PawCareCoralLight),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(PawCareCoralLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = profileInitials(name),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareCoral
            )
        }
    }
}

@Composable
private fun profileFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PawCareTextPrimary,
    unfocusedTextColor = PawCareTextPrimary,
    disabledTextColor = PawCareTextSecondary,
    focusedLabelColor = PawCareCoral,
    unfocusedLabelColor = PawCareTextSecondary,
    focusedLeadingIconColor = PawCareCoral,
    unfocusedLeadingIconColor = PawCareTextSecondary,
    focusedBorderColor = PawCareCoral,
    unfocusedBorderColor = PawCareBorder,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = Color(0xFFF1F2F4),
    cursorColor = PawCareCoral
)

@Composable
private fun PasswordVisibilityButton(
    isVisible: Boolean,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isVisible) {
                Icons.Outlined.Visibility
            } else {
                Icons.Outlined.VisibilityOff
            },
            contentDescription = if (isVisible) "Hide password" else "Show password",
            tint = PawCareTextSecondary
        )
    }
}

private fun profileInitials(name: String): String =
    name.split(Regex("[\\s._-]+"))
        .filter(String::isNotBlank)
        .take(2)
        .mapNotNull { it.firstOrNull() }
        .joinToString("")
        .uppercase()
