package com.daichano.sumi

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalTextApi::class)
private fun google(weight: FontWeight) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/**
 * 英数字は Google Sans Flex(OFL。APK に同梱、約 150KB)。日本語は入っていないので端末の標準フォントで出る。
 * 太さは 400(ふつう)・500(見出し)・600(強調・ボタン)。
 */
val SumiSans: FontFamily = FontFamily(
    google(FontWeight.Normal),
    google(FontWeight.Medium),
    google(FontWeight.SemiBold),
    google(FontWeight.Bold),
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
    spacing: TextUnit = 0.em,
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
    /** 画面の見出し(受信箱・今日)と時計。数字は桁そろえ。 */
    val display: TextStyle,
    /** 詳細の題名・提案の題名。 */
    val title: TextStyle,
    /** カードの題名・セクション見出し。 */
    val heading: TextStyle,
    /** 本文。 */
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

fun sumiTypography(family: FontFamily = SumiSans) = SumiTypography(
    display = style(family, 34, 1.2, FontWeight.Medium, tnum = true),
    title = style(family, 26, 1.3, FontWeight.Medium),
    heading = style(family, 18, 1.4, FontWeight.Medium),
    body = style(family, 16, 1.7, FontWeight.Normal),
    bodyLong = style(family, 18, 1.6, FontWeight.Normal),
    list = style(family, 16, 1.4, FontWeight.Normal),
    label = style(family, 15, 1.2, FontWeight.SemiBold),
    caption = style(family, 14, 1.5, FontWeight.Normal),
    tag = style(family, 13, 1.6, FontWeight.Medium),
    numeric = style(family, 14, 1.5, FontWeight.Normal, tnum = true),
)
