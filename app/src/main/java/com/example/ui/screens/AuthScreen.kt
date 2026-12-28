package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import com.example.core.AuthPrefs
import com.example.core.attemptAutoSignIn
import com.example.core.evaluatePasswordStrength
import com.example.core.findActivity
import com.example.core.isValidEmailAddress
import com.example.core.onGoogleSignInClicked
import com.example.core.registerWithEmail
import com.example.core.sendPasswordReset
import com.example.core.signInWithEmail
import com.example.ui.theme.LocalReducedMotion

private enum class AuthMode {
    LOGIN, REGISTER, FORGOT_PASSWORD
}

/**
 * Clean, modern, approachable healthcare authentication screen for SwaDeh AI.
 * Follows a bright white & serene medical blue visual style on both mobile
 * and wide tablet/desktop split layouts.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onDirectPreview: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Keep system status/navigation icons dark against the bright white authentication canvas
    DisposableEffect(view) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars
        val prevLightNav = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = true
        controller?.isAppearanceLightNavigationBars = true
        onDispose {
            if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
            if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
        }
    }

    var mode by remember { mutableStateOf(AuthMode.LOGIN) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showTermsDialog by remember { mutableStateOf(false) }

    // Login state
    var loginEmail by remember { mutableStateOf(AuthPrefs.getLastEmail(context)) }
    var loginPassword by remember { mutableStateOf("") }
    var loginShowPass by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(AuthPrefs.isRememberMe(context)) }

    // Registration state
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirm by remember { mutableStateOf("") }
    var regShowPass by remember { mutableStateOf(false) }
    var regShowConfirm by remember { mutableStateOf(false) }
    var consentAccepted by remember { mutableStateOf(false) }

    // Password recovery state
    var resetEmail by remember { mutableStateOf(AuthPrefs.getLastEmail(context)) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess(false) },
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = AuthCanvasWhite,
            title = { Text("Terms & Privacy Notice", color = AuthInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "SwaDeh AI provides educational health awareness only — it does not diagnose diseases, prescribe medications, or replace qualified doctors.\n\n" +
                        "Your personal health records are isolated strictly under your account with zero cross-user access. You may export or permanently delete all your data anytime from Settings.",
                    color = AuthMuted
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Got it", color = AuthBrandBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    fun triggerGoogleAuth() {
        errorMessage = null
        infoMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isNew ->
                isLoading = false
                onAuthSuccess(isNew)
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = { isLoading = false }
        )
    }

    fun submitLogin() {
        errorMessage = null
        isLoading = true
        signInWithEmail(
            context = context,
            email = loginEmail,
            password = loginPassword,
            rememberMe = rememberMe,
            scope = scope,
            onSuccess = { isLoading = false; onAuthSuccess(false) },
            onError = { msg -> isLoading = false; errorMessage = msg }
        )
    }

    fun submitRegister() {
        errorMessage = null
        isLoading = true
        registerWithEmail(
            context = context,
            fullName = regName,
            email = regEmail,
            password = regPassword,
            confirmPassword = regConfirm,
            consentAccepted = consentAccepted,
            scope = scope,
            onSuccess = { isNew -> isLoading = false; onAuthSuccess(isNew) },
            onError = { msg -> isLoading = false; errorMessage = msg }
        )
    }

    fun submitReset() {
        errorMessage = null
        infoMessage = null
        isLoading = true
        sendPasswordReset(
            email = resetEmail,
            scope = scope,
            onSuccess = { msg -> isLoading = false; infoMessage = msg },
            onError = { msg -> isLoading = false; errorMessage = msg }
        )
    }

    val formBody: @Composable (Boolean) -> Unit = { showMobileHeader ->
        val reducedMotion = LocalReducedMotion.current
        val switchMode: (AuthMode) -> Unit = { next ->
            mode = next
            errorMessage = null
            infoMessage = null
        }

        val renderMode: @Composable (AuthMode) -> Unit = { activeMode ->
            when (activeMode) {
                AuthMode.LOGIN -> LoginFormView(
                    showMobileHeader = showMobileHeader,
                    email = loginEmail,
                    password = loginPassword,
                    showPassword = loginShowPass,
                    rememberMe = rememberMe,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    infoMessage = infoMessage,
                    onEmailChange = { loginEmail = it; errorMessage = null },
                    onPasswordChange = { loginPassword = it; errorMessage = null },
                    onTogglePassword = { loginShowPass = !loginShowPass },
                    onRememberMeChange = { rememberMe = it },
                    onForgotPassword = { switchMode(AuthMode.FORGOT_PASSWORD) },
                    onSubmit = ::submitLogin,
                    onGoogleSignIn = ::triggerGoogleAuth,
                    onDirectPreview = onDirectPreview,
                    onSwitchToRegister = { switchMode(AuthMode.REGISTER) }
                )

                AuthMode.REGISTER -> RegisterFormView(
                    showMobileHeader = showMobileHeader,
                    fullName = regName,
                    email = regEmail,
                    password = regPassword,
                    confirmPassword = regConfirm,
                    showPassword = regShowPass,
                    showConfirm = regShowConfirm,
                    consentAccepted = consentAccepted,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    infoMessage = infoMessage,
                    onNameChange = { regName = it; errorMessage = null },
                    onEmailChange = { regEmail = it; errorMessage = null },
                    onPasswordChange = { regPassword = it; errorMessage = null },
                    onConfirmChange = { regConfirm = it; errorMessage = null },
                    onTogglePassword = { regShowPass = !regShowPass },
                    onToggleConfirm = { regShowConfirm = !regShowConfirm },
                    onConsentChange = { consentAccepted = it; errorMessage = null },
                    onOpenTerms = { showTermsDialog = true },
                    onSubmit = ::submitRegister,
                    onGoogleSignUp = ::triggerGoogleAuth,
                    onSwitchToLogin = { switchMode(AuthMode.LOGIN) }
                )

                AuthMode.FORGOT_PASSWORD -> ForgotPasswordFormView(
                    email = resetEmail,
                    isLoading = isLoading,
                    errorMessage = errorMessage,
                    infoMessage = infoMessage,
                    onEmailChange = { resetEmail = it; errorMessage = null; infoMessage = null },
                    onSubmit = ::submitReset,
                    onBackToLogin = { switchMode(AuthMode.LOGIN) }
                )
            }
        }

        if (reducedMotion) {
            renderMode(mode)
        } else {
            AnimatedContent(
                targetState = mode,
                transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                label = "auth_mode_fade"
            ) { target -> renderMode(target) }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthCanvasWhite)
            .systemBarsPadding()
            .imePadding()
    ) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                AuthWideHeroPanel(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                )
                Box(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .background(AuthCanvasWhite)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 44.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        formBody(false)
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to AuthHeroWash,
                                0.34f to AuthCanvasWhite,
                                1.0f to AuthCanvasWhite
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp)) {
                        formBody(true)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Educational health awareness only — not medical advice.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF8C9BB0),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun LoginFormView(
    showMobileHeader: Boolean,
    email: String,
    password: String,
    showPassword: Boolean,
    rememberMe: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onDirectPreview: () -> Unit,
    onSwitchToRegister: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showMobileHeader) {
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SwaDehEmblem(size = 32.dp)
                Text(
                    "SwaDeh AI",
                    style = MaterialTheme.typography.titleMedium,
                    color = AuthInk,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(18.dp))
            AuthLoginHeroVisual()
            Spacer(Modifier.height(20.dp))
        }

        Text(
            text = "Log in",
            style = MaterialTheme.typography.headlineLarge,
            color = AuthBrandBlue,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Welcome back to your personal health space",
            style = MaterialTheme.typography.bodyMedium,
            color = AuthMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(26.dp))

        LabeledAuthField(
            label = "Email Address",
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Enter your email address",
            isError = email.isNotBlank() && !isValidEmailAddress(email),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            fieldTestTag = "login_email_field"
        )

        Spacer(Modifier.height(14.dp))

        LabeledAuthField(
            label = "Password",
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Enter your password",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password",
                        tint = AuthMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); if (!isLoading) onSubmit() }),
            fieldTestTag = "login_password_field"
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onRememberMeChange(!rememberMe) }
                    .padding(end = 6.dp)
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = onRememberMeChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AuthBrandBlue,
                        uncheckedColor = Color(0xFFAAB9CC),
                        checkmarkColor = Color.White
                    )
                )
                Text("Remember me", style = MaterialTheme.typography.bodySmall, color = AuthMuted)
            }
            TextButton(
                onClick = onForgotPassword,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier.testTag("forgot_password_button")
            ) {
                Text(
                    "Forgot Password?",
                    style = MaterialTheme.typography.labelMedium,
                    color = AuthBrandBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        AuthStatusBanners(errorMessage, infoMessage)
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { focusManager.clearFocus(); onSubmit() },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthBrandBlue,
                contentColor = Color.White,
                disabledContainerColor = AuthBrandBlue.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Login", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(20.dp))
        AuthOrDivider("or login with")
        Spacer(Modifier.height(16.dp))

        GoogleAuthButton(
            text = "Continue with Google",
            enabled = !isLoading,
            onClick = onGoogleSignIn,
            testTag = "google_sign_in_button"
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onDirectPreview,
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthSoftBlueTint,
                contentColor = AuthBrandBlueDeep
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("direct_preview_button")
        ) {
            Text(
                "Explore App Directly",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Opens in local preview mode (not synced to cloud database)",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF7B8CA3),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Don't have an account?", style = MaterialTheme.typography.bodySmall, color = AuthMuted)
            TextButton(
                onClick = onSwitchToRegister,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                modifier = Modifier.testTag("switch_to_register_button")
            ) {
                Text("Sign up", style = MaterialTheme.typography.bodySmall, color = AuthBrandBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun RegisterFormView(
    showMobileHeader: Boolean,
    fullName: String,
    email: String,
    password: String,
    confirmPassword: String,
    showPassword: Boolean,
    showConfirm: Boolean,
    consentAccepted: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onToggleConfirm: () -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onOpenTerms: () -> Unit,
    onSubmit: () -> Unit,
    onGoogleSignUp: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showMobileHeader) {
            Spacer(Modifier.height(8.dp))
            SwaDehEmblem(size = 52.dp)
            Spacer(Modifier.height(14.dp))
        }

        Text(
            text = "Sign up",
            style = MaterialTheme.typography.headlineLarge,
            color = AuthBrandBlue,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Create your private SwaDeh AI account",
            style = MaterialTheme.typography.bodyMedium,
            color = AuthMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        LabeledAuthField(
            label = "Full Name",
            value = fullName,
            onValueChange = onNameChange,
            placeholder = "Enter your full name",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            fieldTestTag = "register_name_field"
        )

        Spacer(Modifier.height(12.dp))

        LabeledAuthField(
            label = "Email Address",
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Enter your email address",
            isError = email.isNotBlank() && !isValidEmailAddress(email),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            fieldTestTag = "register_email_field"
        )

        Spacer(Modifier.height(12.dp))

        LabeledAuthField(
            label = "Password",
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Create a password",
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password",
                        tint = AuthMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
            fieldTestTag = "register_password_field"
        )

        if (password.isNotEmpty()) {
            val (score, hint) = evaluatePasswordStrength(password)
            val meterColor = when (score) {
                1 -> Color(0xFFDC2626)
                2 -> Color(0xFFD97706)
                3 -> AuthBrandBlue
                else -> Color(0xFF0D9488)
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (score / 4f).coerceIn(0.15f, 1f) },
                    color = meterColor,
                    trackColor = Color(0xFFE7EFFA),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp))
                )
                Text(hint, style = MaterialTheme.typography.labelSmall, color = meterColor)
            }
        }

        Spacer(Modifier.height(12.dp))

        LabeledAuthField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = onConfirmChange,
            placeholder = "Re-enter password",
            visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
            isError = confirmPassword.isNotEmpty() && confirmPassword != password,
            trailingIcon = {
                IconButton(onClick = onToggleConfirm) {
                    Icon(
                        imageVector = if (showConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showConfirm) "Hide confirm password" else "Show confirm password",
                        tint = AuthMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); if (!isLoading) onSubmit() }),
            fieldTestTag = "register_confirm_field"
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = consentAccepted,
                onCheckedChange = onConsentChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = AuthBrandBlue,
                    uncheckedColor = Color(0xFFAAB9CC),
                    checkmarkColor = Color.White
                ),
                modifier = Modifier.testTag("register_consent_checkbox")
            )
            Text(
                text = "I agree to ",
                style = MaterialTheme.typography.bodySmall,
                color = AuthMuted
            )
            Text(
                text = "Terms & Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = AuthBrandBlue,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onOpenTerms() }.padding(vertical = 10.dp)
            )
        }

        Spacer(Modifier.height(6.dp))
        AuthStatusBanners(errorMessage, infoMessage)
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { focusManager.clearFocus(); onSubmit() },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthBrandBlue,
                contentColor = Color.White,
                disabledContainerColor = AuthBrandBlue.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("register_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Sign up", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(18.dp))
        AuthOrDivider("or sign up with")
        Spacer(Modifier.height(14.dp))

        GoogleAuthButton(
            text = "Sign up with Google",
            enabled = !isLoading,
            onClick = onGoogleSignUp,
            testTag = "google_register_button"
        )

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have an account?", style = MaterialTheme.typography.bodySmall, color = AuthMuted)
            TextButton(
                onClick = onSwitchToLogin,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                modifier = Modifier.testTag("switch_to_login_button")
            ) {
                Text("Log in", style = MaterialTheme.typography.bodySmall, color = AuthBrandBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ForgotPasswordFormView(
    email: String,
    isLoading: Boolean,
    errorMessage: String?,
    infoMessage: String?,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onBackToLogin,
                modifier = Modifier.align(Alignment.CenterStart).testTag("recovery_back_button")
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to log in",
                    tint = AuthInk
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AuthSoftBlueTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.LockReset,
                contentDescription = null,
                tint = AuthBrandBlue,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Reset Password",
            style = MaterialTheme.typography.headlineMedium,
            color = AuthBrandBlue,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Enter your registered email address and we'll send you a secure reset link.",
            style = MaterialTheme.typography.bodyMedium,
            color = AuthMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(26.dp))

        LabeledAuthField(
            label = "Registered Email Address",
            value = email,
            onValueChange = onEmailChange,
            placeholder = "Enter your email address",
            isError = email.isNotBlank() && !isValidEmailAddress(email),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); if (!isLoading) onSubmit() }),
            fieldTestTag = "recovery_email_field"
        )

        Spacer(Modifier.height(10.dp))
        AuthStatusBanners(errorMessage, infoMessage)
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { focusManager.clearFocus(); onSubmit() },
            enabled = !isLoading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AuthBrandBlue,
                contentColor = Color.White,
                disabledContainerColor = AuthBrandBlue.copy(alpha = 0.6f),
                disabledContentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("recovery_submit_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Send Reset Link", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(14.dp))

        TextButton(onClick = onBackToLogin) {
            Text("Back to Log in", style = MaterialTheme.typography.bodySmall, color = AuthBrandBlue, fontWeight = FontWeight.SemiBold)
        }
    }
}
