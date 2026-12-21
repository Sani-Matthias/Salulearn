package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProgressState
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.SyneFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoHeartsSheet(
    countdownSeconds: Int?,
    coins: Int,
    onBuyRefill: () -> Unit,
    onGetPro: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val price = ProgressState.HEART_REFILL_PRICE
    val canAfford = coins >= price

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "💔", fontSize = 44.sp)
            Text(
                text = "Leider keine Herzen mehr",
                fontFamily = SyneFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.text,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Nächstes Herz in",
                fontFamily = DmSansFontFamily,
                fontSize = 15.sp,
                color = palette.textMuted,
                textAlign = TextAlign.Center
            )
            Text(
                text = formatCountdown(countdownSeconds),
                fontFamily = SyneFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = palette.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            SaluButton(
                text = "⭐ SaluLearn Pro – unendlich Herzen",
                variant = SaluButtonVariant.INFO,
                onClick = onGetPro,
                testTagName = "no_hearts_pro"
            )
            SaluButton(
                text = "❤️ Herzen auffüllen – $price 🪙",
                variant = SaluButtonVariant.SUCCESS,
                enabled = canAfford,
                onClick = onBuyRefill,
                testTagName = "no_hearts_buy"
            )
            Text(
                text = if (canAfford) "Du hast $coins 🪙" else "Du hast $coins 🪙 – dir fehlen ${price - coins} 🪙",
                fontFamily = DmSansFontFamily,
                fontSize = 13.sp,
                color = palette.textMuted,
                textAlign = TextAlign.Center
            )
            SaluButton(
                text = "Warten",
                variant = SaluButtonVariant.GRAY,
                onClick = onDismiss,
                testTagName = "no_hearts_dismiss"
            )
        }
    }
}

private fun formatCountdown(seconds: Int?): String {
    if (seconds == null) return "--:--"
    val m = seconds / 60
    val s = seconds % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
