# sumi(Compose 版)

自作 Android アプリ(fumi・tane・niwa・hb-raw・tomoshibi)が共通で使う、見た目の決まりと部品。黒に近い地に白と灰だけで作り、余白と文字の大きさで見せる。色が付くのは Claude の提案と警告だけ。

- 決まりの正本: デザインシステム「sumi」 https://claude.ai/artifact/7imswinKXLQNcqiSEUpoy1
- 画面案: キャンバス「自作アプリ 共通デザイン案」 https://claude.ai/artifact/UqBq46bzM3YwBXmUFYbdKS
- 値(色・文字・余白・角丸)は上の tokens.json と同じ。変えるときは両方を同時に直す

## 構成

| 場所 | 中身 |
|---|---|
| `ds/` | ライブラリ本体(`com.daichano.sumi`) |
| `catalog/` | 見本アプリ「sumi 見本」。部品の一覧と fumi・tane の画面案を実機で見る |

## アプリへの取り込み方(git submodule)

1. アプリのリポジトリで `git submodule add https://github.com/Daichano/sumi sumi`
2. `settings.gradle.kts` に追加

   ```kotlin
   include(":sumi")
   project(":sumi").projectDir = file("sumi/ds")
   ```

3. ルートの `build.gradle.kts` の plugins に `id("com.android.library") version "8.7.3" apply false` を追加
4. `app/build.gradle.kts` の dependencies に `implementation(project(":sumi"))`
5. Actions の checkout に `submodules: true`(fumi は設定済み)
6. sumi を新しくするときは、アプリ側で `git submodule update --remote sumi` してコミット

AGP・Kotlin・Compose BOM の版はアプリとそろえる(いまは AGP 8.7.3 / Kotlin 2.1.0 / BOM 2024.12.01)。

## 使い方

```kotlin
setContent {
    SumiTheme {
        // 色・文字・余白は Sumi から読む
        Text("受信箱", style = Sumi.type.title, color = Sumi.colors.textPrimary)
        SumiButton("カレンダーに追加", onClick = { … })
    }
}
```

- `Sumi.colors` / `Sumi.type` / `Sumi.spacing` / `Sumi.radius`、`SumiOpacity`
- `Sumi.spacing.screen` は画面の左右の余白(幅 600dp 未満 24dp、以上 32dp。Fold の内画面で自動で広がる)。面を置くときは `Sumi.spacing.card`(12dp / 20dp)
- M3 の部品を使っても sumi の色になる(colorScheme を対応させてある)。ダイナミックカラーは使わない
- 英数字は Google Sans Flex(同梱、約 150KB)。日本語は端末の標準フォント

## 部品

| 部品 | 使う所 |
|---|---|
| `SumiButton`(Filled / Tonal / Text、Large 56・Medium 48・Small 40) | 塗りは1画面に1つ |
| `SumiIconButton`・`SumiFab`・`SumiButtonRow` | 戻る・閉じる、画面右下の主操作 |
| `TaskCheck` | 丸チェック。完了で白く塗られて弾み、軽く振動 |
| `CollapsibleSection` | 「期限切れ / 今日 / 完了」の折りたたみ見出し |
| `AddTaskBar` | 画面下の「+ タスクを追加」 |
| `SumiTextField` | ラベル・補足・エラー付きの入力欄 |
| `SumiSwitchRow` | オン・オフの行 |
| `SumiChip`・`SumiChipRow` | 絞り込み(すべて / icloud / ogat4) |
| `SegmentedControl` | 要対応 / 通知 / 広告 / すべて |
| `BottomTabBar`・`SideNav` | 下の丸いタブ(action に `SumiFab` を渡すと右に並ぶ)、Fold 内画面の左列 |
| `SumiCard`・`SumiInfoCard` | カード、見出し付きカード(要約・予定の候補) |
| `SumiTag`(Accent / Danger / Info / Neutral)・`Dot`・`Avatar` | 要返信・支払い・予定の候補、小さな印 |
| `SumiListRow`・`MessageRow`・`TaskRow` | 一覧の行(メール・タスク) |
| `ProposalCard`・`ClaudeCard`・`ClaudeLabel` | Claude の提案。反映する / 直す / 見送る。反映するまで何も変えない |
| `CompareView`・`PhotoLabel` | 今と提案の見比べ(押して切り替え)、写真の上の文字 |
| `PhotoTile`・`SelectionBar` | 写真の一覧、長押しで選択、選択中の上の帯 |
| `SumiSlider` | 調整。変えた項目だけ印、名前の 2 回押しで戻す |
| `UndoBar`・`ResultBar`・`ProgressCard` | 元に戻す(4 秒)、完了・失敗・送信待ち、進み具合 |
| `OtpCard`・`formatOtp` | 認証コードのカード |
| `NoticeBar`・`BarAction` | HTML 表示枠の上の帯(外部の画像 N件を止めています / 表示 / テキスト) |
| `ScreenHeader`・`TopBar`・`BottomActionBar`・`EmptyState`・`SumiDivider` | 画面の枠 |
| `SumiIcons` | 線アイコン(戻る・進む・下向き・追加・閉じる・チェック・ペン・検索・その他) |

## tokens.json にない値

- `infoMuted`(info の 12%):タグ「予定の候補」の地
- タグの文字 13sp(画面案どおり。ほかは 14sp 未満を使わない)
- `scrim`(surface-raised の 86%):写真の上に載せるボタンの地

## 同梱しているもの

- Google Sans Flex(SIL OFL 1.1)`ds/licenses/google-sans-flex-OFL.txt`
- Hugeicons 無料版の形(MIT)`ds/licenses/hugeicons-MIT.md`
