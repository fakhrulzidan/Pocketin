package com.pocketin.app.feature.settings

import androidx.compose.foundation.selection.selectable
import com.pocketin.app.core.domain.model.Theme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketin.app.R
import com.pocketin.app.core.designsystem.icon.Glyph

@Composable
internal fun SettingsScreen(
    theme: Theme,
    onSelectTheme: (Theme) -> Unit,
    saveError: Boolean,
    onBack: () -> Unit,
    onOpenCategories: () -> Unit = {}
) {
    val themeOptions = listOf(Theme.SYSTEM to "Sesuai sistem", Theme.LIGHT to "Terang", Theme.DARK to "Gelap")

    val contentColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = contentColor.copy(alpha = 0.7f)
    val cardBg = MaterialTheme.colorScheme.surface
    val cardBorder = contentColor.copy(alpha = 0.08f)
    val dividerColor = contentColor.copy(alpha = 0.12f)
    val activeAccent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header: Tombol Back bulat + Judul Pengaturan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(role = Role.Button, onClick = onBack),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_left)
                        }
                    }
                }

                Text(
                    text = "Pengaturan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }

        // Card 1: Tampilan
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Tampilan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                themeOptions.forEachIndexed { index, (value, label) ->
                    val selected = theme == value
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton
                            ) { onSelectTheme(value) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = activeAccent,
                                unselectedColor = contentColor.copy(alpha = 0.5f)
                            )
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = contentColor
                        )
                    }
                    if (index < themeOptions.lastIndex) {
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)
                    }
                }
            }
        }

        if (saveError) Text("Tema belum tersimpan. Pilih kembali untuk mencoba lagi.", color = MaterialTheme.colorScheme.error)

        // Card 2: Pencatatan (Kategori)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = cardBg,
            border = BorderStroke(1.dp, cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "Pencatatan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                HorizontalDivider(thickness = 1.dp, color = dividerColor)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onOpenCategories)
                        .padding(top = 14.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Kategori",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                        Text(
                            text = "Kelola pilihan pemasukan dan pengeluaran",
                            fontSize = 13.sp,
                            color = mutedColor
                        )
                    }
                    CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = 0.85f)) {
                        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.saku_chevron_right)
                        }
                    }
                }
            }
        }
    }
}
