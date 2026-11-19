package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.AppCatalog
import com.example.model.CategoryId
import com.example.model.ProgressState
import com.example.model.UserProfile
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class SaluButtonVariant {
    PRIMARY,
    SUCCESS,
    INFO,
    GRAY
}

@Composable
fun SaluButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SaluButtonVariant = SaluButtonVariant.PRIMARY,
    enabled: Boolean = true,
    testTagName: String? = null
) {
    val palette = LocalSaluPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 3.dp else 0.dp,
        label = "buttonPressOffset"
    )

    val (bgColor, shadowColor, textColor) = when (variant) {
        SaluButtonVariant.PRIMARY -> Triple(palette.primary, palette.primaryDark, White)
        SaluButtonVariant.SUCCESS -> Triple(palette.success, palette.successDark, White)
        SaluButtonVariant.INFO -> Triple(palette.info, palette.infoDark, White)
        SaluButtonVariant.GRAY -> Triple(palette.surface, palette.surfaceDark, palette.text)
    }

    val effectiveAlpha = if (enabled) 1f else 0.45f
    val buttonModifier = modifier
        .defaultMinSize(minHeight = 52.dp)
        .let { if (testTagName != null) it.testTag(testTagName) else it }

    Box(
        modifier = buttonModifier
            .clip(RoundedCornerShape(16.dp))
            .background(shadowColor.copy(alpha = effectiveAlpha))
            .padding(bottom = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(16.dp))
                .background(bgColor.copy(alpha = effectiveAlpha))
                .then(
                    if (variant == SaluButtonVariant.GRAY) {
                        Modifier.border(2.dp, palette.border, RoundedCornerShape(16.dp))
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                color = textColor.copy(alpha = effectiveAlpha),
                style = MaterialTheme.typography.labelLarge,
                letterSpacing = 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AvatarFrameBox(
    frameId: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "proFrameTransition")
    val shiftColor by infiniteTransition.animateColor(
        initialValue = Color(0xFFFFD700),
        targetValue = Color(0xFF1CB0F6),
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "proFrameColor"
    )

    val frameBrush: Brush? = when (frameId) {
        "frame_bronze" -> Brush.linearGradient(listOf(Color(0xFFCD7F32), Color(0xFFE5A667)))
        "frame_gold" -> Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500)))
        "frame_neon" -> Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF7000FF)))
        "frame_flame" -> Brush.linearGradient(listOf(Color(0xFFFF4B00), Color(0xFFFFC800)))
        "frame_pro" -> Brush.linearGradient(listOf(shiftColor, Color(0xFFFF4B4B), Color(0xFFFFD700)))
        else -> null
    }

    val paddingDp = if (frameBrush == null) 0.dp else if (size >= 80.dp) 5.dp else 3.dp
    Box(
        modifier = modifier
            .size(size + paddingDp * 2)
            .clip(CircleShape)
            .then(
                if (frameBrush != null) Modifier.background(frameBrush).padding(paddingDp)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun TopStatsBar(
    progress: ProgressState,
    profile: UserProfile?,
    isHomeCategoryRoute: Boolean,
    currentCategoryId: CategoryId,
    heartCountdownSeconds: Int?,
    onCategoryClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val activeCategory = AppCatalog.getCategory(currentCategoryId)
    val isPro = profile?.isPro == true

    Surface(
        color = palette.background,
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_salulearn_logo),
                contentDescription = "SaluLearn Logo",
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            if (isHomeCategoryRoute) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(activeCategory.tintHex))
                        .clickable(onClick = onCategoryClick)
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("category_switcher_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = activeCategory.icon, fontSize = 14.sp)
                    Text(
                        text = activeCategory.label,
                        color = Color(activeCategory.colorDarkHex),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                    Text(
                        text = "⌄",
                        color = Color(activeCategory.colorDarkHex),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Streak
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(text = "🔥", fontSize = 16.sp)
                Text(
                    text = "${progress.streak}",
                    color = Color(0xFFFF6600),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            // Hearts + regen timer
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(text = "❤️", fontSize = 16.sp)
                if (isPro) {
                    Text(
                        text = "∞",
                        color = palette.primary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    Text(
                        text = if (progress.hearts < ProgressState.MAX_HEARTS) {
                            "${progress.hearts}/${ProgressState.MAX_HEARTS}"
                        } else {
                            "${progress.hearts}"
                        },
                        color = palette.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (heartCountdownSeconds != null) {
                        val mins = heartCountdownSeconds / 60
                        val secs = heartCountdownSeconds % 60
                        Text(
                            text = "$mins:${secs.toString().padStart(2, '0')}",
                            color = palette.primary.copy(alpha = 0.75f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Coins
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(text = "🪙", fontSize = 16.sp)
                Text(
                    text = "${progress.coins}",
                    color = Color(0xFFCC8800),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (profile != null) {
                val letter = profile.displayName.firstOrNull()?.uppercase() ?: "U"
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.surface)
                        .clickable(onClick = onProfileClick)
                        .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
                        .widthIn(max = 128.dp)
                        .testTag("top_bar_account_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvatarFrameBox(frameId = progress.equippedFrame, size = 30.dp) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(palette.primary, Color(0xFFFF9090))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.avatarUri != null) {
                                AsyncImage(
                                    model = profile.avatarUri,
                                    contentDescription = profile.displayName,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = letter,
                                    color = White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                    Text(
                        text = profile.displayName,
                        color = palette.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE5F7FE))
                        .clickable(onClick = onLoginClick)
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("top_bar_login_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Einloggen",
                        color = palette.info,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Lernen", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    TRAINING("Training", Icons.Filled.TrackChanges, Icons.Outlined.TrackChanges, "nav_training"),
    LEADERBOARD("Rangliste", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_leaderboard"),
    SHOP("Shop", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart, "nav_shop"),
    PROFILE("Profil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun SaluBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val palette = LocalSaluPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 2.dp, color = palette.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val tint = if (selected) palette.primary else palette.textMuted
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = tab.label.uppercase(),
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val sizeDp: Float,
    val color: Color,
    val speed: Float,
    val phase: Float,
    val isCircle: Boolean
)

@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val colors = remember {
        listOf(
            Color(0xFFFF4B4B),
            Color(0xFF58CC02),
            Color(0xFFFFC800),
            Color(0xFF1CB0F6),
            Color(0xFFCE82FF),
            Color(0xFFFF9600)
        )
    }
    val pieces = remember {
        val rnd = Random(42)
        List(55) { i ->
            ConfettiPiece(
                xFraction = rnd.nextFloat(),
                sizeDp = 7f + rnd.nextFloat() * 8f,
                color = colors[i % colors.size],
                speed = 0.7f + rnd.nextFloat() * 0.6f,
                phase = rnd.nextFloat(),
                isCircle = i % 3 == 0
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confettiProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEach { piece ->
            val t = (progress * piece.speed + piece.phase) % 1f
            val y = -40f + t * (size.height + 80f)
            val sway = sin((t * 4f * PI).toFloat()) * 22f
            val x = piece.xFraction * size.width + sway
            val pxSize = piece.sizeDp.dp.toPx()

            if (piece.isCircle) {
                drawCircle(
                    color = piece.color,
                    radius = pxSize / 2f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = t * 540f, pivot = Offset(x, y)) {
                    drawRect(
                        color = piece.color,
                        topLeft = Offset(x - pxSize / 2f, y - pxSize / 2f),
                        size = Size(pxSize, pxSize * 0.7f)
                    )
                }
            }
        }
    }
}
