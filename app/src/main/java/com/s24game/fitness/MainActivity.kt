package com.s24game.fitness

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.s24game.fitness.camera.CameraCoachScreen
import com.s24game.fitness.coach.VoiceCoach
import com.s24game.fitness.data.Catalog
import com.s24game.fitness.data.Exercise
import com.s24game.fitness.data.Store
import com.s24game.fitness.focus.FocusLockActivity
import com.s24game.fitness.focus.FocusPermissions
import com.s24game.fitness.reminder.ReminderScheduler
import com.s24game.fitness.ui.Bg
import com.s24game.fitness.ui.BrickWorkoutScreen
import com.s24game.fitness.ui.CardBg
import com.s24game.fitness.ui.Cyan
import com.s24game.fitness.ui.DashboardScreen
import com.s24game.fitness.ui.DietScreen
import com.s24game.fitness.ui.Emerald
import com.s24game.fitness.ui.FitnessTheme
import com.s24game.fitness.ui.Gold
import com.s24game.fitness.ui.GradientCard
import com.s24game.fitness.ui.HandstandScreen
import com.s24game.fitness.ui.Mint
import com.s24game.fitness.ui.ProfileScreen
import com.s24game.fitness.ui.PullUpScreen
import com.s24game.fitness.ui.TutorialDetailScreen
import com.s24game.fitness.ui.TutorialListScreen
import com.s24game.fitness.ui.WorkoutScreen
import kotlinx.coroutines.delay

private enum class Tab { DASHBOARD, WORKOUT, PROFILE }
private enum class SubScreen { NONE, DIET, TUTORIALS, TUTORIAL_DETAIL, HANDSTAND, CAMERA, BRICK, PULLUP }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ReminderScheduler.scheduleAll(this)
        setContent {
            FitnessTheme { FitnessApp() }
        }
    }
}

@Composable
fun FitnessApp() {
    val context = LocalContext.current
    val store = remember { Store(context) }
    val coach = remember { VoiceCoach(context) }
    var tab by remember { mutableStateOf(Tab.DASHBOARD) }
    var sub by remember { mutableStateOf(SubScreen.NONE) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var toast by remember { mutableStateOf("") }

    fun syncCoach() {
        coach.languageCode = store.voiceLanguage()
        coach.style = store.voiceStyle()
        coach.enabled = store.voiceEnabled()
        coach.applyVoice()
    }
    LaunchedEffect(Unit) { syncCoach() }
    DisposableEffect(Unit) { onDispose { coach.shutdown() } }

    // Notification permission (Android 13+)
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun speak(kind: String) {
        val profile = store.profile()
        coach.speak(VoiceCoach.line(kind, store.voiceLanguage(), profile.name, store.streak()))
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0A1F16)) {
                val colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    selectedTextColor = Emerald,
                    indicatorColor = Emerald,
                    unselectedIconColor = Mint,
                    unselectedTextColor = Mint
                )
                NavigationBarItem(
                    selected = tab == Tab.DASHBOARD, colors = colors,
                    onClick = { tab = Tab.DASHBOARD; sub = SubScreen.NONE },
                    icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard") }
                )
                NavigationBarItem(
                    selected = tab == Tab.WORKOUT, colors = colors,
                    onClick = { tab = Tab.WORKOUT; sub = SubScreen.NONE },
                    icon = { Icon(Icons.Filled.FitnessCenter, contentDescription = "Workout") },
                    label = { Text("Workout") }
                )
                NavigationBarItem(
                    selected = tab == Tab.PROFILE, colors = colors,
                    onClick = { tab = Tab.PROFILE; sub = SubScreen.NONE },
                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().background(Bg).padding(padding)) {
            when (sub) {
                SubScreen.DIET -> DietScreen(store, refreshKey) { refreshKey++ }
                SubScreen.TUTORIALS -> TutorialListScreen { exercise ->
                    selectedExercise = exercise; sub = SubScreen.TUTORIAL_DETAIL
                }
                SubScreen.TUTORIAL_DETAIL -> {
                    val exercise = selectedExercise ?: Catalog.exercises.first()
                    TutorialDetailScreen(
                        exercise = exercise,
                        onBack = { sub = SubScreen.TUTORIALS },
                        onCamera = { sub = SubScreen.CAMERA },
                        onOpenExercise = { selectedExercise = it }
                    )
                }
                SubScreen.HANDSTAND -> HandstandScreen(
                    store = store,
                    onOpenTutorial = { selectedExercise = it; sub = SubScreen.TUTORIAL_DETAIL },
                    onChanged = { refreshKey++ }
                )
                SubScreen.BRICK -> BrickWorkoutScreen(
                    store = store,
                    onOpenTutorial = { selectedExercise = it; sub = SubScreen.TUTORIAL_DETAIL },
                    onWorkoutFinished = {
                        refreshKey++
                        toast = "🏆 +50 XP • Streak ${store.streak()} days"
                        sub = SubScreen.NONE
                        tab = Tab.DASHBOARD
                    },
                    onSpeak = { speak(it) }
                )
                SubScreen.PULLUP -> PullUpScreen(
                    onOpenTutorial = { selectedExercise = it; sub = SubScreen.TUTORIAL_DETAIL }
                )
                SubScreen.CAMERA -> CameraCoachScreen(
                    exerciseName = selectedExercise?.name ?: "Push-Up",
                    geminiKey = store.geminiKey(),
                    onSaveKey = { store.setGeminiKey(it); refreshKey++; toast = "✓ Gemini key saved" },
                    onFeedback = { feedback -> coach.speak(feedback) }
                )
                SubScreen.NONE -> when (tab) {
                    Tab.DASHBOARD -> DashboardScreen(
                        store = store, refreshKey = refreshKey,
                        onStartMission = { tab = Tab.WORKOUT },
                        onOpenDiet = { sub = SubScreen.DIET },
                        onSpeak = { speak(it) }
                    )
                    Tab.WORKOUT -> WorkoutScreen(
                        store = store,
                        onOpenTutorial = { selectedExercise = it; sub = SubScreen.TUTORIAL_DETAIL },
                        onOpenTutorials = { sub = SubScreen.TUTORIALS },
                        onOpenHandstand = { sub = SubScreen.HANDSTAND },
                        onOpenCamera = { sub = SubScreen.CAMERA },
                        onOpenBrick = { sub = SubScreen.BRICK },
                        onOpenPullUp = { sub = SubScreen.PULLUP },
                        onWorkoutFinished = {
                            refreshKey++
                            toast = "🏆 +50 XP • Streak ${store.streak()} days"
                            tab = Tab.DASHBOARD
                        },
                        onSpeak = { speak(it) },
                        onChallengeReps = { store.addChallengeReps(it); refreshKey++ }
                    )
                    Tab.PROFILE -> ProfileScreen(
                        store = store,
                        onSaved = { refreshKey++ },
                        onOpenDiet = { sub = SubScreen.DIET },
                        onVoiceSettingsChanged = { syncCoach(); speak("greeting") },
                        onRemindersChanged = { ReminderScheduler.scheduleAll(context) },
                        focusSection = { FocusSection(store) { refreshKey++ } }
                    )
                }
            }
            if (toast.isNotBlank()) {
                LaunchedEffect(toast) { delay(2600); toast = "" }
                Box(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
                        .background(Emerald, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) { Text(toast, color = Color.Black, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun FocusSection(store: Store, onChanged: () -> Unit) {
    val context = LocalContext.current
    var focusUntil by remember { mutableLongStateOf(store.focusUntil()) }
    var pin by remember { mutableStateOf(store.focusPin()) }
    var usageGranted by remember { mutableStateOf(FocusPermissions.hasUsageAccess(context)) }
    var accessibilityOn by remember { mutableStateOf(FocusPermissions.isAccessibilityEnabled(context)) }
    val active = System.currentTimeMillis() < focusUntil
    val remainingMin = ((focusUntil - System.currentTimeMillis()) / 60000).coerceAtLeast(0)

    GradientCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("🔒 Focus Mode — App Block", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(
                "Block Facebook, Instagram, TikTok and YouTube during your focus session. " +
                    "Two permissions are needed — you enable them yourself in Android Settings.",
                color = Mint, fontSize = 13.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (accessibilityOn) "✓ Blocker service ON" else "1) Enable Fitness Focus Blocker",
                    color = if (accessibilityOn) Emerald else Color.White, modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    FocusPermissions.openAccessibilitySettings(context)
                    accessibilityOn = FocusPermissions.isAccessibilityEnabled(context)
                }) { Text("Open Settings") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (usageGranted) "✓ Usage access ON" else "2) Allow Usage Access (screen time)",
                    color = if (usageGranted) Emerald else Color.White, modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    FocusPermissions.openUsageAccessSettings(context)
                    usageGranted = FocusPermissions.hasUsageAccess(context)
                }) { Text("Open Settings") }
            }
            if (usageGranted) {
                store.blockedPackages().forEach { pkg ->
                    val mins = FocusPermissions.usageMinutesToday(context, pkg)
                    Text("• ${pkg.substringAfterLast('.')}: ${if (mins < 0) "—" else "$mins min today"}", color = Mint, fontSize = 13.sp)
                }
            }
            if (active) {
                Text("🔥 Focus active — $remainingMin min left", color = Emerald, fontWeight = FontWeight.Bold)
                Button(
                    onClick = {
                        context.startActivity(
                            android.content.Intent(context, FocusLockActivity::class.java)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Open Lock Screen") }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60, 90).forEach { minutes ->
                        Button(
                            onClick = {
                                val until = System.currentTimeMillis() + minutes * 60000L
                                store.setFocusUntil(until)
                                focusUntil = until
                                onChanged()
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("${minutes}m") }
                    }
                }
                Text("Start focus for 15 / 30 / 60 / 90 minutes", color = Mint, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    pin, { pin = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text("Unlock PIN") }, modifier = Modifier.weight(1f), singleLine = true
                )
                Button(onClick = { if (pin.length >= 4) store.setFocusPin(pin) }) { Text("Save PIN") }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                "Streak protection: start Focus before workout, unlock by finishing the mission or with your PIN.",
                color = Cyan, fontSize = 12.sp
            )
        }
    }
}
