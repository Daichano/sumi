package com.daichano.sumi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** 結果の種類。Done は自動で消してよい。Failed と Waiting は消さずに残す。 */
enum class SumiResult { Done, Failed, Waiting }

/** 結果の帯。何が起きたか([title])、次の一手([detail])、操作([action])。 */
@Composable
fun ResultBar(
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    result: SumiResult = SumiResult.Done,
    action: BarAction? = null,
) {
    val c = Sumi.colors
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Sumi.radius.md))
            .background(c.surface)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = Sumi.spacing.s4, end = Sumi.spacing.s2, top = Sumi.spacing.s1, bottom = Sumi.spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (result == SumiResult.Done) {
            Icon(SumiIcons.Check, contentDescription = null, tint = c.accent, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                title,
                style = Sumi.type.list.copy(fontWeight = FontWeight.Bold),
                color = if (result == SumiResult.Failed) c.danger else c.textPrimary,
            )
            if (detail != null) Text(detail, style = Sumi.type.caption, color = c.textSecondary)
        }
        if (action != null) {
            SumiButton(action.label, action.onClick, variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium)
        }
    }
}

/**
 * 「元に戻す」の帯。4 秒たつと [onTimeout] を呼ぶ(呼ぶ側で消す)。
 * 元に戻せる操作は、確認を出さずにすぐ行い、これを出す。
 */
@Composable
fun UndoBar(
    message: String,
    onUndo: () -> Unit,
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier,
    timeoutMillis: Long = 4000,
) {
    val c = Sumi.colors
    val timeout by rememberUpdatedState(onTimeout)
    LaunchedEffect(message) {
        delay(timeoutMillis)
        timeout()
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Sumi.radius.md))
            .background(c.surfaceOverlay)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = Sumi.spacing.s4, end = Sumi.spacing.s2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, style = Sumi.type.list, color = c.textPrimary, modifier = Modifier.weight(1f))
        SumiButton("元に戻す", onUndo, variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium)
    }
}

/** 進み具合。[progress] は 0〜1。数と残り時間は [detail] に書く。[onStop] を渡すと「止める」が出る。 */
@Composable
fun ProgressCard(
    title: String,
    detail: String,
    progress: Float,
    modifier: Modifier = Modifier,
    onStop: (() -> Unit)? = null,
) {
    val c = Sumi.colors
    val p = progress.coerceIn(0f, 1f)
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Sumi.radius.md))
            .background(c.surface)
            .padding(start = Sumi.spacing.s4, end = Sumi.spacing.s4, top = 10.dp, bottom = Sumi.spacing.s4),
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = Sumi.type.list.copy(fontWeight = FontWeight.Bold), color = c.textPrimary)
                Text(detail, style = Sumi.type.caption, color = c.textSecondary)
            }
            if (onStop != null) {
                SumiButton("止める", onStop, variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.outline)
                .semantics {
                    contentDescription = title
                    progressBarRangeInfo = ProgressBarRangeInfo(p, 0f..1f)
                },
        ) {
            Box(Modifier.fillMaxWidth(p).fillMaxHeight().background(c.accent))
        }
    }
}

/** 選択中の上の帯。例: × 3枚を選択中 すべて選ぶ。 */
@Composable
fun SelectionBar(
    text: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = Sumi.spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SumiIconButton(SumiIcons.Close, contentDescription = "選択をやめる", onClick = onClose, tint = Sumi.colors.textPrimary)
        Text(text, style = Sumi.type.heading, color = Sumi.colors.textPrimary, modifier = Modifier.weight(1f))
        actions()
    }
}
