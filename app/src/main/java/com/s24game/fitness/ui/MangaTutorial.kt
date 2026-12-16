package com.s24game.fitness.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s24game.fitness.data.Catalog
import com.s24game.fitness.data.Exercise
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Manga-style tutorial stage: pure black background, monochrome figure,
 * ghost afterimage, glowing red/green/cyan muscle highlights with labels,
 * stamina bar and rep counter. Drawn with Canvas (no copyrighted artwork).
 */
/** Orange-red glow used for target muscles on the pull-up / brick stages. */
val MuscleGlow = Color(0xFFFF5722)
val BrickColor = Color(0xFFB45309)

/**
 * Pull-up muscle-highlight stage: back view figure hanging from a bar,
 * lats + traps glowing red/orange with a neon outline and leader-line
 * labels, grip variations (Wide / Normal / Close) shown at the top.
 * Original Canvas drawing — no creator artwork copied.
 */
@Composable
fun PullUpStage(exercise: Exercise, wrongForm: Boolean = false, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pullup")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pullPhase"
    )
    val flash by transition.animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "pullFlash"
    )
    val grip = exercise.grip ?: "Normal"
    Box(modifier.fillMaxWidth().height(320.dp).background(Color.Black, RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.44f
            val barY = h * 0.16f
            val lift = sin(phase * PI).toFloat() * h * 0.10f // body rises toward bar
            val shake = if (wrongForm) (flash - 0.65f) * 10f else 0f
            val handSpread = when (grip) {
                "Wide" -> w * 0.30f
                "Close" -> w * 0.09f
                else -> w * 0.19f
            }
            // bar
            drawLine(Color(0xFF9CA3AF), Offset(w * 0.05f, barY), Offset(w * 0.95f, barY),
                strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(Cyan.copy(alpha = 0.5f), Offset(w * 0.05f, barY - 7f), Offset(w * 0.95f, barY - 7f),
                strokeWidth = 3f, cap = StrokeCap.Round)

            fun backFigure(rise: Float, alpha: Float, body: Color, glowAlpha: Float) {
                val shoulderY = h * 0.34f - rise
                val hipY = h * 0.66f - rise
                val headC = Offset(cx + shake, shoulderY - h * 0.085f)
                // arms up to the bar (hands spread by grip)
                for (side in listOf(-1f, 1f)) {
                    val hand = Offset(cx + side * handSpread, barY)
                    val shoulder = Offset(cx + side * w * 0.11f + shake, shoulderY)
                    val elbow = Offset(
                        (hand.x + shoulder.x) / 2 + side * w * 0.045f,
                        (hand.y + shoulder.y) / 2 + rise * 0.35f
                    )
                    drawLine(body.copy(alpha = alpha), hand, elbow, strokeWidth = 15f, cap = StrokeCap.Round)
                    drawLine(body.copy(alpha = alpha), elbow, shoulder, strokeWidth = 17f, cap = StrokeCap.Round)
                    // biceps glow
                    drawCircle(MuscleGlow.copy(alpha = 0.55f * glowAlpha),
                        radius = 17f, center = Offset((elbow.x + shoulder.x) / 2, (elbow.y + shoulder.y) / 2))
                    drawCircle(body.copy(alpha = alpha), radius = 10f, center = hand)
                }
                // legs (dark shorts + legs hanging)
                for (side in listOf(-1f, 1f)) {
                    drawLine(body.copy(alpha = alpha), Offset(cx + side * w * 0.055f + shake, hipY),
                        Offset(cx + side * w * 0.07f + shake, h * 0.90f - rise),
                        strokeWidth = 15f, cap = StrokeCap.Round)
                }
                drawRect(Color(0xFF1F2937).copy(alpha = alpha),
                    topLeft = Offset(cx - w * 0.105f + shake, hipY - h * 0.045f),
                    size = androidx.compose.ui.geometry.Size(w * 0.21f, h * 0.11f))
                // back torso with neon outline
                val torso = Path().apply {
                    moveTo(cx - w * 0.13f + shake, shoulderY)
                    lineTo(cx + w * 0.13f + shake, shoulderY)
                    lineTo(cx + w * 0.075f + shake, hipY)
                    lineTo(cx - w * 0.075f + shake, hipY)
                    close()
                }
                drawPath(torso, body.copy(alpha = alpha))
                drawPath(torso, Cyan.copy(alpha = 0.85f * alpha), style = Stroke(width = 3.5f))
                // traps glow (upper back diamond)
                val traps = Path().apply {
                    moveTo(cx + shake, shoulderY - h * 0.01f)
                    lineTo(cx + w * 0.085f + shake, shoulderY + h * 0.075f)
                    lineTo(cx + shake, shoulderY + h * 0.16f)
                    lineTo(cx - w * 0.085f + shake, shoulderY + h * 0.075f)
                    close()
                }
                drawPath(traps, MuscleGlow.copy(alpha = (if (wrongForm) flash else 0.9f) * glowAlpha))
                drawPath(traps, Color(0xFFFFC107).copy(alpha = glowAlpha), style = Stroke(width = 3f))
                // lats glow (wings down both sides)
                for (side in listOf(-1f, 1f)) {
                    val lat = Path().apply {
                        moveTo(cx + side * w * 0.02f + shake, shoulderY + h * 0.10f)
                        lineTo(cx + side * w * 0.125f + shake, shoulderY + h * 0.05f)
                        lineTo(cx + side * w * 0.07f + shake, hipY - h * 0.02f)
                        lineTo(cx + side * w * 0.015f + shake, hipY - h * 0.05f)
                        close()
                    }
                    drawPath(lat, MuscleGlow.copy(alpha = (if (wrongForm) flash else 0.85f) * glowAlpha))
                    drawPath(lat, Color(0xFFFFC107).copy(alpha = glowAlpha), style = Stroke(width = 3f))
                }
                // spine line
                drawLine(Color(0xFF374151).copy(alpha = alpha),
                    Offset(cx + shake, shoulderY), Offset(cx + shake, hipY), strokeWidth = 4f)
                // head (back view)
                drawCircle(body.copy(alpha = alpha), radius = h * 0.062f, center = headC)
                drawArc(Color(0xFF111827).copy(alpha = alpha), 180f, 180f, false,
                    topLeft = Offset(headC.x - h * 0.062f, headC.y - h * 0.075f),
                    size = androidx.compose.ui.geometry.Size(h * 0.124f, h * 0.11f),
                    style = Stroke(width = 9f))
                if (wrongForm) {
                    // pain spikes on shoulder
                    val zone = Offset(cx + w * 0.13f + shake, shoulderY)
                    for (i in 0 until 8) {
                        val angle = i * PI / 4
                        drawLine(Danger.copy(alpha = flash),
                            Offset(zone.x + cos(angle).toFloat() * 24f, zone.y + sin(angle).toFloat() * 24f),
                            Offset(zone.x + cos(angle).toFloat() * (40f + flash * 16f),
                                zone.y + sin(angle).toFloat() * (40f + flash * 16f)),
                            strokeWidth = 5f, cap = StrokeCap.Round)
                    }
                }
            }
            // ghost afterimage, then main figure
            backFigure(rise = lift * 0.35f - h * 0.03f, alpha = 0.25f,
                body = Color(0xFF9CA3AF), glowAlpha = 0.25f)
            backFigure(rise = lift, alpha = 1f, body = Color(0xFFF9FAFB), glowAlpha = 1f)
            // leader lines to labels (right side)
            val trapsPt = Offset(cx + w * 0.07f, h * 0.34f - lift + h * 0.06f)
            val latsPt = Offset(cx + w * 0.10f, h * 0.34f - lift + h * 0.18f)
            drawLine(MuscleGlow, trapsPt, Offset(w * 0.80f, h * 0.30f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawCircle(MuscleGlow, radius = 6f, center = Offset(w * 0.80f, h * 0.30f))
            drawLine(MuscleGlow, latsPt, Offset(w * 0.80f, h * 0.48f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawCircle(MuscleGlow, radius = 6f, center = Offset(w * 0.80f, h * 0.48f))
        }
        Column(Modifier.padding(14.dp)) {
            Text(exercise.name.uppercase(), color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)
            Text(exercise.muscle.uppercase(), color = if (wrongForm) Danger else MuscleGlow,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (wrongForm) Text("OUCH! ⚠", color = Danger, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
        // grip variations selector (visual — tap in detail screen to switch)
        Row(
            Modifier.align(Alignment.TopEnd).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Catalog.pullUpGrips.forEach { g ->
                Box(
                    Modifier.background(
                        if (g == grip) MuscleGlow else Color(0xFF1F2937), RoundedCornerShape(50)
                    ).padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(g.uppercase(), color = if (g == grip) Color.White else Mint,
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        Text("TRAPS", color = MuscleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 84.dp, end = 16.dp))
        Text("LATS", color = MuscleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 140.dp, end = 16.dp))
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("STAMINA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.fillMaxWidth(0.45f).height(8.dp).background(Color(0xFF1F2937), RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(1f - phase * 0.55f).height(8.dp)
                    .background(if (phase > 0.7f) Danger else Emerald, RoundedCornerShape(4.dp)))
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(14.dp)) {
            Text("REP ${(phase * 8).toInt() + 1}", color = Cyan,
                fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

/**
 * Desi Brick stage: standing figure holding a brick in each hand on a
 * rooftop/home floor line, arm path changes per exercise (curl / lateral
 * raise / overhead press / row / squat). Original Canvas drawing.
 */
@Composable
fun BrickStage(exercise: Exercise, wrongForm: Boolean = false, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "brick")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
        label = "brickPhase"
    )
    val flash by transition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "brickFlash"
    )
    Box(modifier.fillMaxWidth().height(320.dp).background(Color.Black, RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.44f
            val t = sin(phase * PI).toFloat() // 0..1..0 lift cycle
            val shake = if (wrongForm) (flash - 0.65f) * 9f else 0f
            val squatDip = if (exercise.id in setOf("brick_squat", "brick_lunge", "brick_rdl"))
                t * h * 0.07f else 0f

            fun brickAt(center: Offset, alpha: Float) {
                val bw = w * 0.11f
                val bh = h * 0.055f
                drawRect(BrickColor.copy(alpha = alpha),
                    topLeft = Offset(center.x - bw / 2, center.y - bh / 2),
                    size = androidx.compose.ui.geometry.Size(bw, bh))
                drawRect(Color(0xFF78350F).copy(alpha = alpha),
                    topLeft = Offset(center.x - bw / 2, center.y - bh / 2),
                    size = androidx.compose.ui.geometry.Size(bw, bh), style = Stroke(width = 3f))
                drawLine(Color(0xFF78350F).copy(alpha = alpha),
                    Offset(center.x - bw / 2, center.y), Offset(center.x + bw / 2, center.y),
                    strokeWidth = 2.5f)
            }

            fun figure(alpha: Float, body: Color, liftT: Float) {
                val shoulderY = h * 0.34f + squatDip
                val hipY = h * 0.58f + squatDip
                val headC = Offset(cx + shake, shoulderY - h * 0.10f)
                // legs
                for (side in listOf(-1f, 1f)) {
                    val knee = Offset(cx + side * w * 0.09f + shake, h * 0.74f + squatDip * 0.4f)
                    val foot = Offset(cx + side * w * 0.11f + shake, h * 0.90f)
                    drawLine(body.copy(alpha = alpha), Offset(cx + side * w * 0.05f + shake, hipY), knee,
                        strokeWidth = 16f, cap = StrokeCap.Round)
                    drawLine(body.copy(alpha = alpha), knee, foot, strokeWidth = 13f, cap = StrokeCap.Round)
                }
                // torso + shorts
                drawLine(body.copy(alpha = alpha), Offset(cx + shake, shoulderY), Offset(cx + shake, hipY),
                    strokeWidth = 34f, cap = StrokeCap.Round)
                drawRect(Color(0xFF1F2937).copy(alpha = alpha),
                    topLeft = Offset(cx - w * 0.10f + shake, hipY - h * 0.04f),
                    size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.10f))
                // arms + bricks, path depends on exercise
                for (side in listOf(-1f, 1f)) {
                    val shoulder = Offset(cx + side * w * 0.115f + shake, shoulderY + h * 0.02f)
                    val handLow = Offset(cx + side * w * 0.20f + shake, hipY + h * 0.04f)
                    val hand = when (exercise.id) {
                        "brick_curl", "brick_hammer" -> Offset(
                            cx + side * w * (0.20f - 0.05f * liftT) + shake,
                            hipY + h * 0.04f - liftT * h * 0.24f
                        )
                        "brick_lateral" -> Offset(
                            cx + side * w * (0.20f + 0.13f * liftT) + shake,
                            hipY + h * 0.04f - liftT * h * 0.26f
                        )
                        "brick_press" -> Offset(
                            cx + side * w * 0.16f + shake,
                            shoulderY - liftT * h * 0.24f
                        )
                        "brick_row" -> Offset(
                            cx + side * w * 0.19f + shake,
                            hipY + h * 0.10f - liftT * h * 0.13f
                        )
                        else -> handLow // squat / lunge / rdl: bricks held low or at chest
                    }
                    val elbow = Offset(
                        (shoulder.x + hand.x) / 2 + side * w * 0.03f,
                        (shoulder.y + hand.y) / 2 + h * 0.03f
                    )
                    drawLine(body.copy(alpha = alpha), shoulder, elbow, strokeWidth = 15f, cap = StrokeCap.Round)
                    drawLine(body.copy(alpha = alpha), elbow, hand, strokeWidth = 13f, cap = StrokeCap.Round)
                    // target-muscle glow on upper arm / shoulder
                    val zoneColor = if (wrongForm) Danger.copy(alpha = flash) else MuscleGlow
                    drawCircle(zoneColor.copy(alpha = 0.5f * alpha), radius = 20f,
                        center = Offset((shoulder.x + elbow.x) / 2, (shoulder.y + elbow.y) / 2))
                    brickAt(hand, alpha)
                }
                if (exercise.id == "brick_squat") {
                    // single brick held at chest
                    brickAt(Offset(cx + shake, shoulderY + h * 0.10f), alpha)
                }
                // head
                drawCircle(body.copy(alpha = alpha), radius = h * 0.065f, center = headC)
                drawArc(Color(0xFF111827).copy(alpha = alpha), 180f, 180f, false,
                    topLeft = Offset(headC.x - h * 0.065f, headC.y - h * 0.08f),
                    size = androidx.compose.ui.geometry.Size(h * 0.13f, h * 0.11f),
                    style = Stroke(width = 9f))
                if (wrongForm) {
                    val zone = Offset(cx + w * 0.13f + shake, shoulderY)
                    for (i in 0 until 8) {
                        val angle = i * PI / 4
                        drawLine(Danger.copy(alpha = flash),
                            Offset(zone.x + cos(angle).toFloat() * 24f, zone.y + sin(angle).toFloat() * 24f),
                            Offset(zone.x + cos(angle).toFloat() * (40f + flash * 16f),
                                zone.y + sin(angle).toFloat() * (40f + flash * 16f)),
                            strokeWidth = 5f, cap = StrokeCap.Round)
                    }
                }
            }
            figure(alpha = 0.25f, body = Color(0xFF9CA3AF), liftT = t * 0.45f)
            figure(alpha = 1f, body = Color(0xFFF9FAFB), liftT = t)
            // rooftop / home floor line
            drawLine(Color(0xFF374151), Offset(w * 0.05f, h * 0.92f), Offset(w * 0.95f, h * 0.92f),
                strokeWidth = 4f)
            drawLine(BrickColor.copy(alpha = 0.7f), Offset(w * 0.05f, h * 0.92f),
                Offset(w * 0.30f, h * 0.92f), strokeWidth = 4f)
        }
        Column(Modifier.padding(14.dp)) {
            Text(exercise.name.uppercase(), color = Color.White, fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic)
            Text("🧱 DESI BRICK • " + exercise.muscle.uppercase(),
                color = if (wrongForm) Danger else Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (wrongForm) Text("OUCH! ⚠", color = Danger, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
        if (exercise.muscleLabels.isNotEmpty()) {
            Column(
                Modifier.align(Alignment.TopEnd).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.End
            ) {
                exercise.muscleLabels.take(3).forEach { label ->
                    Box(
                        Modifier.background(MuscleGlow.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(label, color = MuscleGlow, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("STAMINA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.fillMaxWidth(0.45f).height(8.dp).background(Color(0xFF1F2937), RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(1f - phase * 0.55f).height(8.dp)
                    .background(if (phase > 0.7f) Danger else Emerald, RoundedCornerShape(4.dp)))
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(14.dp)) {
            Text("REP ${(phase * 12).toInt() + 1}", color = Cyan,
                fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

@Composable
fun MangaStage(exercise: Exercise, wrongForm: Boolean = false, modifier: Modifier = Modifier) {
    when (exercise.category) {
        "Pull-Up" -> { PullUpStage(exercise, wrongForm, modifier); return }
        "Desi Brick" -> { BrickStage(exercise, wrongForm, modifier); return }
    }
    val transition = rememberInfiniteTransition(label = "manga")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
        label = "phase"
    )
    val flash by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = LinearEasing), RepeatMode.Reverse),
        label = "flash"
    )
    Box(modifier.fillMaxWidth().height(300.dp).background(Color.Black, RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bob = sin(phase * PI).toFloat() * h * 0.06f
            val shake = if (wrongForm) (flash - 0.6f) * 8f else 0f

            fun figure(offsetY: Float, alpha: Float, bodyColor: Color) {
                val cx = w * 0.42f + shake
                val hipY = h * 0.52f + offsetY
                val shoulderY = h * 0.40f + offsetY + if (wrongForm) h * 0.05f else 0f
                val head = Offset(cx - w * 0.20f, shoulderY - h * 0.07f)
                // legs
                drawLine(bodyColor.copy(alpha = alpha), Offset(cx, hipY), Offset(cx + w * 0.24f, h * 0.66f),
                    strokeWidth = 16f, cap = StrokeCap.Round)
                drawLine(bodyColor.copy(alpha = alpha), Offset(cx + w * 0.24f, h * 0.66f),
                    Offset(cx + w * 0.36f, h * 0.66f), strokeWidth = 13f, cap = StrokeCap.Round)
                // torso (dark shorts at hip)
                drawLine(bodyColor.copy(alpha = alpha), Offset(cx - w * 0.16f, shoulderY), Offset(cx, hipY),
                    strokeWidth = 30f, cap = StrokeCap.Round)
                drawCircle(Color(0xFF1F2937).copy(alpha = alpha), radius = 24f, center = Offset(cx, hipY))
                // arm
                val elbow = Offset(cx - w * 0.17f, shoulderY + h * 0.16f + offsetY * 0.4f)
                val hand = Offset(cx - w * 0.18f, h * 0.72f)
                drawLine(bodyColor.copy(alpha = alpha), Offset(cx - w * 0.16f, shoulderY), elbow,
                    strokeWidth = 14f, cap = StrokeCap.Round)
                drawLine(bodyColor.copy(alpha = alpha), elbow, hand, strokeWidth = 12f, cap = StrokeCap.Round)
                // head
                drawCircle(bodyColor.copy(alpha = alpha), radius = h * 0.075f, center = head)
                drawArc(bodyColor.copy(alpha = alpha), 180f, 180f, false,
                    topLeft = Offset(head.x - h * 0.075f, head.y - h * 0.09f),
                    size = androidx.compose.ui.geometry.Size(h * 0.15f, h * 0.12f),
                    style = Stroke(width = 8f))
                // muscle highlight
                val zoneColor = if (wrongForm) Danger.copy(alpha = flash) else Emerald
                val zone = Offset(cx - w * 0.13f, shoulderY + h * 0.03f)
                drawCircle(zoneColor.copy(alpha = 0.35f * alpha), radius = 34f, center = zone)
                drawCircle(zoneColor.copy(alpha = alpha), radius = 18f, center = zone)
                drawCircle(Cyan.copy(alpha = alpha), radius = 10f,
                    center = Offset(cx - w * 0.05f, shoulderY + h * 0.08f))
                // leader line to label
                drawLine(zoneColor.copy(alpha = alpha), zone, Offset(w * 0.78f, h * 0.30f),
                    strokeWidth = 3f, cap = StrokeCap.Round)
                drawCircle(zoneColor.copy(alpha = alpha), radius = 6f, center = Offset(w * 0.78f, h * 0.30f))
                if (wrongForm) {
                    // pain spikes
                    for (i in 0 until 8) {
                        val angle = i * PI / 4
                        val inner = Offset(zone.x + cos(angle).toFloat() * 26f, zone.y + sin(angle).toFloat() * 26f)
                        val outer = Offset(zone.x + cos(angle).toFloat() * (44f + flash * 16f),
                            zone.y + sin(angle).toFloat() * (44f + flash * 16f))
                        drawLine(Danger.copy(alpha = flash), inner, outer, strokeWidth = 5f, cap = StrokeCap.Round)
                    }
                }
            }
            // ghost afterimage (previous position)
            figure(offsetY = bob * 0.35f - h * 0.045f, alpha = 0.28f, bodyColor = Color(0xFF9CA3AF))
            // main figure
            figure(offsetY = bob, alpha = 1f, bodyColor = Color(0xFFF9FAFB))
            // floor
            drawLine(Color(0xFF374151), Offset(w * 0.06f, h * 0.74f), Offset(w * 0.94f, h * 0.74f), strokeWidth = 4f)
        }
        Column(Modifier.padding(14.dp)) {
            Text(
                exercise.name.uppercase(), color = Color.White, fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic
            )
            Text(exercise.muscle.uppercase(), color = if (wrongForm) Danger else Emerald,
                fontSize = 12.sp, fontWeight = FontWeight.Bold)
            if (wrongForm) Text("OUCH! ⚠", color = Danger, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
        // stamina bar + rep counter
        Column(
            Modifier.align(androidx.compose.ui.Alignment.BottomStart).padding(14.dp)
        ) {
            Text("STAMINA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.fillMaxWidth(0.45f).height(8.dp).background(Color(0xFF1F2937), RoundedCornerShape(4.dp))) {
                Box(Modifier.fillMaxWidth(1f - phase * 0.55f).height(8.dp)
                    .background(if (phase > 0.7f) Danger else Emerald, RoundedCornerShape(4.dp)))
            }
        }
        Box(Modifier.align(androidx.compose.ui.Alignment.BottomEnd).padding(14.dp)) {
            val reps = (phase * 12).toInt() + 1
            Text("REP $reps", color = Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
    }
}

@Composable
fun MuscleGroupSelector(selected: String, onSelect: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Catalog.muscleGroups.forEach { group ->
            val isSelected = group == selected
            Box(
                Modifier.background(
                    if (isSelected) MuscleGlow else Color(0xFF1F2937), RoundedCornerShape(50)
                ).clickable { onSelect(group) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(group, color = if (isSelected) Color.White else Mint,
                    fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun TutorialListScreen(onOpen: (Exercise) -> Unit) {
    var muscleGroup by remember { mutableStateOf("All") }
    val visible = Catalog.exercises.filter { Catalog.matchesMuscleGroup(it, muscleGroup) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("📚 Tutorials — Manga Style")
        Text("Pick a muscle group", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        MuscleGroupSelector(muscleGroup) { muscleGroup = it }
        // Desi Brick banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1503)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().clickable { muscleGroup = "Desi Brick" }
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("🧱 DESI BRICK WORKOUT", color = Gold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(
                    "No gym, no dumbbells — a brick in each hand. Curls, lateral raises, " +
                        "overhead press, rows and squats, rooftop style. Tap to filter.",
                    color = Color.White, fontSize = 13.sp
                )
            }
        }
        // Pull-Up muscle-highlight banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A0E03)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().clickable { muscleGroup = "Pull-Up" }
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("🔥 PULL-UP MUSCLE MAP", color = MuscleGlow, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(
                    "Back-view muscle highlight — lats and traps glow red/orange. " +
                        "Wide, normal and close grip variations. Tap to filter.",
                    color = Color.White, fontSize = 13.sp
                )
            }
        }
        // Injury Prevention banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF3B0A0A)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().clickable { onOpen(Catalog.exercises.first()) }
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("⚠ INJURY PREVENTION", color = Danger, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text(
                    "Every tutorial shows WRONG vs CORRECT animated injury zones. " +
                        "Tap any exercise, then tap an injury zone chip.",
                    color = Color.White, fontSize = 13.sp
                )
            }
        }
        if (visible.isEmpty()) {
            Text("No tutorials in this group yet.", color = Mint)
        }
        visible.forEach { exercise ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpen(exercise) }
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(exercise.name, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Text(exercise.muscle, color = Emerald, fontSize = 12.sp)
                            Text(
                                exercise.category +
                                    (exercise.grip?.let { " • $it grip" } ?: "") +
                                    " • " + exercise.equipment,
                                color = Mint, fontSize = 11.sp
                            )
                        }
                        Chip("${exercise.sets} × ${exercise.reps}", Gold)
                    }
                    MangaStage(exercise)
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
fun TutorialDetailScreen(
    exercise: Exercise,
    onBack: () -> Unit,
    onCamera: () -> Unit,
    onOpenExercise: (Exercise) -> Unit = {},
) {
    var showWrong by remember { mutableStateOf(false) }
    // Local selection so the pull-up grip selector can switch variations in place.
    var current by remember(exercise.id) { mutableStateOf(exercise) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Button(onClick = onBack) { Text("← Back") }
        if (current.category == "Pull-Up") {
            Text("Grip variation", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Catalog.pullUpGrips.forEach { grip ->
                    val isSelected = current.grip == grip
                    Box(
                        Modifier.weight(1f).background(
                            if (isSelected) MuscleGlow else Color(0xFF1F2937), RoundedCornerShape(14.dp)
                        ).clickable {
                            current = Catalog.pullUpForGrip(grip)
                            showWrong = false
                            onOpenExercise(current)
                        }.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(grip.uppercase() + " GRIP",
                            color = if (isSelected) Color.White else Mint,
                            fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        MangaStage(current, wrongForm = showWrong)
        if (current.muscleLabels.isNotEmpty()) {
            Text("Target muscles", color = Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                current.muscleLabels.forEach { label ->
                    Box(
                        Modifier.background(MuscleGlow.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = MuscleGlow, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { showWrong = false }, modifier = Modifier.weight(1f)) { Text("✓ CORRECT") }
            Button(onClick = { showWrong = true }, modifier = Modifier.weight(1f)) { Text("✗ WRONG / INJURY") }
        }
        GradientCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle("Form Checkpoints")
                current.cues.forEach { Text("• $it", color = Color.White) }
                Text("Target: ${current.muscle} — ${current.sets} sets × ${current.reps}", color = Gold)
                Text("Equipment: ${current.equipment}", color = Mint, fontSize = 13.sp)
            }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A0E0E)),
            shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("⚠ INJURY ZONE: ${current.injuryZone}", color = Danger, fontWeight = FontWeight.ExtraBold)
                Text("Risk: ${current.injuryName}", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Severity: " + "🔴".repeat(current.severity) + "⚪".repeat(5 - current.severity), color = Color.White)
                Text("Wrong form: ${current.wrongForm}", color = Mint)
                Text("Prevention: ${current.prevention}", color = Emerald)
                Text("Recovery: ${current.recovery}", color = Cyan)
                Text(
                    "Red flags — see a doctor: sharp pain, swelling, numbness, pain lasting over 7 days.",
                    color = Gold, fontSize = 13.sp
                )
            }
        }
        if (current.category == "Desi Brick") {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1503)),
                shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("🧱 BRICK SAFETY — READ FIRST", color = Gold, fontWeight = FontWeight.ExtraBold)
                    Catalog.brickSafetyNotes.forEach { Text(it, color = Color.White, fontSize = 13.sp) }
                }
            }
        }
        Button(onClick = onCamera, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("📷 Check My Form with Camera Coach", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(80.dp))
    }
}
