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
import com.daichano.sumi.ScreenHeader
import com.daichano.sumi.SegmentedControl
import com.daichano.sumi.Sumi
import com.daichano.sumi.SumiButton
import com.daichano.sumi.SumiButtonSize
import com.daichano.sumi.SumiButtonVariant
import com.daichano.sumi.SumiCard
import com.daichano.sumi.SumiCardVariant
import com.daichano.sumi.SumiChip
import com.daichano.sumi.SumiChipRow
import com.daichano.sumi.SumiDivider
import com.daichano.sumi.SumiFab
import com.daichano.sumi.SumiIcons
import com.daichano.sumi.SumiInfoCard
import com.daichano.sumi.SumiPalette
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
            var palette by rememberSaveable { mutableStateOf(SumiPalette.Amber) }
            SumiTheme(palette) {
                Catalog(palette, { palette = it })
            }
        }
    }
}

@Composable
private fun Catalog(palette: SumiPalette, onPalette: (SumiPalette) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(
        Modifier
            .fillMaxSize()
            .background(Sumi.colors.bg)
            .statusBarsPadding(),
    ) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> PartsScreen()
                1 -> PhotoSample()
                2 -> FumiInboxSample()
                3 -> FumiDetailSample()
                else -> TaneTodaySample()
            }
        }
        // 色の見比べ。どの画面でもその場で替わる
        SumiChipRow(Modifier.background(Sumi.colors.bg)) {
            SumiPalette.entries.forEach { p -> SumiChip(p.label, selected = p == palette, onClick = { onPalette(p) }) }
        }
        BottomTabBar(
            items = listOf("部品", "写真", "受信箱", "メール", "今日"),
            selectedIndex = tab,
            onSelect = { tab = it },
            badges = mapOf(2 to 12),
            modifier = Modifier.navigationBarsPadding(),
        )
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
        ScreenHeader(title = "部品", overline = "sumi 見本 v${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_SHA})")

        Group("色") {
            val swatches = listOf(
                "bg" to c.bg, "surface" to c.surface, "raised" to c.surfaceRaised, "overlay" to c.surfaceOverlay,
                "outline" to c.outline, "text-1" to c.textPrimary, "text-2" to c.textSecondary, "text-3" to c.textTertiary,
                "accent" to c.accent, "danger" to c.danger, "info" to c.info, "disabled" to c.textDisabled,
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
            Sample("display", t.display, "12:48")
            Sample("title", t.title, "受け箱")
            Sample("heading", t.heading, "歯医者の予約")
            Sample("body", t.body, "直してから入れる。勝手には入りません。")
            Sample("list", t.list, "請求書の PDF を確認する")
            Sample("label", t.label, "カレンダーに追加")
            Sample("caption", t.caption, "from fumi ・ 12/18")
        }

        Group("ボタン") {
            SumiButton("カレンダーに追加", onClick = {}, block = true)
            Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                SumiButton("受け箱へ送る", onClick = {}, variant = SumiButtonVariant.Outlined, modifier = Modifier.weight(1f))
                SumiButton("あとで", onClick = {}, variant = SumiButtonVariant.Text)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                SumiButton("送信中", onClick = {}, loading = true)
                SumiButton("押せない", onClick = {}, enabled = false, variant = SumiButtonVariant.Outlined)
                SumiButton("小", onClick = {}, size = SumiButtonSize.Small, variant = SumiButtonVariant.Outlined)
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
            SumiInfoCard("予定の候補", variant = SumiCardVariant.Outlined, dot = c.info) {
                Text("歯医者 ・ 12/18(木) 19:00–20:00", style = Sumi.type.heading, color = c.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                    SumiButton("受け箱へ送る", {}, variant = SumiButtonVariant.Outlined, modifier = Modifier.weight(1f))
                    SumiButton("カレンダーに追加", {}, modifier = Modifier.weight(1.4f))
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

private data class Mail(
    val sender: String, val account: String, val time: String, val subject: String, val snippet: String,
    val unread: Boolean, val importance: Int, val tags: List<Pair<String, SumiTone>>,
)

private val mails = listOf(
    Mail("歯科クリニック", "ogat4", "9:12", "ご予約の確認(12/18 19:00)", "12/18 19:00 の予約確認。変更は前日まで。", true, 3,
        listOf("要返信" to SumiTone.Accent, "予定の候補" to SumiTone.Info)),
    Mail("Hilton Honors", "icloud", "8:40", "ご利用明細のお知らせ", "12月分の明細が確定。引き落としは 1/10。", true, 2,
        listOf("支払い" to SumiTone.Danger)),
    Mail("箱根の宿", "ogat4", "12/9", "ご宿泊のご案内", "1/10 15:00 チェックイン。駐車場あり。", false, 0,
        listOf("予定の候補" to SumiTone.Info)),
)

@Composable
private fun FumiInboxSample() {
    val ctx = LocalContext.current
    var account by remember { mutableIntStateOf(0) }
    var seg by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize()) {
            item { ScreenHeader(title = "受信箱", overline = "fumi", count = 12) }
            item {
                SumiChipRow(Modifier.padding(bottom = 10.dp)) {
                    listOf("すべて", "icloud", "ogat4").forEachIndexed { i, s ->
                        SumiChip(s, selected = account == i, onClick = { account = i })
                    }
                }
            }
            item {
                SegmentedControl(
                    listOf("要対応", "通知", "広告", "すべて"), seg, { seg = it },
                    modifier = Modifier.padding(horizontal = Sumi.spacing.screen).padding(bottom = 10.dp),
                )
            }
            item {
                OtpCard(
                    code = "482913",
                    meta = "認証コード ・ Apple ・ 2分前",
                    onCopy = { copy(ctx, "482913") },
                    modifier = Modifier.padding(horizontal = Sumi.spacing.screen).padding(bottom = Sumi.spacing.s2),
                )
            }
            items(mails.size) { i ->
                val m = mails[i]
                MessageRow(
                    sender = m.sender, subject = m.subject, snippet = m.snippet, time = m.time,
                    unread = m.unread, importance = m.importance, account = m.account, onClick = {},
                    tags = { m.tags.forEach { (t, tone) -> SumiTag(t, tone = tone) } },
                )
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
        SumiFab(
            SumiIcons.Pencil, contentDescription = "新規作成", onClick = {},
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = Sumi.spacing.screen, bottom = Sumi.spacing.s6),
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
            SumiInfoCard("予定の候補", variant = SumiCardVariant.Outlined, dot = c.info) {
                Text("歯医者 ・ 12/18(木) 19:00–20:00", style = Sumi.type.heading, color = c.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(Sumi.spacing.s2)) {
                    SumiButton("受け箱へ送る", {}, variant = SumiButtonVariant.Outlined, modifier = Modifier.weight(1f))
                    SumiButton("カレンダーに追加", {}, variant = SumiButtonVariant.Outlined, modifier = Modifier.weight(1.4f))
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
            SumiButton("転送", {}, variant = SumiButtonVariant.Outlined, modifier = Modifier.weight(1f))
            SumiButton("返信", {}, modifier = Modifier.weight(2f))
        }
    }
}

// ───────────── tane の画面案 ─────────────

@Composable
private fun TaneTodaySample() {
    val c = Sumi.colors
    val tasks = remember {
        mutableStateListOf(
            Triple("請求書の PDF を確認する", "期限切れ ・ 12/10", true),
            Triple("歯医者の予約を入れる", "今日", false),
            Triple("箱根の宿に駐車場を確認", "今日 ・ fumi から", false),
        )
    }
    val done = remember { mutableStateListOf<Int>() }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "今日", overline = "tane", count = tasks.size - done.size)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            CollapsibleSection("期限切れ", count = 1, titleColor = c.danger) {
                TaskRow(
                    tasks[0].first, 0 in done, { if (it) done.add(0) else done.remove(0) },
                    meta = tasks[0].second, metaColor = c.danger,
                )
            }
            CollapsibleSection("今日", count = 2) {
                for (i in 1..2) {
                    TaskRow(
                        tasks[i].first, i in done, { if (it) done.add(i) else done.remove(i) },
                        meta = tasks[i].second,
                        tags = if (i == 2) ({ SumiTag("提案", tone = SumiTone.Info) }) else null,
                    )
                }
            }
            CollapsibleSection("完了", count = done.size, initiallyOpen = false) {
                if (done.isEmpty()) {
                    Text(
                        "まだありません",
                        style = Sumi.type.caption,
                        color = c.textTertiary,
                        modifier = Modifier.padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s2),
                    )
                }
            }
        }
        AddTaskBar(
            onAdd = { tasks.add(Triple(it, "今日", false)) },
            modifier = Modifier.padding(horizontal = Sumi.spacing.screen, vertical = Sumi.spacing.s3),
        )
    }
}
