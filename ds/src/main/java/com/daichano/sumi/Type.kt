package com.daichano.sumi

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)
private val notoJp = GoogleFont("Noto Sans JP")

/**
 * Noto Sans JP(Google Fonts のダウンロード型)。APK に入れないので軽い。
 * 初回は端末が取りに行き、取れないあいだは端末の標準フォントで出る。
 * 太さは 400 と 700 が基本。500 は枠線ボタンとタブの非選択だけ。
 */
val NotoSansJp: FontFamily = FontFamily(
    Font(googleFont = notoJp, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = notoJp, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = notoJp, fontProvider = provider, weight = FontWeight.Bold),
)

private val centered = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    family: FontFamily,
    size: Int,
    lineHeight: Double,
    weight: FontWeight,
    spacing: TextUnit = 0.02.em,
    tnum: Boolean = false,
) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = lineHeight.em,
    letterSpacing = spacing,
    fontWeight = weight,
    fontFeatureSettings = if (tnum) "tnum" else null,
    lineHeightStyle = centered,
)

/** sumi の文字(tokens.json の Text グループ)。14sp 未満は使わない(タグだけ 13sp)。 */
@Immutable
data class SumiTypography(
    /** niwa の時計など。数字は桁そろえ。 */
    val display: TextStyle,
    /** 画面の見出し。 */
    val title: TextStyle,
    /** カードの題名・セクション見出し。 */
    val heading: TextStyle,
    /** 本文(DADS Std-16N-170)。 */
    val body: TextStyle,
    /** 長文。Fold の内画面。 */
    val bodyLong: TextStyle,
    /** タスク行・メール一覧。 */
    val list: TextStyle,
    /** ボタン・タブ。 */
    val label: TextStyle,
    /** メタ情報。 */
    val caption: TextStyle,
    /** タグ(要返信・支払い など)。 */
    val tag: TextStyle,
    /** 時刻・件数・認証コードなど、桁をそろえたい数字。 */
    val numeric: TextStyle,
)

fun sumiTypography(family: FontFamily = NotoSansJp) = SumiTypography(
    display = style(family, 32, 1.4, FontWeight.Bold, spacing = 0.01.em, tnum = true),
    title = style(family, 22, 1.5, FontWeight.Bold),
    heading = style(family, 17, 1.5, FontWeight.Bold),
    body = style(family, 16, 1.7, FontWeight.Normal),
    bodyLong = style(family, 18, 1.6, FontWeight.Normal),
    list = style(family, 16, 1.3, FontWeight.Normal),
    label = style(family, 15, 1.0, FontWeight.Bold),
    caption = style(family, 14, 1.5, FontWeight.Normal),
    tag = style(family, 13, 1.6, FontWeight.Bold),
    numeric = style(family, 14, 1.5, FontWeight.Normal, tnum = true),
)
