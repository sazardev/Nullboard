package dev.nullboard.keyboard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Hand-drawn icon set: flat, stroke-based and geometric, matching the Nothing
 * minimal language without pulling in an icon dependency or emoji glyphs.
 */
enum class NbIcon {
    Pencil,
    History,
    Sparkle,
    Smiley,
    Mic,
    Backspace,
    Enter,
    Shift,
    CapsLock,
    Trash,
    Clipboard,
    Close,
    Undo,
    ChevronRight,
    Check,
}

@Composable
fun NbIconView(
    icon: NbIcon,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    strokeWidth: Dp = 1.6.dp,
    contentDescription: String? = null,
) {
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    Canvas(modifier = modifier.size(size).then(semanticsModifier)) {
        drawIcon(icon, tint, strokeWidth.toPx())
    }
}

private fun DrawScope.drawIcon(icon: NbIcon, color: Color, stroke: Float) {
    val w = size.width
    val h = size.height

    fun o(x: Float, y: Float) = Offset(x * w, y * h)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
        drawLine(color, o(x1, y1), o(x2, y2), stroke, StrokeCap.Round)
    }

    fun outline(path: Path) {
        drawPath(path, color, style = Stroke(stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))
    }

    when (icon) {
        NbIcon.Pencil -> {
            val body = Path().apply {
                moveTo(0.30f * w, 0.66f * h)
                lineTo(0.62f * w, 0.34f * h)
                lineTo(0.76f * w, 0.48f * h)
                lineTo(0.44f * w, 0.80f * h)
                close()
            }
            outline(body)
            val tip = Path().apply {
                moveTo(0.30f * w, 0.66f * h)
                lineTo(0.44f * w, 0.80f * h)
                lineTo(0.20f * w, 0.88f * h)
                close()
            }
            outline(tip)
        }

        NbIcon.History -> {
            drawCircle(color, radius = 0.36f * w, style = Stroke(stroke))
            line(0.5f, 0.5f, 0.5f, 0.28f)
            line(0.5f, 0.5f, 0.67f, 0.58f)
        }

        NbIcon.Sparkle -> {
            val star = Path().apply {
                moveTo(0.5f * w, 0.06f * h)
                lineTo(0.6f * w, 0.4f * h)
                lineTo(0.94f * w, 0.5f * h)
                lineTo(0.6f * w, 0.6f * h)
                lineTo(0.5f * w, 0.94f * h)
                lineTo(0.4f * w, 0.6f * h)
                lineTo(0.06f * w, 0.5f * h)
                lineTo(0.4f * w, 0.4f * h)
                close()
            }
            drawPath(star, color)
        }

        NbIcon.Smiley -> {
            drawCircle(color, radius = 0.4f * w, style = Stroke(stroke))
            drawCircle(color, radius = 0.035f * w, center = o(0.36f, 0.4f))
            drawCircle(color, radius = 0.035f * w, center = o(0.64f, 0.4f))
            drawArc(
                color = color,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = o(0.3f, 0.42f),
                size = Size(0.4f * w, 0.34f * h),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }

        NbIcon.Mic -> {
            drawRoundRect(
                color = color,
                topLeft = o(0.38f, 0.1f),
                size = Size(0.24f * w, 0.42f * h),
                cornerRadius = CornerRadius(0.12f * w),
                style = Stroke(stroke),
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = o(0.26f, 0.26f),
                size = Size(0.48f * w, 0.38f * h),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            line(0.5f, 0.64f, 0.5f, 0.82f)
            line(0.36f, 0.84f, 0.64f, 0.84f)
        }

        NbIcon.Backspace -> {
            val body = Path().apply {
                moveTo(0.36f * w, 0.22f * h)
                lineTo(0.88f * w, 0.22f * h)
                lineTo(0.88f * w, 0.78f * h)
                lineTo(0.36f * w, 0.78f * h)
                lineTo(0.1f * w, 0.5f * h)
                close()
            }
            outline(body)
            line(0.48f, 0.38f, 0.7f, 0.62f)
            line(0.7f, 0.38f, 0.48f, 0.62f)
        }

        NbIcon.Enter -> {
            line(0.74f, 0.2f, 0.74f, 0.52f)
            line(0.74f, 0.52f, 0.28f, 0.52f)
            line(0.28f, 0.52f, 0.42f, 0.38f)
            line(0.28f, 0.52f, 0.42f, 0.66f)
        }

        NbIcon.Shift, NbIcon.CapsLock -> {
            val arrow = Path().apply {
                moveTo(0.5f * w, 0.16f * h)
                lineTo(0.84f * w, 0.48f * h)
                lineTo(0.64f * w, 0.48f * h)
                lineTo(0.64f * w, 0.78f * h)
                lineTo(0.36f * w, 0.78f * h)
                lineTo(0.36f * w, 0.48f * h)
                lineTo(0.16f * w, 0.48f * h)
                close()
            }
            if (icon == NbIcon.CapsLock) {
                drawPath(arrow, color)
                line(0.3f, 0.88f, 0.7f, 0.88f)
            } else {
                outline(arrow)
            }
        }

        NbIcon.Trash -> {
            line(0.2f, 0.28f, 0.8f, 0.28f)
            line(0.38f, 0.28f, 0.4f, 0.16f)
            line(0.62f, 0.28f, 0.6f, 0.16f)
            line(0.4f, 0.16f, 0.6f, 0.16f)
            line(0.28f, 0.28f, 0.34f, 0.86f)
            line(0.72f, 0.28f, 0.66f, 0.86f)
            line(0.34f, 0.86f, 0.66f, 0.86f)
            line(0.44f, 0.4f, 0.45f, 0.72f)
            line(0.56f, 0.4f, 0.55f, 0.72f)
        }

        NbIcon.Clipboard -> {
            drawRoundRect(
                color = color,
                topLeft = o(0.26f, 0.18f),
                size = Size(0.48f * w, 0.7f * h),
                cornerRadius = CornerRadius(0.07f * w),
                style = Stroke(stroke),
            )
            drawRoundRect(
                color = color,
                topLeft = o(0.4f, 0.1f),
                size = Size(0.2f * w, 0.16f * h),
                cornerRadius = CornerRadius(0.04f * w),
                style = Stroke(stroke),
            )
            line(0.38f, 0.42f, 0.62f, 0.42f)
            line(0.38f, 0.56f, 0.62f, 0.56f)
        }

        NbIcon.Close -> {
            line(0.26f, 0.26f, 0.74f, 0.74f)
            line(0.74f, 0.26f, 0.26f, 0.74f)
        }

        NbIcon.Undo -> {
            val curve = Path().apply {
                moveTo(0.74f * w, 0.72f * h)
                cubicTo(
                    0.8f * w, 0.44f * h,
                    0.62f * w, 0.3f * h,
                    0.32f * w, 0.3f * h,
                )
            }
            drawPath(
                curve,
                color,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            line(0.32f, 0.3f, 0.44f, 0.18f)
            line(0.32f, 0.3f, 0.44f, 0.42f)
        }

        NbIcon.ChevronRight -> {
            line(0.4f, 0.26f, 0.62f, 0.5f)
            line(0.62f, 0.5f, 0.4f, 0.74f)
        }

        NbIcon.Check -> {
            line(0.22f, 0.52f, 0.42f, 0.72f)
            line(0.42f, 0.72f, 0.8f, 0.3f)
        }
    }
}
