package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.repository.SaluRepository
import com.example.model.LeaderboardEntry
import com.example.model.LeagueStatus
import com.example.model.LigaTier
import com.example.model.ProgressState
import com.example.model.UserProfile
import com.example.model.ZoneType
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

private val FALLBACK_AVATARS = listOf("🧑", "👩", "👨", "🧒", "👦", "👧", "🧑‍🎓", "👩‍🏫", "🧑‍🚒", "👩‍⚕️")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaderboardScreen(
    progress: ProgressState,
    profile: UserProfile?,
    leagueStatus: LeagueStatus,
    entries: List<LeaderboardEntry>
) {
    val palette = LocalSaluPalette.current
    val currentTier = leagueStatus.tier
    val myEntry = entries.find { it.isMe }
    val myRank = myEntry?.position
    val myWeeklyXp = if (profile != null) leagueStatus.weeklyXp else progress.points
    val nextTier = currentTier.nextTier()
    val prevTier = currentTier.prevTier()
    val timeLeft = remember(leagueStatus.seasonEndMillis) {
        SaluRepository.formatTimeLeft(leagueStatus.seasonEndMillis)
    }

    val promotionEntries = remember(entries) { entries.filter { it.position <= 10 } }
    val stayEntries = remember(entries) { entries.filter { it.position in 11..20 } }
    val relegationEntries = remember(entries) { entries.filter { it.position > 20 } }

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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Rangliste 🏆", fontSize = 28.sp, fontWeight = FontWeight.Black, color = palette.text)
                    Text(text = "Wöchentliche Liga", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = palette.textMuted)
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(currentTier.gradientStartHex), Color(currentTier.gradientEndHex))
                            )
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = currentTier.emoji, fontSize = 46.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${currentTier.displayName}-Liga",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = White
                        )
                        Text(
                            text = "${if (myRank != null) "Platz $myRank • " else ""}$myWeeklyXp XP diese Woche",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "⏳ Saison endet in $timeLeft",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = White.copy(alpha = 0.85f)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LigaTier.entries.reversed().forEach { tier ->
                            val isCurrent = tier == currentTier
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .scale(if (isCurrent) 1.4f else 1f)
                                    .clip(CircleShape)
                                    .background(if (isCurrent) White else White.copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (nextTier != null) {
                        ZoneLegendPill(
                            text = "⬆️ Top 10 → ${nextTier.displayName}",
                            bg = Color(0xFFD4EDDA),
                            fg = Color(0xFF155724)
                        )
                    }
                    ZoneLegendPill(
                        text = "➡️ Platz 11–20 bleibt",
                        bg = Color(0xFFE9ECEF),
                        fg = Color(0xFF495057)
                    )
                    if (prevTier != null) {
                        ZoneLegendPill(
                            text = "⬇️ Platz 21–30 → ${prevTier.displayName}",
                            bg = Color(0xFFF8D7DA),
                            fg = Color(0xFF721C24)
                        )
                    }
                }
            }

            if (promotionEntries.isNotEmpty()) {
                item { ZoneDividerRow(label = "Aufstieg", icon = "⬆️", color = Color(0xFF28A745)) }
                itemsIndexed(promotionEntries, key = { _, e -> "p_${e.userId}" }) { idx, entry ->
                    LeaderboardRow(entry = entry, idx = idx)
                }
            }

            if (stayEntries.isNotEmpty()) {
                item { ZoneDividerRow(label = "Bleibt", icon = "➡️", color = Color(0xFF6C757D)) }
                itemsIndexed(stayEntries, key = { _, e -> "s_${e.userId}" }) { idx, entry ->
                    LeaderboardRow(entry = entry, idx = promotionEntries.size + idx)
                }
            }

            if (relegationEntries.isNotEmpty()) {
                item { ZoneDividerRow(label = "Abstieg", icon = "⬇️", color = Color(0xFFDC3545)) }
                itemsIndexed(relegationEntries, key = { _, e -> "r_${e.userId}" }) { idx, entry ->
                    LeaderboardRow(entry = entry, idx = promotionEntries.size + stayEntries.size + idx)
                }
            }

            if (profile == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "💡 Erstelle ein Konto, um in einer echten Liga zu konkurrieren!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun ZoneLegendPill(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ZoneDividerRow(label: String, icon: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = icon, fontSize = 14.sp)
        Text(
            text = label.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color.copy(alpha = 0.85f),
            letterSpacing = 0.6.sp
        )
        Text(text = icon, fontSize = 14.sp)
    }
}

@Composable
private fun LeaderboardRow(entry: LeaderboardEntry, idx: Int) {
    val palette = LocalSaluPalette.current
    val zone = SaluRepository.getZone(entry.position)
    val medal = when (entry.position) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "${entry.position}"
    }
    val zoneAccent = when (zone) {
        ZoneType.PROMOTION -> Color(0xFF28A745)
        ZoneType.STAY -> Color.Transparent
        ZoneType.RELEGATION -> Color(0xFFDC3545)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (zone == ZoneType.RELEGATION && !entry.isMe) 0.85f else 1f)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (entry.isMe) Brush.linearGradient(listOf(Color(0xFFEAFFC4), Color(0xFFD0F890)))
                else Brush.linearGradient(listOf(palette.surface, palette.surface))
            )
            .then(
                if (entry.isMe) Modifier.border(2.dp, palette.success, RoundedCornerShape(16.dp))
                else if (zoneAccent != Color.Transparent) Modifier.border(1.dp, zoneAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = medal,
            fontSize = if (entry.position <= 3) 22.sp else 16.sp,
            fontWeight = FontWeight.Black,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.size(30.dp)
        )

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(palette.primary, Color(0xFFFF9090)))),
            contentAlignment = Alignment.Center
        ) {
            if (entry.avatarUrl != null) {
                AsyncImage(
                    model = entry.avatarUrl,
                    contentDescription = entry.displayName,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = FALLBACK_AVATARS[idx % FALLBACK_AVATARS.size],
                    fontSize = 18.sp
                )
            }
        }

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = entry.displayName,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.text
            )
            if (entry.isMe) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.success)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = "Du", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = White)
                }
            }
        }

        Text(
            text = "${entry.weeklyXp} XP",
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = palette.info
        )
    }
}

