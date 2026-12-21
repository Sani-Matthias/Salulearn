package com.example.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SaluButton
import com.example.ui.components.SaluButtonVariant
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

// ERC 2025: 100–120 compressions per minute, 30:2
private const val TARGET_BPM = 110
private const val MIN_BPM = 100
private const val MAX_BPM = 120
private const val COMPRESSIONS_PER_CYCLE = 30
private const val CYCLES = 2
private const val BREATH_PAUSE_SECONDS = 4
private const val GAUGE_MIN_BPM = 60f
private const val GAUGE_MAX_BPM = 160f

private enum class CprPhase { INTRO, COUNTDOWN, COMPRESSIONS, BREATHS, RESULT }

private data class CprResult(val avgBpm: Int, val inRangePct: Int, val xp: Int)

@Composable
fun CprTrainerScreen(
    onXpEarned: (Int) -> Unit,
    onExit: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var phase by remember { mutableStateOf(CprPhase.INTRO) }
    var metronomeOn by remember { mutableStateOf(true) }
    var soundOn by remember { mutableStateOf(true) }
    var countdown by remember { mutableIntStateOf(3) }
    var cycle by remember { mutableIntStateOf(1) }
    var compressions by remember { mutableIntStateOf(0) }
    var lastTapAt by remember { mutableStateOf<Long?>(null) }
    val intervals = remember { mutableStateListOf<Long>() }
    var liveBpm by remember { mutableStateOf<Int?>(null) }
    var beat by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<CprResult?>(null) }

    val pressScale = remember { Animatable(1f) }
    val pulse = remember { Animatable(0f) }

    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 60) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { tone?.release() } }

    fun start() {
        cycle = 1
        compressions = 0
        lastTapAt = null
        intervals.clear()
        liveBpm = null
        result = null
        phase = CprPhase.COUNTDOWN
    }

    fun finish() {
        val bpms = intervals.map { 60_000.0 / it }
        val avg = if (intervals.isEmpty()) 0 else (60_000.0 / intervals.average()).roundToInt()
        val inRange = if (bpms.isEmpty()) 0 else (bpms.count { it in MIN_BPM.toDouble()..MAX_BPM.toDouble() } * 100) / bpms.size
        val xp = when {
            inRange >= 80 -> 10
            inRange >= 50 -> 5
            else -> 2
        }
        result = CprResult(avg, inRange, xp)
        onXpEarned(xp)
        phase = CprPhase.RESULT
    }

    fun onCompression() {
        if (phase != CprPhase.COMPRESSIONS) return
        val now = SystemClock.uptimeMillis()
        lastTapAt?.let { prev ->
            val iv = now - prev
            // Ignore double-taps and long pauses
            if (iv in 250L..2000L) {
                intervals.add(iv)
                liveBpm = (60_000.0 / intervals.takeLast(4).average()).roundToInt()
            }
        }
        lastTapAt = now
        compressions += 1
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch {
            pressScale.snapTo(0.88f)
            pressScale.animateTo(1f, tween(180))
        }
        if (compressions >= COMPRESSIONS_PER_CYCLE) {
            phase = if (cycle < CYCLES) CprPhase.BREATHS else {
                finish()
                CprPhase.RESULT
            }
        }
    }
    val currentOnCompression by rememberUpdatedState(::onCompression)

    // Phase timers
    LaunchedEffect(phase) {
        when (phase) {
            CprPhase.COUNTDOWN -> {
                for (i in 3 downTo 1) {
                    countdown = i
                    delay(1000L)
                }
                phase = CprPhase.COMPRESSIONS
            }
            CprPhase.BREATHS -> {
                for (i in BREATH_PAUSE_SECONDS downTo 1) {
                    countdown = i
                    delay(1000L)
                }
                cycle += 1
                compressions = 0
                lastTapAt = null
                phase = CprPhase.COMPRESSIONS
            }
            else -> Unit
        }
    }

    // Metronome at target rate
    LaunchedEffect(phase, metronomeOn, soundOn) {
        if (phase != CprPhase.COMPRESSIONS || !metronomeOn) return@LaunchedEffect
        val periodMs = 60_000L / TARGET_BPM
        var next = SystemClock.uptimeMillis()
        while (isActive) {
            beat += 1
            if (soundOn) runCatching { tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 40) }
            next += periodMs
            delay((next - SystemClock.uptimeMillis()).coerceAtLeast(0L))
        }
    }
    LaunchedEffect(beat) {
        if (beat > 0) {
            pulse.snapTo(1f)
            pulse.animateTo(0f, tween(400))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.surface)
                    .border(2.dp, palette.border, CircleShape)
                    .clickable(onClick = onExit)
                    .testTag("cpr_exit_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            }
            Text(
                text = "🫀 Herzdruckmassage",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(40.dp))
        }
        HorizontalDivider(thickness = 2.dp, color = palette.border)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            when (phase) {
                CprPhase.INTRO -> {
                    Text(text = "🫀", fontSize = 64.sp)
                    Text(
                        text = "Drück im richtigen Takt!",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = palette.text,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tippe bei jeder Kompression auf den Kreis. Du übst 2 Zyklen à 30 Kompressionen mit Beatmungspause.",
                        fontSize = 15.sp,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                    InfoRow("⏱️", "100–120 Kompressionen pro Minute")
                    InfoRow("⬇️", "5–6 cm tief, Mitte des Brustkorbs")
                    InfoRow("🔁", "30 Kompressionen : 2 Beatmungen")
                    InfoRow("💡", "Ohne Beatmungsausbildung: einfach durchgehend drücken – auch das rettet Leben!")

                    ToggleRow("Takt-Hilfe (Metronom)", metronomeOn) { metronomeOn = it }
                    if (metronomeOn) {
                        ToggleRow("Ton", soundOn) { soundOn = it }
                    }

                    SaluButton(
                        text = "Start 💪",
                        onClick = { start() },
                        testTagName = "cpr_start_button"
                    )
                }

                CprPhase.COUNTDOWN -> {
                    Spacer(modifier = Modifier.height(60.dp))
                    Text(text = "Bereit machen…", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    Text(text = "$countdown", fontSize = 96.sp, fontWeight = FontWeight.Black, color = palette.primary)
                }

                CprPhase.COMPRESSIONS -> {
                    Text(
                        text = "Zyklus $cycle von $CYCLES",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMuted
                    )

                    val (feedback, feedbackColor) = when {
                        liveBpm == null -> "Los geht's – drück im Takt!" to palette.textMuted
                        liveBpm!! < MIN_BPM -> "Schneller! ⬆️" to palette.warningDark
                        liveBpm!! > MAX_BPM -> "Langsamer! ⬇️" to palette.primary
                        else -> "Perfekter Takt! ✅" to palette.success
                    }
                    Text(text = feedback, fontSize = 22.sp, fontWeight = FontWeight.Black, color = feedbackColor)
                    Text(
                        text = liveBpm?.let { "$it / min" } ?: "– / min",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMuted
                    )
                    RateGauge(bpm = liveBpm)

                    // Tap target with metronome pulse ring
                    Box(
                        modifier = Modifier.size(270.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(270.dp)
                                .clip(CircleShape)
                                .border(6.dp, palette.primary.copy(alpha = 0.15f + 0.6f * pulse.value), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .scale(pressScale.value)
                                .clip(CircleShape)
                                .background(palette.primary)
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false)
                                        currentOnCompression()
                                    }
                                }
                                .testTag("cpr_tap_target"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$compressions",
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Black,
                                    color = White
                                )
                                Text(
                                    text = "von $COMPRESSIONS_PER_CYCLE",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "DRÜCKEN", fontSize = 14.sp, fontWeight = FontWeight.Black, color = White)
                            }
                        }
                    }
                }

                CprPhase.BREATHS -> {
                    Spacer(modifier = Modifier.height(40.dp))
                    Text(text = "🌬️", fontSize = 72.sp)
                    Text(
                        text = "2x beatmen",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = palette.text
                    )
                    Text(
                        text = "Kopf überstrecken, Nase zuhalten, 2 Beatmungen à ca. 1 Sekunde.",
                        fontSize = 15.sp,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Weiter drücken in $countdown…",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary
                    )
                }

                CprPhase.RESULT -> {
                    val r = result ?: return@Column
                    val (emoji, title) = when {
                        r.inRangePct >= 80 -> "🏆" to "Hervorragender Takt!"
                        r.inRangePct >= 50 -> "👍" to "Gut gemacht!"
                        else -> "💪" to "Übe weiter!"
                    }
                    Text(text = emoji, fontSize = 80.sp)
                    Text(text = title, fontSize = 28.sp, fontWeight = FontWeight.Black, color = palette.text)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompleteStatCard("⏱️", "${r.avgBpm}", "Ø pro Min.", Modifier.weight(1f))
                        CompleteStatCard("🎯", "${r.inRangePct}%", "im Zielbereich", Modifier.weight(1f))
                        CompleteStatCard("⭐", "+${r.xp}", "XP", Modifier.weight(1f))
                    }
                    Text(
                        text = when {
                            r.avgBpm < MIN_BPM -> "Du warst im Schnitt etwas zu langsam. Ziel: 100–120 pro Minute."
                            r.avgBpm > MAX_BPM -> "Du warst im Schnitt etwas zu schnell. Ziel: 100–120 pro Minute."
                            else -> "Dein Durchschnitt liegt im Zielbereich von 100–120 pro Minute."
                        },
                        fontSize = 15.sp,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                    SaluButton(
                        text = "Nochmal 🔄",
                        variant = SaluButtonVariant.SUCCESS,
                        onClick = { start() },
                        testTagName = "cpr_retry_button"
                    )
                    SaluButton(
                        text = "Zurück",
                        variant = SaluButtonVariant.INFO,
                        onClick = onExit,
                        testTagName = "cpr_back_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(emoji: String, text: String) {
    val palette = LocalSaluPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surface)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.text)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalSaluPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** Horizontal gauge from 60 to 160 /min with the 100–120 target zone highlighted. */
@Composable
private fun RateGauge(bpm: Int?) {
    val palette = LocalSaluPalette.current
    val track = Color(0xFFE5E5E5)
    val zone = palette.success
    val marker = palette.text
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val y = size.height / 2
        val stroke = 12.dp.toPx()
        fun xFor(v: Float) = ((v - GAUGE_MIN_BPM) / (GAUGE_MAX_BPM - GAUGE_MIN_BPM)).coerceIn(0f, 1f) * size.width
        drawLine(track, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(zone, Offset(xFor(MIN_BPM.toFloat()), y), Offset(xFor(MAX_BPM.toFloat()), y), strokeWidth = stroke, cap = StrokeCap.Round)
        if (bpm != null) {
            drawCircle(marker, radius = 10.dp.toPx(), center = Offset(xFor(bpm.toFloat()), y))
        }
    }
}
