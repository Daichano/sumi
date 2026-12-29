package com.daichano.sumi.catalog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.daichano.sumi.AddTaskBar
import com.daichano.sumi.Avatar
import com.daichano.sumi.BarAction
import com.daichano.sumi.BottomActionBar
import com.daichano.sumi.BottomTabBar
import com.daichano.sumi.CollapsibleSection
import com.daichano.sumi.Dot
import com.daichano.sumi.MessageRow
import com.daichano.sumi.NoticeBar
import com.daichano.sumi.OtpCard
import com.daichano.sumi.ProposalCard
import com.daichano.sumi.ProgressCard
import com.daichano.sumi.ResultBar
import com.daichano.sumi.SumiResult
import com.daichano.sumi.SumiIconButton
import com.daichano.sumi.ScreenHeader
import com.daichano.sumi.SegmentedControl
import com.daichano.sumi.Sumi
import com.daichano.sumi.SumiButton
import com.daichano.sumi.SumiButtonSize
import com.daichano.sumi.SumiButtonVariant
import com.daichano.sumi.SumiChip
import com.daichano.sumi.SumiChipRow
import com.daichano.sumi.SumiFab
import com.daichano.sumi.SumiIcons
import com.daichano.sumi.SumiInfoCard
import com.daichano.sumi.SumiSwitchRow
import com.daichano.sumi.SumiTag
import com.daichano.sumi.SumiTextField
import com.daichano.sumi.SumiTheme
import com.daichano.sumi.SumiTone
import com.daichano.sumi.TaskCheck
import com.daichano.sumi.TaskRow
import com.daichano.sumi.TopBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SumiTheme {
                Catalog()
            }
        }
    }
}

private val pages = listOf("今日", "受信箱", "メール", "提案", "写真", "部品")

@Composable
private fun Catalog() {
    var page by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier
            .fillMaxSize()
            .background(Sumi.colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // 見本の切り替え。下のタブは各画面の実物なので、こちらは上に置く
        SumiChipRow {
            pages.forEachIndexed { i, s -> SumiChip(s, selected = page == i, onClick = { page = i }) }
        }
        Box(Modifier.weight(1f)) {
            when (page) {
                0 -> TaneTodaySample()
                1 -> FumiInboxSample()
                2 -> FumiDetailSample()
                3 -> ProposalSample()
                4 -> PhotoSample()
                else -> PartsScreen()
            }
        }
    }
}

// ───────────── 部品の一覧 ─────────────

@Composable
private fun PartsScreen() {
    val c = Sumi.colors
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = Sumi.spacing.s8),
    ) {
        ScreenHeader(title = "部品", subtitle = "sumi 見本 v${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_SHA})")

        Group("色") {
            val swatches = listOf(
                "bg" to c.bg, "surface" to c.surface, "raised" to c.surfaceRaised, "overlay" to c.surfaceOverlay,
                "outline" to c.outline, "text-1" to c.textPrimary, "text-2" to c.textSecondary, "text-3" to c.textTertiary,
                "accent" to c.accent, "claude" to c.claude, "danger" to c.danger, "info" to c.info,
            )
            swatches.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                    row.forEach { (name, color) ->
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(Sumi.radius.sm))
                                    .background(color),
                            )
                            Text(name, style = Sumi.type.tag.copy(fontWeight = null), color = c.textSecondary)
                        }
                    }
                }
            }
        }

        Group("文字") {
            val t = Sumi.type
            Sample("display", t.display, "受信箱 12:48")
            Sample("title", t.title, "少し明るくする")
            Sample("heading", t.heading, "歯医者の予約")
            Sample("body", t.body, "直してから入れる。勝手には入りません。")
            Sample("list", t.list, "請求書の PDF を確認する")
            Sample("label", t.label, "カレンダーに追加")
            Sample("caption", t.caption, "from fumi ・ 12/18")
        }

        Group("ボタン") {
            SumiButton("カレンダーに追加", onClick = {}, block = true)
            Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                SumiButton("受け箱へ送る", onClick = {}, variant = SumiButtonVariant.Tonal, modifier = Modifier.weight(1f))
                SumiButton("あとで", onClick = {}, variant = SumiButtonVariant.Text)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                SumiButton("送信中", onClick = {}, loading = true, size = SumiButtonSize.Medium)
                SumiButton("押せない", onClick = {}, enabled = false, size = SumiButtonSize.Medium, variant = SumiButtonVariant.Tonal)
                SumiButton("小", onClick = {}, size = SumiButtonSize.Small, variant = SumiButtonVariant.Tonal)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s4)) {
                SumiFab(SumiIcons.Pencil, contentDescription = "新規作成", onClick = {})
                SumiFab(SumiIcons.Plus, contentDescription = "追加", onClick = {})
            }
        }

        Group("選ぶ") {
            var chip by remember { mutableIntStateOf(0) }
            var seg by remember { mutableIntStateOf(0) }
            Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                listOf("すべて", "icloud", "ogat4").forEachIndexed { i, s ->
                    SumiChip(s, selected = chip == i, onClick = { chip = i })
                }
            }
            SegmentedControl(listOf("要対応", "通知", "広告", "すべて"), seg, { seg = it })
            var on by remember { mutableStateOf(true) }
            SumiSwitchRow("充電中に自動で動かす", on, { on = it }, note = "30分おきに新しい写真を探します")
        }

        Group("タグ・印") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                SumiTag("要返信", tone = SumiTone.Accent)
                SumiTag("支払い", tone = SumiTone.Danger)
                SumiTag("予定の候補", tone = SumiTone.Info)
                SumiTag("通知")
                Dot(c.accent)
                Dot(c.info)
                Avatar("歯")
            }
        }

        Group("チェック") {
            var a by remember { mutableStateOf(false) }
            var b by remember { mutableStateOf(true) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TaskCheck(a, { a = it })
                Text(if (a) "完了(もう一度押すと戻る)" else "押してみてください", style = Sumi.type.body, color = c.textSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TaskCheck(b, { b = it })
                TaskCheck(false, {}, enabled = false)
            }
        }

        Group("入力") {
            var text by remember { mutableStateOf("") }
            val added = remember { mutableStateListOf<String>() }
            AddTaskBar(onAdd = { added.add(0, it) })
            if (added.isNotEmpty()) Text("追加: ${added.joinToString("、")}", style = Sumi.type.caption, color = c.textSecondary)
            SumiTextField(text, { text = it }, label = "件名", placeholder = "件名を入力", supporting = "空でも送れます")
            SumiTextField("", {}, label = "宛先", error = "宛先を入れてください")
        }

        Group("カード") {
            OtpCard(code = "482913", meta = "認証コード ・ Apple ・ 2分前", onCopy = { copy(ctx, "482913") })
            SumiInfoCard("要約(Claude)") {
                Text("12/18(木)19:00 の予約確認。変更・キャンセルは前日 18時まで電話で。", style = Sumi.type.body, color = c.textPrimary)
            }
            SumiInfoCard("予定の候補", dot = c.info) {
                Text("歯医者 ・ 12/18(木) 19:00–20:00", style = Sumi.type.heading, color = c.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                    SumiButton("受け箱へ", {}, size = SumiButtonSize.Medium, variant = SumiButtonVariant.Tonal, modifier = Modifier.weight(1f))
                    SumiButton("追加", {}, size = SumiButtonSize.Medium, modifier = Modifier.weight(1f))
                }
            }
            NoticeBar(
                "外部の画像 3件を止めています",
                actions = listOf(BarAction("表示") {}, BarAction("テキスト") {}),
            )
        }

        FeedbackParts()

        CollapsibleSection("折りたたみ", count = 2) {
            Text(
                "見出しを押すと閉じます。",
                style = Sumi.type.body,
                color = c.textSecondary,
                modifier = Modifier.padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s2),
            )
        }
    }
}

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Sumi.spacing.screen)
            .padding(top = Sumi.spacing.s6),
        verticalArrangement = Arrangement.spacedBy(Sumi.spacing.s3),
    ) {
        Text(title, style = Sumi.type.heading, color = Sumi.colors.textPrimary)
        content()
    }
}

@Composable
private fun Sample(name: String, style: TextStyle, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = Sumi.type.caption, color = Sumi.colors.textTertiary, modifier = Modifier.width(72.dp))
        Text(text, style = style, color = Sumi.colors.textPrimary)
    }
}

private fun copy(ctx: Context, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("code", text))
}

// ───────────── fumi の画面案 ─────────────

private data class Mail(val sender: String, val time: String, val subject: String, val snippet: String, val unread: Boolean)

private val mails = listOf(
    Mail("歯科クリニック", "9:12", "ご予約の確認", "12/18 19:00。変更は前日まで", true),
    Mail("Hilton Honors", "8:40", "ご利用明細のお知らせ", "引き落としは 1/10", true),
    Mail("箱根の宿", "昨日", "ご宿泊のご案内", "1/10 15:00 チェックイン", false),
    Mail("GitHub", "昨日", "ビルドが完了しました", "hb-raw v0.1.29", false),
)

@Composable
private fun FumiInboxSample() {
    val ctx = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                ScreenHeader(title = "受信箱", subtitle = "要対応が2件", compact = true) {
                    SumiIconButton(SumiIcons.Search, contentDescription = "検索", onClick = {})
                }
            }
            item {
                OtpCard(
                    code = "482913",
                    meta = "認証コード ・ Apple ・ 2分前",
                    onCopy = { copy(ctx, "482913") },
                    modifier = Modifier.padding(horizontal = Sumi.spacing.card).padding(bottom = Sumi.spacing.s2),
                )
            }
            items(mails.size) { i ->
                val m = mails[i]
                if (i > 0 && mails[i - 1].unread && !m.unread) {
                    Text(
                        "読むだけ",
                        style = Sumi.type.caption,
                        color = Sumi.colors.textSecondary,
                        modifier = Modifier.padding(start = Sumi.spacing.screen, top = Sumi.spacing.s5),
                    )
                }
                MessageRow(
                    sender = m.sender, subject = m.subject, snippet = m.snippet, time = m.time,
                    unread = m.unread, onClick = {},
                )
            }
            item { Spacer(Modifier.height(100.dp)) }
        }
        BottomTabBar(
            items = listOf("受信箱", "やること", "整理"),
            selectedIndex = tab,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
            action = { SumiFab(SumiIcons.Pencil, contentDescription = "書く", onClick = {}) },
        )
    }
}

@Composable
private fun FumiDetailSample() {
    val c = Sumi.colors
    Column(Modifier.fillMaxSize()) {
        TopBar(onBack = {}, center = "ogat4 宛 ・ 9:12")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s1),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("ご予約の確認(12/18 19:00)", style = Sumi.type.title, color = c.textPrimary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Avatar("歯")
                Column {
                    Text("歯科クリニック", style = Sumi.type.label.copy(lineHeight = Sumi.type.caption.lineHeight), color = c.textPrimary)
                    Text("yoyaku@example-dental.jp", style = Sumi.type.caption, color = c.textSecondary)
                }
            }
            SumiInfoCard("要約(Claude)") {
                Text("12/18(木)19:00 の予約確認。変更・キャンセルは前日 18時まで電話で。", style = Sumi.type.body, color = c.textPrimary)
            }
            SumiInfoCard("予定の候補", dot = c.info) {
                Text("歯医者 ・ 12/18(木) 19:00–20:00", style = Sumi.type.heading, color = c.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                    SumiButton("受け箱へ", {}, size = SumiButtonSize.Medium, variant = SumiButtonVariant.Tonal, modifier = Modifier.weight(1f))
                    SumiButton("追加", {}, size = SumiButtonSize.Medium, variant = SumiButtonVariant.Tonal, modifier = Modifier.weight(1f))
                }
            }
            NoticeBar("外部の画像 3件を止めています", actions = listOf(BarAction("表示") {}, BarAction("テキスト") {}))
            // HTML 本文の場所(実物は WebView。メールの見た目のまま白い地)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(Sumi.radius.md))
                    .background(Color(0xFFF6F5F2)),
                contentAlignment = Alignment.Center,
            ) {
                Text("ここに HTML 本文", style = Sumi.type.caption, color = Color(0xFF5C5C5C))
            }
        }
        BottomActionBar {
            SumiButton("転送", {}, variant = SumiButtonVariant.Tonal, modifier = Modifier.weight(1f))
            SumiButton("返信", {}, modifier = Modifier.weight(2f))
        }
    }
}

// ───────────── tane の画面案 ─────────────

@Composable
private fun TaneTodaySample() {
    var tab by remember { mutableIntStateOf(0) }
    val tasks = remember { mutableStateListOf("歯科の予約を返信する" to "メール", "猫のごはんを注文する" to "今日", "洗濯物をたたむ" to "今日") }
    val done = remember { mutableStateListOf(2) }
    var proposal by remember { mutableIntStateOf(0) } // 0=表示 1=反映した 2=見送った
    var adding by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 100.dp)) {
            ScreenHeader(title = "今日", subtitle = "12月26日 土曜日") {
                SumiIconButton(SumiIcons.More, contentDescription = "設定", onClick = {})
            }
            tasks.forEachIndexed { i, (title, meta) ->
                TaskRow(title, i in done, { if (it) done.add(i) else done.remove(i) }, meta = meta)
            }
            if (adding) {
                AddTaskBar(
                    onAdd = { tasks.add(it to "今日"); adding = false },
                    modifier = Modifier.padding(horizontal = Sumi.spacing.card, vertical = Sumi.spacing.s2),
                )
            }
            Column(Modifier.padding(horizontal = Sumi.spacing.card).padding(top = Sumi.spacing.s4)) {
                when (proposal) {
                    0 -> ProposalCard(
                        kind = "予定", title = "箱根の宿を予定に入れる", reason = "1/10 15:00。宿のメールから",
                        onAccept = { proposal = 1 }, onDismiss = { proposal = 2 },
                    )
                    1 -> ResultBar("予定に入れました", action = BarAction("元に戻す") { proposal = 0 })
                    else -> ResultBar(
                        "提案を見送りました", detail = "予定は元のままです", result = SumiResult.Waiting,
                        action = BarAction("もう一度見る") { proposal = 0 },
                    )
                }
            }
            ProgressCard(
                "写真を現像中", "12枚中5枚。あと約1分", 5f / 12f,
                Modifier.padding(horizontal = Sumi.spacing.screen).padding(top = Sumi.spacing.s4),
            )
        }
        BottomTabBar(
            items = listOf("今日", "予定", "すべて"),
            selectedIndex = tab,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
            action = { SumiFab(SumiIcons.Plus, contentDescription = "追加", onClick = { adding = !adding }) },
        )
    }
}
