package com.pocketin.app.core.designsystem.icon

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
internal fun CloseCrossIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val strokeWidth = size.width * 0.12f
        val pad = size.width * 0.1f
        drawLine(
            color = color,
            start = Offset(pad, pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width - pad, pad),
            end = Offset(pad, size.height - pad),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
internal fun SwitcherChevronIcon(
    isLeft: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = if (isLeft) {
            Path().apply {
                moveTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.28f, h * 0.50f)
                lineTo(w * 0.68f, h * 0.86f)
            }
        } else {
            Path().apply {
                moveTo(w * 0.32f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.86f)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
internal fun PickerChevron(isLeft: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = if (isLeft) {
            Path().apply {
                moveTo(w * 0.68f, h * 0.14f)
                lineTo(w * 0.28f, h * 0.50f)
                lineTo(w * 0.68f, h * 0.86f)
            }
        } else {
            Path().apply {
                moveTo(w * 0.32f, h * 0.14f)
                lineTo(w * 0.72f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.86f)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
internal fun CheckMarkIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.52f)
            lineTo(w * 0.40f, h * 0.76f)
            lineTo(w * 0.84f, h * 0.24f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
