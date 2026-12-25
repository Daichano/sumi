package com.daichano.sumi

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** 絞り込みのチップ(「すべて / icloud / ogat4」)。選択中は白い塗り。 */
@Composable
fun SumiChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(50)
    // 見た目は 36dp、押せる範囲は 44dp
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .selectable(
                selected = selected,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .clip(shape)
                .background(if (selected) c.accent else c.surfaceRaised)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1),
        ) {
            Text(
                text,
                style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                color = if (selected) c.onAccent else c.textSecondary,
                maxLines = 1,
            )
            if (count != null) {
                Text("$count", style = Sumi.type.numeric, color = if (selected) c.onAccent else c.textSecondary)
            }
        }
    }
}

/** チップを横に並べる行(画面の左右余白つき)。入り切らないときは横に動かせる。 */
@Composable
fun SumiChipRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Sumi.spacing.screen),
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** セグメント(「要対応 / 通知 / 広告 / すべて」)。選択中は一段明るい面。 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surfaceRaised)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            val bg by animateColorAsState(
                if (selected) c.surfaceOverlay else Color.Transparent,
                tween(150),
                label = "segment",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(shape)
                    .background(bg)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (selected) c.textPrimary else c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 下のタブ。灰の丸い帯に文字だけを並べ、選択中は一段明るくする。
 * [action] に [SumiFab] を渡すと、右端に主操作が並ぶ。
 * 中身の上に浮かせるときは、親の Box の下端に置き、一覧の終わりに 100dp ほど余白を取る。
 */
@Composable
fun BottomTabBar(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badges: Map<Int, Int> = emptyMap(),
    action: (@Composable () -> Unit)? = null,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(50)
    Row(
        modifier.fillMaxWidth().padding(horizontal = Sumi.spacing.s5, vertical = Sumi.spacing.s4),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f, fill = false)
                .clip(shape)
                .background(c.surfaceRaised)
                .padding(6.dp)
                .selectableGroup(),
        ) {
            items.forEachIndexed { i, label ->
                val selected = i == selectedIndex
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(shape)
                        .background(if (selected) c.surfaceOverlay else Color.Transparent)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) })
                        .padding(horizontal = if (items.size <= 3) 18.dp else Sumi.spacing.s3),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1),
                ) {
                    Text(
                        label,
                        style = Sumi.type.label.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                        color = if (selected) c.textPrimary else c.textSecondary,
                        maxLines = 1,
                    )
                    val n = badges[i]
                    if (n != null && n > 0) {
                        Text("$n", style = Sumi.type.numeric, color = if (selected) c.textPrimary else c.textSecondary)
                    }
                }
            }
        }
        if (action != null) {
            Spacer(Modifier.width(Sumi.spacing.s3))
            action()
        }
    }
}

/** 縦のナビ(Fold の内画面の左列)。選択中は灰の面。 */
@Composable
fun SideNav(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    header: String? = null,
    badges: Map<Int, Int> = emptyMap(),
) {
    val c = Sumi.colors
    Column(
        modifier
            .padding(Sumi.spacing.s3)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (header != null) {
            Text(
                header,
                style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                color = c.textSecondary,
                modifier = Modifier.padding(horizontal = Sumi.spacing.s3, vertical = Sumi.spacing.s2),
            )
        }
        items.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) c.surfaceRaised else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) })
                    .padding(horizontal = Sumi.spacing.s4),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
                    color = if (selected) c.textPrimary else c.textSecondary,
                    modifier = Modifier.weight(1f),
                )
                val n = badges[i]
                if (n != null && n > 0) {
                    Text("$n", style = Sumi.type.numeric, color = if (selected) c.accent else c.textSecondary)
                }
            }
        }
    }
}

/** 小さな丸い印(未読・予定の候補 など)。 */
@Composable
fun Dot(color: Color, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 8.dp) {
    Box(modifier.size(size).clip(RoundedCornerShape(50)).background(color))
}

/** オン・オフの行。名前と補足、右にスイッチ。行のどこを押しても切り替わる。 */
@Composable
fun SumiSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
    enabled: Boolean = true,
) {
    val c = Sumi.colors
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = Sumi.spacing.s1),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s4),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = Sumi.type.list, color = if (enabled) c.textPrimary else c.textDisabled)
            if (note != null) Text(note, style = Sumi.type.caption, color = c.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onAccent,
                checkedTrackColor = c.accent,
                uncheckedThumbColor = c.textSecondary,
                uncheckedTrackColor = c.surfaceRaised,
                uncheckedBorderColor = c.surfaceOverlay,
            ),
        )
    }
}
