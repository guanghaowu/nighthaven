package com.nighthaven.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nighthaven.app.data.NightHavenRepository
import com.nighthaven.app.domain.engine.MicroCardLibrary
import com.nighthaven.app.domain.model.CardCategory
import com.nighthaven.app.domain.model.EmotionTag
import com.nighthaven.app.ui.theme.NightPalette

@Composable
fun CardsScreen(
    readCardIds: Set<String>,
    highlightedEmotion: EmotionTag?
) {
    var selectedCategory by remember { mutableStateOf<CardCategory?>(null) }
    var expandedCardId by remember(highlightedEmotion) {
        mutableStateOf(
            if (highlightedEmotion != null) {
                MicroCardLibrary.recommendForEmotion(highlightedEmotion, readCardIds).id
            } else null
        )
    }

    val cards = remember(selectedCategory) {
        MicroCardLibrary.filterByCategory(selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightPalette.ObsidianBg)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "暗光微卡片 · ${readCardIds.size}/${MicroCardLibrary.allCards.size} 已读",
            color = NightPalette.WarmLinen,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "零说教、纯科学，专门在深夜替代擦边直播的 2 分钟认知营养。",
            color = NightPalette.MutedAsh,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipItem("全部", selectedCategory == null) { selectedCategory = null }
            CardCategory.entries.forEach { cat ->
                FilterChipItem(cat.label, selectedCategory == cat) { selectedCategory = cat }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(cards, key = { it.id }) { card ->
                val expanded = expandedCardId == card.id
                val isRead = card.id in readCardIds
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NightPalette.DeepSurface)
                        .border(
                            1.dp,
                            if (expanded) NightPalette.CandleAmber.copy(alpha = 0.7f)
                            else NightPalette.SubtleBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            expandedCardId = if (expanded) null else card.id
                            if (!expanded) NightHavenRepository.markCardRead(card.id)
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = card.category.label,
                            color = NightPalette.CandleAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (isRead) {
                            Text(
                                text = "已读 ✓",
                                color = NightPalette.CalmSage,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = card.title,
                        color = NightPalette.WarmLinen,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = card.summary,
                        color = NightPalette.MutedAsh,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    if (expanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = card.body,
                            color = NightPalette.WarmLinen.copy(alpha = 0.92f),
                            fontSize = 13.sp,
                            lineHeight = 21.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NightPalette.CalmSage.copy(alpha = 0.14f))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "此刻微行动：${card.microAction}",
                                color = NightPalette.CalmSage,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) NightPalette.CandleAmber.copy(alpha = 0.22f)
                else NightPalette.DeepSurface
            )
            .border(
                1.dp,
                if (selected) NightPalette.CandleAmber else NightPalette.SubtleBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) NightPalette.CandleAmber else NightPalette.WarmLinen,
            fontSize = 12.sp
        )
    }
}
