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

/** sumi の色(tokens.json と同じ値)。ダークのみ。 */
@Immutable
data class SumiColors(
    val bg: Color = Color(0xFF16171A),
    val surface: Color = Color(0xFF1F2125),
    val surfaceRaised: Color = Color(0xFF25272C),
    val surfaceOverlay: Color = Color(0xFF2C2E33),
    val outline: Color = Color(0xFF33363B),
    val textPrimary: Color = Color(0xFFE6E6E6),
    val textSecondary: Color = Color(0xFFA0A3A8),
    val textTertiary: Color = Color(0xFF8A8D93),
    val textDisabled: Color = Color(0xFF6E7178),
    /** 琥珀。押せる・選択中・完了・今日 だけ。 */
    val accent: Color = Color(0xFFF2B66D),
    val onAccent: Color = Color(0xFF16171A),
    val accentMuted: Color = Color(0x29F2B66D), // 0.16
    val danger: Color = Color(0xFFF29A8E),
    val dangerMuted: Color = Color(0x24F29A8E), // 0.14
    /** 予定・メール由来の印。面には使わない。 */
    val info: Color = Color(0xFF8CC0F2),
    val infoMuted: Color = Color(0x248CC0F2), // 0.14(タグの地だけ)
)

/**
 * 色の組み合わせ。見た目を決めるまでの見比べ用で、既定は今までどおりの琥珀。
 * 部品は [Sumi.colors] だけを読むので、ここを替えると全部品の色が変わる。
 */
enum class SumiPalette(val label: String, val colors: SumiColors) {
    Amber("琥珀(今)", SumiColors()),
    White(
        "白",
        SumiColors(
            bg = Color(0xFF0A0A0B), surface = Color(0xFF151517), surfaceRaised = Color(0xFF1C1C1F), surfaceOverlay = Color(0xFF2A2A2E),
            outline = Color(0xFF2E2E33), textPrimary = Color(0xFFFAFAFA), textSecondary = Color(0xFF9B9BA1), textTertiary = Color(0xFF85858C),
            accent = Color(0xFFFAFAFA), onAccent = Color(0xFF0A0A0B), accentMuted = Color(0x24FAFAFA),
        ),
    ),
    Iris(
        "青紫",
        SumiColors(
            bg = Color(0xFF0C0D13), surface = Color(0xFF161822), surfaceRaised = Color(0xFF1C1F2B), surfaceOverlay = Color(0xFF2A2D3B),
            outline = Color(0xFF2C3040), textPrimary = Color(0xFFF1F2F8), textSecondary = Color(0xFF9DA1B3), textTertiary = Color(0xFF858A9E),
            accent = Color(0xFFA3A9FF), onAccent = Color(0xFF12132A), accentMuted = Color(0x2EA3A9FF),
        ),
    ),
    Gauge(
        "計器",
        SumiColors(
            bg = Color(0xFF080B0C), surface = Color(0xFF10181A), surfaceRaised = Color(0xFF162023), surfaceOverlay = Color(0xFF223033),
            outline = Color(0xFF26363A), textPrimary = Color(0xFFE4F0F0), textSecondary = Color(0xFF86999B), textTertiary = Color(0xFF7A8D8F),
            accent = Color(0xFF6CF0E4), onAccent = Color(0xFF04201E), accentMuted = Color(0x296CF0E4),
        ),
    ),
}

/** 4dp 刻みの余白。[screen] は画面の左右(カバー画面 16 / 内画面 24)。 */
@Immutable
data class SumiSpacing(
    val s1: Dp = 4.dp,
    val s2: Dp = 8.dp,
    val s3: Dp = 12.dp,
    val s4: Dp = 16.dp,
    val s6: Dp = 24.dp,
    val s8: Dp = 32.dp,
    val s12: Dp = 48.dp,
    val screen: Dp = 16.dp,
)

@Immutable
data class SumiRadius(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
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
fun SumiTheme(palette: SumiPalette = SumiPalette.Amber, content: @Composable () -> Unit) {
    val colors = palette.colors
    val type = sumiTypography()
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    val spacing = SumiSpacing(screen = if (wide) 24.dp else 16.dp)
    val radius = SumiRadius()

    val scheme = darkColorScheme(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        primaryContainer = colors.accentMuted,
        onPrimaryContainer = colors.textPrimary,
        secondary = colors.textSecondary,
        onSecondary = colors.bg,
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
        displaySmall = type.display,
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
