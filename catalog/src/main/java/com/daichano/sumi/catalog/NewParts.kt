package com.daichano.sumi.catalog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import com.daichano.sumi.BarAction
import com.daichano.sumi.BottomActionBar
import com.daichano.sumi.CompareView
import com.daichano.sumi.PhotoTile
import com.daichano.sumi.ProgressCard
import com.daichano.sumi.ClaudeLabel
import com.daichano.sumi.SumiIconButton
import com.daichano.sumi.SumiIcons
import com.daichano.sumi.ResultBar
import com.daichano.sumi.ScreenHeader
import com.daichano.sumi.SelectionBar
import com.daichano.sumi.Sumi
import com.daichano.sumi.SumiButton
import com.daichano.sumi.SumiButtonSize
import com.daichano.sumi.SumiButtonVariant
import com.daichano.sumi.SumiResult
import com.daichano.sumi.SumiSlider
import com.daichano.sumi.UndoBar

/** 見本用の絵(写真の代わり)。[light] で明るさを変える。 */
@Composable
private fun Picture(kind: Int, light: Float = 1f) {
    fun l(c: Long): Color = Color(c).let { Color(it.red * light, it.green * light, it.blue * light) }
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        when (kind % 3) {
            0 -> {
                drawRect(l(0xFF46525C))
                drawOval(l(0xFFDFE5E8), Offset(w * 0.25f, h * 0.5f), Size(w * 0.5f, h * 0.8f))
                drawOval(l(0xFFDFE5E8), Offset(w * 0.32f, h * 0.28f), Size(w * 0.36f, h * 0.36f))
                for (s in listOf(0.33f, 0.53f)) {
                    drawPath(
                        Path().apply { moveTo(w * s, h * 0.38f); lineTo(w * (s + 0.05f), h * 0.18f); lineTo(w * (s + 0.14f), h * 0.32f); close() },
                        l(0xFFDFE5E8),
                    )
                }
                drawCircle(l(0xFF28313A), w * 0.018f, Offset(w * 0.44f, h * 0.45f))
                drawCircle(l(0xFF28313A), w * 0.018f, Offset(w * 0.56f, h * 0.45f))
            }
            1 -> {
                drawRect(l(0xFF3D4853))
                drawCircle(l(0xFFC9B48A), w * 0.08f, Offset(w * 0.72f, h * 0.28f))
                drawPath(Path().apply { moveTo(0f, h); lineTo(0f, h * 0.7f); lineTo(w * 0.35f, h * 0.4f); lineTo(w * 0.7f, h * 0.75f); lineTo(w, h * 0.6f); lineTo(w, h); close() }, l(0xFF222930))
            }
            else -> {
                drawRect(l(0xFF5A5046))
                drawCircle(l(0xFF443C34), w * 0.36f, Offset(w / 2, h / 2))
                drawCircle(l(0xFFE6CFA4), w * 0.24f, Offset(w / 2, h / 2))
            }
        }
    }
}

/** 「部品」に足す、状態の伝え方。 */
@Composable
internal fun FeedbackParts() {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = Sumi.spacing.screen).padding(top = Sumi.spacing.s6),
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s2),
    ) {
        Text("状態の伝え方", style = Sumi.type.heading, color = Sumi.colors.textPrimary)
        ProgressCard("現像しています", "12枚中5枚。あと約1分", 0.42f, onStop = {})
        ResultBar("12枚を書き出しました", action = BarAction("開く") {})
        ResultBar("NAS に届きません", detail = "家の Wi-Fi につなぐと再開します", result = SumiResult.Failed, action = BarAction("もう一度") {})
        ResultBar("2件が送信待ちです", detail = "つながったら自動で送ります", result = SumiResult.Waiting)
    }
}

/** hb-raw の提案画面。写真を上いっぱいに出し、下の「今 / 提案」で見比べる。 */
@Composable
internal fun ProposalSample() {
    val c = Sumi.colors
    var state by remember { mutableIntStateOf(0) } // 0=提案 1=反映した 2=見送った
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().weight(1f)) {
            CompareView(
                Modifier.fillMaxSize(), shape = RectangleShape,
                before = { Picture(0, 0.65f) }, after = { Picture(0, 1f) },
            )
            Row(Modifier.fillMaxWidth().padding(Sumi.spacing.s4), horizontalArrangement = Arrangement.SpaceBetween) {
                SumiIconButton(SumiIcons.Back, contentDescription = "戻る", onClick = {}, container = c.scrim)
                SumiIconButton(SumiIcons.More, contentDescription = "設定", onClick = {}, container = c.scrim)
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s5)) {
            ClaudeLabel()
            Text("少し明るくする", style = Sumi.type.title, color = c.textPrimary, modifier = Modifier.padding(top = Sumi.spacing.s2))
            Text("顔の毛が暗め。白飛びは増えません", style = Sumi.type.list, color = c.textSecondary)
            Row(Modifier.fillMaxWidth().padding(top = Sumi.spacing.s4)) {
                listOf("明るさ" to "+0.30", "影" to "+0.12", "白飛び" to "0.1%").forEach { (name, value) ->
                    Column(Modifier.weight(1f)) {
                        Text(name, style = Sumi.type.caption, color = c.textSecondary)
                        Text(value, style = Sumi.type.heading, color = c.textPrimary)
                    }
                }
            }
        }
        if (state == 0) {
            BottomActionBar {
                SumiButton(
                    "見送る", { state = 2 },
                    modifier = Modifier.weight(1f), variant = SumiButtonVariant.Text, contentColor = c.textSecondary,
                )
                SumiButton("反映する", { state = 1 }, modifier = Modifier.weight(2f))
            }
        } else {
            ResultBar(
                if (state == 1) "提案を反映しました" else "提案を見送りました",
                result = if (state == 1) SumiResult.Done else SumiResult.Waiting,
                action = BarAction("元に戻す") { state = 0 },
                modifier = Modifier.padding(horizontal = Sumi.spacing.card).padding(bottom = Sumi.spacing.s5),
            )
        }
    }
}

/** 写真の一覧の見本。長押しでの選択、元に戻す、スライダー。 */
@Composable
internal fun PhotoSample() {
    val hidden = remember { mutableStateListOf<Int>() }
    val picked = remember { mutableStateListOf<Int>() }
    var selecting by remember { mutableStateOf(false) }
    var undo by remember { mutableStateOf<List<Int>?>(null) }
    var light by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(0f) }
    val shown = (0 until 9).filter { it !in hidden }
    fun endSelect() { selecting = false; picked.clear() }

    Column(Modifier.fillMaxSize()) {
        if (selecting) {
            SelectionBar("${picked.size}枚を選択中", onClose = { endSelect() }) {
                SumiButton(
                    "すべて選ぶ", { picked.clear(); picked.addAll(shown) },
                    variant = SumiButtonVariant.Text, size = SumiButtonSize.Medium,
                )
            }
        } else {
            ScreenHeader(title = "写真", subtitle = "長押しで選べます") {
                SumiIconButton(SumiIcons.More, contentDescription = "設定", onClick = {})
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = Sumi.spacing.card, vertical = Sumi.spacing.s2),
            verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s4),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s1)) {
                shown.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s1)) {
                        row.forEach { i ->
                            PhotoTile(
                                description = "写真 ${i + 1}",
                                onClick = {
                                    if (selecting) {
                                        if (i in picked) picked.remove(i) else picked.add(i)
                                    }
                                },
                                onLongClick = { selecting = true; if (i !in picked) picked.add(i) },
                                label = if (i % 4 == 0) "採用" else null,
                                selecting = selecting,
                                selected = i in picked,
                                modifier = Modifier.weight(1f).aspectRatio(1f),
                            ) { Picture(i) }
                        }
                        repeat(3 - row.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
            if (!selecting) {
                Column(Modifier.padding(horizontal = Sumi.spacing.s3)) {
                    SumiSlider("明るさ", light, { light = it }, range = -3f..3f)
                    SumiSlider("コントラスト", contrast, { contrast = it })
                }
            }
        }
        undo?.let { ids ->
            UndoBar(
                "${ids.size}枚を不採用にしました",
                onUndo = { hidden.removeAll(ids); undo = null },
                onTimeout = { undo = null },
                modifier = Modifier.padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s2),
            )
        }
        if (selecting) {
            BottomActionBar {
                SumiButton("採用", { endSelect() }, modifier = Modifier.weight(1f), enabled = picked.isNotEmpty())
                SumiButton(
                    "不採用",
                    {
                        val ids = picked.toList()
                        hidden.addAll(ids)
                        undo = ids
                        endSelect()
                    },
                    modifier = Modifier.weight(1f), variant = SumiButtonVariant.Tonal, enabled = picked.isNotEmpty(),
                )
            }
        }
    }
}
