package com.daichano.sumi

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Things 3 風の丸チェック。押すと縮んで戻り、琥珀で塗られてチェックが弾む(約 0.4 秒)。
 * 完了にしたときだけ軽く振動する。タップ領域は 44dp。
 */
@Composable
fun TaskCheck(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "完了にする",
    enabled: Boolean = true,
) {
    val c = Sumi.colors
    val view = LocalView.current
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 0.86f else 1f, tween(120), label = "press")
    val ring by animateColorAsState(if (checked) c.accent else c.textSecondary, tween(180), label = "ring")
    val fill by animateColorAsState(if (checked) c.accent else Color.Transparent, tween(180), label = "fill")
    val pop = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(checked) }

    LaunchedEffect(checked) {
        if (checked && !previous && !reduceMotion) {
            pop.snapTo(0.4f)
            pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 600f))
        }
        previous = checked
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interaction,
                indication = null,
            ) { next ->
                if (next) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                onCheckedChange(next)
            }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = press
                    scaleY = press
                    alpha = if (enabled) 1f else SumiOpacity.disabled
                },
        ) {
            val u = size.minDimension / 24f
            val thin = 1.6.dp.toPx()
            drawCircle(fill, radius = 10f * u)
            drawCircle(ring, radius = 10f * u, style = Stroke(thin))
            val mark = Path().apply {
                moveTo(7.5f * u, 12.2f * u)
                lineTo(10.5f * u, 15.2f * u)
                lineTo(16.5f * u, 8.8f * u)
            }
            if (checked) {
                scale(pop.value, pivot = center) {
                    drawPath(
                        mark,
                        c.onAccent,
                        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            } else {
                drawPath(
                    mark,
                    c.textSecondary.copy(alpha = 0.4f),
                    style = Stroke(thin, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}
