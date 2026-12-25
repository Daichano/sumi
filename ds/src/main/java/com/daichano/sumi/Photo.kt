package com.daichano.sumi

import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val Scrim = Color(0xB816171A)

/** 写真の上に載せる小さな文字(「今」「提案」「採用」)。 */
@Composable
fun PhotoLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = Sumi.type.tag,
        color = Color.White,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(Sumi.radius.xs))
            .background(Scrim)
            .padding(horizontal = 6.dp, vertical = 1.dp),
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
                    .background(if (selected) c.accent else Color(0x7316171A))
                    .then(if (selected) Modifier else Modifier.border(2.dp, Color.White, CircleShape)),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Icon(SumiIcons.Check, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/**
 * 今と提案の見比べ。真ん中の線を左右に動かすと、左に [before]、右に [after] が見える。
 * 2 つは同じ大きさで描くこと。
 */
@Composable
fun CompareView(
    modifier: Modifier = Modifier,
    beforeLabel: String = "今",
    afterLabel: String = "提案",
    before: @Composable BoxScope.() -> Unit,
    after: @Composable BoxScope.() -> Unit,
) {
    var split by remember { mutableFloatStateOf(0.5f) }
    var width by remember { mutableFloatStateOf(1f) }
    Box(
        modifier
            .clip(RoundedCornerShape(Sumi.radius.md))
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .semantics {
                contentDescription = "${beforeLabel}と${afterLabel}の見比べ"
                progressBarRangeInfo = ProgressBarRangeInfo(split, 0f..1f)
                setProgress { split = it.coerceIn(0f, 1f); true }
            }
            .pointerInput(Unit) {
                // 横に動かしたときだけ受け取り、縦のスクロールは親に渡す
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    if (start != null) {
                        split = (start.position.x / width).coerceIn(0f, 1f)
                        horizontalDrag(start.id) { change ->
                            split = (change.position.x / width).coerceIn(0f, 1f)
                            change.consume()
                        }
                    }
                }
            },
    ) {
        Box(Modifier.fillMaxSize(), content = after)
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent { clipRect(right = size.width * split) { this@drawWithContent.drawContent() } },
            content = before,
        )
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val x = size.width * split
                    drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5.dp.toPx())
                },
        )
        Row(
            Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((width * split - 22.dp.toPx()).roundToInt(), 0) }
                .size(44.dp)
                .clip(CircleShape)
                .background(Scrim)
                .border(1.5.dp, Color.White, CircleShape),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(SumiIcons.Back, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Icon(SumiIcons.Forward, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
        PhotoLabel(beforeLabel, Modifier.align(Alignment.TopStart).padding(Sumi.spacing.s2))
        PhotoLabel(afterLabel, Modifier.align(Alignment.TopEnd).padding(Sumi.spacing.s2))
    }
}

/**
 * 調整のスライダー。変えた項目だけ差し色の点が付く。名前を 2 回押すと [default] に戻る。
 * [default] の近くで吸い付き、軽く振動する。縦のスクロールは親に渡す。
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
) {
    val c = Sumi.colors
    val view = LocalView.current
    val change by rememberUpdatedState(onValueChange)
    val current by rememberUpdatedState(value)
    var width by remember { mutableFloatStateOf(1f) }
    val span = range.endInclusive - range.start
    val changed = kotlin.math.abs(value - default) > span * 0.001f
    fun at(x: Float) {
        var v = range.start + (x / width).coerceIn(0f, 1f) * span
        if (kotlin.math.abs(v - default) < span * 0.02f) v = default
        if (v == default && current != default) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        if (v != current) change(v)
    }
    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .heightIn(min = 28.dp)
                    .weight(1f)
                    .pointerInput(default) { detectTapGestures(onDoubleTap = { change(default) }) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
            ) {
                Dot(if (changed) c.accent else Color.Transparent, size = 6.dp)
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                    color = if (changed) c.textPrimary else c.textSecondary,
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
                    setProgress { change(it.coerceIn(range.start, range.endInclusive)); true }
                }
                .pointerInput(range, default) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, _ -> ch.consume() }
                        if (start != null) {
                            at(start.position.x)
                            horizontalDrag(start.id) { ch -> at(ch.position.x); ch.consume() }
                        }
                    }
                }
                .drawBehind {
                    val y = size.height / 2
                    val r = 8.dp.toPx()
                    val dx = size.width * ((default - range.start) / span)
                    val vx = (size.width * ((value - range.start) / span)).coerceIn(r, size.width - r)
                    drawLine(c.outline, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
                    drawLine(c.textTertiary, Offset(dx, y - 5.dp.toPx()), Offset(dx, y + 5.dp.toPx()), strokeWidth = 1.dp.toPx())
                    if (changed) drawLine(c.accent, Offset(dx, y), Offset(vx, y), strokeWidth = 2.dp.toPx())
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
