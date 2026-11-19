package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.AppCatalog
import com.example.model.BlogArticle
import com.example.model.CategoryId
import com.example.ui.components.SaluButton
import com.example.ui.components.SaluButtonVariant
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.White

@Composable
fun ComingSoonScreen(
    categoryId: CategoryId,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }
    val palette = LocalSaluPalette.current
    val category = AppCatalog.getCategory(categoryId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(category.tintHex)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = category.icon, fontSize = 44.sp)
        }

        Text(
            text = category.label,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = palette.text
        )

        Row(
            modifier = Modifier.widthIn(max = 320.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "🦦", fontSize = 44.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp))
                    .background(palette.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Daran arbeite ich noch für dich – bald geht's los!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.text
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        SaluButton(
            text = "Zurück zum Lernpfad",
            variant = SaluButtonVariant.INFO,
            onClick = onBackHome,
            modifier = Modifier.widthIn(max = 340.dp),
            testTagName = "coming_soon_back_button"
        )
    }
}

@Composable
fun BlogScreen(
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val palette = LocalSaluPalette.current
    var expandedArticleId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBack)
                    .testTag("blog_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "←", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = palette.textMuted)
            }
            Column {
                Text(
                    text = "SaluLearn Blog",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.text
                )
                Text(
                    text = "Erste Hilfe Wissen · Tipps · Lernhilfen",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMuted
                )
            }
        }
        HorizontalDivider(thickness = 2.dp, color = palette.border)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            items(AppCatalog.blogArticles, key = { it.id }) { article ->
                val expanded = expandedArticleId == article.id
                BlogArticleCard(
                    article = article,
                    expanded = expanded,
                    onClick = {
                        expandedArticleId = if (expanded) null else article.id
                    }
                )
            }

            item {
                Text(
                    text = "© 2026 SaluLearn · Erste Hilfe lernen, wann immer du willst.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun BlogArticleCard(
    article: BlogArticle,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSaluPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 18.dp)
            .testTag("blog_card_${article.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(article.tagColorHex))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = article.tag.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = White
                )
            }
            Text(text = article.date, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textMuted)
            Text(text = "• ${article.readTime}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = palette.textMuted)
        }

        Text(
            text = article.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = palette.text,
            lineHeight = 22.sp
        )

        Text(
            text = article.summary,
            fontSize = 13.sp,
            color = palette.textMuted,
            lineHeight = 19.sp
        )

        AnimatedVisibility(visible = expanded) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surface)
                    .padding(14.dp)
            ) {
                Text(
                    text = article.body,
                    fontSize = 14.sp,
                    color = palette.text,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = if (expanded) "Weniger anzeigen ▲" else "Artikel lesen ›",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = palette.info
        )
    }
    HorizontalDivider(thickness = 2.dp, color = palette.border)
}
