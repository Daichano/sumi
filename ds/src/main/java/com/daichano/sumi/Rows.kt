package com.daichano.sumi

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * 一覧の1行の土台。左右は画面の余白、上下 14dp。行は余白で分け、線は引かない([divider] で足せる)。
 * 長押しはまとめて操作の入口に使う。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SumiListRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    selected: Boolean = false,
    divider: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Sumi.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .then(if (selected) Modifier.background(c.accentMuted) else Modifier)
                .then(
                    if (onClick != null || onLongClick != null) {
                        Modifier.combinedClickable(onClick = { onClick?.invoke() }, onLongClick = onLongClick)
                    } else Modifier,
                )
                .padding(horizontal = Sumi.spacing.screen, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            leading?.invoke()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp), content = content)
        }
        if (divider) SumiDivider()
    }
}

/**
 * メール一覧の1行(fumi の受信箱)。
 * 題名を先に大きく出す。未読は白い太字、既読は灰。[importance] 3 以上で「!!」、2 で「!」。
 */
@Composable
fun MessageRow(
    sender: String,
    subject: String,
    snippet: String,
    time: String,
    modifier: Modifier = Modifier,
    unread: Boolean = false,
    importance: Int = 0,
    account: String? = null,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    tags: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = Sumi.colors
    SumiListRow(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        selected = selected,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s3)) {
            val mark = when {
                importance >= 3 -> "!! "
                importance == 2 -> "! "
                else -> ""
            }
            Text(
                mark + subject,
                style = Sumi.type.heading.copy(fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal),
                color = if (unread) c.textPrimary else c.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).semantics { if (unread) stateDescription = "未読" },
            )
            Text(time, style = Sumi.type.numeric, color = c.textSecondary, modifier = Modifier.padding(top = 2.dp))
        }
        Text(
            listOfNotNull(sender, account, snippet.ifBlank { null }).joinToString("、"),
            style = Sumi.type.caption,
            color = c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (tags != null) {
            Row(
                Modifier.padding(top = Sumi.spacing.s1),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                content = tags,
            )
        }
    }
}

/**
 * タスクの1行(tane の今日・すべて)。左に丸チェック、下にメタ情報とタグ。
 * 完了にすると文字が薄くなり打ち消し線が付く。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TaskRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    meta: String? = null,
    metaColor: Color? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    divider: Boolean = false,
    tags: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = Sumi.colors
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null || onLongClick != null) {
                        Modifier.combinedClickable(onClick = { onClick?.invoke() }, onLongClick = onLongClick)
                    } else Modifier,
                )
                .padding(start = Sumi.spacing.screen - 11.dp, end = Sumi.spacing.screen, top = Sumi.spacing.s1, bottom = Sumi.spacing.s1),
            verticalAlignment = Alignment.Top,
        ) {
            TaskCheck(checked = checked, onCheckedChange = onCheckedChange, label = if (checked) "未完了に戻す" else "完了にする")
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 2.dp, top = 11.dp, bottom = 11.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    title,
                    style = Sumi.type.list.copy(fontWeight = if (checked) FontWeight.Normal else FontWeight.Medium, textDecoration = if (checked) TextDecoration.LineThrough else null),
                    color = if (checked) c.textTertiary else c.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (meta != null || tags != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (meta != null) Text(meta, style = Sumi.type.caption, color = metaColor ?: c.textSecondary)
                        tags?.invoke(this)
                    }
                }
            }
        }
        if (divider) SumiDivider(Modifier.padding(start = Sumi.spacing.screen + 32.dp))
    }
}
