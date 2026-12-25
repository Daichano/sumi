# sumi(共通デザインシステムの Compose 版)

全自作アプリが git submodule で取り込む部品ライブラリと、見本アプリ。使い方は README.md。

## 守ること

- 色・文字・余白・角丸の値は、デザインシステム「sumi」(https://claude.ai/artifact/7imswinKXLQNcqiSEUpoy1)の tokens.json と同じにする。変えるときは両方を直す
- 画面は白・灰・黒だけで作る。色は Claude の提案(claude)と警告(danger)だけ。白い塗りボタンは1画面に1つ(下のタブの横の丸ボタンは数えない)
- 線と枠はできるだけ引かず、余白と文字の大きさで分ける
- 部品を足したら、`catalog/` の見本にも足す(実機で確かめる場所はここ)
- アプリ固有の部品はここに入れない。2つ以上のアプリで使うものだけ
- 互換を壊す変更(引数の削除・名前の変更)をしたら、取り込んでいる各アプリの直しも同じ日にやる
- 有料 API・有料サービスは使わない

## ビルドと配布(スキル android-app-from-phone の hb-raw 方式)

- `main` に push → `.github/workflows/build.yml` が `:catalog:assembleRelease` → Release `v0.1.<run>` に `sumi-catalog-0.1.<run>.apk`
- Gradle wrapper はコミットしない(CI で Gradle 8.11.1 を指定)
- 見本アプリの鍵 `keystore/catalog.p12` はパスワードごとリポジトリにある(権限もデータも持たない見本だけの例外)。作り直さない

## 運用ルール

- 報告は短く、結論から。新しい版:できたこと → 入っている機能 → 実機で確認してほしいこと → URL 2つ
  - https://github.com/Daichano/sumi/releases/tag/v0.1.<run>
  - https://github.com/Daichano/sumi/releases/download/v0.1.<run>/sumi-catalog-0.1.<run>.apk
- 見本アプリの画面が変わったら、同じコミットで `docs/MANUAL.md` を改版する
- 質問は選択式にする
