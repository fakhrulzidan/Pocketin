package com.pocketin.app.core.ui.state

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiText {
    data class Resource(@StringRes val id: Int, val argument: String? = null) : UiText
    data class Literal(val value: String) : UiText
}

@Composable
internal fun UiText.resolve(): String = when (this) {
    is UiText.Resource -> if (argument == null) stringResource(id) else stringResource(id, argument)
    is UiText.Literal -> value
}
