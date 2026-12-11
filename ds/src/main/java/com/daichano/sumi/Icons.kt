package com.daichano.sumi

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** sumi の線アイコン(24 グリッド・線幅 1.8)。色は Icon の tint で付ける。 */
object SumiIcons {
    val Back: ImageVector by lazy { line("Back") { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) } }
    val Forward: ImageVector by lazy { line("Forward") { moveTo(9f, 5f); lineTo(16f, 12f); lineTo(9f, 19f) } }
    val ChevronDown: ImageVector by lazy { line("ChevronDown") { moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f) } }
    val Plus: ImageVector by lazy {
        line("Plus", 2f) { moveTo(12f, 5f); lineTo(12f, 19f); moveTo(5f, 12f); lineTo(19f, 12f) }
    }
    val Close: ImageVector by lazy {
        line("Close") { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
    }
    val Check: ImageVector by lazy { line("Check", 2f) { moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7.5f) } }
    /** 新規作成(ペン)。 */
    val Pencil: ImageVector by lazy {
        line("Pencil", 2f) {
            moveTo(4f, 20f); lineTo(8f, 20f); lineTo(19f, 9f); lineTo(15f, 5f); lineTo(4f, 16f); close()
        }
    }
    val Search: ImageVector by lazy {
        line("Search") {
            moveTo(15.5f, 15.5f); lineTo(20f, 20f)
            moveTo(17f, 10.5f)
            arcTo(6.5f, 6.5f, 0f, true, true, 4f, 10.5f)
            arcTo(6.5f, 6.5f, 0f, true, true, 17f, 10.5f)
        }
    }
    val More: ImageVector by lazy {
        line("More", 2.6f) {
            moveTo(6f, 12f); lineTo(6.01f, 12f)
            moveTo(12f, 12f); lineTo(12.01f, 12f)
            moveTo(18f, 12f); lineTo(18.01f, 12f)
        }
    }
}

private fun line(name: String, width: Float = 1.8f, block: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = width,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = block,
    ).build()
