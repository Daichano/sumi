package com.daichano.sumi

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * sumi の線アイコン(24 グリッド・線幅 1.5〜2)。色は Icon の tint で付ける。
 * 形は Hugeicons の無料版(MIT、licenses/hugeicons-MIT.md)。足すときも同じ所から取る。
 */
object SumiIcons {
    val Back: ImageVector by lazy {
        line(
            "Back",
            "M15 6C15 6 9.00001 10.4189 9 12C8.99999 13.5812 15 18 15 18",
        )
    }
    val Forward: ImageVector by lazy {
        line(
            "Forward",
            "M9.00005 6C9.00005 6 15 10.4189 15 12C15 13.5812 9 18 9 18",
        )
    }
    val ChevronDown: ImageVector by lazy {
        line(
            "ChevronDown",
            "M18 9.00005C18 9.00005 13.5811 15 12 15C10.4188 15 6 9 6 9",
        )
    }
    val Plus: ImageVector by lazy {
        line(
            "Plus",
            "M12 4V20M20 12H4",
        )
    }
    val Close: ImageVector by lazy {
        line(
            "Close",
            "M18.9991 19L5 5.00098",
            "M19 5L5.00092 18.999",
        )
    }
    val Check: ImageVector by lazy {
        line(
            "Check",
            "M5 14L8.5 17.5L19 6.5",
            width = 2f,
        )
    }
    /** 新規作成(ペン)。 */
    val Pencil: ImageVector by lazy {
        line(
            "Pencil",
            "M16.4249 4.60509L17.4149 3.6151C18.2351 2.79497 19.5648 2.79497 20.3849 3.6151C21.205 4.43524 21.205 5.76493 20.3849 6.58507L19.3949 7.57506M16.4249 4.60509L9.76558 11.2644C9.25807 11.772 8.89804 12.4078 8.72397 13.1041L8 16L10.8959 15.276C11.5922 15.102 12.228 14.7419 12.7356 14.2344L19.3949 7.57506M16.4249 4.60509L19.3949 7.57506",
            "M18.9999 13.5C18.9999 16.7875 18.9999 18.4312 18.092 19.5376C17.9258 19.7401 17.7401 19.9258 17.5375 20.092C16.4312 21 14.7874 21 11.4999 21H11C7.22876 21 5.34316 21 4.17159 19.8284C3.00003 18.6569 3 16.7712 3 13V12.5C3 9.21252 3 7.56879 3.90794 6.46244C4.07417 6.2599 4.2599 6.07417 4.46244 5.90794C5.56879 5 7.21252 5 10.5 5",
        )
    }
    val Search: ImageVector by lazy {
        line(
            "Search",
            "M17 17L21 21",
            "M19 11C19 6.58172 15.4183 3 11 3C6.58172 3 3 6.58172 3 11C3 15.4183 6.58172 19 11 19C15.4183 19 19 15.4183 19 11Z",
        )
    }
    /** 設定・その他。 */
    val More: ImageVector by lazy {
        line(
            "More",
            "M6.00449 12.5V12M18.0045 12.5V12M12.0045 12.5V12M7.00449 12.5C7.00449 11.9477 6.55677 11.5 6.00449 11.5C5.4522 11.5 5.00449 11.9477 5.00449 12.5C5.00449 13.0523 5.4522 13.5 6.00449 13.5C6.55677 13.5 7.00449 13.0523 7.00449 12.5ZM19.0045 12.5C19.0045 11.9477 18.5568 11.5 18.0045 11.5C17.4522 11.5 17.0045 11.9477 17.0045 12.5C17.0045 13.0523 17.4522 13.5 18.0045 13.5C18.5568 13.5 19.0045 13.0523 19.0045 12.5ZM13.0045 12.5C13.0045 11.9477 12.5568 11.5 12.0045 11.5C11.4522 11.5 11.0045 11.9477 11.0045 12.5C11.0045 13.0523 11.4522 13.5 12.0045 13.5C12.5568 13.5 13.0045 13.0523 13.0045 12.5Z",
        )
    }
    /** Claude の提案の印。 */
    val Sparkles: ImageVector by lazy {
        line(
            "Sparkles",
            "M15 2L15.5387 4.39157C15.9957 6.42015 17.5798 8.00431 19.6084 8.46127L22 9L19.6084 9.53873C17.5798 9.99569 15.9957 11.5798 15.5387 13.6084L15 16L14.4613 13.6084C14.0043 11.5798 12.4202 9.99569 10.3916 9.53873L8 9L10.3916 8.46127C12.4201 8.00431 14.0043 6.42015 14.4613 4.39158L15 2Z",
            "M7 12L7.38481 13.7083C7.71121 15.1572 8.84275 16.2888 10.2917 16.6152L12 17L10.2917 17.3848C8.84275 17.7112 7.71121 18.8427 7.38481 20.2917L7 22L6.61519 20.2917C6.28879 18.8427 5.15725 17.7112 3.70827 17.3848L2 17L3.70827 16.6152C5.15725 16.2888 6.28879 15.1573 6.61519 13.7083L7 12Z",
        )
    }
}

private fun line(name: String, vararg paths: String, width: Float = 1.5f): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        paths.forEach {
            addPath(
                pathData = addPathNodes(it),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()
