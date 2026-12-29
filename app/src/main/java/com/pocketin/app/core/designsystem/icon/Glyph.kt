package com.pocketin.app.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource

@Composable internal fun Glyph(id: Int, description: String? = null) =
    Icon(painterResource(id), description, Modifier.size(20.dp))
