package com.example.ui.screens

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.catalog.AppCatalog
import com.example.model.ProgressState
import com.example.model.ShopItem
import com.example.model.ShopItemType
import com.example.model.UserProfile
import com.example.ui.components.AvatarFrameBox
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

@Composable
fun ShopScreen(
    progress: ProgressState,
    profile: UserProfile?,
    onProClick: () -> Unit,
    onPurchase: (ShopItem) -> Unit,
    onEquip: (ShopItemType, String?) -> Unit
) {
    val palette = LocalSaluPalette.current
    val isPro = profile?.isPro == true
    val frames = AppCatalog.shopItems.filter { it.type == ShopItemType.FRAME }
    val themes = AppCatalog.shopItems.filter { it.type == ShopItemType.THEME }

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
            // Curved Hero Header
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
                        .padding(top = 28.dp, bottom = 44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🛒 Shop",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = White
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(White.copy(alpha = 0.92f))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "🪙 ${progress.coins} Münzen",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = palette.primaryDark
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(palette.background)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // SaluLearn Pro Banner (TODO billing placeholder)
                if (isPro) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF2B2B2B), Color(0xFF1A1A1A))))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = "⭐", fontSize = 28.sp)
                        Text(
                            text = "Du bist Pro-Mitglied",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = White
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500))))
                            .clickable(onClick = onProClick)
                            .padding(18.dp)
                            .testTag("shop_pro_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(text = "⭐", fontSize = 28.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SaluLearn Pro werden",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF4A3600)
                            )
                            Text(
                                text = "Unbegrenzte Herzen, +50% XP & mehr",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6B4E00)
                            )
                        }
                        Text(text = "›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4A3600))
                    }
                }

                Text(
                    text = "AVATAR-RAHMEN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textMuted,
                    letterSpacing = 0.8.sp
                )
                ShopGrid(
                    items = frames,
                    progress = progress,
                    isPro = isPro,
                    onPurchase = onPurchase,
                    onEquip = onEquip
                )

                Text(
                    text = "APP-THEMES",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.textMuted,
                    letterSpacing = 0.8.sp
                )
                ShopGrid(
                    items = themes,
                    progress = progress,
                    isPro = isPro,
                    onPurchase = onPurchase,
                    onEquip = onEquip
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ShopGrid(
    items: List<ShopItem>,
    progress: ProgressState,
    isPro: Boolean,
    onPurchase: (ShopItem) -> Unit,
    onEquip: (ShopItemType, String?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { item ->
                    ShopItemCard(
                        item = item,
                        progress = progress,
                        isPro = isPro,
                        onPurchase = onPurchase,
                        onEquip = onEquip,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ShopItemCard(
    item: ShopItem,
    progress: ProgressState,
    isPro: Boolean,
    onPurchase: (ShopItem) -> Unit,
    onEquip: (ShopItemType, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSaluPalette.current
    val owned = if (item.proOnly) isPro else progress.inventory.contains(item.id)
    val equipped = when (item.type) {
        ShopItemType.FRAME -> progress.equippedFrame == item.id
        ShopItemType.THEME -> progress.equippedTheme == item.id
    }
    val locked = item.proOnly && !isPro
    val canAfford = progress.coins >= item.price

    val buttonLabel = when {
        equipped -> "Ablegen"
        owned -> "Anlegen"
        locked -> "Nur für Pro"
        !canAfford -> "Zu wenig 🪙"
        else -> "Kaufen · ${item.price} 🪙"
    }

    val cardBg = if (equipped) {
        Brush.linearGradient(listOf(Color(0xFFFFF8D0), Color(0xFFFFE870)))
    } else {
        Brush.linearGradient(listOf(palette.surface, palette.surface))
    }

    Column(
        modifier = modifier
            .alpha(if (locked) 0.55f else 1f)
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .then(
                if (equipped) Modifier.border(2.dp, palette.warning, RoundedCornerShape(18.dp))
                else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (item.type == ShopItemType.FRAME) {
            AvatarFrameBox(frameId = item.id, size = 48.dp) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.surfaceDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.preview, fontSize = 22.sp)
                }
            }
        } else {
            val swatchBrush = when (item.id) {
                "theme_forest" -> Brush.linearGradient(listOf(Color(0xFF2E8B3D), Color(0xFF58B968)))
                "theme_ocean" -> Brush.linearGradient(listOf(Color(0xFF1C7FB0), Color(0xFF4FA9D6)))
                else -> Brush.linearGradient(listOf(Color(0xFFFF7A45), Color(0xFFFFA377)))
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(swatchBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.preview, fontSize = 22.sp)
            }
        }

        Text(
            text = item.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.text,
            textAlign = TextAlign.Center
        )
        Text(
            text = item.description,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        val btnEnabled = equipped || owned || (!locked)
        val btnBg = when {
            equipped -> palette.success
            locked || (!owned && !canAfford) -> palette.surfaceDark
            else -> palette.primary
        }
        val btnFg = if (locked || (!owned && !canAfford)) palette.textMuted else White

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(btnBg)
                .clickable(enabled = btnEnabled) {
                    when {
                        equipped -> onEquip(item.type, null)
                        owned -> onEquip(item.type, item.id)
                        !locked -> onPurchase(item)
                    }
                }
                .padding(vertical = 9.dp)
                .testTag("shop_item_${item.id}"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = buttonLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = btnFg
            )
        }
    }
}
