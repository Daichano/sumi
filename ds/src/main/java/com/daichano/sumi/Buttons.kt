package com.daichano.sumi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 塗り(琥珀・1画面に1つ)→ 枠線 → 文字 の3段。 */
enum class SumiButtonVariant { Filled, Outlined, Text }

/** 高さ。Large=48(基本)、Medium=44(カードの中)、Small=36(バーの中)。 */
enum class SumiButtonSize(val height: Dp) { Large(48.dp), Medium(44.dp), Small(36.dp) }

/**
 * sumi のボタン。文言は動詞(「追加」「保存」)。
 * [block] で横幅いっぱい。[loading] 中は押せず、少し薄くなる。
 */
@Composable
fun SumiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SumiButtonVariant = SumiButtonVariant.Filled,
    size: SumiButtonSize = SumiButtonSize.Large,
    enabled: Boolean = true,
    loading: Boolean = false,
    block: Boolean = false,
    leadingIcon: ImageVector? = null,
    contentColor: Color? = null,
) {
    val c = Sumi.colors
    val r = Sumi.radius
    val shape = RoundedCornerShape(r.sm)
    val (bg, fg, border) = when (variant) {
        SumiButtonVariant.Filled -> Triple(c.accent, c.onAccent, Color.Transparent)
        SumiButtonVariant.Outlined -> Triple(Color.Transparent, c.textPrimary, c.outline)
        SumiButtonVariant.Text -> Triple(Color.Transparent, c.accent, Color.Transparent)
    }
    val fgColor = contentColor ?: fg
    val alpha = when {
        !enabled -> SumiOpacity.disabled
        loading -> SumiOpacity.loading
        else -> 1f
    }
    val hPad = if (variant == SumiButtonVariant.Text) Sumi.spacing.s2 else Sumi.spacing.s4
    val weight = if (variant == SumiButtonVariant.Outlined) FontWeight.Medium else FontWeight.Bold

    Box(
        modifier = modifier
            .then(if (block) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = size.height)
            .alpha(alpha)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onClick)
            .semantics { if (loading) stateDescription = "処理中" }
            .padding(horizontal = hPad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = fgColor, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                style = Sumi.type.label.copy(fontWeight = weight),
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** アイコンだけのボタン(44dp 四方)。戻る・閉じる など。 */
@Composable
fun SumiIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Sumi.colors.textSecondary,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(Sumi.radius.sm))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription }
            .alpha(if (enabled) 1f else SumiOpacity.disabled),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

/** 画面右下の主操作(56dp・琥珀)。塗りボタンと同じ画面には置かない。 */
@Composable
fun SumiFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Sumi.colors
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(Sumi.radius.lg))
            .background(c.accent)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(24.dp))
    }
}

/** 横に並べるボタンの行(右寄せ・間は 8dp)。 */
@Composable
fun SumiButtonRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.padding(vertical = Sumi.spacing.s1),
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
