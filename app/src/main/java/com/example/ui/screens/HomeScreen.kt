package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.LessonCatalog
import com.example.model.Lesson
import com.example.model.Module
import com.example.model.ProgressState
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White
import kotlinx.coroutines.delay

private enum class NodeStatus {
    COMPLETED,
    ACTIVE,
    LOCKED
}

@Composable
fun HomeScreen(
    progress: ProgressState,
    onStartLesson: (String) -> Unit
) {
    val palette = LocalSaluPalette.current
    val modules = LessonCatalog.modules
    val allLessons = LessonCatalog.allLessons
    val completedSet = remember(progress.completedLessons) { progress.completedLessons.toSet() }
    var lockedPopId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(lockedPopId) {
        if (lockedPopId != null) {
            delay(1800L)
            lockedPopId = null
        }
    }

    fun getStatus(lessonId: String): NodeStatus {
        if (completedSet.contains(lessonId)) return NodeStatus.COMPLETED
        val idx = allLessons.indexOfFirst { it.id == lessonId }
        if (idx <= 0) return NodeStatus.ACTIVE
        val prev = allLessons[idx - 1]
        return if (completedSet.contains(prev.id)) NodeStatus.ACTIVE else NodeStatus.LOCKED
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
        ) {
            itemsIndexed(modules, key = { _, mod -> mod.id }) { modIdx, module ->
                if (modIdx > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(palette.border)
                        )
                    }
                }

                ModuleCardSection(
                    module = module,
                    moduleIndex = modIdx,
                    completedSet = completedSet,
                    lockedPopId = lockedPopId,
                    getStatus = ::getStatus,
                    onLessonClick = { lessonId, status ->
                        if (status == NodeStatus.LOCKED) {
                            lockedPopId = lessonId
                        } else {
                            onStartLesson(lessonId)
                        }
                    }
                )
            }

            if (progress.completedLessons.size >= allLessons.size) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFFD700), Color(0xFFFFA500))
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🏆", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Kurs abgeschlossen!",
                            color = White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Du hast alle 30 Lektionen gemeistert. Du bist ein Erste-Hilfe-Experte!",
                            color = White.copy(alpha = 0.92f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ModuleCardSection(
    module: Module,
    moduleIndex: Int,
    completedSet: Set<String>,
    lockedPopId: String?,
    getStatus: (String) -> NodeStatus,
    onLessonClick: (String, NodeStatus) -> Unit
) {
    val palette = LocalSaluPalette.current
    val completedCount = module.lessons.count { completedSet.contains(it.id) }
    val progressPct = if (module.lessons.isEmpty()) 0f else completedCount.toFloat() / module.lessons.size.toFloat()

    Column(modifier = Modifier.fillMaxWidth()) {
        // Module Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(module.colorHex), Color(module.colorDarkHex))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "MODUL ${moduleIndex + 1}",
                color = White.copy(alpha = 0.8f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${module.emoji} ${module.title}",
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = module.description,
                color = White.copy(alpha = 0.88f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(White.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressPct.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(White)
                )
            }
        }

        // Lesson nodes row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top
        ) {
            module.lessons.forEach { lesson ->
                val status = getStatus(lesson.id)
                LessonNodeItem(
                    lesson = lesson,
                    status = status,
                    isLockedHintVisible = lockedPopId == lesson.id,
                    modifier = Modifier.weight(1f),
                    onClick = { onLessonClick(lesson.id, status) }
                )
            }
        }
    }
}

@Composable
private fun LessonNodeItem(
    lesson: Lesson,
    status: NodeStatus,
    isLockedHintVisible: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_${lesson.id}")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val (circleColor, shadowColor) = when (status) {
        NodeStatus.COMPLETED -> palette.success to palette.successShadow
        NodeStatus.ACTIVE -> palette.primary to palette.primaryShadow
        NodeStatus.LOCKED -> palette.surfaceDark to Color(0xFFC8C8C8)
    }

    Column(
        modifier = modifier
            .padding(horizontal = 4.dp)
            .clickable(onClick = onClick)
            .testTag("lesson_node_${lesson.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(78.dp)
                .scale(if (status == NodeStatus.ACTIVE) pulseScale else 1f)
                .alpha(if (status == NodeStatus.LOCKED) 0.72f else 1f),
            contentAlignment = Alignment.Center
        ) {
            // 3D bottom lip
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(shadowColor)
            )
            // Main circle
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(circleColor)
                    .border(
                        width = 3.dp,
                        color = if (status == NodeStatus.LOCKED) Color.Transparent else White.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when (status) {
                        NodeStatus.COMPLETED -> "✓"
                        NodeStatus.LOCKED -> "🔒"
                        NodeStatus.ACTIVE -> lesson.emoji
                    },
                    fontSize = 30.sp,
                    color = if (status == NodeStatus.COMPLETED) White else Color.Unspecified,
                    fontWeight = FontWeight.Black
                )
            }
            if (status == NodeStatus.COMPLETED) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(2.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(palette.success)
                        .border(2.dp, White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        color = White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        Text(
            text = if (isLockedHintVisible) "🔒 Gesperrt" else lesson.title,
            color = if (status == NodeStatus.LOCKED) palette.textMuted else palette.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "+${lesson.xpReward} XP",
            color = if (status == NodeStatus.LOCKED) palette.textMuted else palette.info,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
