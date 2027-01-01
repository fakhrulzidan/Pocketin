package com.pocketin.app.core.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.component.BottomSheetBase
import com.pocketin.app.core.designsystem.component.DiscardConfirmation
import com.pocketin.app.core.designsystem.icon.Glyph
import com.pocketin.app.core.ui.state.UiText
import com.pocketin.app.core.ui.state.resolve

internal data class SheetStatus(
    val dirty: Boolean,
    val busy: Boolean,
    val uncertain: Boolean,
    val error: UiText?,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeatureSheet(
    title: String,
    status: SheetStatus,
    onClose: () -> Unit,
    highlight: Boolean = false,
    onCancelPrompt: (() -> Unit)? = null,
    prompt: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    var discard by remember { mutableStateOf(false) }
    val currentStatus by rememberUpdatedState(status)
    val cancelPrompt by rememberUpdatedState(onCancelPrompt)
    fun keepEditing() {
        discard = false
        cancelPrompt?.invoke()
    }
    fun requestClose() {
        when {
            currentStatus.busy || currentStatus.uncertain || discard -> Unit
            cancelPrompt != null -> keepEditing()
            currentStatus.dirty -> discard = true
            else -> onClose()
        }
    }
    val sheet = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target ->
            when {
                target != SheetValue.Hidden -> true
                currentStatus.busy || currentStatus.uncertain || discard || cancelPrompt != null -> false
                currentStatus.dirty -> {
                    // Material also calls onDismissRequest after a denied Back dismissal.
                    discard = true
                    false
                }
                else -> true
            }
        },
    )
    val callout = highlight || discard || prompt != null
    val colors = MaterialTheme.colorScheme
    val ink = if (callout) colors.onBackground else colors.onSurface
    BottomSheetBase(
        onDismissRequest = ::requestClose,
        sheetState = sheet,
        containerColor = if (callout) colors.background else colors.surface,
        contentColor = ink,
    ) {
        when {
            discard -> DiscardConfirmation(title, onContinue = ::keepEditing, onDiscard = {
                discard = false
                onClose()
            })
            prompt != null -> prompt()
            else -> Column(
                Modifier.fillMaxWidth().navigationBarsPadding().imePadding()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ink)
                    IconButton(onClick = ::requestClose, enabled = !status.busy, modifier = Modifier.size(32.dp)) {
                        CompositionLocalProvider(LocalContentColor provides ink.copy(alpha = 0.85f)) {
                            Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) { Glyph(R.drawable.saku_x) }
                        }
                    }
                }
                content()
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
internal fun SheetSaveError(error: UiText?) {
    error?.let { Text(it.resolve(), color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
}

@Composable
internal fun SheetSaveButton(
    status: SheetStatus,
    onSave: () -> Unit,
    label: Int = R.string.save,
    enabled: Boolean = true,
    fullWidth: Boolean = false,
) {
    val focus = LocalFocusManager.current
    Spacer(Modifier.height(4.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Button(
            onClick = { focus.clearFocus(); onSave() },
            enabled = !status.busy && (status.uncertain || enabled),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 14.dp),
            modifier = Modifier.heightIn(min = 48.dp).then(if (fullWidth) Modifier.fillMaxWidth() else Modifier),
        ) {
            Text(stringResource(when {
                status.busy -> R.string.saving
                status.uncertain -> R.string.check_save
                else -> label
            }), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun rememberAmountReveal(hidden: Boolean): MutableState<Boolean> {
    val reveal = remember(hidden) { mutableStateOf(!hidden) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val focus = LocalFocusManager.current
    DisposableEffect(lifecycle, hidden, focus) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                reveal.value = !hidden
                focus.clearFocus()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    return reveal
}
