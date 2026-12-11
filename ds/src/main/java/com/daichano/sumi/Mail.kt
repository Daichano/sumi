package com.daichano.sumi

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** 数字だけの認証コードを 3 桁ずつに区切る(482913 → 482 913)。それ以外はそのまま。 */
fun formatOtp(code: String): String =
    if (code.length in 6..8 && code.all { it.isDigit() }) code.chunked(3).joinToString(" ") else code

/**
 * 認証コードのカード(fumi の受信箱の上)。大きな数字と「コピー」。
 * コピーすると 2 秒だけ「コピーしました」になる。
 */
@Composable
fun OtpCard(
    code: String,
    meta: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val c = Sumi.colors
    var copied by remember(code) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }
    SumiCard(
        modifier = modifier.border(1.dp, c.outline, RoundedCornerShape(Sumi.radius.md)),
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Sumi.spacing.s4,
            vertical = Sumi.spacing.s3,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s3)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(meta, style = Sumi.type.caption, color = c.textSecondary)
                Text(
                    formatOtp(code),
                    style = Sumi.type.numeric.copy(
                        fontSize = 24.sp,
                        lineHeight = 1.3.em,
                        letterSpacing = 0.12.em,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = c.textPrimary,
                    modifier = Modifier.semantics { contentDescription = "認証コード ${code.toList().joinToString(" ")}" },
                )
            }
            SumiButton(
                text = if (copied) "コピーしました" else "コピー",
                onClick = {
                    onCopy()
                    copied = true
                },
                variant = SumiButtonVariant.Outlined,
                size = SumiButtonSize.Medium,
            )
        }
    }
}

/** バーの中のボタン1つ分。最初のものが主(琥珀)、残りは控えめ。 */
data class BarAction(val label: String, val onClick: () -> Unit)

/**
 * お知らせの帯(HTML 表示枠の上「外部の画像 3件を止めています / 表示 / テキスト」など)。
 * 枠線だけで、面は塗らない。
 */
@Composable
fun NoticeBar(
    message: String,
    modifier: Modifier = Modifier,
    actions: List<BarAction> = emptyList(),
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(Sumi.radius.sm)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, c.outline, shape)
            .padding(start = Sumi.spacing.s3, end = Sumi.spacing.s1, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
    ) {
        Text(
            message,
            style = Sumi.type.caption,
            color = c.textSecondary,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 6.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1)) {
            actions.forEachIndexed { i, a ->
                SumiButton(
                    text = a.label,
                    onClick = a.onClick,
                    variant = SumiButtonVariant.Text,
                    size = SumiButtonSize.Small,
                    contentColor = if (i == 0) c.accent else c.textSecondary,
                )
            }
        }
    }
}
