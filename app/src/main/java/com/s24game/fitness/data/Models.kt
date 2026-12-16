package com.s24game.fitness.data

data class Profile(
    val name: String = "",
    val age: Int = 20,
    val weightKg: Float = 60f,
    val heightCm: Int = 170,
    val bodyType: String = "Average", // Skinny / Average / Heavy / Muscular
    val goal: String = "Build Muscle",
    val level: String = "Beginner",
    val daysPerWeek: Int = 5,
    val equipment: String = "Home - No Equipment",
) {
    val bmi: Float get() = if (heightCm > 0) weightKg / ((heightCm / 100f) * (heightCm / 100f)) else 0f
    val proteinTargetG: Int get() = (weightKg * 1.8f).toInt().coerceIn(60, 220)
    val calorieTarget: Int get() {
        val base = (weightKg * 33f).toInt()
        return when (goal) {
            "Lose Fat" -> base - 400
            "Build Muscle" -> base + 300
            else -> base
        }.coerceIn(1400, 4000)
    }
}

data class Exercise(
    val id: String,
    val name: String,
    val muscle: String,
    val sets: Int,
    val reps: String,
    val cues: List<String>,
    val injuryZone: String,
    val injuryName: String,
    val wrongForm: String,
    val prevention: String,
    val recovery: String,
    val severity: Int, // 1..5
    val category: String = "Bodyweight", // Bodyweight / Desi Brick / Pull-Up / Handstand
    val muscleLabels: List<String> = emptyList(), // glowing labels on the muscle-highlight stage
    val grip: String? = null, // pull-up grip variation: Wide / Normal / Close
    val equipment: String = "No equipment",
)

object Catalog {
    val exercises = listOf(
        Exercise("pushup", "Push-Up", "Chest / Triceps", 4, "12-15 reps",
            listOf("Hands under shoulders", "Body in one straight line", "Chest to fist-height from floor", "Exhale as you push up"),
            "Wrist / Shoulder", "Wrist strain, shoulder impingement",
            "Elbows flaring 90 degrees, hips sagging, head dropping",
            "Elbows 45 degrees, brace core and glutes, neutral neck",
            "Rest 48-72h, wrist mobility, ice if swollen", 3),
        Exercise("diamond", "Diamond Push-Up", "Triceps / Inner Chest", 3, "8-12 reps",
            listOf("Hands form a diamond under chest", "Elbows close to body", "Slow negative"),
            "Wrist / Elbow", "Wrist strain, elbow tendinitis",
            "Hands too far forward, elbows flaring",
            "Warm up wrists, keep elbows tucked", "Reduce volume, forearm stretches", 3),
        Exercise("incline", "Incline Push-Up", "Lower Chest", 3, "12-15 reps",
            listOf("Hands on chair/bed edge", "Straight body line", "Full range of motion"),
            "Shoulder", "Shoulder strain",
            "Hips bending, partial reps",
            "Brace core, controlled tempo", "Rest, band external rotations", 2),
        Exercise("decline", "Decline Push-Up", "Upper Chest / Shoulders", 3, "10-12 reps",
            listOf("Feet elevated on box", "Hands slightly wider", "Head neutral"),
            "Shoulder / Neck", "Shoulder impingement, neck strain",
            "Box too high, head looking up",
            "Moderate box height, chin tucked", "Neck mobility, rest shoulders", 3),
        Exercise("squat", "Squat", "Quads / Glutes", 4, "15-20 reps",
            listOf("Feet shoulder width", "Knees track over toes", "Chest up, hips back", "Drive through full foot"),
            "Knee / Lower Back", "Knee pain, lower back strain",
            "Knees caving in, back rounding, heels lifting",
            "Push knees out, brace core, flat back",
            "Rest, hip mobility, reduce depth if pain", 4),
        Exercise("situp", "Sit-Up", "Abs / Hip Flexors", 3, "15 reps",
            listOf("Knees bent, feet flat", "Curl up vertebra by vertebra", "Exhale at top"),
            "Neck / Lower Back", "Neck strain, disc irritation",
            "Pulling head with hands, jerking up",
            "Hands crossed on chest, slow tempo", "McGill curl-up instead, rest", 3),
        Exercise("crunch", "Crunch", "Abs", 3, "15-20 reps",
            listOf("Lower back stays on floor", "Shoulder blades lift only", "Exhale and squeeze"),
            "Neck", "Neck strain",
            "Chin to chest, pulling head",
            "Fingertips light behind ears, gaze up", "Neck stretches, rest", 2),
        Exercise("plank", "Plank", "Core", 3, "40-60 sec",
            listOf("Elbows under shoulders", "Glutes squeezed", "Straight line head to heels"),
            "Lower Back / Shoulder", "Lower back strain",
            "Hips sagging or piking up",
            "Brace like expecting a punch", "Shorter holds, dead bugs", 2),
        Exercise("lunge", "Lunge", "Legs / Glutes", 3, "10 each leg",
            listOf("Long step forward", "Front knee over ankle", "Torso tall"),
            "Knee", "Knee strain",
            "Knee caving, torso leaning far forward",
            "Push through front heel", "Rest, quad stretching", 3),
        Exercise("pike", "Pike Push-Up", "Shoulders", 3, "8-10 reps",
            listOf("Hips high, inverted V", "Head between arms", "Press floor away"),
            "Shoulder / Neck", "Shoulder impingement",
            "Elbows flaring, head crashing down",
            "Tripod head position, controlled negative", "Rest shoulders 72h", 4),
        Exercise("scapula", "Scapula Push-Up", "Serratus / Shoulders", 3, "15 reps",
            listOf("Arms straight, plank position", "Sink chest, then push floor away", "Only shoulder blades move"),
            "Shoulder", "Shoulder irritation",
            "Bending elbows, hips moving",
            "Small controlled range", "Rest, wall slides", 2),
        Exercise("hollow", "Hollow Body Hold", "Core", 3, "40-50 sec",
            listOf("Lower back pressed to floor", "Arms and legs extended", "Ribs down"),
            "Lower Back", "Lower back strain",
            "Back arching off floor",
            "Tuck knees if back lifts", "Dead bugs, rest", 2),
        Exercise("frogstand", "Frogstand", "Wrists / Balance", 4, "10-20 sec",
            listOf("Hands flat, fingers spread", "Knees on elbows", "Lean slowly, gaze forward"),
            "Wrist / Face fall", "Wrist strain, fall injury",
            "Leaning too fast, no pillow in front",
            "Pillow in front, finger brakes", "Wrist rest, ice if needed", 4),
        Exercise("wallhandstand", "Wall Handstand Drill", "Shoulders / Balance", 4, "20-40 sec",
            listOf("Kick up to wall", "Push tall through shoulders", "Leg switches slowly"),
            "Shoulder / Wrist / Neck", "Shoulder strain, fall injury",
            "Arched back, bent elbows, no bail-out plan",
            "Learn cartwheel bail-out first, wall support", "Rest, shoulder mobility", 5),

        // ---- Desi Brick Workout / No-Gym Home Weights ----
        // Rooftop/home training with a brick in each hand instead of dumbbells.
        Exercise("brick_curl", "Brick Curl", "Biceps / Forearms", 4, "12-15 reps",
            listOf("One brick in each hand, palms facing forward", "Elbows pinned to your sides", "Curl up slow, squeeze biceps 1 sec", "Lower slowly — do not swing or drop the brick"),
            "Wrist / Elbow", "Wrist strain, elbow tendinitis, dropped-brick foot injury",
            "Swinging the body, elbows drifting forward, loose grip on a dusty brick",
            "Wash and dry bricks first, grip the flat sides firmly, start light, shoes on",
            "Rest 48h, forearm stretches, ice if swollen", 3,
            category = "Desi Brick", muscleLabels = listOf("BICEPS", "FOREARMS"),
            equipment = "2 bricks"),
        Exercise("brick_hammer", "Brick Hammer Curl", "Biceps / Brachialis / Forearms", 3, "12 reps",
            listOf("Palms facing each other (neutral grip)", "Curl bricks up to shoulder height", "Keep wrists straight and locked"),
            "Wrist / Forearm", "Forearm strain, wrist sprain",
            "Bending wrists back, using momentum",
            "Neutral grip is wrist-friendly — keep it strict and slow",
            "Rest, wrist mobility circles", 2,
            category = "Desi Brick", muscleLabels = listOf("BRACHIALIS", "FOREARMS", "BICEPS"),
            equipment = "2 bricks"),
        Exercise("brick_lateral", "Brick Lateral Raise", "Side Delts / Shoulders", 4, "12-15 reps",
            listOf("Slight bend in elbows, bricks at your sides", "Raise out to shoulder height, pinkies slightly up", "Lead with elbows, not hands", "Lower slowly — 3 seconds down"),
            "Shoulder", "Shoulder impingement, trap overuse",
            "Shrugging up to ears, raising above shoulder height, swinging",
            "Start very light (half-brick if needed), stop at shoulder height",
            "Rest shoulders 72h, band external rotations", 3,
            category = "Desi Brick", muscleLabels = listOf("SIDE DELTS", "TRAPS"),
            equipment = "2 bricks (light)"),
        Exercise("brick_press", "Brick Overhead Press", "Shoulders / Triceps", 4, "10-12 reps",
            listOf("Bricks at shoulder height, palms forward", "Brace core and glutes, ribs down", "Press overhead until arms are straight", "Do not arch the lower back"),
            "Shoulder / Lower Back", "Shoulder impingement, lower back strain, dropped brick",
            "Arching back, pressing in front of the face, loose grip overhead",
            "Firm grip, clear space overhead, start light, stop if shoulders pinch",
            "Rest, thoracic mobility, dead hangs", 4,
            category = "Desi Brick", muscleLabels = listOf("FRONT DELTS", "TRICEPS", "CORE"),
            equipment = "2 bricks"),
        Exercise("brick_row", "Brick Bent-Over Row", "Lats / Upper Back / Biceps", 4, "12 reps",
            listOf("Hinge at hips, flat back, bricks hanging down", "Pull bricks to your lower ribs", "Squeeze shoulder blades together", "Neck neutral, gaze at floor"),
            "Lower Back", "Lower back strain, hamstring pull",
            "Rounded back, standing too upright, jerking the bricks up",
            "Flat back, brace core, hinge — do not squat the weight up",
            "Rest, cat-cow, hip hinge practice with no weight", 4,
            category = "Desi Brick", muscleLabels = listOf("LATS", "RHOMBOIDS", "BICEPS"),
            equipment = "2 bricks"),
        Exercise("brick_squat", "Brick Goblet Squat", "Quads / Glutes", 4, "15 reps",
            listOf("Hold one brick at your chest with both hands", "Feet shoulder width, sit hips down between heels", "Knees track over toes, chest tall", "Drive through full foot to stand"),
            "Knee / Lower Back", "Knee pain, lower back strain",
            "Knees caving in, heels lifting, brick pulling chest down",
            "Elbows under the brick, brace core, controlled depth",
            "Rest, hip mobility, reduce load if knees ache", 3,
            category = "Desi Brick", muscleLabels = listOf("QUADS", "GLUTES", "CORE"),
            equipment = "1 brick"),
        Exercise("brick_rdl", "Brick Romanian Deadlift", "Hamstrings / Glutes / Lower Back", 3, "12 reps",
            listOf("Bricks in front of thighs, soft knees", "Push hips back, bricks slide down your legs", "Flat back, feel hamstring stretch", "Squeeze glutes to stand tall"),
            "Lower Back / Hamstring", "Lower back strain, hamstring strain",
            "Rounding the back, bending knees into a squat, bricks drifting away",
            "Hinge, do not squat; keep bricks close to legs; start light",
            "Rest, gentle hamstring stretches after 48h", 4,
            category = "Desi Brick", muscleLabels = listOf("HAMSTRINGS", "GLUTES", "LOWER BACK"),
            equipment = "2 bricks"),
        Exercise("brick_lunge", "Brick Walking Lunge", "Legs / Glutes", 3, "10 each leg",
            listOf("Brick in each hand at your sides", "Long step, torso tall", "Front knee tracks over toes", "Push through front heel"),
            "Knee / Ankle", "Knee strain, ankle roll on uneven roof/floor",
            "Short steps, knee caving, training on wet or uneven surface",
            "Flat dry surface, shoes on, controlled steps",
            "Rest, quad and calf stretching", 3,
            category = "Desi Brick", muscleLabels = listOf("QUADS", "GLUTES", "CALVES"),
            equipment = "2 bricks"),

        // ---- Pull-Up variations (muscle-highlight: lats / traps glow) ----
        Exercise("pullup_wide", "Wide-Grip Pull-Up", "Lats / Traps / Rear Delts", 4, "5-8 reps",
            listOf("Grip wider than shoulders, palms away", "Hang with straight arms, shoulders down", "Pull chest to bar, elbows drive down and out", "Lower slowly to a full hang"),
            "Shoulder / Elbow", "Shoulder impingement, elbow tendinitis",
            "Half reps, swinging/kipping, shrugging to ears",
            "Full range, controlled tempo, build up with negatives first",
            "Rest 72h, dead hangs, shoulder mobility", 4,
            category = "Pull-Up", muscleLabels = listOf("LATS", "TRAPS", "REAR DELTS", "BICEPS"),
            grip = "Wide", equipment = "Pull-up bar / strong rod"),
        Exercise("pullup_normal", "Normal-Grip Pull-Up", "Lats / Biceps / Traps", 4, "6-10 reps",
            listOf("Grip at shoulder width, palms away", "Brace core, legs still", "Chin over bar, chest tall", "Lower under control to straight arms"),
            "Elbow / Shoulder", "Elbow tendinitis, shoulder strain",
            "Kicking legs, chin jutting, dropping fast",
            "Strict form, squeeze lats at top, slow negative",
            "Rest, forearm stretches, ice elbows if sore", 3,
            category = "Pull-Up", muscleLabels = listOf("LATS", "BICEPS", "TRAPS", "FOREARMS"),
            grip = "Normal", equipment = "Pull-up bar / strong rod"),
        Exercise("pullup_close", "Close-Grip Pull-Up", "Biceps / Lats / Forearms", 3, "8-12 reps",
            listOf("Hands close together (under shoulder width), palms away or facing you", "Pull until chin clears bar", "Elbows travel close to ribs", "Full hang at the bottom"),
            "Elbow / Wrist", "Elbow tendinitis, wrist strain",
            "Hands so close wrists bend hard, half reps",
            "Keep a small gap between hands, neutral wrists",
            "Rest, wrist mobility, reduce volume", 3,
            category = "Pull-Up", muscleLabels = listOf("BICEPS", "LATS", "FOREARMS"),
            grip = "Close", equipment = "Pull-up bar / strong rod"),
        Exercise("pullup_negative", "Negative Pull-Up", "Lats / Biceps (builder)", 4, "4-6 reps, 5 sec down",
            listOf("Jump or step up so chin is over bar", "Lower yourself as slowly as possible", "Aim for 5 seconds on the way down", "Reset each rep — this builds your first pull-up"),
            "Elbow / Shoulder", "Muscle soreness, elbow irritation",
            "Dropping fast, no control at bottom",
            "Use a chair to get up safely, control every centimetre",
            "48-72h rest — negatives make you very sore at first", 3,
            category = "Pull-Up", muscleLabels = listOf("LATS", "BICEPS", "TRAPS"),
            equipment = "Pull-up bar / strong rod + chair"),
        Exercise("dead_hang", "Dead Hang", "Grip / Shoulders / Lats", 3, "30-60 sec",
            listOf("Hang from bar, arms straight", "Shoulders active — pull them down from ears", "Breathe slowly, core lightly braced"),
            "Shoulder / Grip", "Shoulder irritation, hand blisters",
            "Completely relaxed shoulders, swinging",
            "Active shoulders, build time gradually, chalk/towel for grip",
            "Hand care, shoulder mobility", 2,
            category = "Pull-Up", muscleLabels = listOf("FOREARMS", "LATS", "SHOULDERS"),
            equipment = "Pull-up bar / strong rod"),
    )

    val weeklyRoutine: List<Pair<String, List<String>>> = listOf(
        "Day 1 - Push" to listOf("pushup", "diamond", "incline", "plank"),
        "Day 2 - Legs" to listOf("squat", "lunge", "squat", "plank"),
        "Day 3 - Core" to listOf("crunch", "situp", "hollow", "plank"),
        "Day 4 - Push + Shoulders" to listOf("decline", "pike", "pushup", "scapula"),
        "Day 5 - Full Body" to listOf("squat", "pushup", "lunge", "crunch"),
        "Day 6 - Rest" to emptyList(),
        "Day 7 - Rest" to emptyList(),
    )

    fun exercise(id: String): Exercise = exercises.first { it.id == id }

    // ---- Desi Brick Workout / No-Gym Home Weights ----
    val brickExercises: List<Exercise> get() = exercises.filter { it.category == "Desi Brick" }

    /** One full rooftop/home session, in order. */
    val brickRoutine: List<String> = listOf(
        "brick_curl", "brick_lateral", "brick_press", "brick_row", "brick_squat", "brick_rdl"
    )

    val brickSafetyNotes: List<String> = listOf(
        "🧱 Wash bricks with water and let them dry — dust and grit ruin your grip",
        "✋ Grip the flat sides firmly; check for cracks before every session",
        "⚠ Mind sharp edges and corners — gloves or a cloth wrap help",
        "🪶 Start light: one brick, or a half-brick, until form is perfect",
        "👟 Wear shoes and train on a flat, dry surface — never over your feet",
        "🚫 Never press a brick overhead with a loose grip; clear space around you",
        "🧼 Wash hands after training; keep bricks away from food areas",
        "📈 Progress by reps first, then a heavier brick — not both at once",
    )

    // ---- Pull-Up variations ----
    val pullUpExercises: List<Exercise> get() = exercises.filter { it.category == "Pull-Up" }

    /** Grip selector order shown at the top of pull-up tutorials. */
    val pullUpGrips: List<String> = listOf("Wide", "Normal", "Close")

    fun pullUpForGrip(grip: String): Exercise =
        pullUpExercises.firstOrNull { it.grip == grip } ?: exercise("pullup_normal")

    /** Beginner progression: hang -> negative -> close -> normal -> wide. */
    val pullUpProgression: List<String> = listOf(
        "dead_hang", "pullup_negative", "pullup_close", "pullup_normal", "pullup_wide"
    )

    // ---- Muscle-group selector (tutorials) ----
    val muscleGroups: List<String> = listOf(
        "All", "Chest", "Back", "Shoulders", "Arms", "Legs", "Core",
        "Desi Brick", "Pull-Up", "Handstand"
    )

    fun matchesMuscleGroup(exercise: Exercise, group: String): Boolean {
        val m = exercise.muscle.lowercase()
        return when (group) {
            "All" -> true
            "Chest" -> "chest" in m
            "Back" -> "lats" in m || "back" in m || "traps" in m
            "Shoulders" -> "shoulder" in m || "delt" in m
            "Arms" -> "biceps" in m || "triceps" in m || "forearm" in m || "brachialis" in m
            "Legs" -> "quad" in m || "glute" in m || "legs" in m || "hamstring" in m
            "Core" -> "core" in m || "abs" in m
            "Desi Brick" -> exercise.category == "Desi Brick"
            "Pull-Up" -> exercise.category == "Pull-Up"
            "Handstand" -> exercise.id in setOf(
                "scapula", "hollow", "pike", "frogstand", "wallhandstand"
            )
            else -> true
        }
    }
}

data class Meal(val name: String, val kcal: Int, val proteinG: Int)

val sampleMeals = listOf(
    Meal("Egg (1 pc)", 70, 6),
    Meal("Chicken breast 100g", 165, 31),
    Meal("Rice 1 cup cooked", 200, 4),
    Meal("Milk 250ml", 150, 8),
    Meal("Banana", 105, 1),
    Meal("Peanuts 30g", 170, 8),
    Meal("Lentils (dal) 1 cup", 230, 18),
    Meal("Fish 100g", 180, 26),
    Meal("Oats 50g", 190, 7),
    Meal("Yogurt 200g", 120, 10),
)
