package com.pocketin.app.feature.transactions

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
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Category
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun CategoryOption(category: Category, isSelected: Boolean, contentColor: Color) {
    val palette = listOf(
        Color(0xFFF6BE9A), // peach
        Color(0xFFD6E2FF), // biru muda
        Color(0xFFF6C7D4), // pink muda
        Color(0xFFE2D9F9)  // lavender muda
    )
    val badgeBg = palette[kotlin.math.abs(category.name.hashCode()) % palette.size]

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
            CompositionLocalProvider(LocalContentColor provides Color(0xFF2E2844)) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                    Glyph(R.drawable.saku_tag)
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
