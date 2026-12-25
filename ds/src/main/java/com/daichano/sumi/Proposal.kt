package com.daichano.sumi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Claude の提案。全アプリで同じ形にする。
 * 札 → 何をするか → 中身([content])→ 理由 → 反映する / 直す / 見送る。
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
    SumiCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
            SumiTag("Claude の提案", tone = SumiTone.Accent)
            Text(kind, style = Sumi.type.caption, color = c.textSecondary)
        }
        Text(title, style = Sumi.type.heading, color = c.textPrimary)
        content?.invoke(this)
        Text("理由:${reason}", style = Sumi.type.caption, color = c.textSecondary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
            SumiButton(
                acceptLabel, onAccept,
                variant = if (primary) SumiButtonVariant.Filled else SumiButtonVariant.Outlined,
                size = SumiButtonSize.Medium,
            )
            if (onEdit != null) {
                SumiButton("直す", onEdit, variant = SumiButtonVariant.Outlined, size = SumiButtonSize.Medium)
            }
            Spacer(Modifier.weight(1f))
            SumiButton(
                "見送る", onDismiss,
                variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium, contentColor = c.textSecondary,
            )
        }
    }
}
