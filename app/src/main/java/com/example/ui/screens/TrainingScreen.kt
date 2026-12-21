package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.LessonCatalog
import com.example.model.LessonStep
import com.example.model.ProgressState
import com.example.ui.components.SaluButton
import com.example.ui.components.SaluButtonVariant
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

private const val XP_PER_CORRECT = 2

private data class TrainingQuestion(
    val step: LessonStep,
    val lessonEmoji: String,
    val lessonTitle: String
)

private enum class TrainingPhase {
    HUB,
    CPR,
    LOBBY,
    QUIZ,
    RESULTS
}

@Composable
fun TrainingScreen(
    progress: ProgressState,
    onXpEarned: (Int) -> Unit,
    onExit: () -> Unit
) {
    var phase by remember { mutableStateOf(TrainingPhase.HUB) }
    BackHandler { if (phase == TrainingPhase.HUB) onExit() else phase = TrainingPhase.HUB }

    val palette = LocalSaluPalette.current
    val pool = remember(progress.completedLessons) {
        buildList {
            for (lesson in LessonCatalog.allLessons) {
                if (!progress.completedLessons.contains(lesson.id)) continue
                for (step in lesson.steps) {
                    if (step is LessonStep.MultipleChoice || step is LessonStep.TrueFalse || step is LessonStep.Ordering) {
                        add(TrainingQuestion(step, lesson.emoji, lesson.title))
                    }
                }
            }
        }
    }

    var selectedSize by remember { mutableIntStateOf(10) }
    var questions by remember { mutableStateOf<List<TrainingQuestion>>(emptyList()) }
    var qIdx by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }

    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var tfAnswer by remember { mutableStateOf<Boolean?>(null) }
    var showFeedback by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var orderItems by remember { mutableStateOf<List<Int>>(emptyList()) }

    fun startSession(size: Int) {
        val qs = pool.shuffled().take(size)
        questions = qs
        qIdx = 0
        correctCount = 0
        selectedOption = null
        tfAnswer = null
        showFeedback = false
        phase = TrainingPhase.QUIZ
    }

    LaunchedEffect(qIdx, questions) {
        val step = questions.getOrNull(qIdx)?.step
        if (step is LessonStep.Ordering) {
            orderItems = step.items.indices.shuffled()
        }
        selectedOption = null
        tfAnswer = null
        showFeedback = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (phase) {
            TrainingPhase.HUB -> TrainingHub(
                questionCount = pool.size,
                onPracticeLessons = { phase = TrainingPhase.LOBBY },
                onCpr = { phase = TrainingPhase.CPR },
                onExit = onExit
            )

            TrainingPhase.CPR -> CprTrainerScreen(
                onXpEarned = onXpEarned,
                onExit = { phase = TrainingPhase.HUB }
            )

            TrainingPhase.LOBBY -> {
                val availableSizes = listOf(5, 10, 15).filter { it <= pool.size }
                val effectiveSize = if (availableSizes.contains(selectedSize)) {
                    selectedSize
                } else {
                    availableSizes.lastOrNull() ?: pool.size
                }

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
                            .clickable { phase = TrainingPhase.HUB }
                            .testTag("training_exit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    }
                    Text(
                        text = "🎯 Trainingscenter",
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
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    if (pool.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(text = "😅", fontSize = 64.sp)
                            Text(
                                text = "Noch nichts gelernt!",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.text
                            )
                            Text(
                                text = "Schließe zuerst einige Lektionen ab – dann kannst du dein Wissen hier trainieren.",
                                fontSize = 15.sp,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SaluButton(
                                text = "Zum Lernen →",
                                onClick = onExit,
                                testTagName = "training_empty_go_learn"
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(palette.surface)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🎯", fontSize = 52.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${pool.size} Fragen bereit",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.text
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "aus ${progress.completedLessons.size} abgeschlossenen Lektionen",
                                fontSize = 14.sp,
                                color = palette.textMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Wie viele Fragen?",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.text
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                listOf(5, 10, 15).forEach { count ->
                                    val available = count <= pool.size
                                    val active = effectiveSize == count
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                when {
                                                    active -> Color(0xFFFFF0F0)
                                                    available -> palette.surface
                                                    else -> Color(0xFFF0F0F0)
                                                }
                                            )
                                            .border(
                                                width = if (active) 3.dp else 2.dp,
                                                color = if (active) palette.primary else palette.border,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable(enabled = available) { selectedSize = count }
                                            .alpha(if (available) 1f else 0.5f)
                                            .padding(vertical = 16.dp)
                                            .testTag("training_size_$count"),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$count",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (active) palette.primary else palette.text
                                        )
                                        Text(
                                            text = if (available) "Fragen" else "—",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.textMuted
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFEAF4FF))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text = "💡", fontSize = 20.sp)
                            Text(
                                text = "Fragen aus allen deinen Lektionen werden zufällig gemischt. Du bekommst +$XP_PER_CORRECT XP pro richtiger Antwort!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A5276),
                                lineHeight = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        SaluButton(
                            text = "Training starten 💪",
                            onClick = { startSession(effectiveSize.coerceAtMost(pool.size)) },
                            testTagName = "training_start_button"
                        )
                    }
                }
            }

            TrainingPhase.QUIZ -> {
                val current = questions.getOrNull(qIdx) ?: return@Column
                val step = current.step
                val progressPct = if (questions.isNotEmpty()) qIdx.toFloat() / questions.size.toFloat() else 0f

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.surface)
                            .border(2.dp, palette.border, CircleShape)
                            .clickable { phase = TrainingPhase.HUB }
                            .testTag("training_quiz_exit"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(palette.surface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressPct.coerceIn(0f, 1f))
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.success)
                        )
                    }
                    Text(
                        text = "${qIdx + 1}/${questions.size}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMuted
                    )
                }
                HorizontalDivider(thickness = 2.dp, color = palette.border)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .align(Alignment.CenterHorizontally)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFF0F0F0))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${current.lessonEmoji} ${current.lessonTitle}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.text
                        )
                    }

                    when (step) {
                        is LessonStep.MultipleChoice -> MultipleChoiceQuestionBlock(
                            step = step,
                            selectedOption = selectedOption,
                            showFeedback = showFeedback,
                            onSelect = { idx ->
                                if (showFeedback) return@MultipleChoiceQuestionBlock
                                selectedOption = idx
                                val ok = idx == step.correctIndex
                                isCorrect = ok
                                if (ok) correctCount += 1
                                showFeedback = true
                            }
                        )

                        is LessonStep.TrueFalse -> TrueFalseQuestionBlock(
                            step = step,
                            tfAnswer = tfAnswer,
                            showFeedback = showFeedback,
                            onSelect = { ans ->
                                if (showFeedback) return@TrueFalseQuestionBlock
                                tfAnswer = ans
                                val ok = ans == step.correct
                                isCorrect = ok
                                if (ok) correctCount += 1
                                showFeedback = true
                            }
                        )

                        is LessonStep.Ordering -> OrderingQuestionBlock(
                            step = step,
                            orderItems = orderItems,
                            showFeedback = showFeedback,
                            onMove = { from, to ->
                                if (showFeedback) return@OrderingQuestionBlock
                                val mutable = orderItems.toMutableList()
                                val item = mutable.removeAt(from)
                                mutable.add(to, item)
                                orderItems = mutable
                            },
                            onCheck = {
                                val ok = orderItems == step.correctOrder
                                isCorrect = ok
                                if (ok) correctCount += 1
                                showFeedback = true
                            }
                        )

                        else -> Unit
                    }
                }

                if (showFeedback) {
                    val explanation = when (step) {
                        is LessonStep.MultipleChoice -> step.explanation
                        is LessonStep.TrueFalse -> step.explanation
                        is LessonStep.Ordering -> step.explanation
                        else -> ""
                    }
                    FeedbackBottomBar(
                        isCorrect = isCorrect,
                        explanation = explanation,
                        buttonText = if (qIdx + 1 < questions.size) "Weiter →" else "Auswertung →",
                        onContinue = {
                            if (qIdx + 1 >= questions.size) {
                                onXpEarned(correctCount * XP_PER_CORRECT)
                                phase = TrainingPhase.RESULTS
                            } else {
                                qIdx += 1
                            }
                        }
                    )
                }
            }

            TrainingPhase.RESULTS -> {
                val total = questions.size.coerceAtLeast(1)
                val pct = ((correctCount.toFloat() / total.toFloat()) * 100f).toInt()
                val xpEarned = correctCount * XP_PER_CORRECT
                val emoji = when {
                    pct >= 90 -> "🏆"
                    pct >= 70 -> "🌟"
                    pct >= 50 -> "👍"
                    else -> "💪"
                }
                val title = when {
                    pct >= 90 -> "Hervorragend!"
                    pct >= 70 -> "Sehr gut!"
                    pct >= 50 -> "Weiter so!"
                    else -> "Übe weiter!"
                }
                val ringColor = when {
                    pct >= 70 -> palette.success
                    pct >= 50 -> palette.warning
                    else -> palette.primary
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .align(Alignment.CenterHorizontally)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = emoji, fontSize = 84.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = title, fontSize = 30.sp, fontWeight = FontWeight.Black, color = palette.text)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$correctCount von $total Fragen richtig",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMuted
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                        modifier = Modifier.size(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = Color(0xFFE5E5E5),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = 360f * (pct / 100f),
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$pct%",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = ringColor
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompleteStatCard("✅", "$correctCount", "Richtig", Modifier.weight(1f))
                        CompleteStatCard("❌", "${total - correctCount}", "Falsch", Modifier.weight(1f))
                        CompleteStatCard("⭐", "+$xpEarned", "XP verdient", Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    SaluButton(
                        text = "Nochmal trainieren 🔄",
                        variant = SaluButtonVariant.SUCCESS,
                        onClick = { startSession(questions.size) },
                        testTagName = "training_retry_button"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SaluButton(
                        text = "Beenden",
                        variant = SaluButtonVariant.INFO,
                        onClick = { phase = TrainingPhase.HUB },
                        testTagName = "training_finish_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainingHub(
    questionCount: Int,
    onPracticeLessons: () -> Unit,
    onCpr: () -> Unit,
    onExit: () -> Unit
) {
    val palette = LocalSaluPalette.current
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
                    .testTag("training_hub_exit"),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "✕", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            }
            Text(
                text = "🎯 Trainingscenter",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SaluButton(
                text = "📚 Lektionen üben",
                onClick = onPracticeLessons,
                testTagName = "training_practice_lessons"
            )
            Text(
                text = if (questionCount > 0) "$questionCount Fragen aus deinen abgeschlossenen Lektionen" else "Schließe zuerst Lektionen ab, um sie hier zu üben",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Section header with divider line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "INTERAKTIVES LERNEN",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textMuted,
                    letterSpacing = 0.8.sp
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 2.dp,
                    color = palette.border
                )
            }

            InteractiveExerciseCard(
                emoji = "🫀",
                title = "Herzdruckmassage",
                description = "Drück im richtigen Takt – 100 bis 120 Mal pro Minute",
                onClick = onCpr,
                testTagName = "training_cpr_card"
            )

            Text(
                text = "Weitere interaktive Übungen folgen bald ✨",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun InteractiveExerciseCard(
    emoji: String,
    title: String,
    description: String,
    onClick: () -> Unit,
    testTagName: String
) {
    val palette = LocalSaluPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(2.dp, palette.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(palette.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 28.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
            Text(text = description, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textMuted)
        }
        Text(text = "›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
    }
}
