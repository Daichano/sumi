package com.daichano.sumi

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** 写真の上に載せる小さな文字(「採用」など)。 */
@Composable
fun PhotoLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = Sumi.type.tag,
        color = Color.White,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(Sumi.colors.scrim)
            .padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

/**
 * 写真のタイル。[label] は左下の文字(「採用」など)。
 * [selecting] の間は右上に丸を出し、[selected] なら枠と丸を差し色にする。長押しで選択を始める。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PhotoTile(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    label: String? = null,
    selecting: Boolean = false,
    selected: Boolean = false,
    image: @Composable BoxScope.() -> Unit,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(Sumi.radius.xs)
    Box(
        modifier
            .clip(shape)
            .background(c.surface)
            .semantics {
                contentDescription = description
                if (selecting) stateDescription = if (selected) "選択中" else "選んでいません"
            }
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        image()
        if (label != null) PhotoLabel(label, Modifier.align(Alignment.BottomStart).padding(6.dp))
        if (selecting) {
            if (selected) Box(Modifier.matchParentSize().border(3.dp, c.accent, shape))
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (selected) c.accent else Color(0x730E0F11))
                    .then(if (selected) Modifier else Modifier.border(2.dp, Color.White, CircleShape)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Icon(SumiIcons.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * 今と提案の見比べ。下の「今 / 提案」を押すと、同じ位置のまま切り替わる。
 * 2 つは同じ大きさで描くこと。画面いっぱいに出すときは [shape] に RectangleShape を渡す。
 */
@Composable
fun CompareView(
    modifier: Modifier = Modifier,
    beforeLabel: String = "今",
    afterLabel: String = "提案",
    shape: Shape = RoundedCornerShape(Sumi.radius.md),
    before: @Composable BoxScope.() -> Unit,
    after: @Composable BoxScope.() -> Unit,
) {
    val c = Sumi.colors
    var showAfter by rememberSaveable { mutableStateOf(true) }
    val shown by animateFloatAsState(if (showAfter) 1f else 0f, tween(150), label = "compare")
    Box(modifier.clip(shape)) {
        Box(Modifier.fillMaxSize(), content = before)
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = shown }, content = after)
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Sumi.spacing.s4)
                .clip(CircleShape)
                .background(c.scrim)
                .padding(4.dp)
                .selectableGroup(),
        ) {
            listOf(false to beforeLabel, true to afterLabel).forEach { (value, label) ->
                val selected = showAfter == value
                Box(
                    Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.accent else Color.Transparent)
                        .selectable(selected = selected, role = Role.Tab, onClick = { showAfter = value })
                        .padding(horizontal = Sumi.spacing.s6),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = Sumi.type.label, color = if (selected) c.onAccent else c.textPrimary)
                }
            }
        }
    }
}

/**
 * 調整のスライダー。変えた項目だけ差し色の点が付く。名前を 2 回押すと [default] に戻る。
 * [default] の近くで吸い付き、軽く振動する。縦のスクロールは親に渡す。
 * [swatch] は名前の前の色見本。[track] を渡すと線をその色で塗る(色相など)。
 * [detent] を false にすると、印・目盛り・吸い付き・2 回押しをやめる(基準の値がないもの)。
 */
@Composable
fun SumiSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = -1f..1f,
    default: Float = 0f,
    format: (Float) -> String = { signed(it) },
    onValueChangeFinished: (() -> Unit)? = null,
    swatch: Color? = null,
    track: Brush? = null,
    detent: Boolean = true,
) {
    val c = Sumi.colors
    val view = LocalView.current
    val change by rememberUpdatedState(onValueChange)
    val current by rememberUpdatedState(value)
    val finished by rememberUpdatedState(onValueChangeFinished)
    var width by remember { mutableFloatStateOf(1f) }
    val span = range.endInclusive - range.start
    val changed = detent && kotlin.math.abs(value - default) > span * 0.001f
    fun at(x: Float) {
        var v = range.start + (x / width).coerceIn(0f, 1f) * span
        if (detent && kotlin.math.abs(v - default) < span * 0.02f) v = default
        if (detent && v == default && current != default) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        if (v != current) change(v)
    }
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .heightIn(min = 28.dp)
                    .weight(1f)
                    .pointerInput(default, detent) {
                        if (detent) detectTapGestures(onDoubleTap = { change(default); finished?.invoke() })
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
            ) {
                if (changed) Dot(c.accent, size = 6.dp)
                if (swatch != null) Dot(swatch, size = 12.dp)
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                    color = if (changed || !detent) c.textPrimary else c.textSecondary,
                )
            }
            Text(format(value), style = Sumi.type.numeric, color = if (changed) c.textPrimary else c.textSecondary)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
                .semantics {
                    contentDescription = label
                    stateDescription = format(value)
                    progressBarRangeInfo = ProgressBarRangeInfo(value, range)
                    setProgress { change(it.coerceIn(range.start, range.endInclusive)); finished?.invoke(); true }
                }
                .pointerInput(range, default, detent) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, _ -> ch.consume() }
                        if (start != null) {
                            at(start.position.x)
                            horizontalDrag(start.id) { ch -> at(ch.position.x); ch.consume() }
                            finished?.invoke()
                        }
                    }
                }
                .drawBehind {
                    val y = size.height / 2
                    val r = 8.dp.toPx()
                    val dx = size.width * ((default - range.start) / span)
                    val vx = (size.width * ((value - range.start) / span)).coerceIn(r, size.width - r)
                    if (track != null) {
                        drawLine(track, Offset(0f, y), Offset(size.width, y), strokeWidth = 4.dp.toPx())
                    } else {
                        drawLine(c.surfaceOverlay, Offset(0f, y), Offset(size.width, y), strokeWidth = 3.dp.toPx())
                    }
                    if (detent) drawLine(c.textTertiary, Offset(dx, y - 5.dp.toPx()), Offset(dx, y + 5.dp.toPx()), strokeWidth = 1.dp.toPx())
                    if (changed) drawLine(c.accent, Offset(dx, y), Offset(vx, y), strokeWidth = 3.dp.toPx())
                    drawCircle(c.textPrimary, r, Offset(vx, y))
                },
        )
    }
}

/** +0.30 / 0 / −0.24 の形。 */
fun signed(v: Float): String {
    val n = (v * 100).roundToInt()
    if (n == 0) return "0"
    val a = kotlin.math.abs(n)
    return (if (n > 0) "+" else "−") + "${a / 100}." + (a % 100).toString().padStart(2, '0')
}
