package com.pocketin.app.navigation

import com.pocketin.app.core.designsystem.theme.SakuColors

import androidx.compose.ui.res.stringResource

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph

internal val tabs = mapOf(
    "Beranda" to R.drawable.saku_house,
    "Rekening" to R.drawable.saku_wallet,
    "Riwayat" to R.drawable.saku_history
)

@Composable
internal fun BottomNavBar(
    selectedTab: String,
    dark: Boolean,
    onSelectTab: (String) -> Unit,
    onCatatClick: () -> Unit
) {
    val pillHeight = 64.dp
    val bubbleOverhang = 20.dp
    val totalHeight = pillHeight + bubbleOverhang

    val pillColor = if (dark) MaterialTheme.colorScheme.surface else SakuColors.NavSurface
    val ringColor = if (dark) MaterialTheme.colorScheme.surface else Color.White
    val activeColor = MaterialTheme.colorScheme.primary
    val activeIconColor = MaterialTheme.colorScheme.onPrimary
    val inactiveContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
    val catatBgColor = if (dark) SakuColors.CatatDarkFill else SakuColors.CatatFill
    val catatContentColor = if (dark) SakuColors.DarkBackground else SakuColors.Primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(totalHeight)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(pillHeight)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.06f),
                        spotColor = Color.Black.copy(alpha = 0.10f)
                    )
                    .background(pillColor, CircleShape)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp)
                    .selectableGroup(),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEach { (label, icon) ->
                    val selected = selectedTab == label
                    FloatingNavTabItem(
                        label = label,
                        icon = icon,
                        selected = selected,
                        activeColor = activeColor,
                        activeIconColor = activeIconColor,
                        ringColor = ringColor,
                        inactiveContentColor = inactiveContentColor,
                        onClick = { onSelectTab(label) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tab-$label")
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(pillHeight)
                .shadow(
                    elevation = 8.dp,
                    ambientColor = Color.Black.copy(alpha = 0.06f),
                    spotColor = Color.Black.copy(alpha = 0.10f)
                )
                .clip(
                    RoundedCornerShape(
                        topStart = 60.dp,
                        topEnd = 85.dp,
                        bottomEnd = 85.dp,
                        bottomStart = 85.dp
                    )
                )
                .background(catatBgColor)
                .clickable(role = Role.Button, onClick = onCatatClick),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides catatContentColor) {
                    Glyph(R.drawable.saku_plus)
                }
                Text(
                    text = stringResource(R.string.record),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = catatContentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun FloatingNavTabItem(
    label: String,
    icon: Int,
    selected: Boolean,
    activeColor: Color,
    activeIconColor: Color,
    ringColor: Color,
    inactiveContentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconOffsetY by animateDpAsState(
        targetValue = if (selected) (-30).dp else (-14).dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tabIconOffset"
    )
    val bubbleScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.55f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tabBubbleScale"
    )
    val bubbleAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        label = "tabBubbleAlpha"
    )
    val bubbleElevation by animateDpAsState(
        targetValue = if (selected) 8.dp else 0.dp,
        label = "tabBubbleElevation"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) activeIconColor else inactiveContentColor,
        label = "tabIconColor"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) activeColor else inactiveContentColor,
        label = "tabLabelColor"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = iconOffsetY)
                .size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .scale(bubbleScale)
                    .alpha(bubbleAlpha)
                    .shadow(
                        elevation = bubbleElevation,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.18f)
                    )
                    .background(ringColor, CircleShape)
                    .padding(3.dp)
                    .background(activeColor, CircleShape)
            )
            CompositionLocalProvider(LocalContentColor provides iconColor) {
                Glyph(icon)
            }
        }

        Text(
            text = destinationLabel(label),
            modifier = Modifier.padding(bottom = 10.dp),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            softWrap = false
        )
    }
}
