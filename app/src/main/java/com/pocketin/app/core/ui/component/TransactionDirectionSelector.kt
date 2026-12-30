package com.pocketin.app.core.ui.component

import com.pocketin.app.core.designsystem.component.FormFieldLabel

import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.domain.model.Direction
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.format.label

@Composable
internal fun TransactionDirectionSelector(
    selectedDirection: Direction,
    label: String = stringResource(R.string.entry_type),
    enabled: Boolean = true,
    onSelect: (Direction) -> Unit,
) {
    val contentColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val unselectedBg = contentColor.copy(alpha = 0.06f)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FormFieldLabel(label)
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(Direction.EXPENSE, Direction.INCOME).forEach { direction ->
                val selected = direction == selectedDirection
                val bgColor = if (selected) primaryColor else unselectedBg
                val fgColor = if (selected) onPrimaryColor else contentColor
                val iconRes = if (direction == Direction.EXPENSE) {
                    R.drawable.saku_arrow_down_right
                } else {
                    R.drawable.saku_arrow_up_right
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) {
                            if (direction != selectedDirection) {
                                onSelect(direction)
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    contentColor = fgColor
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CompositionLocalProvider(LocalContentColor provides fgColor) {
                            Box(
                                modifier = Modifier.size(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Glyph(iconRes)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = direction.label(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = fgColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
