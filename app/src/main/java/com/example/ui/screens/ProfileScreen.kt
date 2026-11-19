package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.catalog.AppCatalog
import com.example.data.repository.SaluRepository
import com.example.model.ProgressState
import com.example.model.UserProfile
import com.example.ui.components.AvatarFrameBox
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

@Composable
fun ProfileScreen(
    progress: ProgressState,
    profile: UserProfile?,
    onShowAuth: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateAvatar: (String) -> Unit,
    onOpenBlog: () -> Unit,
    onOpenShop: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = LocalSaluPalette.current
    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }

    // Android Zero-Permission Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateAvatar(uri.toString())
        }
    }

    val level = SaluRepository.calculateLevel(progress.points)
    val (leagueName, leagueEmoji, _) = SaluRepository.getLeagueBadgeInfo(progress.points)
    val displayName = profile?.displayName ?: "Gast"
    val avatarLetter = displayName.firstOrNull()?.uppercase() ?: "G"
    val completedCount = progress.completedLessons.size

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(palette.primary, Color(0xFFFF8080))
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 34.dp, bottom = 52.dp, start = 20.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        AvatarFrameBox(frameId = progress.equippedFrame, size = 96.dp) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.25f))
                                    .border(4.dp, White.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profile?.avatarUri != null) {
                                    AsyncImage(
                                        model = profile.avatarUri,
                                        contentDescription = displayName,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = avatarLetter,
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.Black,
                                        color = White
                                    )
                                }
                            }
                        }

                        if (profile != null) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(White)
                                    .border(2.dp, palette.border, CircleShape)
                                    .clickable {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("profile_avatar_edit"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "✏️", fontSize = 14.sp)
                            }
                        }
                    }

                    if (editingName) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = White,
                                    unfocusedContainerColor = White,
                                    focusedBorderColor = palette.info
                                ),
                                modifier = Modifier.widthIn(max = 200.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.success)
                                    .clickable {
                                        if (nameInput.isNotBlank()) {
                                            onUpdateName(nameInput)
                                            editingName = false
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(text = "✓", color = White, fontWeight = FontWeight.Black)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .clickable { editingName = false }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(text = "✕", color = palette.textMuted, fontWeight = FontWeight.Black)
                            }
                        }
                    } else {
                        Text(
                            text = if (profile != null) "$displayName ✏️" else displayName,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = White,
                            modifier = Modifier.clickable(enabled = profile != null) {
                                nameInput = profile?.displayName ?: ""
                                editingName = true
                            }
                        )
                    }

                    if (profile != null) {
                        Text(
                            text = profile.email,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = White.copy(alpha = 0.8f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(White.copy(alpha = 0.92f))
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$leagueEmoji $leagueName-Liga",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.primaryDark
                            )
                        }
                        if (profile?.isPro == true) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Brush.linearGradient(listOf(Color(0xFFFFE870), Color(0xFFFFD700))))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "⭐ Pro",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF7A5A00)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(26.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(palette.background)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader("STATISTIKEN")

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatGridCard("⭐", "${progress.points}", "XP GESAMT", Modifier.weight(1f))
                    StatGridCard("🔥", "${progress.streak}", "TAGE-STREAK", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatGridCard("❤️", "${progress.hearts}/${ProgressState.MAX_HEARTS}", "HERZEN", Modifier.weight(1f))
                    StatGridCard("🎓", "Lv. $level", "LEVEL", Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(palette.surface)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "📚", fontSize = 28.sp)
                    Column {
                        Text(
                            text = "$completedCount / ${ProgressState.TOTAL_LESSONS}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.text
                        )
                        Text(
                            text = "LEKTIONEN ABGESCHLOSSEN",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(palette.border)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((completedCount.toFloat() / ProgressState.TOTAL_LESSONS.toFloat()).coerceIn(0f, 1f))
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(palette.success)
                        )
                    }
                }

                SectionHeader("ABZEICHEN")
                AppCatalog.achievements.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { ach ->
                            val earned = progress.badges.contains(ach.id)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (earned) 1f else 0.45f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (earned) Brush.linearGradient(listOf(Color(0xFFFFF8D0), Color(0xFFFFE870)))
                                        else Brush.linearGradient(listOf(palette.surface, palette.surface))
                                    )
                                    .then(
                                        if (earned) Modifier.border(2.dp, palette.warning, RoundedCornerShape(16.dp))
                                        else Modifier
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(text = ach.icon, fontSize = 24.sp)
                                Column {
                                    Text(text = ach.name, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                    Text(text = ach.description, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textMuted)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Blog CTA Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(palette.info, Color(0xFF6FD3FF))))
                        .clickable(onClick = onOpenBlog)
                        .padding(18.dp)
                        .testTag("profile_blog_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(text = "📰", fontSize = 30.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "SaluLearn Blog", fontSize = 16.sp, fontWeight = FontWeight.Black, color = White)
                        Text(text = "Artikel & Neuigkeiten entdecken", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = White.copy(alpha = 0.9f))
                    }
                    Text(text = "›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = White.copy(alpha = 0.9f))
                }

                SectionHeader("EINSTELLUNGEN")
                if (profile == null) {
                    SettingsMenuRow(
                        icon = "🔑",
                        label = "Einloggen / Registrieren",
                        onClick = onShowAuth,
                        testTagName = "profile_login_row"
                    )
                    Text(
                        text = "Erstelle ein Konto um deinen Fortschritt zu speichern!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                } else {
                    SettingsMenuRow(
                        icon = "✏️",
                        label = "Name ändern",
                        onClick = {
                            nameInput = profile.displayName
                            editingName = true
                        },
                        testTagName = "profile_edit_name_row"
                    )
                    SettingsMenuRow(
                        icon = "⭐",
                        label = if (profile.isPro) "Pro verwalten" else "SaluLearn Pro",
                        onClick = onOpenShop,
                        testTagName = "profile_pro_row"
                    )
                    SettingsMenuRow(
                        icon = "🚪",
                        label = "Ausloggen",
                        isDanger = true,
                        onClick = onLogout,
                        testTagName = "profile_logout_row"
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val palette = LocalSaluPalette.current
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Black,
        color = palette.textMuted,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun StatGridCard(
    icon: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalSaluPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = icon, fontSize = 28.sp)
        Column {
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = palette.text)
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
        }
    }
}

@Composable
private fun SettingsMenuRow(
    icon: String,
    label: String,
    isDanger: Boolean = false,
    onClick: () -> Unit,
    testTagName: String
) {
    val palette = LocalSaluPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surface)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = icon, fontSize = 20.sp)
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDanger) palette.primary else palette.text,
            modifier = Modifier.weight(1f)
        )
        Text(text = "›", fontSize = 20.sp, color = palette.textMuted, fontWeight = FontWeight.Bold)
    }
}
