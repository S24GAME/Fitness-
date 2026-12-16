package com.s24game.fitness.focus

import android.accessibilityservice.AccessibilityService
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s24game.fitness.MainActivity
import com.s24game.fitness.data.Store
import kotlinx.coroutines.delay

/**
 * Focus / app-block system.
 *
 * Two layers:
 * 1. AccessibilityService watches the foreground app; if a blocked app opens during an
 *    active focus session, it immediately shows the lock screen.
 * 2. UsageStats permission lets the app show today's screen time per app.
 *
 * The user must enable both manually in Android Settings — the Profile screen guides them.
 * Nothing is blocked without the user's explicit setup.
 */
class FocusAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return
        val store = Store(this)
        val focusActive = System.currentTimeMillis() < store.focusUntil()
        if (focusActive && pkg in store.blockedPackages()) {
            startActivity(
                Intent(this, FocusLockActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra("blockedPkg", pkg)
                }
            )
        }
    }

    override fun onInterrupt() {}
}

object FocusPermissions {
    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
        val mode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun openAccessibilitySettings(context: Context) {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(context.packageName)
    }

    /** Today's foreground minutes for a package (needs Usage Access). */
    fun usageMinutesToday(context: Context, pkg: String): Long {
        if (!hasUsageAccess(context)) return -1
        val manager = context.getSystemService(UsageStatsManager::class.java) ?: return -1
        val end = System.currentTimeMillis()
        val start = end - 24 * 60 * 60 * 1000L
        val stats = manager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
        val total = stats.filter { it.packageName == pkg }.sumOf { it.totalTimeInForeground }
        return total / 60000
    }
}

class FocusLockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = Store(this)
        val blockedPkg = intent.getStringExtra("blockedPkg") ?: ""
        setContent {
            MaterialTheme {
                var remaining by remember { mutableLongStateOf(store.focusUntil() - System.currentTimeMillis()) }
                var pin by remember { mutableStateOf("") }
                var error by remember { mutableStateOf("") }
                LaunchedEffect(Unit) {
                    while (remaining > 0) {
                        delay(1000)
                        remaining = store.focusUntil() - System.currentTimeMillis()
                    }
                    finish()
                }
                val mins = (remaining / 60000).coerceAtLeast(0)
                val secs = ((remaining % 60000) / 1000).coerceAtLeast(0)
                Column(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF06130E)).padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🔒 FOCUS MODE", color = Color(0xFFF3D37A), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (blockedPkg.isNotBlank()) "This app is blocked during your focus session."
                        else "Distractions are locked. Finish your mission first, bro.",
                        color = Color.White
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("%02d:%02d".format(mins, secs), color = Color(0xFF10B981), fontSize = 44.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            startActivity(Intent(this@FocusLockActivity, MainActivity::class.java))
                            finish()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Go to Workout") }
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = pin, onValueChange = { pin = it },
                        label = { Text("Unlock PIN") }, modifier = Modifier.fillMaxWidth()
                    )
                    if (error.isNotBlank()) Text(error, color = Color.Red)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (pin == store.focusPin()) {
                                store.setFocusUntil(0L)
                                finish()
                            } else error = "Wrong PIN"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Unlock with PIN") }
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Stay locked; back does not bypass focus mode.
    }
}
