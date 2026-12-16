package com.s24game.fitness.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF06130E)
val CardBg = Color(0xFF0B241A)
val Emerald = Color(0xFF10B981)
val Gold = Color(0xFFF3D37A)
val Mint = Color(0xFFB7F4D8)
val Danger = Color(0xFFEF4444)
val Cyan = Color(0xFF22D3EE)

@Composable
fun FitnessTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Emerald, secondary = Gold, background = Bg,
            surface = CardBg, onBackground = Color.White, onSurface = Color.White
        ),
        content = content
    )
}

@Composable
fun GradientCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Box(
            Modifier.background(
                Brush.linearGradient(listOf(Color(0xFF0E3B28), Color(0xFF0B241A), Color(0xFF123524)))
            ).padding(18.dp)
        ) { content() }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
}

@Composable
fun ProgressRing(progress: Float, label: String, sub: String, sizeDp: Int = 130) {
    Box(Modifier.size(sizeDp.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sizeDp.dp)) {
            val stroke = 14f
            drawArc(
                color = Color(0xFF1E3A2E), startAngle = -90f, sweepAngle = 360f,
                useCenter = false, topLeft = Offset(stroke, stroke),
                size = Size(size.width - stroke * 2, size.height - stroke * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(Emerald, Gold, Emerald)),
                startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false, topLeft = Offset(stroke, stroke),
                size = Size(size.width - stroke * 2, size.height - stroke * 2),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(sub, fontSize = 12.sp, color = Mint)
        }
    }
}

@Composable
fun Bar(label: String, value: Float, target: Float, color: Color = Emerald, unit: String = "") {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("${value.toInt()}$unit / ${target.toInt()}$unit", color = Mint)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(10.dp).background(Color(0xFF1E3A2E), RoundedCornerShape(6.dp))) {
            val frac = if (target > 0) (value / target).coerceIn(0f, 1f) else 0f
            Box(
                Modifier.fillMaxWidth(frac).height(10.dp)
                    .background(Brush.horizontalGradient(listOf(color, Gold)), RoundedCornerShape(6.dp))
            )
        }
    }
}

@Composable
fun Chip(text: String, color: Color = Emerald) {
    Box(
        Modifier.background(color.copy(alpha = 0.18f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) { Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
}
