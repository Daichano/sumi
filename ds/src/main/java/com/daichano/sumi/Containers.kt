package com.daichano.sumi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** カードの見た目。Filled=surface の面、Outlined=枠線だけ。 */
enum class SumiCardVariant { Filled, Outlined }

/** カード。内側 20dp、角丸 lg。影は使わない。面が要らないときは余白だけで分ける。 */
@Composable
fun SumiCard(
    modifier: Modifier = Modifier,
    variant: SumiCardVariant = SumiCardVariant.Filled,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Sumi.spacing.s5),
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(Sumi.radius.lg)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                when (variant) {
                    SumiCardVariant.Filled -> Modifier.background(c.surface)
                    SumiCardVariant.Outlined -> Modifier.border(1.dp, c.outline, shape)
                },
            )
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        content = content,
    )
}

/**
 * 見出し付きのカード(「要約(Claude)」「予定の候補」など)。
 * [dot] を渡すと見出しの前に小さな印を付ける(予定の候補なら info)。
 */
@Composable
fun SumiInfoCard(
    label: String,
    modifier: Modifier = Modifier,
    variant: SumiCardVariant = SumiCardVariant.Filled,
    dot: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    SumiCard(modifier = modifier, variant = variant) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (dot != null) Dot(dot)
            Text(
                label,
                style = Sumi.type.caption.copy(fontWeight = if (dot == null) FontWeight.SemiBold else FontWeight.Medium),
                color = Sumi.colors.textSecondary,
            )
        }
        content()
    }
}

/** タグの色の意味。Accent=要返信・今日、Danger=期限切れ・支払い、Info=予定・メール由来、Claude=Claude が作ったもの。 */
enum class SumiTone { Accent, Danger, Info, Neutral, Claude }

/** 小さなラベル(「要返信」「支払い」「予定の候補」)。 */
@Composable
fun SumiTag(text: String, modifier: Modifier = Modifier, tone: SumiTone = SumiTone.Neutral) {
    val c = Sumi.colors
    val (bg, fg) = when (tone) {
        SumiTone.Accent -> c.accentMuted to c.accent
        SumiTone.Danger -> c.dangerMuted to c.danger
        SumiTone.Info -> c.infoMuted to c.info
        SumiTone.Neutral -> c.surfaceRaised to c.textSecondary
        SumiTone.Claude -> c.claudeMuted to c.claude
    }
    Text(
        text,
        style = Sumi.type.tag,
        color = fg,
        maxLines = 1,
        modifier = modifier
            .clip(RoundedCornerShape(Sumi.radius.xs))
            .background(bg)
            .padding(horizontal = Sumi.spacing.s2, vertical = 2.dp),
    )
}

/** 区切り線(1dp・outline)。迷ったら線ではなく余白で分ける。 */
@Composable
fun SumiDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Sumi.colors.outline))
}

/** 差出人などの頭文字の丸(36dp)。 */
@Composable
fun Avatar(initial: String, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 36.dp) {
    val c = Sumi.colors
    Box(
        modifier.size(size).clip(RoundedCornerShape(50)).background(c.surfaceOverlay),
        contentAlignment = Alignment.Center,
    ) {
        Text(initial.take(1), style = Sumi.type.label, color = c.textPrimary)
    }
}

/**
 * 画面の見出し。大きな題名と、下に一言([subtitle])。右端に操作。
 * 例: 受信箱 / 要対応が2件
 */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    count: Int? = null,
    subtitle: String? = null,
    /** 一覧を多く見せたい画面用。題名を小さくし、上下の余白を詰める。 */
    compact: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Sumi.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = Sumi.spacing.screen,
                end = Sumi.spacing.s3,
                top = if (compact) Sumi.spacing.s3 else Sumi.spacing.s8,
                bottom = if (compact) Sumi.spacing.s2 else Sumi.spacing.s4,
            ),
        verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s1)) {
            if (overline != null) {
                Text(overline, style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium), color = c.textSecondary)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    title,
                    style = if (compact) Sumi.type.heading.copy(fontSize = 20.sp) else Sumi.type.display,
                    color = c.textPrimary,
                    modifier = Modifier.semantics { heading() },
                )
                if (count != null) {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "$count",
                        style = Sumi.type.numeric.copy(fontSize = Sumi.type.body.fontSize, fontWeight = FontWeight.Medium),
                        color = c.textSecondary,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            if (subtitle != null) Text(subtitle, style = if (compact) Sumi.type.caption else Sumi.type.list, color = c.textSecondary)
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = actions)
    }
}

/** 詳細画面の上の帯。左に戻る、真ん中に小さな情報、右に操作。 */
@Composable
fun TopBar(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    center: String? = null,
    backLabel: String = "戻る",
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Sumi.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Sumi.spacing.s2, end = Sumi.spacing.s2, top = Sumi.spacing.s3, bottom = Sumi.spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            SumiIconButton(SumiIcons.Back, contentDescription = backLabel, onClick = onBack)
        } else {
            Spacer(Modifier.width(48.dp))
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (center != null) {
                Text(
                    center,
                    style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            modifier = Modifier.widthIn(min = 48.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}

/** 画面の下に固定する操作の帯。例: 転送 / 返信。 */
@Composable
fun BottomActionBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().background(Sumi.colors.bg)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = Sumi.spacing.s5, end = Sumi.spacing.s5, top = 10.dp, bottom = Sumi.spacing.s5),
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

/** 何もないときの表示。短い一文と、あれば次の一手。 */
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = Sumi.spacing.s12, horizontal = Sumi.spacing.screen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s4),
    ) {
        Text(message, style = Sumi.type.body, color = Sumi.colors.textSecondary)
        action?.invoke()
    }
}
