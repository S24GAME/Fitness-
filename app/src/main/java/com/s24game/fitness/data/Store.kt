package com.s24game.fitness.data

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Simple local persistence (SharedPreferences). No account, no cloud. */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("fitness_app", Context.MODE_PRIVATE)

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    // Profile
    fun saveProfile(p: Profile) = prefs.edit()
        .putString("name", p.name).putInt("age", p.age)
        .putFloat("weight", p.weightKg).putInt("height", p.heightCm)
        .putString("bodyType", p.bodyType).putString("goal", p.goal)
        .putString("level", p.level).putInt("days", p.daysPerWeek)
        .putString("equipment", p.equipment)
        .putBoolean("profileDone", true).apply()

    fun profile(): Profile = Profile(
        name = prefs.getString("name", "") ?: "",
        age = prefs.getInt("age", 20),
        weightKg = prefs.getFloat("weight", 60f),
        heightCm = prefs.getInt("height", 170),
        bodyType = prefs.getString("bodyType", "Average") ?: "Average",
        goal = prefs.getString("goal", "Build Muscle") ?: "Build Muscle",
        level = prefs.getString("level", "Beginner") ?: "Beginner",
        daysPerWeek = prefs.getInt("days", 5),
        equipment = prefs.getString("equipment", "Home - No Equipment") ?: "Home - No Equipment",
    )

    fun profileDone(): Boolean = prefs.getBoolean("profileDone", false)

    // XP / streak
    fun xp(): Int = prefs.getInt("xp", 0)
    fun addXp(amount: Int) = prefs.edit().putInt("xp", xp() + amount).apply()
    fun level(): Int = xp() / 500 + 1

    fun streak(): Int {
        val last = prefs.getString("lastWorkoutDay", "") ?: ""
        val stored = prefs.getInt("streak", 0)
        if (last == today() || last == yesterday()) return stored
        return 0
    }

    private fun yesterday(): String {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    /** Call when a workout session is finished. Returns new streak. */
    fun completeWorkoutToday(): Int {
        val last = prefs.getString("lastWorkoutDay", "") ?: ""
        if (last == today()) return streak()
        val newStreak = if (last == yesterday()) prefs.getInt("streak", 0) + 1 else 1
        prefs.edit().putString("lastWorkoutDay", today()).putInt("streak", newStreak).apply()
        addXp(50)
        return newStreak
    }

    fun workoutDoneToday(): Boolean = (prefs.getString("lastWorkoutDay", "") ?: "") == today()

    // Daily challenge (reps logged today)
    fun challengeReps(): Int =
        if ((prefs.getString("challengeDay", "") ?: "") == today()) prefs.getInt("challengeReps", 0) else 0

    fun addChallengeReps(reps: Int) {
        val total = challengeReps() + reps
        prefs.edit().putString("challengeDay", today()).putInt("challengeReps", total).apply()
        if (total >= CHALLENGE_TARGET && !prefs.getBoolean("challengePaid_" + today(), false)) {
            prefs.edit().putBoolean("challengePaid_" + today(), true).apply()
            addXp(25)
        }
    }

    // Meals today
    fun mealsToday(): List<Meal> {
        val raw = prefs.getString("meals_" + today(), "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull {
            val parts = it.split("|")
            if (parts.size == 3) Meal(parts[0], parts[1].toIntOrNull() ?: 0, parts[2].toIntOrNull() ?: 0) else null
        }
    }

    fun addMeal(meal: Meal) {
        val list = mealsToday() + meal
        val raw = list.joinToString(";") { "${it.name}|${it.kcal}|${it.proteinG}" }
        prefs.edit().putString("meals_" + today(), raw).apply()
    }

    fun clearMealsToday() = prefs.edit().remove("meals_" + today()).apply()

    // Handstand foundation
    fun saveFoundation(pushups: Int, scapula: Int, hollowSec: Int, pikeSec: Int) = prefs.edit()
        .putInt("f_pushups", pushups).putInt("f_scapula", scapula)
        .putInt("f_hollow", hollowSec).putInt("f_pike", pikeSec).apply()

    fun foundation(): IntArray = intArrayOf(
        prefs.getInt("f_pushups", 0), prefs.getInt("f_scapula", 0),
        prefs.getInt("f_hollow", 0), prefs.getInt("f_pike", 0)
    )

    fun handstandSessionsDone(): Set<String> =
        (prefs.getString("hs_done", "") ?: "").split(",").filter { it.isNotBlank() }.toSet()

    fun toggleHandstandSession(id: String) {
        val set = handstandSessionsDone().toMutableSet()
        if (!set.add(id)) set.remove(id)
        prefs.edit().putString("hs_done", set.joinToString(",")).apply()
    }

    // Settings: voice + Gemini
    fun voiceLanguage(): String = prefs.getString("voiceLang", "en") ?: "en"
    fun setVoiceLanguage(code: String) = prefs.edit().putString("voiceLang", code).apply()
    fun voiceStyle(): String = prefs.getString("voiceStyle", "Friendly Bro") ?: "Friendly Bro"
    fun setVoiceStyle(style: String) = prefs.edit().putString("voiceStyle", style).apply()
    fun voiceEnabled(): Boolean = prefs.getBoolean("voiceOn", true)
    fun setVoiceEnabled(on: Boolean) = prefs.edit().putBoolean("voiceOn", on).apply()

    fun geminiKey(): String = prefs.getString("geminiKey", "") ?: ""
    fun setGeminiKey(key: String) = prefs.edit().putString("geminiKey", key.trim()).apply()

    // Reminders: "label|hour|minute|enabled" joined by ;
    fun reminders(): List<Reminder> {
        val raw = prefs.getString("reminders", DEFAULT_REMINDERS) ?: DEFAULT_REMINDERS
        return raw.split(";").mapNotNull {
            val p = it.split("|")
            if (p.size == 4) Reminder(p[0], p[1].toIntOrNull() ?: 7, p[2].toIntOrNull() ?: 0, p[3] == "1") else null
        }
    }

    fun saveReminders(list: List<Reminder>) {
        val raw = list.joinToString(";") { "${it.label}|${it.hour}|${it.minute}|${if (it.enabled) 1 else 0}" }
        prefs.edit().putString("reminders", raw).apply()
    }

    // Focus block
    fun focusUntil(): Long = prefs.getLong("focusUntil", 0L)
    fun setFocusUntil(epochMs: Long) = prefs.edit().putLong("focusUntil", epochMs).apply()
    fun focusPin(): String = prefs.getString("focusPin", "1234") ?: "1234"
    fun setFocusPin(pin: String) = prefs.edit().putString("focusPin", pin).apply()
    fun blockedPackages(): Set<String> =
        (prefs.getString("blockedPkgs", DEFAULT_BLOCKED) ?: DEFAULT_BLOCKED)
            .split(",").filter { it.isNotBlank() }.toSet()

    fun setBlockedPackages(pkgs: Set<String>) =
        prefs.edit().putString("blockedPkgs", pkgs.joinToString(",")).apply()

    companion object {
        const val CHALLENGE_TARGET = 50
        private const val DEFAULT_REMINDERS =
            "Workout|7|0|1;Meal - Protein|13|0|1;Water|16|0|1;Sleep|22|30|1"
        private const val DEFAULT_BLOCKED =
            "com.facebook.katana,com.instagram.android,com.zhiliaoapp.musically,com.google.android.youtube"
    }
}

data class Reminder(val label: String, val hour: Int, val minute: Int, val enabled: Boolean)
