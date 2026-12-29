package com.pocketin.app.core.designsystem.component

import androidx.compose.ui.res.stringResource

import com.pocketin.app.core.designsystem.icon.Glyph
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.ui.Alignment
import com.pocketin.app.R

private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"))

@Composable
internal fun Period(label: String, month: YearMonth, set: (YearMonth) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), fontWeight = FontWeight.Bold)
        IconButton(onClick = { set(month.minusMonths(1)) }) {
            Glyph(
                R.drawable.saku_chevron_left,
                stringResource(R.string.prev_month)
            )
        }
        Text(month.format(monthFormat))
        IconButton(
            onClick = { set(month.plusMonths(1)) },
            enabled = month < YearMonth.now()
        ) { Glyph(R.drawable.saku_chevron_right, stringResource(R.string.next_month)) }
    }
}
