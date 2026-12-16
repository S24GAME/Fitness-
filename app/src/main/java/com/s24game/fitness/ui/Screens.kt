package com.s24game.fitness.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s24game.fitness.coach.VoiceCoach
import com.s24game.fitness.data.Catalog
import com.s24game.fitness.data.Exercise
import com.s24game.fitness.data.Meal
import com.s24game.fitness.data.Profile
import com.s24game.fitness.data.Reminder
import com.s24game.fitness.data.Store
import com.s24game.fitness.data.sampleMeals
import java.util.Calendar

@Composable
fun DashboardScreen(
    store: Store,
    refreshKey: Int,
    onStartMission: () -> Unit,
    onOpenDiet: () -> Unit,
    onSpeak: (String) -> Unit,
) {
    val profile = remember(refreshKey) { store.profile() }
    val xp = remember(refreshKey) { store.xp() }
    val streak = remember(refreshKey) { store.streak() }
    val meals = remember(refreshKey) { store.mealsToday() }
    val kcal = meals.sumOf { it.kcal }
    val protein = meals.sumOf { it.proteinG }
    val dayIndex = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7 // Mon=0
    val todayPlan = Catalog.weeklyRoutine[dayIndex]
    val challenge = remember(refreshKey) { store.challengeReps() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            if (profile.name.isBlank()) "Hey Bro 💪" else "Hey ${profile.name} 💪",
            fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Chip("🔥 $streak day streak", Gold)
            Chip("⭐ Level ${store.level()} • $xp XP", Emerald)
            Chip(profile.goal, Cyan)
        }

        // Today's Mission hero
        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier.background(
                    Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF0B241A), Color(0xFF7C2D12)))
                ).padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎯 TODAY'S MISSION", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Text(todayPlan.first, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        if (todayPlan.second.isEmpty()) "Rest day — walk, stretch, recover. Muscles grow on rest days."
                        else todayPlan.second.joinToString(" • ") { Catalog.exercise(it).name },
                        color = Mint
                    )
                    Bar("Level progress", (xp % 500).toFloat(), 500f, Gold, " XP")
                    Button(
                        onClick = onStartMission, modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            if (store.workoutDoneToday()) "✓ Mission Done — Train Again" else "🚀 START MISSION (+50 XP)",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    OutlinedButton(onClick = { onSpeak("greeting") }, modifier = Modifier.fillMaxWidth()) {
                        Text("🎙 Hear me, coach!")
                    }
                }
            }
        }

        // Daily challenge
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E1065)),
            shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🏆 DAILY CHALLENGE", color = Color(0xFFC4B5FD), fontWeight = FontWeight.ExtraBold)
                Text("50 Squats Today (+25 XP)", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Bar("Squats", challenge.toFloat(), Store.CHALLENGE_TARGET.toFloat(), Color(0xFFA78BFA), " reps")
                if (challenge >= Store.CHALLENGE_TARGET)
                    Text("✓ Challenge complete! +25 XP earned", color = Gold, fontWeight = FontWeight.Bold)
            }
        }

        // Meal target
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        SectionTitle("🍗 Meal Target")
                        Text("Protein goal ${profile.proteinTargetG}g • ${profile.calorieTarget} kcal", color = Mint)
                    }
                    ProgressRing(
                        progress = if (profile.calorieTarget > 0) kcal.toFloat() / profile.calorieTarget else 0f,
                        label = "$kcal", sub = "kcal", sizeDp = 104
                    )
                }
                Bar("Protein", protein.toFloat(), profile.proteinTargetG.toFloat(), Emerald, "g")
                Bar("Calories", kcal.toFloat(), profile.calorieTarget.toFloat(), Gold, " kcal")
                val left = (profile.proteinTargetG - protein).coerceAtLeast(0)
                Text(
                    if (left == 0) "✓ Protein goal complete. Muscle building mode ON!"
                    else "Still need ${left}g protein — try chicken, eggs, dal or milk.",
                    color = if (left == 0) Emerald else Gold
                )
                Button(onClick = onOpenDiet, modifier = Modifier.fillMaxWidth()) { Text("Open Fuel Station (Diet)") }
            }
        }

        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("💬 Coach says", color = Gold, fontWeight = FontWeight.Bold)
                Text(
                    "\"Discipline beats motivation. Show up today, your future body is watching.\"",
                    color = Color.White, fontSize = 16.sp
                )
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
fun WorkoutScreen(
    store: Store,
    onOpenTutorial: (Exercise) -> Unit,
    onOpenTutorials: () -> Unit,
    onOpenHandstand: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenBrick: () -> Unit = {},
    onOpenPullUp: () -> Unit = {},
    onWorkoutFinished: () -> Unit,
    onSpeak: (String) -> Unit,
    onChallengeReps: (Int) -> Unit,
) {
    var sessionActive by remember { mutableStateOf(false) }
    var doneSets by remember { mutableStateOf(setOf<String>()) }
    val dayIndex = (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7
    val todayPlan = Catalog.weeklyRoutine[dayIndex]
    val exercises = todayPlan.second.map { Catalog.exercise(it) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("🏋 Workout")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = onOpenTutorials, modifier = Modifier.weight(1f)) { Text("📚 Tutorials") }
            Button(onClick = onOpenHandstand, modifier = Modifier.weight(1f)) { Text("🤸 Handstand") }
            Button(onClick = onOpenCamera, modifier = Modifier.weight(1f)) { Text("📷 Camera") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1503)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).clickable { onOpenBrick() }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("🧱 Desi Brick Workout", color = Gold, fontWeight = FontWeight.ExtraBold)
                    Text("No-Gym Home Weights — brick curls, lateral raises, press, squat",
                        color = Mint, fontSize = 12.sp)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A0E03)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).clickable { onOpenPullUp() }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("🔥 Pull-Up Muscle Map", color = MuscleGlow, fontWeight = FontWeight.ExtraBold)
                    Text("Lats + traps glow — wide / normal / close grip variations",
                        color = Mint, fontSize = 12.sp)
                }
            }
        }

        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Weekly Routine — Beginner, 5 days/week, home, no equipment", color = Gold, fontWeight = FontWeight.Bold)
                Catalog.weeklyRoutine.forEachIndexed { i, (day, ids) ->
                    Text(
                        (if (i == dayIndex) "▶ " else "• ") + day +
                            if (ids.isEmpty()) " — recovery" else " — " + ids.joinToString(", ") { Catalog.exercise(it).name },
                        color = if (i == dayIndex) Color.White else Mint,
                        fontWeight = if (i == dayIndex) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        if (!sessionActive) {
            Button(
                onClick = { sessionActive = true; doneSets = emptySet(); onSpeak("start") },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
            ) { Text("▶ Start Today's Session — ${todayPlan.first}", fontWeight = FontWeight.ExtraBold) }
        } else {
            SectionTitle("Session: ${todayPlan.first}")
            exercises.forEach { exercise ->
                GradientCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("${exercise.muscle} • ${exercise.sets} × ${exercise.reps}", color = Mint, fontSize = 13.sp)
                            }
                            OutlinedButton(onClick = { onOpenTutorial(exercise) }) { Text("Tutorial") }
                        }
                        for (set in 1..exercise.sets) {
                            val key = "${exercise.id}_$set"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = key in doneSets,
                                    onCheckedChange = { checked ->
                                        doneSets = if (checked) doneSets + key else doneSets - key
                                        if (checked) {
                                            onSpeak("set")
                                            if (exercise.id == "squat") onChallengeReps(15)
                                        }
                                    }
                                )
                                Text("Set $set — ${exercise.reps}", color = Color.White)
                            }
                        }
                    }
                }
            }
            val totalSets = exercises.sumOf { it.sets }
            Bar("Session progress", doneSets.size.toFloat(), totalSets.coerceAtLeast(1).toFloat(), Emerald, " sets")
            Button(
                onClick = {
                    sessionActive = false
                    store.completeWorkoutToday()
                    onSpeak("finish")
                    onWorkoutFinished()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
            ) { Text("🏆 Finish Workout (+50 XP, streak up)", fontWeight = FontWeight.ExtraBold) }
            OutlinedButton(onClick = { sessionActive = false }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel session")
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
fun DietScreen(store: Store, refreshKey: Int, onChanged: () -> Unit) {
    val profile = remember(refreshKey) { store.profile() }
    val meals = remember(refreshKey) { store.mealsToday() }
    val kcal = meals.sumOf { it.kcal }
    val protein = meals.sumOf { it.proteinG }
    var customName by remember { mutableStateOf("") }
    var customKcal by remember { mutableStateOf("") }
    var customProtein by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("🍗 Fuel Station — Diet Plan")
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Today: $kcal / ${profile.calorieTarget} kcal", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Protein: ${protein}g / ${profile.proteinTargetG}g", color = Mint)
                        val perMealProtein = profile.proteinTargetG / 4
                        val perMealKcal = profile.calorieTarget / 4
                        Text("Meal target: ~$perMealKcal kcal + ${perMealProtein}g protein × 4 meals", color = Gold)
                    }
                    ProgressRing(
                        progress = if (profile.proteinTargetG > 0) protein.toFloat() / profile.proteinTargetG else 0f,
                        label = "${protein}g", sub = "protein", sizeDp = 104
                    )
                }
                Bar("Protein", protein.toFloat(), profile.proteinTargetG.toFloat(), Emerald, "g")
                Bar("Calories", kcal.toFloat(), profile.calorieTarget.toFloat(), Gold, " kcal")
                val left = (profile.proteinTargetG - protein).coerceAtLeast(0)
                Text(
                    if (left == 0) "✓ Daily protein complete!"
                    else "Need ${left}g more protein. Cheap options: eggs, dal, milk, peanuts, chicken.",
                    color = if (left == 0) Emerald else Gold
                )
            }
        }

        SectionTitle("Quick Add")
        sampleMeals.chunked(2).forEach { rowMeals ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowMeals.forEach { meal ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f).clickable { store.addMeal(meal); onChanged() }
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(meal.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("${meal.kcal} kcal • ${meal.proteinG}g protein", color = Mint, fontSize = 12.sp)
                            Text("+ Add", color = Emerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (rowMeals.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add Custom Meal", color = Gold, fontWeight = FontWeight.Bold)
                OutlinedTextField(customName, { customName = it }, label = { Text("Food name") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(customKcal, { customKcal = it.filter { c -> c.isDigit() } },
                        label = { Text("kcal") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(customProtein, { customProtein = it.filter { c -> c.isDigit() } },
                        label = { Text("Protein g") }, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        if (customName.isNotBlank()) {
                            store.addMeal(Meal(customName, customKcal.toIntOrNull() ?: 0, customProtein.toIntOrNull() ?: 0))
                            customName = ""; customKcal = ""; customProtein = ""
                            onChanged()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Add Meal") }
            }
        }

        if (meals.isNotEmpty()) {
            SectionTitle("Today's Meals")
            meals.forEach { meal ->
                Row(Modifier.fillMaxWidth()) {
                    Text(meal.name, color = Color.White, modifier = Modifier.weight(1f))
                    Text("${meal.kcal} kcal • ${meal.proteinG}g", color = Mint)
                }
            }
            OutlinedButton(onClick = { store.clearMealsToday(); onChanged() }) { Text("Clear today's meals") }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
fun HandstandScreen(store: Store, onOpenTutorial: (Exercise) -> Unit, onChanged: () -> Unit) {
    val foundation = remember { store.foundation() }
    var pushups by remember { mutableStateOf(foundation[0].toString()) }
    var scapula by remember { mutableStateOf(foundation[1].toString()) }
    var hollow by remember { mutableStateOf(foundation[2].toString()) }
    var pike by remember { mutableStateOf(foundation[3].toString()) }
    var done by remember { mutableStateOf(store.handstandSessionsDone()) }

    val targets = listOf(
        Triple("Push-Ups", pushups.toIntOrNull() ?: 0, 40),
        Triple("Scapula Push-Ups", scapula.toIntOrNull() ?: 0, 30),
        Triple("Hollow Hold (sec)", hollow.toIntOrNull() ?: 0, 45),
        Triple("Pike Hold (sec)", pike.toIntOrNull() ?: 0, 30),
    )
    val ready = targets.all { it.second >= it.third }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("🤸 Unlock Handstand in a Month")
        Text("4 weeks • 3 sessions/week (Mon/Wed/Fri) • wall support • learn bail-out first", color = Mint)

        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Foundation Check", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                targets.forEach { (label, value, target) ->
                    Bar(label, value.toFloat(), target.toFloat(), if (value >= target) Emerald else Gold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(pushups, { pushups = it.filter { c -> c.isDigit() } },
                        label = { Text("Push-ups") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(scapula, { scapula = it.filter { c -> c.isDigit() } },
                        label = { Text("Scapula") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(hollow, { hollow = it.filter { c -> c.isDigit() } },
                        label = { Text("Hollow sec") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(pike, { pike = it.filter { c -> c.isDigit() } },
                        label = { Text("Pike sec") }, modifier = Modifier.weight(1f))
                }
                Button(
                    onClick = {
                        store.saveFoundation(
                            pushups.toIntOrNull() ?: 0, scapula.toIntOrNull() ?: 0,
                            hollow.toIntOrNull() ?: 0, pike.toIntOrNull() ?: 0
                        ); onChanged()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Foundation Results") }
                Text(
                    if (ready) "✓ Foundation ready — start Week 1!"
                    else "Build the foundation first. No rush, bro — strong base, safe handstand.",
                    color = if (ready) Emerald else Gold, fontWeight = FontWeight.Bold
                )
            }
        }

        val weeks = listOf(
            "Week 1" to listOf("Elevated Pike Steps 3×8", "Pike Push-Ups 3×5", "Frogstand 4×10s"),
            "Week 2" to listOf("Elevated Pike Steps 3×10", "Pike Push-Ups 4×6", "Wall Handstand 4×20s"),
            "Week 3" to listOf("Pike Push-Ups 4×8", "Wall Handstand leg switches 4×30s", "Frogstand 4×20s"),
            "Week 4" to listOf("Wall Handstand 5×40s", "Balance attempts (1 leg off wall)", "Pike Push-Ups 4×10"),
        )
        weeks.forEachIndexed { weekIndex, (week, items) ->
            GradientCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(week, color = Gold, fontWeight = FontWeight.ExtraBold)
                    items.forEach { Text("• $it", color = Color.White) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("A", "B", "C").forEach { letter ->
                            val id = "W${weekIndex + 1}$letter"
                            val isDone = id in done
                            Button(
                                onClick = {
                                    store.toggleHandstandSession(id)
                                    done = store.handstandSessionsDone()
                                    if (!isDone) { store.completeWorkoutToday(); onChanged() }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text(if (isDone) "✓ $id" else id) }
                        }
                    }
                }
            }
        }
        Text("Progress: ${done.size}/12 sessions", color = Mint)
        Bar("Handstand program", done.size.toFloat(), 12f, Cyan, " sessions")

        SectionTitle("Tutorials")
        listOf("scapula", "hollow", "pike", "frogstand", "wallhandstand").forEach { id ->
            val exercise = Catalog.exercise(id)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenTutorial(exercise) }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(exercise.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(exercise.muscle, color = Emerald, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

@Composable
fun ProfileScreen(
    store: Store,
    onSaved: () -> Unit,
    onOpenDiet: () -> Unit,
    onVoiceSettingsChanged: () -> Unit,
    onRemindersChanged: (List<Reminder>) -> Unit,
    focusSection: @Composable () -> Unit,
) {
    val existing = remember { store.profile() }
    var name by remember { mutableStateOf(existing.name) }
    var age by remember { mutableStateOf(existing.age.toString()) }
    var weight by remember { mutableStateOf(existing.weightKg.toInt().toString()) }
    var height by remember { mutableStateOf(existing.heightCm.toString()) }
    var bodyType by remember { mutableStateOf(existing.bodyType) }
    var goal by remember { mutableStateOf(existing.goal) }
    var level by remember { mutableStateOf(existing.level) }
    var days by remember { mutableIntStateOf(existing.daysPerWeek) }
    var savedMsg by remember { mutableStateOf("") }

    var voiceLang by remember { mutableStateOf(store.voiceLanguage()) }
    var voiceStyle by remember { mutableStateOf(store.voiceStyle()) }
    var voiceOn by remember { mutableStateOf(store.voiceEnabled()) }
    var geminiKey by remember { mutableStateOf(store.geminiKey()) }
    var reminders by remember { mutableStateOf(store.reminders()) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("👤 Profile — Athlete Card")
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (name.isBlank()) "Your Name" else name,
                    color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("⭐ Level ${store.level()}", Gold)
                    Chip("🔥 ${store.streak()} day streak", Emerald)
                    Chip("${store.xp()} XP", Cyan)
                }
                val p = Profile(
                    weightKg = weight.toFloatOrNull() ?: 60f,
                    heightCm = height.toIntOrNull() ?: 170, goal = goal
                )
                Text(
                    "BMI ${"%.1f".format(p.bmi)} • Protein ${p.proteinTargetG}g/day • ${p.calorieTarget} kcal/day",
                    color = Mint
                )
                Text("Meal target: ~${p.calorieTarget / 4} kcal + ${p.proteinTargetG / 4}g protein per meal", color = Gold)
                Button(onClick = onOpenDiet, modifier = Modifier.fillMaxWidth()) { Text("🍗 Open Diet / Meal Target") }
            }
        }

        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Profile Setup", color = Gold, fontWeight = FontWeight.ExtraBold)
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(age, { age = it.filter { c -> c.isDigit() } },
                        label = { Text("Age") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(weight, { weight = it.filter { c -> c.isDigit() } },
                        label = { Text("Weight (kg)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(height, { height = it.filter { c -> c.isDigit() } },
                        label = { Text("Height (cm)") }, modifier = Modifier.weight(1f))
                }
                Text("Body type", color = Mint, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Skinny", "Average", "Heavy", "Muscular").forEach { type ->
                        Box(
                            Modifier.background(
                                if (bodyType == type) Emerald else CardBg, RoundedCornerShape(50)
                            ).clickable { bodyType = type }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(type, color = if (bodyType == type) Color.Black else Color.White,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("Goal", color = Mint, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Build Muscle", "Lose Fat", "Stay Fit").forEach { g ->
                        Box(
                            Modifier.background(if (goal == g) Gold else CardBg, RoundedCornerShape(50))
                                .clickable { goal = g }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(g, color = if (goal == g) Color.Black else Color.White,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text("Level: $level • $days days/week • Home, no equipment", color = Mint)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { l ->
                        Box(
                            Modifier.background(if (level == l) Cyan else CardBg, RoundedCornerShape(50))
                                .clickable { level = l }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(l, color = if (level == l) Color.Black else Color.White,
                                fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Days/week: $days", color = Color.White)
                    OutlinedButton(onClick = { if (days > 1) days-- }) { Text("-") }
                    OutlinedButton(onClick = { if (days < 7) days++ }) { Text("+") }
                }
                Button(
                    onClick = {
                        store.saveProfile(
                            Profile(
                                name = name, age = age.toIntOrNull() ?: 20,
                                weightKg = weight.toFloatOrNull() ?: 60f,
                                heightCm = height.toIntOrNull() ?: 170,
                                bodyType = bodyType, goal = goal, level = level,
                                daysPerWeek = days, equipment = "Home - No Equipment"
                            )
                        )
                        savedMsg = "✓ Profile saved. Routine, diet and protein target updated."
                        onSaved()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
                if (savedMsg.isNotBlank()) Text(savedMsg, color = Emerald)
            }
        }

        // Voice coach settings
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎙 AI Voice Coach", color = Gold, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Switch(checked = voiceOn, onCheckedChange = {
                        voiceOn = it; store.setVoiceEnabled(it); onVoiceSettingsChanged()
                    })
                }
                Text("Voice language", color = Mint, fontWeight = FontWeight.Bold)
                VoiceCoach.LANGUAGES.chunked(2).forEach { rowLangs ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowLangs.forEach { (code, label) ->
                            Box(
                                Modifier.weight(1f).background(
                                    if (voiceLang == code) Emerald else CardBg, RoundedCornerShape(14.dp)
                                ).clickable {
                                    voiceLang = code; store.setVoiceLanguage(code); onVoiceSettingsChanged()
                                }.padding(12.dp)
                            ) {
                                Text(label, color = if (voiceLang == code) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
                Text("Coach style", color = Mint, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VoiceCoach.STYLES.forEach { style ->
                        Box(
                            Modifier.background(if (voiceStyle == style) Gold else CardBg, RoundedCornerShape(50))
                                .clickable {
                                    voiceStyle = style; store.setVoiceStyle(style); onVoiceSettingsChanged()
                                }.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(style, color = if (voiceStyle == style) Color.Black else Color.White,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Text(
                    "Tip: install Google Text-to-Speech voices for Bangla/Hindi/Urdu in Android Settings for the most human voice.",
                    color = Mint, fontSize = 12.sp
                )
            }
        }

        // Gemini key
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🤖 Gemini API Key", color = Gold, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Used for AI camera form check, food scan and pep talks. Free from Google AI Studio. Stored only on this phone.",
                    color = Mint, fontSize = 13.sp
                )
                OutlinedTextField(
                    geminiKey, { geminiKey = it }, label = { Text("Gemini API key") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Button(onClick = { store.setGeminiKey(geminiKey); savedMsg = "✓ API key saved on this phone." },
                    modifier = Modifier.fillMaxWidth()) { Text("Save API Key") }
            }
        }

        // Reminders
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("⏰ Reminders", color = Gold, fontWeight = FontWeight.ExtraBold)
                reminders.forEachIndexed { index, reminder ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(reminder.label, color = Color.White, fontWeight = FontWeight.Bold)
                            Text("%02d:%02d".format(reminder.hour, reminder.minute), color = Mint)
                        }
                        OutlinedButton(onClick = {
                            val updated = reminders.toMutableList()
                            val r = updated[index]
                            updated[index] = r.copy(hour = (r.hour + 1) % 24)
                            reminders = updated; store.saveReminders(updated); onRemindersChanged(updated)
                        }) { Text("+1h") }
                        Switch(checked = reminder.enabled, onCheckedChange = { on ->
                            val updated = reminders.toMutableList()
                            updated[index] = updated[index].copy(enabled = on)
                            reminders = updated; store.saveReminders(updated); onRemindersChanged(updated)
                        })
                    }
                }
                Text("Allow notifications when asked so reminders can ring.", color = Mint, fontSize = 12.sp)
            }
        }

        focusSection()
        Spacer(Modifier.height(84.dp))
    }
}

/**
 * Desi Brick Workout / No-Gym Home Weights: rooftop-style session with a
 * brick in each hand. Safety first, then a sets checklist like the main
 * workout session; finishing counts toward XP + streak.
 */
@Composable
fun BrickWorkoutScreen(
    store: Store,
    onOpenTutorial: (Exercise) -> Unit,
    onWorkoutFinished: () -> Unit,
    onSpeak: (String) -> Unit,
) {
    var sessionActive by remember { mutableStateOf(false) }
    var doneSets by remember { mutableStateOf(setOf<String>()) }
    val exercises = Catalog.brickRoutine.map { Catalog.exercise(it) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("🧱 Desi Brick Workout")
        Text(
            "No-Gym Home Weights — no dumbbells, no problem. One brick in each hand, " +
                "rooftop or home floor, full upper-body + legs session.",
            color = Mint
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1503)),
            shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🧱 BRICK SAFETY — READ FIRST", color = Gold, fontWeight = FontWeight.ExtraBold)
                Catalog.brickSafetyNotes.forEach { Text(it, color = Color.White, fontSize = 13.sp) }
            }
        }

        if (!sessionActive) {
            Button(
                onClick = { sessionActive = true; doneSets = emptySet(); onSpeak("start") },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
            ) { Text("▶ Start Brick Session (+50 XP)", fontWeight = FontWeight.ExtraBold) }
        } else {
            SectionTitle("Brick Session")
            exercises.forEach { exercise ->
                GradientCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row {
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("${exercise.muscle} • ${exercise.sets} × ${exercise.reps}",
                                    color = Mint, fontSize = 13.sp)
                            }
                            OutlinedButton(onClick = { onOpenTutorial(exercise) }) { Text("Tutorial") }
                        }
                        for (set in 1..exercise.sets) {
                            val key = "${exercise.id}_$set"
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = key in doneSets,
                                    onCheckedChange = { checked ->
                                        doneSets = if (checked) doneSets + key else doneSets - key
                                        if (checked) onSpeak("set")
                                    }
                                )
                                Text("Set $set — ${exercise.reps}", color = Color.White)
                            }
                        }
                    }
                }
            }
            val totalSets = exercises.sumOf { it.sets }
            Bar("Session progress", doneSets.size.toFloat(), totalSets.coerceAtLeast(1).toFloat(),
                Emerald, " sets")
            Button(
                onClick = {
                    sessionActive = false
                    store.completeWorkoutToday()
                    onSpeak("finish")
                    onWorkoutFinished()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
            ) { Text("🏆 Finish Brick Workout (+50 XP, streak up)", fontWeight = FontWeight.ExtraBold) }
            OutlinedButton(onClick = { sessionActive = false }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel session")
            }
        }

        SectionTitle("All Brick Exercises")
        Catalog.brickExercises.forEach { exercise ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenTutorial(exercise) }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(exercise.name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(exercise.muscle, color = Emerald, fontSize = 12.sp)
                        }
                        Chip("${exercise.sets} × ${exercise.reps}", Gold)
                    }
                    MangaStage(exercise)
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}

/**
 * Pull-Up Muscle Map: back-view muscle-highlight stage (lats/traps glow
 * red-orange), grip variations selector at the top, and the beginner
 * progression dead hang -> negative -> close -> normal -> wide.
 */
@Composable
fun PullUpScreen(onOpenTutorial: (Exercise) -> Unit) {
    var grip by remember { mutableStateOf("Normal") }
    val selected = Catalog.pullUpForGrip(grip)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("🔥 Pull-Up Muscle Map")
        Text(
            "Back view — target muscles glow red/orange. Pick a grip to see how " +
                "hand position changes the lats, traps and biceps work.",
            color = Mint
        )

        Text("Grip variation", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Catalog.pullUpGrips.forEach { g ->
                val isSelected = grip == g
                Box(
                    Modifier.weight(1f).background(
                        if (isSelected) MuscleGlow else CardBg, RoundedCornerShape(14.dp)
                    ).clickable { grip = g }.padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(g.uppercase() + " GRIP",
                        color = if (isSelected) Color.White else Mint,
                        fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        MangaStage(selected)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            selected.muscleLabels.forEach { label -> Chip(label, MuscleGlow) }
        }
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(selected.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("${selected.muscle} • ${selected.sets} sets × ${selected.reps}", color = Gold)
                selected.cues.forEach { Text("• $it", color = Color.White) }
                Button(onClick = { onOpenTutorial(selected) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Full Tutorial (injury zones)")
                }
            }
        }

        SectionTitle("Beginner Progression")
        Text("No pull-up yet? Climb this ladder, bro.", color = Mint)
        Catalog.pullUpProgression.forEachIndexed { index, id ->
            val exercise = Catalog.exercise(id)
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenTutorial(exercise) }
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${index + 1}", color = MuscleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${exercise.muscle} • ${exercise.sets} × ${exercise.reps}",
                            color = Mint, fontSize = 12.sp)
                    }
                    Text("›", color = Mint, fontSize = 20.sp)
                }
            }
        }
        Spacer(Modifier.height(84.dp))
    }
}
