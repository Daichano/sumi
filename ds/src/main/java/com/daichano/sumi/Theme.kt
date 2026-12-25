package com.daichano.sumi

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** sumi の色(tokens.json と同じ値)。ダークのみ。画面は中立色だけで作り、色は Claude の提案と警告にだけ付ける。 */
@Immutable
data class SumiColors(
    val bg: Color = Color(0xFF0E0F11),
    val surface: Color = Color(0xFF1A1B1E),
    val surfaceRaised: Color = Color(0xFF26282C),
    val surfaceOverlay: Color = Color(0xFF3A3D43),
    val outline: Color = Color(0xFF2E3035),
    val textPrimary: Color = Color(0xFFEDEEF0),
    val textSecondary: Color = Color(0xFF9FA3AB),
    val textTertiary: Color = Color(0xFF8D919A),
    val textDisabled: Color = Color(0xFF6B6F77),
    /** 白。主ボタン・完了・未読・進み具合 だけ。 */
    val accent: Color = Color(0xFFEDEEF0),
    val onAccent: Color = Color(0xFF121316),
    val accentMuted: Color = Color(0x1FEDEEF0), // 0.12
    /** Claude が考えたものの印。提案の札と、提案カードの地([claudeMuted])だけ。 */
    val claude: Color = Color(0xFF9DB8FF),
    val claudeMuted: Color = Color(0xFF252C45),
    val danger: Color = Color(0xFFF29A8E),
    val dangerMuted: Color = Color(0x24F29A8E), // 0.14
    /** 予定・メール由来の印。色は付けず、少し明るい灰にする。 */
    val info: Color = Color(0xFFC3C7CF),
    val infoMuted: Color = Color(0x1FC3C7CF), // 0.12
    /** 写真の上に載せる部品の地。 */
    val scrim: Color = Color(0xDB26282C), // 0.86
)

/** 4dp 刻みの余白。[screen] は文字の左右(カバー画面 24 / 内画面 32)、[card] は面の左右(12 / 20)。 */
@Immutable
data class SumiSpacing(
    val s1: Dp = 4.dp,
    val s2: Dp = 8.dp,
    val s3: Dp = 12.dp,
    val s4: Dp = 16.dp,
    val s5: Dp = 20.dp,
    val s6: Dp = 24.dp,
    val s8: Dp = 32.dp,
    val s12: Dp = 48.dp,
    val screen: Dp = 24.dp,
    val card: Dp = 12.dp,
)

@Immutable
data class SumiRadius(
    val xs: Dp = 8.dp,
    val sm: Dp = 16.dp,
    val md: Dp = 22.dp,
    val lg: Dp = 28.dp,
    val xl: Dp = 32.dp,
    val full: Dp = 9999.dp,
)

object SumiOpacity {
    const val disabled = 0.38f
    const val loading = 0.6f
}

val LocalSumiColors = staticCompositionLocalOf { SumiColors() }
val LocalSumiSpacing = staticCompositionLocalOf { SumiSpacing() }
val LocalSumiRadius = staticCompositionLocalOf { SumiRadius() }
val LocalSumiType = staticCompositionLocalOf { sumiTypography() }

/** 画面から sumi のトークンを読む入口。例: `Sumi.colors.accent`、`Sumi.type.body`。 */
object Sumi {
    val colors: SumiColors
        @Composable @ReadOnlyComposable get() = LocalSumiColors.current
    val spacing: SumiSpacing
        @Composable @ReadOnlyComposable get() = LocalSumiSpacing.current
    val radius: SumiRadius
        @Composable @ReadOnlyComposable get() = LocalSumiRadius.current
    val type: SumiTypography
        @Composable @ReadOnlyComposable get() = LocalSumiType.current
}

/**
 * 全アプリ共通のテーマ。ダイナミックカラーは使わない。
 * M3 の部品を使っても sumi の色になるよう、colorScheme も対応させる。
 */
@Composable
fun SumiTheme(content: @Composable () -> Unit) {
    val colors = SumiColors()
    val type = sumiTypography()
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    val spacing = if (wide) SumiSpacing(screen = 32.dp, card = 20.dp) else SumiSpacing()
    val radius = SumiRadius()

    val scheme = darkColorScheme(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        primaryContainer = colors.accentMuted,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.textSecondary,
        onSecondary = colors.bg,
        secondaryContainer = colors.surfaceOverlay,
        onSecondaryContainer = colors.textPrimary,
        tertiary = colors.textSecondary,
        onTertiary = colors.bg,
        tertiaryContainer = colors.surfaceOverlay,
        onTertiaryContainer = colors.textPrimary,
        surfaceTint = colors.surface,
        inversePrimary = colors.bg,
        background = colors.bg,
        onBackground = colors.textPrimary,
        surface = colors.bg,
        onSurface = colors.textPrimary,
        surfaceVariant = colors.surface,
        onSurfaceVariant = colors.textSecondary,
        surfaceContainerLowest = colors.bg,
        surfaceContainerLow = colors.surface,
        surfaceContainer = colors.surface,
        surfaceContainerHigh = colors.surfaceRaised,
        surfaceContainerHighest = colors.surfaceOverlay,
        surfaceBright = colors.surfaceOverlay,
        surfaceDim = colors.bg,
        inverseSurface = colors.textPrimary,
        inverseOnSurface = colors.bg,
        outline = colors.outline,
        outlineVariant = colors.outline,
        error = colors.danger,
        onError = colors.bg,
        errorContainer = colors.dangerMuted,
        onErrorContainer = colors.danger,
        scrim = Color(0x99000000),
    )
    val typography = Typography(
        displayLarge = type.display,
        displayMedium = type.display,
        displaySmall = type.display,
        headlineLarge = type.display,
        headlineMedium = type.title,
        headlineSmall = type.title,
        titleLarge = type.title,
        titleMedium = type.heading,
        titleSmall = type.label,
        bodyLarge = type.body,
        bodyMedium = type.caption,
        bodySmall = type.caption,
        labelLarge = type.label,
        labelMedium = type.caption,
        labelSmall = type.caption,
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(radius.xs),
        small = RoundedCornerShape(radius.sm),
        medium = RoundedCornerShape(radius.md),
        large = RoundedCornerShape(radius.lg),
        extraLarge = RoundedCornerShape(radius.xl),
    )

    CompositionLocalProvider(
        LocalSumiColors provides colors,
        LocalSumiSpacing provides spacing,
        LocalSumiRadius provides radius,
        LocalSumiType provides type,
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes) {
            CompositionLocalProvider(
                LocalContentColor provides colors.textPrimary,
                LocalTextStyle provides type.body,
                content = content,
            )
        }
    }
}
