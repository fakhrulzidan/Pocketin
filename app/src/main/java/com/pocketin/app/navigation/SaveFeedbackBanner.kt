package com.pocketin.app.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.theme.SakuColors
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.core.ui.state.resolve
import kotlinx.coroutines.delay

@Composable
internal fun SaveFeedbackBanner(
    message: UiText?,
    entryId: Long?,
    dark: Boolean,
    onOpenEntry: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember(message, entryId) { mutableStateOf(message != null) }
    LaunchedEffect(message, entryId) {
        if (message != null) {
            delay(3_000)
            visible = false
        }
    }
    if (visible && message != null) {
        val text = message.resolve()
        Surface(
            modifier = modifier
                .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = if (dark) SakuColors.ToastDarkSurface else SakuColors.Primary,
            contentColor = Color.White,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 8.dp,
                    top = 6.dp,
                    bottom = 6.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                entryId?.let { id ->
                    TextButton(
                        onClick = {
                            visible = false
                            onOpenEntry(id)
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.view_detail),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dark) SakuColors.WalletPaper else SakuColors.CatatFill
                        )
                    }
                }
            }
        }
    }
}
