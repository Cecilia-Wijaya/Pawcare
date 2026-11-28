package org.umn.projekutssemester5.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.exceptions.RestException
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.umn.projekutssemester5.data.remote.SupabaseConfig
import org.umn.projekutssemester5.ui.theme.MintGreenBg
import org.umn.projekutssemester5.ui.theme.MintGreenText
import org.umn.projekutssemester5.ui.theme.PawCareBorder
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import org.umn.projekutssemester5.ui.theme.PawCareCoralDark
import org.umn.projekutssemester5.ui.theme.PawCareCoralLight
import org.umn.projekutssemester5.ui.theme.PawCareSurface
import org.umn.projekutssemester5.ui.theme.PawCareTextPrimary
import org.umn.projekutssemester5.ui.theme.PawCareTextSecondary

@Composable
fun SplashScreen(onFinished: (hasActiveSession: Boolean) -> Unit) {
    LaunchedEffect(Unit) { //compose coroutine, jalan sekali pas screen load
        SupabaseConfig.client.auth.awaitInitialization() //nunggi supabase auth sdk selesai baca session dari lokal storage
        delay(1_800)
        onFinished(SupabaseConfig.client.auth.currentSessionOrNull() != null) //cek apakah user masih login
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8F5), Color(0xFFFFFDFB), Color(0xFFFFF6F2))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(142.dp)
                        .clip(CircleShape)
                        .background(PawCareCoral.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White, Color(0xFFFFEDE7))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pets,
                            contentDescription = "PawCare",
                            tint = PawCareCoral,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp, end = 12.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE7F5EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF42A978))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "PawCare",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = PawCareTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Helping animals find a home.",
                fontSize = 14.sp,
                color = PawCareTextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SplashBadge("Find Rescues")
                SplashBadge("Compassionate Care")
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "A Community Connection",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawCareTextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Together for every paw",
                fontSize = 10.sp,
                color = PawCareTextSecondary.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun SplashBadge(label: String) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, PawCareBorder.copy(alpha = 0.7f))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            fontSize = 10.sp,
            color = PawCareTextSecondary
        )
    }
}

@Composable
fun LoginScreen(onAuthenticated: () -> Unit) {
    var isCreatingAccount by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFFFF9F6), Color(0xFFFFFDFC), Color(0xFFFFF8F5))
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(PawCareCoralLight.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pets,
                        contentDescription = "PawCare",
                        tint = PawCareCoralDark,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isCreatingAccount) "Create an account" else "Welcome back",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = PawCareTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isCreatingAccount) {
                        "Join PawCare and help animals find a home."
                    } else {
                        "Sign in to rescue animals and make a difference."
                    },
                    fontSize = 12.sp,
                    color = PawCareTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF0EFF0))
                        .padding(4.dp)
                ) {
                    AuthTab(
                        label = "Sign In",
                        selected = !isCreatingAccount,
                        modifier = Modifier.weight(1f)
                    ) {
                        isCreatingAccount = false
                    }
                    AuthTab(
                        label = "Create Account",
                        selected = isCreatingAccount,
                        modifier = Modifier.weight(1f)
                    ) {
                        isCreatingAccount = true
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                AuthFieldLabel("Email Address")
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("your.email@example.com", fontSize = 13.sp)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = authFieldColors()
                )

                Spacer(modifier = Modifier.height(11.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AuthFieldLabel("Password", modifier = Modifier.weight(1f))
                    if (!isCreatingAccount) {
                        TextButton(
                            onClick = {
                                coroutineScope.launch {
                                    showAuthMessage(
                                        snackbarHostState,
                                        "Password reset is not available yet."
                                    )
                                }
                            },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Forgot password?",
                                fontSize = 10.sp,
                                color = PawCareCoralDark
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter your password", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) {
                                    Icons.Outlined.VisibilityOff
                                } else {
                                    Icons.Outlined.Visibility
                                },
                                contentDescription = if (passwordVisible) {
                                    "Hide password"
                                } else {
                                    "Show password"
                                },
                                tint = PawCareTextSecondary
                            )
                        }
                    },
                    colors = authFieldColors()
                )

                if (isCreatingAccount) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AuthFieldLabel("Confirm Password")
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Re-enter your password", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(13.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        colors = authFieldColors()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        coroutineScope.launch {
                            when {
                                email.isBlank() || password.isBlank() -> {
                                    showAuthMessage(
                                        snackbarHostState,
                                        "Enter your email and password."
                                    )
                                }
                                isCreatingAccount && password != confirmPassword -> {
                                    showAuthMessage(
                                        snackbarHostState,
                                        "Passwords do not match."
                                    )
                                }
                                else -> {
                                    isSubmitting = true
                                    try {
                                        if (isCreatingAccount) { //ambil nama user dari depan email
                                            val username = email.trim().substringBefore("@")
                                            SupabaseConfig.client.auth.signUpWith(Email) { //regis, kirim email+pass ke supabase auth api
                                                this.email = email.trim()
                                                this.password = password
                                                data = buildJsonObject { //untuk data tambahan disimpan bentuk json
                                                    put("username", JsonPrimitive(username))
                                                }
                                            }
                                            // Supabase bisa langsung kasih session aktif kalau "Confirm email"
                                            // di-nonaktifkan. Sign out dulu di sini supaya user tetap diminta
                                            // login manual setelah register, bukan langsung masuk ke Home.
                                            if (SupabaseConfig.client.auth.currentSessionOrNull() != null) {
                                                SupabaseConfig.client.auth.signOut()
                                            }
                                            isCreatingAccount = false
                                            password = ""
                                            confirmPassword = ""
                                            showAuthMessage(
                                                snackbarHostState,
                                                "Account created! Please sign in to continue."
                                            )
                                        } else {
                                            SupabaseConfig.client.auth.signInWith(Email) {
                                                this.email = email.trim() //login, kalo bener session baru, kalo salah throw exception
                                                this.password = password
                                            }
                                            onAuthenticated() //dipanggil kalo signinwith tidak eror, lgsg ke home
                                        }
                                    } catch (error: Exception) {
                                        showAuthMessage(
                                            snackbarHostState,
                                            friendlyAuthErrorMessage(error)
                                        )
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = PawCareCoral)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isCreatingAccount) "Create Account" else "Sign In",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (!isCreatingAccount) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MintGreenBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "New to PawCare?",
                                fontSize = 11.sp,
                                color = MintGreenText
                            )
                            TextButton(
                                onClick = { isCreatingAccount = true },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    start = 6.dp,
                                    end = 0.dp,
                                    top = 0.dp,
                                    bottom = 0.dp
                                )
                            ) {
                                Text(
                                    text = "Create an account",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MintGreenText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "By continuing, you agree to our Terms of Service and Privacy Policy.",
                    fontSize = 9.sp,
                    lineHeight = 14.sp,
                    color = PawCareTextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthTab(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.textButtonColors(
            containerColor = if (selected) PawCareSurface else Color.Transparent,
            contentColor = if (selected) PawCareCoralDark else PawCareTextSecondary
        )
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AuthFieldLabel(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        modifier = modifier
            .fillMaxWidth(),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = PawCareTextPrimary
    )
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PawCareTextPrimary,
    unfocusedTextColor = PawCareTextPrimary,
    focusedPlaceholderColor = PawCareTextSecondary,
    unfocusedPlaceholderColor = PawCareTextSecondary,
    focusedBorderColor = PawCareCoral,
    unfocusedBorderColor = PawCareBorder,
    focusedContainerColor = PawCareSurface,
    unfocusedContainerColor = PawCareSurface,
    cursorColor = PawCareCoral,
    focusedLabelColor = PawCareCoralDark
)

private suspend fun showAuthMessage(hostState: SnackbarHostState, message: String) {
    hostState.showSnackbar(message)
}

/**
 * RestException.message dari supabase-kt sengaja dibuat verbose (error + URL + headers)
 * untuk kebutuhan debugging, jadi di sini dipetakan jadi pesan singkat yang layak ditampilkan ke user.
 */
private fun friendlyAuthErrorMessage(error: Throwable): String {
    val errorCode = (error as? RestException)?.error
    return when (errorCode) {
        "invalid_credentials" -> "Email or password is incorrect."
        "user_already_exists", "user_already_registered", "email_exists" ->
            "This email is already registered. Please sign in instead."
        "email_not_confirmed" -> "Please confirm your email before signing in."
        "over_email_send_rate_limit" -> "Too many attempts. Please try again in a few minutes."
        "weak_password" -> "Password is too weak. Please use a stronger password."
        "validation_failed" -> "Please check your email and password format."
        else -> "Authentication failed. Please try again."
    }
}
