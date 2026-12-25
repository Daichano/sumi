package com.daichano.sumi

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

/**
 * 折りたためる見出し(「期限切れ / 今日 / 完了」など)。件数を横に出す。
 * 開閉は画面を回しても保たれる。
 */
@Composable
fun CollapsibleSection(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    initiallyOpen: Boolean = true,
    titleColor: androidx.compose.ui.graphics.Color = Sumi.colors.textPrimary,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Sumi.colors
    var open by rememberSaveable(title) { mutableStateOf(initiallyOpen) }
    val angle by animateFloatAsState(if (open) 0f else -90f, tween(150), label = "chevron")
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable(role = Role.Button) { open = !open }
                .semantics { stateDescription = if (open) "開いています" else "閉じています" }
                .padding(horizontal = Sumi.spacing.screen),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
        ) {
            Icon(
                SumiIcons.ChevronDown,
                contentDescription = null,
                tint = c.textSecondary,
                modifier = Modifier.size(18.dp).rotate(angle),
            )
            Text(title, style = Sumi.type.label, color = titleColor)
            if (count != null) {
                Text("$count", style = Sumi.type.numeric, color = c.textSecondary)
            }
        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(180)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(120)),
        ) {
            Column(content = content)
        }
    }
}

/**
 * 画面下の「+ タスクを追加」。名前だけで入れられる。
 * 確定(Enter)で [onAdd] を呼び、欄を空に戻す。
 */
@Composable
fun AddTaskBar(
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "タスクを追加",
) {
    val c = Sumi.colors
    var text by rememberSaveable { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(50)
    fun submit() {
        val v = text.trim()
        if (v.isNotEmpty()) {
            onAdd(v)
            text = ""
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(c.surfaceRaised)
            .border(1.dp, if (focused) c.accent else Color.Transparent, shape)
            .padding(horizontal = Sumi.spacing.s5),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
    ) {
        Icon(SumiIcons.Plus, contentDescription = null, tint = c.accent, modifier = Modifier.size(20.dp))
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            textStyle = Sumi.type.body.copy(color = c.textPrimary),
            cursorBrush = SolidColor(c.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = placeholder },
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (text.isEmpty()) Text(placeholder, style = Sumi.type.body, color = c.textTertiary)
                    inner()
                }
            },
        )
    }
}

/**
 * 1行・複数行の入力欄。上に小さなラベル、下に補足やエラー。
 * 灰の面だけで、入力中は白い枠、エラーは赤い枠。
 */
@Composable
fun SumiTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supporting: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val c = Sumi.colors
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(Sumi.radius.sm)
    val borderColor = when {
        error != null -> c.danger
        focused -> c.accent
        else -> Color.Transparent
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s1)) {
        if (label != null) Text(label, style = Sumi.type.caption, color = c.textSecondary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            textStyle = Sumi.type.body.copy(color = c.textPrimary),
            cursorBrush = SolidColor(c.accent),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused }
                .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
            decorationBox = { inner ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(shape)
                        .background(c.surfaceRaised)
                        .border(1.dp, borderColor, shape)
                        .padding(horizontal = Sumi.spacing.s4, vertical = Sumi.spacing.s3),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = Sumi.type.body, color = c.textTertiary)
                    }
                    inner()
                }
            },
        )
        when {
            error != null -> Text(error, style = Sumi.type.caption, color = c.danger)
            supporting != null -> Text(supporting, style = Sumi.type.caption, color = c.textTertiary)
        }
    }
}
