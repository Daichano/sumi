package com.daichano.sumi

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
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

/** 絞り込みのチップ(「すべて / icloud / ogat4」)。選択中は琥珀の枠と淡い地。 */
@Composable
fun SumiChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val c = Sumi.colors
    val shape = RoundedCornerShape(Sumi.radius.sm)
    // 見た目は 32dp、押せる範囲は 44dp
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
                .heightIn(min = 32.dp)
                .clip(shape)
                .background(if (selected) c.accentMuted else Color.Transparent)
                .border(1.dp, if (selected) c.accent else c.outline, shape)
                .padding(horizontal = Sumi.spacing.s3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1),
        ) {
            Text(
                text,
                style = Sumi.type.caption.copy(fontWeight = FontWeight.Medium),
                color = if (selected) c.textPrimary else c.textSecondary,
                maxLines = 1,
            )
            if (count != null) {
                Text("$count", style = Sumi.type.numeric, color = c.textSecondary)
            }
        }
    }
}

/** チップを横に並べる行(画面の左右余白つき)。 */
@Composable
fun SumiChipRow(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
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
    val outer = RoundedCornerShape(Sumi.radius.sm)
    val inner = RoundedCornerShape(Sumi.radius.sm - 2.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(outer)
            .border(1.dp, c.outline, outer)
            .padding(3.dp)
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
                    .clip(inner)
                    .background(bg)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                    color = if (selected) c.textPrimary else c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** 下のタブ。選択中は上に琥珀の短い棒。アイコンは使わず文字だけ。 */
@Composable
fun BottomTabBar(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badges: Map<Int, Int> = emptyMap(),
) {
    val c = Sumi.colors
    Column(modifier.fillMaxWidth().background(c.bg)) {
        SumiDivider()
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            items.forEachIndexed { i, label ->
                val selected = i == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 60.dp)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        Modifier
                            .width(32.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) c.accent else Color.Transparent),
                    )
                    Spacer(Modifier.height(Sumi.spacing.s1))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1),
                    ) {
                        Text(
                            label,
                            style = Sumi.type.caption.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) c.textPrimary else c.textSecondary,
                        )
                        val n = badges[i]
                        if (n != null && n > 0) {
                            Text("$n", style = Sumi.type.numeric, color = c.accent)
                        }
                    }
                }
            }
        }
    }
}

/** 縦のナビ(Fold の内画面の左列)。選択中は淡い琥珀の地。 */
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
                    .clip(RoundedCornerShape(Sumi.radius.sm))
                    .background(if (selected) c.accentMuted else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(i) })
                    .padding(horizontal = Sumi.spacing.s3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    style = Sumi.type.caption.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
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
