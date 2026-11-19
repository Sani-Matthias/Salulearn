package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.LessonCatalog
import com.example.model.LessonStep
import com.example.model.ProgressState
import com.example.model.TextSlideStyle
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.SaluButton
import com.example.ui.components.SaluButtonVariant
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

@Composable
fun LessonScreen(
    lessonId: String,
    progress: ProgressState,
    onComplete: (lessonId: String, xpReward: Int, heartsLost: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val palette = LocalSaluPalette.current
    val lesson = remember(lessonId) { LessonCatalog.getLessonById(lessonId) }

    if (lesson == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "😕", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Lektion nicht gefunden", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
            Spacer(modifier = Modifier.height(20.dp))
            SaluButton(text = "Zurück", onClick = onExit, testTagName = "lesson_not_found_back")
        }
        return
    }

    val alreadyCompleted = remember(lessonId) { progress.completedLessons.contains(lessonId) }
    var stepIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var tfAnswer by remember { mutableStateOf<Boolean?>(null) }
    var showFeedback by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var orderItems by remember { mutableStateOf<List<Int>>(emptyList()) }
    var hearts by remember { mutableIntStateOf(progress.hearts) }
    var heartsLost by remember { mutableIntStateOf(0) }
    var showComplete by remember { mutableStateOf(false) }

    val step = lesson.steps.getOrNull(stepIdx)
    val totalSteps = lesson.steps.size.coerceAtLeast(1)
    val progressPct by animateFloatAsState(
        targetValue = if (totalSteps > 1) stepIdx.toFloat() / (totalSteps - 1).toFloat() else 0f,
        label = "lessonProgress"
    )

    LaunchedEffect(stepIdx) {
        val currentStep = lesson.steps.getOrNull(stepIdx)
        if (currentStep is LessonStep.Ordering) {
            orderItems = currentStep.items.indices.shuffled()
        }
        selectedOption = null
        tfAnswer = null
        showFeedback = false
    }

    fun goNext() {
        if (stepIdx + 1 >= totalSteps) {
            showComplete = true
        } else {
            stepIdx += 1
        }
    }

    if (showComplete) {
        val xpEarned = if (alreadyCompleted) 0 else lesson.xpReward
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ConfettiOverlay()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🏆", fontSize = 86.sp)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Super gemacht!",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.text
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Du hast „${lesson.title}\" erfolgreich abgeschlossen.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompleteStatCard(emoji = "⭐", value = "+$xpEarned", label = "XP", modifier = Modifier.weight(1f))
                    CompleteStatCard(emoji = "❤️", value = "$hearts", label = "Herzen", modifier = Modifier.weight(1f))
                    CompleteStatCard(
                        emoji = "✅",
                        value = "${(totalSteps - 2).coerceAtLeast(1)}",
                        label = "Schritte",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
                SaluButton(
                    text = "Weiter →",
                    variant = SaluButtonVariant.SUCCESS,
                    onClick = {
                        onComplete(lesson.id, lesson.xpReward, heartsLost)
                        onExit()
                    },
                    testTagName = "lesson_complete_continue"
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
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
                    .clickable(onClick = onExit)
                    .testTag("lesson_exit_button"),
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
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.success, Color(0xFF76E217))
                            )
                        )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(ProgressState.MAX_HEARTS) { idx ->
                    Text(
                        text = "❤️",
                        fontSize = 18.sp,
                        modifier = Modifier.alpha(if (idx < hearts) 1f else 0.25f)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 2.dp, color = palette.border)

        // Lesson Body
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 22.dp)
        ) {
            when (step) {
                is LessonStep.Intro -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(text = step.emoji, fontSize = 84.sp)
                        Text(
                            text = step.title,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.text,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = step.subtitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SaluButton(
                            text = "Los geht's!",
                            variant = SaluButtonVariant.PRIMARY,
                            onClick = ::goNext,
                            testTagName = "lesson_intro_start"
                        )
                    }
                }

                is LessonStep.TextSlide -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        step.emoji?.let {
                            Text(
                                text = it,
                                fontSize = 48.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                        Text(
                            text = step.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.text,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val boxBg = when (step.style) {
                            TextSlideStyle.INFO -> Color(0xFFE5F7FE)
                            TextSlideStyle.WARNING -> Color(0xFFFFF8D9)
                            TextSlideStyle.DEFAULT -> palette.surface
                        }
                        val boxBorder = when (step.style) {
                            TextSlideStyle.INFO -> palette.info
                            TextSlideStyle.WARNING -> palette.warning
                            TextSlideStyle.DEFAULT -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(boxBg)
                                .then(
                                    if (boxBorder != Color.Transparent) {
                                        Modifier.border(2.dp, boxBorder, RoundedCornerShape(20.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(20.dp)
                        ) {
                            Text(
                                text = step.content,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text,
                                lineHeight = 25.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SaluButton(
                            text = "Weiter →",
                            variant = SaluButtonVariant.INFO,
                            onClick = ::goNext,
                            testTagName = "lesson_text_continue"
                        )
                    }
                }

                is LessonStep.MultipleChoice -> {
                    MultipleChoiceQuestionBlock(
                        step = step,
                        selectedOption = selectedOption,
                        showFeedback = showFeedback,
                        onSelect = { idx ->
                            if (showFeedback) return@MultipleChoiceQuestionBlock
                            selectedOption = idx
                            val ok = idx == step.correctIndex
                            isCorrect = ok
                            if (!ok && !alreadyCompleted) {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                heartsLost += 1
                            }
                            showFeedback = true
                        }
                    )
                }

                is LessonStep.TrueFalse -> {
                    TrueFalseQuestionBlock(
                        step = step,
                        tfAnswer = tfAnswer,
                        showFeedback = showFeedback,
                        onSelect = { answer ->
                            if (showFeedback) return@TrueFalseQuestionBlock
                            tfAnswer = answer
                            val ok = answer == step.correct
                            isCorrect = ok
                            if (!ok && !alreadyCompleted) {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                heartsLost += 1
                            }
                            showFeedback = true
                        }
                    )
                }

                is LessonStep.Ordering -> {
                    OrderingQuestionBlock(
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
                            if (!ok && !alreadyCompleted) {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                heartsLost += 1
                            }
                            showFeedback = true
                        }
                    )
                }

                is LessonStep.Complete -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(text = "🎉", fontSize = 84.sp)
                        Text(
                            text = "Lektion fertig!",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.text
                        )
                        Text(
                            text = "Du hast alle Fragen beantwortet.",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMuted
                        )
                        SaluButton(
                            text = "Ergebnisse sehen",
                            variant = SaluButtonVariant.SUCCESS,
                            onClick = ::goNext,
                            testTagName = "lesson_see_results"
                        )
                    }
                }

                null -> Unit
            }
        }

        // Sticky Feedback Bar
        if (showFeedback && step != null) {
            val explanation = when (step) {
                is LessonStep.MultipleChoice -> step.explanation
                is LessonStep.TrueFalse -> step.explanation
                is LessonStep.Ordering -> step.explanation
                else -> ""
            }
            FeedbackBottomBar(
                isCorrect = isCorrect,
                explanation = explanation,
                buttonText = "Weiter →",
                onContinue = ::goNext
            )
        }
    }
}


@Composable
internal fun CompleteStatCard(
    emoji: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalSaluPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.surface)
            .padding(horizontal = 10.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = emoji, fontSize = 26.sp)
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = palette.text)
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textMuted
        )
    }
}

@Composable
internal fun MultipleChoiceQuestionBlock(
    step: LessonStep.MultipleChoice,
    selectedOption: Int?,
    showFeedback: Boolean,
    onSelect: (Int) -> Unit
) {
    val palette = LocalSaluPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "WÄHLE DIE RICHTIGE ANTWORT",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = palette.textMuted,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = step.question,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.text,
            lineHeight = 28.sp
        )
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            step.options.forEachIndexed { idx, opt ->
                val isCorrectChoice = showFeedback && idx == step.correctIndex
                val isWrongChoice = showFeedback && idx == selectedOption && idx != step.correctIndex
                val isSelected = !showFeedback && idx == selectedOption

                val borderColor = when {
                    isCorrectChoice -> palette.success
                    isWrongChoice -> palette.primary
                    isSelected -> palette.info
                    else -> palette.border
                }
                val bgColor = when {
                    isCorrectChoice -> Color(0xFFEAFFC4)
                    isWrongChoice -> Color(0xFFFFE5E5)
                    isSelected -> Color(0xFFE5F7FE)
                    else -> White
                }
                val badgeBg = when {
                    isCorrectChoice -> palette.success
                    isWrongChoice -> palette.primary
                    isSelected -> palette.info
                    else -> palette.surface
                }
                val badgeTextColor = if (isCorrectChoice || isWrongChoice || isSelected) White else palette.textMuted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bgColor)
                        .border(3.dp, borderColor, RoundedCornerShape(16.dp))
                        .clickable(enabled = !showFeedback) { onSelect(idx) }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("mc_option_$idx"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .border(2.dp, borderColor, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ('A' + idx).toString(),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = badgeTextColor
                        )
                    }
                    Text(
                        text = opt,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isCorrectChoice -> palette.successDark
                            isWrongChoice -> palette.primaryDark
                            else -> palette.text
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
internal fun TrueFalseQuestionBlock(
    step: LessonStep.TrueFalse,
    tfAnswer: Boolean?,
    showFeedback: Boolean,
    onSelect: (Boolean) -> Unit
) {
    val palette = LocalSaluPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "RICHTIG ODER FALSCH?",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = palette.textMuted,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .padding(horizontal = 20.dp, vertical = 26.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step.statement,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = palette.text,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }
        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val trueBg = when {
                showFeedback && step.correct -> Color(0xFFEAFFC4)
                showFeedback && tfAnswer == true -> Color(0xFFFFE5E5)
                else -> White
            }
            val falseBg = when {
                showFeedback && !step.correct -> Color(0xFFEAFFC4)
                showFeedback && tfAnswer == false -> Color(0xFFFFE5E5)
                else -> White
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(trueBg)
                    .border(3.dp, palette.success, RoundedCornerShape(16.dp))
                    .clickable(enabled = !showFeedback) { onSelect(true) }
                    .padding(vertical = 20.dp)
                    .testTag("tf_true_button"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "✓", fontSize = 30.sp, color = palette.successDark, fontWeight = FontWeight.Black)
                Text(text = "RICHTIG", fontSize = 14.sp, color = palette.successDark, fontWeight = FontWeight.Black)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(falseBg)
                    .border(3.dp, palette.primary, RoundedCornerShape(16.dp))
                    .clickable(enabled = !showFeedback) { onSelect(false) }
                    .padding(vertical = 20.dp)
                    .testTag("tf_false_button"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "✗", fontSize = 30.sp, color = palette.primaryDark, fontWeight = FontWeight.Black)
                Text(text = "FALSCH", fontSize = 14.sp, color = palette.primaryDark, fontWeight = FontWeight.Black)
            }
        }
    }
}

@Composable
internal fun OrderingQuestionBlock(
    step: LessonStep.Ordering,
    orderItems: List<Int>,
    showFeedback: Boolean,
    onMove: (from: Int, to: Int) -> Unit,
    onCheck: () -> Unit
) {
    val palette = LocalSaluPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "BRINGE IN DIE RICHTIGE REIHENFOLGE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = palette.textMuted,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = step.question,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.text,
            lineHeight = 27.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            orderItems.forEachIndexed { pos, itemIdx ->
                val isC = showFeedback && step.correctOrder.getOrNull(pos) == itemIdx
                val isW = showFeedback && step.correctOrder.getOrNull(pos) != itemIdx
                val bg = when {
                    isC -> Color(0xFFEAFFC4)
                    isW -> Color(0xFFFFE5E5)
                    else -> White
                }
                val border = when {
                    isC -> palette.success
                    isW -> palette.primary
                    else -> palette.border
                }
                val badgeBg = when {
                    isC -> palette.success
                    isW -> palette.primary
                    else -> palette.info
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(3.dp, border, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${pos + 1}",
                            color = White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = step.items.getOrElse(itemIdx) { "" },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.text,
                        modifier = Modifier.weight(1f)
                    )
                    if (!showFeedback) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surface)
                                    .clickable(enabled = pos > 0) { onMove(pos, pos - 1) }
                                    .alpha(if (pos > 0) 1f else 0.3f)
                                    .testTag("order_up_$pos"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "▲", fontSize = 12.sp, fontWeight = FontWeight.Black, color = palette.textMuted)
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surface)
                                    .clickable(enabled = pos < orderItems.lastIndex) { onMove(pos, pos + 1) }
                                    .alpha(if (pos < orderItems.lastIndex) 1f else 0.3f)
                                    .testTag("order_down_$pos"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "▼", fontSize = 12.sp, fontWeight = FontWeight.Black, color = palette.textMuted)
                            }
                        }
                    }
                }
            }
        }

        if (!showFeedback) {
            Spacer(modifier = Modifier.height(18.dp))
            SaluButton(
                text = "Prüfen",
                variant = SaluButtonVariant.INFO,
                onClick = onCheck,
                testTagName = "ordering_check_button"
            )
        }
    }
}

@Composable
internal fun FeedbackBottomBar(
    isCorrect: Boolean,
    explanation: String,
    buttonText: String,
    onContinue: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val bg = if (isCorrect) Color(0xFFEAFFC4) else Color(0xFFFFE5E5)
    val borderColor = if (isCorrect) palette.success else palette.primary
    val titleColor = if (isCorrect) palette.successDark else palette.primaryDark

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
    ) {
        HorizontalDivider(thickness = 3.dp, color = borderColor)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = if (isCorrect) "🎉" else "😢", fontSize = 26.sp)
            Text(
                text = if (isCorrect) "Richtig!" else "Nicht ganz...",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = titleColor
            )
            Text(
                text = explanation,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textMuted,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            SaluButton(
                text = buttonText,
                variant = if (isCorrect) SaluButtonVariant.SUCCESS else SaluButtonVariant.PRIMARY,
                onClick = onContinue,
                testTagName = "feedback_continue_button"
            )
        }
    }
}
