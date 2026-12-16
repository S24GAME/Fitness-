package com.s24game.fitness.coach

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

/**
 * Motivational voice coach using Android TextToSpeech.
 * Picks the most natural (neural / network / enhanced) voice for the selected language.
 * Languages: English (en), Bangla (bn), Hindi (hi), Urdu (ur).
 */
class VoiceCoach(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    var languageCode: String = "en"
    var style: String = "Friendly Bro"
    var enabled: Boolean = true
    var onSpeakingChanged: ((Boolean) -> Unit)? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) applyVoice()
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) { onSpeakingChanged?.invoke(true) }
            override fun onDone(id: String?) { onSpeakingChanged?.invoke(false) }
            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) { onSpeakingChanged?.invoke(false) }
        })
    }

    private fun localeFor(code: String): Locale = when (code) {
        "bn" -> Locale("bn", "BD")
        "hi" -> Locale("hi", "IN")
        "ur" -> Locale("ur", "PK")
        else -> Locale.US
    }

    /** Choose the most human-sounding voice: network/neural/enhanced first. */
    private fun bestVoice(locale: Locale): Voice? {
        val voices = try { tts?.voices } catch (e: Exception) { null } ?: return null
        val matching = voices.filter { it.locale.language == locale.language }
        if (matching.isEmpty()) return null
        fun score(v: Voice): Int {
            val name = v.name.lowercase()
            var s = 0
            if (v.isNetworkConnectionRequired) s += 40           // cloud neural voices sound best
            if ("neural" in name || "natural" in name) s += 35
            if ("enhanced" in name || "premium" in name || "wavenet" in name) s += 30
            if ("google" in name) s += 15
            if (v.quality >= Voice.QUALITY_VERY_HIGH) s += 20
            else if (v.quality >= Voice.QUALITY_HIGH) s += 10
            if (v.locale.country == locale.country) s += 5
            return s
        }
        return matching.maxByOrNull { score(it) }
    }

    fun applyVoice() {
        val engine = tts ?: return
        val locale = localeFor(languageCode)
        val voice = bestVoice(locale)
        if (voice != null) engine.voice = voice else engine.language = locale
        when (style) {
            "Strict Coach" -> { engine.setPitch(0.85f); engine.setSpeechRate(1.02f) }
            "Calm Mentor" -> { engine.setPitch(0.95f); engine.setSpeechRate(0.88f) }
            else -> { engine.setPitch(1.05f); engine.setSpeechRate(0.98f) }
        }
    }

    fun setLanguage(code: String) { languageCode = code; if (ready) applyVoice() }
    fun updateStyle(newStyle: String) { style = newStyle; if (ready) applyVoice() }

    /** Speak with natural sentence-by-sentence pacing. */
    fun speak(text: String, flush: Boolean = true) {
        if (!enabled || !ready || text.isBlank()) return
        val engine = tts ?: return
        val sentences = text.split(Regex("(?<=[.!?।])\\s+")).filter { it.isNotBlank() }
        sentences.forEachIndexed { index, sentence ->
            val mode = if (index == 0 && flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val params = Bundle()
            engine.speak(sentence.trim(), mode, params, "coach_$index")
            if (index < sentences.lastIndex) {
                engine.playSilentUtterance(220, TextToSpeech.QUEUE_ADD, "pause_$index")
            }
        }
    }

    fun stop() { tts?.stop(); onSpeakingChanged?.invoke(false) }
    fun shutdown() { tts?.stop(); tts?.shutdown() }

    fun isLanguageAvailable(code: String): Boolean {
        val engine = tts ?: return false
        if (!ready) return false
        return bestVoice(localeFor(code)) != null ||
            engine.isLanguageAvailable(localeFor(code)) >= TextToSpeech.LANG_AVAILABLE
    }

    companion object {
        val LANGUAGES = listOf(
            "en" to "English",
            "bn" to "বাংলা (Bangla)",
            "hi" to "हिन्दी (Hindi)",
            "ur" to "اردو (Urdu)",
        )
        val STYLES = listOf("Friendly Bro", "Strict Coach", "Calm Mentor")

        fun line(kind: String, lang: String, name: String, streak: Int): String {
            val n = if (name.isBlank()) "bro" else name
            return when (lang) {
                "bn" -> when (kind) {
                    "greeting" -> "আসসালামু আলাইকুম $n! আজকের mission ready. Streak $streak দিন. চলো শুরু করি!"
                    "start" -> "চলো $n, workout শুরু! Form ঠিক রাখো, আমি আছি তোমার সাথে।"
                    "set" -> "দারুণ! একটা set শেষ। নিঃশ্বাস নাও, পরেরটা আরও শক্তিশালী হবে।"
                    "halfway" -> "অর্ধেক হয়ে গেছে $n! থামবে না, তুমি পারবে!"
                    "finish" -> "অসাধারণ $n! Workout complete. আজ তুমি নিজেকে হারালে। +50 XP!"
                    "form" -> "Form-টা ঠিক করো $n. পিঠ সোজা, core tight. আস্তে আস্তে করো।"
                    else -> "তুমি পারবে $n. Never give up!"
                }
                "hi" -> when (kind) {
                    "greeting" -> "नमस्ते $n! आज का mission तैयार है। Streak $streak दिन। चलो शुरू करते हैं!"
                    "start" -> "चलो $n, workout शुरू! Form सही रखो, मैं तुम्हारे साथ हूँ।"
                    "set" -> "बहुत बढ़िया! एक set खत्म। साँस लो, अगला और strong होगा।"
                    "halfway" -> "आधा हो गया $n! रुकना मत, तुम कर सकते हो!"
                    "finish" -> "शानदार $n! Workout complete. +50 XP!"
                    "form" -> "Form ठीक करो $n. पीठ सीधी, core tight."
                    else -> "तुम कर सकते हो $n. Never give up!"
                }
                "ur" -> when (kind) {
                    "greeting" -> "السلام علیکم $n! آج کا mission تیار ہے۔ Streak $streak دن۔ چلو شروع کرتے ہیں!"
                    "start" -> "چلو $n، workout شروع! Form ٹھیک رکھو، میں تمہارے ساتھ ہوں۔"
                    "set" -> "زبردست! ایک set ختم۔ سانس لو، اگلا اور مضبوط ہوگا۔"
                    "halfway" -> "آدھا ہو گیا $n! رکنا نہیں، تم کر سکتے ہو!"
                    "finish" -> "شاندار $n! Workout complete. +50 XP!"
                    "form" -> "Form ٹھیک کرو $n. کمر سیدھی، core tight."
                    else -> "تم کر سکتے ہو $n. Never give up!"
                }
                else -> when (kind) {
                    "greeting" -> "Hey $n! Today's mission is ready. $streak day streak. Let's go!"
                    "start" -> "Let's go $n, workout started! Keep your form tight, I'm right here with you."
                    "set" -> "Great set! Breathe. The next one will be even stronger."
                    "halfway" -> "Halfway there $n! Don't stop now, you've got this!"
                    "finish" -> "Amazing $n! Workout complete. You beat yesterday's you. Plus 50 XP!"
                    "form" -> "Fix your form $n. Back straight, core tight. Slow and controlled."
                    else -> "You can do it $n. Never give up!"
                }
            }
        }
    }
}
