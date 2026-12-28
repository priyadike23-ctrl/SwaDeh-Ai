package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AuthPrefs
import com.example.core.LocalPreviewRepository
import com.example.core.SwaDehRepository
import com.example.core.SwaDehViewModel
import com.example.core.TimelineWindow
import com.example.core.configureAppCheck
import com.example.core.performSignOut
import com.example.data.AnatomyCatalog
import com.example.data.AnatomyGuidanceCatalog
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.AnatomyExplorerScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DoctorReportScreen
import com.example.ui.screens.FamilyProfilesScreen
import com.example.ui.screens.HealthcareFinderScreen
import com.example.ui.screens.LearningCentreScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SymptomScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.SwaDehTheme
import com.example.ui.theme.swadehColors
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge and render Compose UI.
        enableEdgeToEdge()
        setContent {
            SwaDehTheme {
                SwaDehRoot()
            }
        }
    }
}

private data class PrimaryTab(
    val route: String,
    val label: (AppLanguage) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

// Clean 5-destination mobile bottom navigation: Home, My Body, Tracker, AI Guide, More
private val primaryTabs = listOf(
    PrimaryTab("dashboard", { AppStrings.navHome.get(it) }, Icons.Rounded.Home, Icons.Outlined.Home),
    PrimaryTab("anatomy", { AppStrings.navMyBody.get(it) }, Icons.Rounded.AccessibilityNew, Icons.Outlined.AccessibilityNew),
    PrimaryTab("tracker", { AppStrings.navHealthTracker.get(it) }, Icons.Rounded.TrackChanges, Icons.Outlined.TrackChanges),
    PrimaryTab("ai_companion", { AppStrings.navAiGuide.get(it) }, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    PrimaryTab("more", { AppStrings.navMore.get(it) }, Icons.Rounded.GridView, Icons.Outlined.GridView),
)

private val secondaryRoutes = setOf("symptoms", "timeline", "reports", "learning", "doctor_report", "finder", "settings", "nutrition", "family")

private fun routeTitle(route: String, lang: AppLanguage): String = when (route) {
    "dashboard" -> "SwaDeh AI"
    "anatomy" -> AppStrings.navMyBody.get(lang)
    "tracker" -> AppStrings.navTracker.get(lang)
    "ai_companion" -> AppStrings.navAiGuide.get(lang)
    "more" -> AppStrings.navMore.get(lang)
    "symptoms" -> AppStrings.navSymptoms.get(lang)
    "timeline" -> AppStrings.navTimeline.get(lang)
    "reports" -> AppStrings.navReports.get(lang)
    "learning" -> AppStrings.navLearning.get(lang)
    "doctor_report" -> AppStrings.navDoctorReport.get(lang)
    "finder" -> AppStrings.navFinder.get(lang)
    "settings" -> AppStrings.navSettings.get(lang)
    "nutrition" -> AppStrings.navNutrition.get(lang)
    "family" -> AppStrings.navFamily.get(lang)
    else -> "SwaDeh AI"
}

@Composable
fun SwaDehRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isLocalPreview by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isLocalPreview = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    when {
        currentUser != null -> {
            val uid = currentUser!!.uid
            val displayName = currentUser?.displayName ?: "SwaDeh Member"
            key(uid) {
                SwaDehAppShell(
                    uid = uid,
                    displayName = displayName,
                    isLocalPreview = false,
                    onExitPreview = {}
                )
            }
        }

        isLocalPreview -> {
            key("local_preview") {
                SwaDehAppShell(
                    uid = "local_preview",
                    displayName = "Guest Explorer",
                    isLocalPreview = true,
                    onExitPreview = { isLocalPreview = false }
                )
            }
        }

        else -> {
            SwaDehTheme(darkTheme = false) {
                AuthScreen(
                    onAuthSuccess = { _ ->
                        isLocalPreview = false
                        currentUser = Firebase.auth.currentUser
                    },
                    onDirectPreview = {
                        isLocalPreview = true
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwaDehAppShell(
    uid: String,
    displayName: String,
    isLocalPreview: Boolean,
    onExitPreview: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: SwaDehViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                SwaDehViewModel(
                    uid = uid,
                    displayName = displayName,
                    repository = if (isLocalPreview) {
                        LocalPreviewRepository(previewUid = uid, initialName = displayName)
                    } else {
                        SwaDehRepository(context.applicationContext)
                    },
                    initialLanguage = AppLanguage.fromCode(AuthPrefs.getLanguageCode(context, uid)),
                    initialDarkTheme = AuthPrefs.isDarkTheme(context, uid),
                    initialReducedMotion = AuthPrefs.isReducedMotion(context, uid),
                    onLanguagePersisted = { AuthPrefs.setLanguageCode(context, uid, it.code) },
                    onDarkThemePersisted = { AuthPrefs.setDarkTheme(context, uid, it) },
                    onReducedMotionPersisted = { AuthPrefs.setReducedMotion(context, uid, it) }
                )
            }
        }
    )

    val lang by vm.language.collectAsStateWithLifecycle()
    val learningMode by vm.learningMode.collectAsStateWithLifecycle()
    val explanationDepth by vm.explanationDepth.collectAsStateWithLifecycle()
    val darkTheme by vm.darkTheme.collectAsStateWithLifecycle()
    val reducedMotion by vm.reducedMotion.collectAsStateWithLifecycle()
    val isInitialLoading by vm.isInitialLoading.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val symptoms by vm.symptoms.collectAsStateWithLifecycle()
    val dailyLogs by vm.dailyLogs.collectAsStateWithLifecycle()
    val reports by vm.reports.collectAsStateWithLifecycle()
    val learningProgress by vm.learningProgress.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val doctorVisits by vm.doctorVisits.collectAsStateWithLifecycle()

    val selectedOrganId by vm.selectedOrganId.collectAsStateWithLifecycle()
    val activeLayers by vm.activeLayers.collectAsStateWithLifecycle()
    val symptomAiState by vm.symptomAiState.collectAsStateWithLifecycle()
    val symptomSafety by vm.symptomSafety.collectAsStateWithLifecycle()
    val reportAiState by vm.reportAiState.collectAsStateWithLifecycle()
    val ocrLoading by vm.ocrLoading.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val chatLoading by vm.chatLoading.collectAsStateWithLifecycle()
    val chatStatusMessage by vm.chatStatusMessage.collectAsStateWithLifecycle()
    val chatEmergency by vm.chatEmergency.collectAsStateWithLifecycle()
    val medicineState by vm.medicineState.collectAsStateWithLifecycle()
    val medicineScannedCode by vm.medicineScannedCode.collectAsStateWithLifecycle()
    val familyMembers by vm.familyMembers.collectAsStateWithLifecycle()
    val mealLogs by vm.mealLogs.collectAsStateWithLifecycle()
    val selectedFamilyMemberId by vm.selectedFamilyMemberId.collectAsStateWithLifecycle()
    val mealAnalysisState by vm.mealAnalysisState.collectAsStateWithLifecycle()
    val aiContextConfig by vm.aiContextConfig.collectAsStateWithLifecycle()
    val isSpeaking by vm.isSpeaking.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    var currentRoute by remember { mutableStateOf("dashboard") }
    var previousTabRoute by remember { mutableStateOf("dashboard") }
    var targetOrganForForm by remember { mutableStateOf<String?>(null) }
    var targetTrackerDateKey by remember { mutableStateOf<String?>(null) }
    var targetDoctorReportWindow by remember { mutableStateOf(TimelineWindow.MONTHLY) }
    var showOnboarding by remember(uid, isLocalPreview) {
        mutableStateOf(!isLocalPreview && !AuthPrefs.isOnboardingDone(context, uid))
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearToast()
        }
    }

    val isSecondary = currentRoute in secondaryRoutes
    val selectedTabRoute = if (isSecondary) "more" else currentRoute

    // Back handler returns gracefully from secondary modules to previous tab or Home
    if (!showOnboarding && currentRoute != "dashboard") {
        BackHandler {
            currentRoute = if (isSecondary) previousTabRoute else "dashboard"
        }
    }

    fun navigateTo(route: String) {
        if (route !in secondaryRoutes) {
            previousTabRoute = route
        } else if (currentRoute !in secondaryRoutes) {
            previousTabRoute = currentRoute
        }
        if (route != "tracker") {
            targetTrackerDateKey = null
        }
        if (route != "symptoms" && route != "learning") {
            targetOrganForForm = null
        }
        currentRoute = route
    }

    SwaDehTheme(darkTheme = darkTheme, reducedMotionPref = reducedMotion) {
        if (showOnboarding) {
            OnboardingScreen(
                displayName = profile?.displayName?.ifBlank { displayName } ?: displayName,
                initialLanguage = lang,
                initialMode = learningMode,
                onComplete = { chosenLang, chosenMode, ageGroup, bloodGroup, conditions, allergies ->
                    AuthPrefs.setOnboardingDone(context, uid, true)
                    vm.setLanguage(chosenLang)
                    vm.setLearningMode(chosenMode)
                    if (ageGroup.isNotBlank() || bloodGroup.isNotBlank() || conditions.isNotBlank() || allergies.isNotBlank()) {
                        vm.updateProfileFields(
                            name = profile?.displayName?.ifBlank { displayName } ?: displayName,
                            ageGroup = ageGroup.ifBlank { profile?.ageGroup ?: "18-30" },
                            bloodGroup = bloodGroup.ifBlank { profile?.bloodGroup.orEmpty() },
                            conditions = conditions.ifBlank { profile?.existingConditions.orEmpty() },
                            allergies = allergies.ifBlank { profile?.allergies.orEmpty() },
                            waterGoalMl = profile?.waterGoalMl ?: 2500L,
                            sleepGoalHours = profile?.sleepGoalHours ?: 7.5,
                            activityGoalMin = profile?.activityGoalMin ?: 40L
                        )
                    }
                    showOnboarding = false
                }
            )
            return@SwaDehTheme
        }

        val effectiveReducedMotion = LocalReducedMotion.current
        val mintColors = MaterialTheme.swadehColors

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        navigationIcon = {
                            if (isSecondary) {
                                IconButton(
                                    onClick = { currentRoute = previousTabRoute },
                                    modifier = Modifier.testTag("topbar_back_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        },
                        title = {
                            Text(
                                text = routeTitle(currentRoute, lang),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (currentRoute == "dashboard") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                            )
                        },
                        actions = {
                            // Language quick-cycle pill (EN -> HI -> MR)
                            Surface(
                                onClick = {
                                    val next = when (lang) {
                                        AppLanguage.EN -> AppLanguage.HI
                                        AppLanguage.HI -> AppLanguage.MR
                                        AppLanguage.MR -> AppLanguage.EN
                                    }
                                    vm.setLanguage(next)
                                },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.padding(end = 4.dp).testTag("language_cycle_button")
                            ) {
                                Text(
                                    text = lang.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                            // Quick Emergency Dialer shortcut (India 112)
                            IconButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Unable to open phone dialer. Please dial 112 directly.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.testTag("topbar_emergency_112")
                            ) {
                                Icon(
                                    Icons.Rounded.Call,
                                    contentDescription = "Emergency dial 112",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWide) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = selectedTabRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label(lang)
                                        )
                                    },
                                    label = {
                                        Text(
                                            tab.label(lang),
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = mintColors.onMintContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = mintColors.mintContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWide) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            primaryTabs.forEach { tab ->
                                val selected = selectedTabRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(tab.route) },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label(lang)
                                        )
                                    },
                                    label = { Text(tab.label(lang), maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = mintColors.onMintContainer,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = mintColors.mintContainer
                                    )
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (isLocalPreview) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth().testTag("local_preview_banner")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = AnatomyGuidanceCatalog.localPreviewBanner.get(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = onExitPreview,
                                        modifier = Modifier.testTag("preview_banner_sign_in")
                                    ) {
                                        Text(AnatomyGuidanceCatalog.signInBtn.get(lang), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        if (isInitialLoading) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().testTag("initial_loading_bar")
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                        val contentBlock: @Composable (String) -> Unit = { route ->
                            Box(
                                modifier = if (isWide && route != "anatomy") {
                                    Modifier.widthIn(max = 840.dp).fillMaxSize()
                                } else {
                                    Modifier.fillMaxSize()
                                }
                            ) {
                            when (route) {
                                "dashboard" -> DashboardScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    profile = profile,
                                    symptoms = symptoms,
                                    dailyLogs = dailyLogs,
                                    reports = reports,
                                    learningProgress = learningProgress,
                                    reminders = reminders,
                                    onNavigateTo = { navigateTo(it) },
                                    onLoadDemoData = { vm.loadDemoData() }
                                )

                                "anatomy" -> AnatomyExplorerScreen(
                                    lang = lang,
                                    learningMode = learningMode,
                                    darkTheme = darkTheme,
                                    selectedOrganId = selectedOrganId,
                                    activeLayers = activeLayers,
                                    isSpeaking = isSpeaking,
                                    onSelectOrgan = { vm.selectOrgan(it) },
                                    onToggleLayer = { vm.toggleLayer(it) },
                                    onSetLayers = { vm.setLayers(it) },
                                    onToggleMode = { vm.setLearningMode(it) },
                                    onSpeak = { vm.speak(context, it) },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    onRecordSymptomForOrgan = { organId ->
                                        targetOrganForForm = organId
                                        navigateTo("symptoms")
                                    },
                                    onOpenLessonForOrgan = { organId ->
                                        targetOrganForForm = organId
                                        navigateTo("learning")
                                    },
                                    symptoms = symptoms,
                                    reports = reports,
                                    onSaveQuickSymptom = { organId, cat, desc, sev ->
                                        vm.submitSymptomAndExplain(
                                            organId,
                                            cat,
                                            desc,
                                            "Reported in 3D check-in",
                                            vm.todayKey,
                                            "",
                                            "Current",
                                            sev,
                                            "",
                                            ""
                                        )
                                    },
                                    onOpenFinder = { navigateTo("finder") },
                                    onOpenDoctorReport = { navigateTo("doctor_report") }
                                )

                                "more" -> MoreHubScreen(
                                    lang = lang,
                                    profile = profile,
                                    symptomCount = symptoms.size,
                                    reportCount = reports.size,
                                    completedLessons = learningProgress.count { it.lessonCompleted },
                                    totalOrgans = AnatomyCatalog.organs.size,
                                    onNavigateTo = { navigateTo(it) }
                                )

                                "symptoms" -> SymptomScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    initialOrganId = targetOrganForForm ?: selectedOrganId,
                                    aiState = symptomAiState,
                                    safetyAssessment = symptomSafety,
                                    isSpeaking = isSpeaking,
                                    onSelectOrganIn3D = { organId ->
                                        vm.selectOrgan(organId)
                                        navigateTo("anatomy")
                                    },
                                    onAskAiGuide = { prompt ->
                                        vm.sendChatMessage(prompt)
                                        navigateTo("ai_companion")
                                    },
                                    onSubmit = { organId, cat, desc, disc, start, dur, freq, sev, trig, obs ->
                                        vm.submitSymptomAndExplain(organId, cat, desc, disc, start, dur, freq, sev, trig, obs)
                                    },
                                    onSpeak = { vm.speak(context, it, lang) },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    onReset = { vm.resetSymptomAi() }
                                )

                                "tracker" -> TrackerScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    dailyLogs = dailyLogs,
                                    initialDateKey = targetTrackerDateKey,
                                    onOpenTimeline = { navigateTo("timeline") },
                                    onSaveDailyLog = { date, water, sleep, act, meals, stress, mood, energy, notes ->
                                        vm.saveDailyLog(date, water, sleep, act, meals, stress, mood, energy, notes)
                                        targetTrackerDateKey = null
                                    }
                                )

                                "timeline" -> TimelineScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    symptoms = symptoms,
                                    dailyLogs = dailyLogs,
                                    reports = reports,
                                    doctorVisits = doctorVisits,
                                    onDeleteSymptom = { id ->
                                        val backup = symptoms.firstOrNull { it.id == id }
                                        vm.deleteSymptom(id)
                                        if (backup != null) {
                                            scope.launch {
                                                val res = snackbarHostState.showSnackbar(
                                                    message = "Symptom entry removed.",
                                                    actionLabel = AppStrings.undoLabel.get(lang),
                                                    duration = SnackbarDuration.Short
                                                )
                                                if (res == SnackbarResult.ActionPerformed) {
                                                    vm.restoreSymptom(backup)
                                                }
                                            }
                                        }
                                    },
                                    onOpenOrgan3D = { organId ->
                                        vm.selectOrgan(organId)
                                        navigateTo("anatomy")
                                    },
                                    onEditDayInTracker = { dateKey ->
                                        targetTrackerDateKey = dateKey
                                        navigateTo("tracker")
                                    },
                                    onOpenReports = {
                                        navigateTo("reports")
                                    },
                                    onOpenDoctorReport = { chosenWindow ->
                                        targetDoctorReportWindow = chosenWindow
                                        navigateTo("doctor_report")
                                    }
                                )

                                "reports" -> ReportsScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    reports = reports,
                                    ocrLoading = ocrLoading,
                                    reportAiState = reportAiState,
                                    onExtractBitmap = { bmp, cb -> vm.extractTextFromReportBitmap(bmp, cb) },
                                    onAnalyzeAndSave = { title, date, lab, src, tests, ver ->
                                        vm.analyzeAndSaveReport(title, date, lab, src, tests, ver)
                                    },
                                    onDeleteReport = { vm.deleteReport(it) },
                                    onHighlightOrganIn3D = { organId ->
                                        vm.selectOrgan(organId)
                                        navigateTo("anatomy")
                                    }
                                )

                                "ai_companion" -> AiCompanionScreen(
                                    lang = lang,
                                    learningMode = learningMode,
                                    explanationDepth = explanationDepth,
                                    messages = chatMessages,
                                    isLoading = chatLoading,
                                    statusMessage = chatStatusMessage,
                                    emergencyAlert = chatEmergency,
                                    isSpeaking = isSpeaking,
                                    aiContextConfig = aiContextConfig,
                                    symptomsCount = symptoms.count { !it.sampleData },
                                    dailyLogsCount = dailyLogs.count { !it.sampleData },
                                    verifiedReportsCount = reports.count { !it.sampleData && it.userVerified },
                                    selectedOrganId = selectedOrganId,
                                    onUpdateAiContextConfig = { vm.updateAiContextConfig(it) },
                                    onOpenOrgan3D = { organId ->
                                        vm.selectOrgan(organId)
                                        navigateTo("anatomy")
                                    },
                                    onClearChat = { vm.clearChatHistory() },
                                    onLanguageChange = { vm.setLanguage(it) },
                                    onModeChange = { vm.setLearningMode(it) },
                                    onDepthChange = { vm.setExplanationDepth(it) },
                                    onSendMessage = { vm.sendChatMessage(it) },
                                    onTransformMessage = { msg, depth, targetLang -> vm.transformMessage(msg, depth, targetLang) },
                                    onDismissEmergency = { vm.dismissChatEmergency() },
                                    onSpeak = { text, speakLang -> vm.speak(context, text, speakLang) },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    medicineState = medicineState,
                                    medicineScannedCode = medicineScannedCode,
                                    onIdentifyMedicine = { query, bmp -> vm.identifyMedicine(query, bmp) },
                                    onClearMedicine = { vm.clearMedicineGuide() }
                                )

                                "learning" -> LearningCentreScreen(
                                    lang = lang,
                                    learningMode = learningMode,
                                    progressList = learningProgress,
                                    initialOrganId = targetOrganForForm ?: selectedOrganId,
                                    onCompleteQuiz = { organId, score, total -> vm.completeQuiz(organId, score, total) },
                                    onExploreIn3D = { organId ->
                                        vm.selectOrgan(organId)
                                        navigateTo("anatomy")
                                    }
                                )

                                "doctor_report" -> DoctorReportScreen(
                                    lang = lang,
                                    todayKey = vm.todayKey,
                                    initialWindow = targetDoctorReportWindow,
                                    profile = profile,
                                    symptoms = symptoms,
                                    dailyLogs = dailyLogs,
                                    reports = reports,
                                    visits = doctorVisits,
                                    onSaveVisit = { title, period, concern, qs -> vm.saveDoctorVisit(title, period, concern, qs) },
                                    onToast = { vm.showToast(it) }
                                )

                                "finder" -> HealthcareFinderScreen(lang = lang)

                                "nutrition" -> NutritionScreen(
                                    lang = lang,
                                    learningMode = learningMode,
                                    profile = profile,
                                    familyMembers = familyMembers,
                                    selectedFamilyMemberId = selectedFamilyMemberId,
                                    mealLogs = mealLogs,
                                    analysisState = mealAnalysisState,
                                    isSpeaking = isSpeaking,
                                    onSelectFamilyMember = { vm.selectFamilyMember(it) },
                                    onAnalyzeMeal = { food, type, bmp -> vm.analyzeMeal(food, type, bmp) },
                                    onSaveMealLog = { type, food, src, analysis -> vm.saveMealLog(type, food, src, analysis) },
                                    onDeleteMealLog = { vm.deleteMealLog(it) },
                                    onClearAnalysis = { vm.clearMealAnalysis() },
                                    onSpeak = { vm.speak(context, it) },
                                    onStopSpeak = { vm.stopSpeaking() },
                                    onOpenFamilyProfiles = { navigateTo("family") }
                                )

                                "family" -> FamilyProfilesScreen(
                                    lang = lang,
                                    profile = profile,
                                    familyMembers = familyMembers,
                                    onSaveMember = { id, name, rel, age, diet, notes, consent ->
                                        vm.saveFamilyMember(id, name, rel, age, diet, notes, consent)
                                    },
                                    onDeleteMember = { vm.deleteFamilyMember(it) },
                                    onLogMealForMember = { memberId ->
                                        vm.selectFamilyMember(memberId)
                                        navigateTo("nutrition")
                                    }
                                )

                                "settings" -> ProfileSettingsScreen(
                                    lang = lang,
                                    learningMode = learningMode,
                                    darkTheme = darkTheme,
                                    reducedMotion = reducedMotion,
                                    profile = profile,
                                    reminders = reminders,
                                    onLanguageChange = { vm.setLanguage(it) },
                                    onModeChange = { vm.setLearningMode(it) },
                                    onDarkThemeChange = { vm.setDarkTheme(it) },
                                    onReducedMotionChange = { vm.setReducedMotion(it) },
                                    onSaveProfile = { name, age, blood, cond, allergy, water, sleep, act ->
                                        vm.updateProfileFields(name, age, blood, cond, allergy, water, sleep, act)
                                    },
                                    onAddReminder = { t, cat, time, freq -> vm.addReminder(t, cat, time, freq) },
                                    onToggleReminder = { id, en -> vm.toggleReminder(id, en) },
                                    onDeleteReminder = { vm.deleteReminder(it) },
                                    onLoadDemoData = { vm.loadDemoData() },
                                    onExportJson = { vm.buildExportJson() },
                                    onDeleteAllData = {
                                        vm.deleteAllData {
                                            AuthPrefs.clearUserPrefs(context, uid)
                                            if (isLocalPreview) {
                                                onExitPreview()
                                            } else {
                                                performSignOut(credentialManager, scope)
                                            }
                                        }
                                    },
                                    onSignOut = {
                                        if (isLocalPreview) {
                                            onExitPreview()
                                        } else {
                                            performSignOut(credentialManager, scope)
                                        }
                                    },
                                    isLocalPreview = isLocalPreview
                                )
                            }
                            }
                        }

                        if (effectiveReducedMotion || currentRoute == "anatomy") {
                            // Keep WebView transitions crisp and respect reduced motion
                            contentBlock(currentRoute)
                        } else {
                            AnimatedContent(
                                targetState = currentRoute,
                                transitionSpec = {
                                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                },
                                label = "screen_transition"
                            ) { route ->
                                contentBlock(route)
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
