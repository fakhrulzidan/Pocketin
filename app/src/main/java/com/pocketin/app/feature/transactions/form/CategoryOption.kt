package com.pocketin.app.feature.transactions.form

import com.pocketin.app.core.designsystem.icon.CheckMarkIcon

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.core.ui.format.categoryIconResource
import com.pocketin.app.core.domain.model.Category
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun CategoryOption(category: Category, isSelected: Boolean, contentColor: Color) {
    val palette = listOf(
        SakuColors.CategoryPeach, // peach
        SakuColors.CategoryBlue, // biru muda
        SakuColors.WalletBadge, // pink muda
        SakuColors.CategoryLavender  // lavender muda
    )
    val badgeBg = palette[Math.floorMod(category.name.hashCode(), palette.size)]

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(badgeBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides SakuColors.WalletInk) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    Glyph(categoryIconResource(category.icon))
                }
            }
        }
        Text(
            text = category.name,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isSelected) {
            CheckMarkIcon(
                color = contentColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
