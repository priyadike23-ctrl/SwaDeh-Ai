package com.example.core

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Device-local authentication preferences (no secrets or medical data).
 */
object AuthPrefs {
    private const val PREFS_NAME = "swadeh_auth_prefs"
    private const val KEY_REMEMBER_ME = "remember_me"
    private const val KEY_LAST_EMAIL = "last_email"
    private const val KEY_ONBOARDING_PREFIX = "onboarding_done_"
    private const val KEY_DARK_THEME_PREFIX = "dark_theme_"
    private const val KEY_REDUCED_MOTION_PREFIX = "reduced_motion_"
    private const val KEY_LANGUAGE_PREFIX = "language_"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isRememberMe(context: Context): Boolean = prefs(context).getBoolean(KEY_REMEMBER_ME, true)

    fun setRememberMe(context: Context, remember: Boolean, email: String? = null) {
        val ed = prefs(context).edit().putBoolean(KEY_REMEMBER_ME, remember)
        if (remember && !email.isNullOrBlank()) {
            ed.putString(KEY_LAST_EMAIL, email.trim())
        } else if (!remember) {
            ed.remove(KEY_LAST_EMAIL)
        }
        ed.apply()
    }

    fun getLastEmail(context: Context): String =
        if (isRememberMe(context)) prefs(context).getString(KEY_LAST_EMAIL, "").orEmpty() else ""

    fun isOnboardingDone(context: Context, uid: String): Boolean =
        prefs(context).getBoolean("$KEY_ONBOARDING_PREFIX$uid", false)

    fun setOnboardingDone(context: Context, uid: String, done: Boolean) {
        prefs(context).edit().putBoolean("$KEY_ONBOARDING_PREFIX$uid", done).apply()
    }

    fun isDarkTheme(context: Context, uid: String): Boolean =
        prefs(context).getBoolean("$KEY_DARK_THEME_PREFIX$uid", false)

    fun setDarkTheme(context: Context, uid: String, enabled: Boolean) {
        prefs(context).edit().putBoolean("$KEY_DARK_THEME_PREFIX$uid", enabled).apply()
    }

    fun isReducedMotion(context: Context, uid: String): Boolean =
        prefs(context).getBoolean("$KEY_REDUCED_MOTION_PREFIX$uid", false)

    fun setReducedMotion(context: Context, uid: String, enabled: Boolean) {
        prefs(context).edit().putBoolean("$KEY_REDUCED_MOTION_PREFIX$uid", enabled).apply()
    }

    fun getLanguageCode(context: Context, uid: String): String =
        prefs(context).getString("$KEY_LANGUAGE_PREFIX$uid", "EN") ?: "EN"

    fun setLanguageCode(context: Context, uid: String, code: String) {
        prefs(context).edit().putString("$KEY_LANGUAGE_PREFIX$uid", code).apply()
    }

    fun clearUserPrefs(context: Context, uid: String) {
        prefs(context).edit()
            .remove("$KEY_ONBOARDING_PREFIX$uid")
            .remove("$KEY_DARK_THEME_PREFIX$uid")
            .remove("$KEY_REDUCED_MOTION_PREFIX$uid")
            .remove("$KEY_LANGUAGE_PREFIX$uid")
            .apply()
    }
}

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun isValidEmailAddress(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.isNotEmpty() &&
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(trimmed)
}

fun evaluatePasswordStrength(password: String): Pair<Int, String> {
    if (password.isEmpty()) return 0 to "Enter a password"
    var score = 0
    if (password.length >= 8) score++
    if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
    if (password.any { it.isDigit() }) score++
    if (password.any { !it.isLetterOrDigit() }) score++
    return when {
        password.length < 6 -> 1 to "Too short (min 8 chars recommended)"
        score <= 1 -> 1 to "Weak — add uppercase, numbers or symbols"
        score == 2 -> 2 to "Fair — add numbers or symbols"
        score == 3 -> 3 to "Good password"
        else -> 4 to "Strong password"
    }
}

fun mapFirebaseAuthError(e: Exception): String {
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    val msg = e.localizedMessage.orEmpty()
    return when (code) {
        "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Incorrect email or password. Please check your details and try again."
        "ERROR_USER_NOT_FOUND" -> "No account found with that email address."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with this email already exists. Try signing in instead."
        "ERROR_WEAK_PASSWORD" -> "Please choose a stronger password (at least 6–8 characters)."
        "ERROR_USER_DISABLED" -> "This account has been disabled. Please contact support."
        "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please wait a moment before trying again."
        "ERROR_OPERATION_NOT_ALLOWED" -> "Email/password sign-in is not enabled on this backend yet. Please use Continue with Google below."
        else -> when {
            msg.contains("network", ignoreCase = true) -> "Network connection error. Please check your internet and try again."
            msg.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true) -> "Email/password sign-in is not configured on this backend yet. Please use Continue with Google below."
            else -> msg.ifBlank { "Authentication failed. Please try again." }
        }
    }
}

fun signInWithEmail(
    context: Context,
    email: String,
    password: String,
    rememberMe: Boolean,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailAddress(cleanEmail)) {
        onError("Please enter a valid email address.")
        return
    }
    if (password.isBlank()) {
        onError("Please enter your password.")
        return
    }
    scope.launch {
        try {
            AuthPrefs.setRememberMe(context, rememberMe, cleanEmail)
            val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val uid = result.user?.uid
            if (uid != null && !AuthPrefs.isOnboardingDone(context, uid)) {
                // Returning email sign-in users already registered earlier
                AuthPrefs.setOnboardingDone(context, uid, true)
            }
            onSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Email sign-in failed", e)
            onError(mapFirebaseAuthError(e))
        }
    }
}

fun registerWithEmail(
    context: Context,
    fullName: String,
    email: String,
    password: String,
    confirmPassword: String,
    consentAccepted: Boolean,
    scope: CoroutineScope,
    onSuccess: (isNewUser: Boolean) -> Unit,
    onError: (String) -> Unit
) {
    val cleanName = fullName.trim()
    val cleanEmail = email.trim()
    if (cleanName.length < 2) {
        onError("Please enter your full name.")
        return
    }
    if (!isValidEmailAddress(cleanEmail)) {
        onError("Please enter a valid email address.")
        return
    }
    if (password.length < 8) {
        onError("Password must be at least 8 characters long.")
        return
    }
    if (password != confirmPassword) {
        onError("Passwords do not match.")
        return
    }
    if (!consentAccepted) {
        onError("Please accept the Terms & Privacy Notice to create your account.")
        return
    }
    scope.launch {
        try {
            AuthPrefs.setRememberMe(context, true, cleanEmail)
            val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user
            if (user != null) {
                try {
                    val req = UserProfileChangeRequest.Builder()
                        .setDisplayName(cleanName.take(80))
                        .build()
                    user.updateProfile(req).await()
                } catch (profileErr: Exception) {
                    Log.w("Auth", "Display name update skipped: ${profileErr.message}")
                }
                AuthPrefs.setOnboardingDone(context, user.uid, false)
            }
            onSuccess(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Registration failed", e)
            onError(mapFirebaseAuthError(e))
        }
    }
}

fun sendPasswordReset(
    email: String,
    scope: CoroutineScope,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val cleanEmail = email.trim()
    if (!isValidEmailAddress(cleanEmail)) {
        onError("Please enter the registered email address.")
        return
    }
    scope.launch {
        try {
            Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
            onSuccess("If an account exists for $cleanEmail, a password reset link has been sent. Please check your inbox and spam folder.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Password reset failed", e)
            onError(mapFirebaseAuthError(e))
        }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    if (!AuthPrefs.isRememberMe(context)) {
        onUnauthenticated()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (isNewUser: Boolean) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authRes = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val isNew = authRes.additionalUserInfo?.isNewUser == true
                val uid = authRes.user?.uid
                if (uid != null && isNew) {
                    AuthPrefs.setOnboardingDone(context, uid, false)
                }
                AuthPrefs.setRememberMe(context, true, authRes.user?.email)
                onAuthSuccess(isNew)
            } else {
                onAuthError("Unexpected credential type returned.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(mapFirebaseAuthError(e))
        }
    }
}

fun performSignOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
