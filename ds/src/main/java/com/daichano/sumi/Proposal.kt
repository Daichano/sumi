package com.daichano.sumi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Claude の提案。全アプリで同じ形にする。
 * 印と札 → 何をするか → 中身([content])→ 理由 → 見送る / 直す / 反映する。
 * sumi で地に色が付くのはここだけ。
 * 「反映する」が押されるまで、呼ぶ側は何も変えないこと。
 * 一覧に並べるときは、先頭の 1 件だけ [primary] を true にする(塗りは 1 画面に 1 つ)。
 */
@Composable
fun ProposalCard(
    kind: String,
    title: String,
    reason: String,
    onAccept: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onEdit: (() -> Unit)? = null,
    primary: Boolean = true,
    acceptLabel: String = "反映する",
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val c = Sumi.colors
    ClaudeCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
            ClaudeLabel()
            Spacer(Modifier.weight(1f))
            Text(kind, style = Sumi.type.caption, color = c.textSecondary)
        }
        Text(title, style = Sumi.type.heading.copy(fontSize = 20.sp), color = c.textPrimary)
        content?.invoke(this)
        Text(reason, style = Sumi.type.caption, color = c.textSecondary)
        Row(
            Modifier.fillMaxWidth().padding(top = Sumi.spacing.s1),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1, Alignment.End),
        ) {
            SumiButton(
                "見送る", onDismiss,
                variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium, contentColor = c.textSecondary,
            )
            if (onEdit != null) {
                SumiButton("直す", onEdit, variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium)
            }
            SumiButton(
                acceptLabel, onAccept,
                variant = if (primary) SumiButtonVariant.Filled else SumiButtonVariant.Tonal,
                size = SumiButtonSize.Medium,
            )
        }
    }
}

/** 「Claude の提案」の印と札。Claude が考えたものには必ず付ける。 */
@Composable
fun ClaudeLabel(text: String = "Claude の提案", modifier: Modifier = Modifier) {
    val c = Sumi.colors
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
    ) {
        Icon(SumiIcons.Sparkles, contentDescription = null, tint = c.claude, modifier = Modifier.size(20.dp))
        Text(text, style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium), color = c.claude)
    }
}

/** Claude が作ったものを入れる面(左上から淡い青)。提案・要約・Claude の調整の記録だけに使う。 */
@Composable
fun ClaudeCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = Sumi.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Sumi.radius.lg))
            .background(c.surface)
            .background(Brush.linearGradient(0f to c.claudeMuted, 0.62f to c.claudeMuted.copy(alpha = 0f)))
            .padding(Sumi.spacing.s5),
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        content = content,
    )
}
