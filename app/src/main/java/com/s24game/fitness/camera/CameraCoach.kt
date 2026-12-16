package com.s24game.fitness.camera

import android.Manifest
import android.content.pm.PackageManager
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Camera posture coach.
 * Live CameraX preview; "Check My Form" captures one frame and sends it to the
 * user's own Gemini API key for posture feedback. Without a key it still shows
 * built-in form cues. The photo is never stored.
 */
@Composable
fun CameraCoachScreen(
    exerciseName: String,
    geminiKey: String,
    onSaveKey: (String) -> Unit,
    onFeedback: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }
    LaunchedEffect(Unit) { if (!hasPermission) launcher.launch(Manifest.permission.CAMERA) }

    var keyInput by remember { mutableStateOf(geminiKey) }
    var feedback by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) { onDispose { executor.shutdown() } }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("📷 AI Camera Coach", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        Text(
            "Exercise: $exerciseName — position your full body in frame, then tap Check My Form.",
            color = Color(0xFFB7F4D8)
        )

        Box(
            Modifier.fillMaxWidth().height(360.dp)
                .background(Color.Black, RoundedCornerShape(20.dp))
        ) {
            if (hasPermission) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            val provider = future.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            try {
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA,
                                    preview, imageCapture
                                )
                            } catch (e: Exception) {
                                provider.bindToLifecycle(
                                    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview, imageCapture
                                )
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Camera permission needed", color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                        Text("Allow Camera")
                    }
                }
            }
        }

        if (geminiKey.isBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0B241A))) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Add your Gemini API key for AI form check", color = Color(0xFFF3D37A), fontWeight = FontWeight.Bold)
                    Text(
                        "Free key from Google AI Studio (aistudio.google.com). Stored only on this phone.",
                        color = Color.White, fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = keyInput, onValueChange = { keyInput = it },
                        label = { Text("Gemini API key") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(onClick = { onSaveKey(keyInput) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save API Key")
                    }
                }
            }
        }

        Button(
            onClick = {
                if (geminiKey.isBlank()) {
                    feedback = "Built-in cue: back straight, core tight, elbows 45 degrees, " +
                        "slow negative, exhale on effort. Add a Gemini key for AI photo analysis."
                    onFeedback(feedback)
                    return@Button
                }
                loading = true
                imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        val jpeg = imageProxyToJpeg(image)
                        image.close()
                        scope.launch {
                            val result = analyzeWithGemini(geminiKey, exerciseName, jpeg)
                            loading = false
                            feedback = result
                            onFeedback(result)
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        scope.launch {
                            loading = false
                            feedback = "Camera capture failed: ${exception.message}"
                        }
                    }
                })
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            enabled = hasPermission && !loading
        ) {
            if (loading) CircularProgressIndicator(color = Color.White)
            else Text("Check My Form", fontWeight = FontWeight.Bold)
        }

        if (feedback.isNotBlank()) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF10281E))) {
                Text(feedback, Modifier.padding(14.dp), color = Color.White)
            }
        }
    }
}

private fun imageProxyToJpeg(image: ImageProxy): ByteArray {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return bytes
}

/** Sends one JPEG frame to Gemini (user's own key) and returns short form feedback. */
suspend fun analyzeWithGemini(apiKey: String, exerciseName: String, jpeg: ByteArray): String =
    withContext(Dispatchers.IO) {
        try {
            val base64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
            val prompt = "You are a friendly fitness coach. The user is doing: $exerciseName. " +
                "Look at the photo and reply in max 80 words: 1) Is posture correct? " +
                "2) Top 2 corrections. 3) One motivational line. Simple English."
            val body = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray()
                        .put(JSONObject().put("text", prompt))
                        .put(JSONObject().put("inline_data", JSONObject()
                            .put("mime_type", "image/jpeg")
                            .put("data", base64))))
                }))
            }
            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "gemini-2.0-flash:generateContent?key=$apiKey"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 20000
                readTimeout = 30000
            }
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val response = stream.bufferedReader().readText()
            val json = JSONObject(response)
            if (json.has("error")) {
                "Gemini error: " + json.getJSONObject("error").optString("message", "check your API key")
            } else {
                json.getJSONArray("candidates").getJSONObject(0)
                    .getJSONObject("content").getJSONArray("parts")
                    .getJSONObject(0).getString("text").trim()
            }
        } catch (e: Exception) {
            "Could not analyze right now (${e.message}). Built-in cue: back straight, core tight, slow reps."
        }
    }

/** Food photo calorie/protein estimate with the user's Gemini key. */
suspend fun analyzeFoodWithGemini(apiKey: String, jpeg: ByteArray): String =
    withContext(Dispatchers.IO) {
        try {
            val base64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
            val prompt = "Estimate this meal: name, calories (kcal), protein (g), carbs (g). " +
                "Reply in one short line like: Chicken rice — 550 kcal, protein 35g, carbs 60g."
            val body = JSONObject().apply {
                put("contents", JSONArray().put(JSONObject().apply {
                    put("parts", JSONArray()
                        .put(JSONObject().put("text", prompt))
                        .put(JSONObject().put("inline_data", JSONObject()
                            .put("mime_type", "image/jpeg")
                            .put("data", base64))))
                }))
            }
            val url = URL(
                "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "gemini-2.0-flash:generateContent?key=$apiKey"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                doOutput = true
                connectTimeout = 20000
                readTimeout = 30000
            }
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val json = JSONObject(stream.bufferedReader().readText())
            if (json.has("error")) "Gemini error: check your API key"
            else json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts")
                .getJSONObject(0).getString("text").trim()
        } catch (e: Exception) {
            "Could not analyze food right now (${e.message})."
        }
    }
