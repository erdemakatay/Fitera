package com.fitera.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fitera.app.data.model.AppTheme
import com.fitera.app.ui.theme.FiteraTheme

/**
 * "FİTERA" logosu (decisions.md → F/16). Kaynak çizim: docs/design/fitera_logo.svg.
 *
 * Harfler [letterColor], İ'nin noktası [accentColor] ile çizilir; varsayılanlar temadan gelir,
 * böylece logo 4 temada da doğru renkte görünür. Boyut [width] ile verilir, yükseklik orana göre hesaplanır.
 */
@Composable
fun FiteraLogo(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    width: Dp = DefaultLogoWidth,
    letterColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val logo = remember(letterColor, accentColor) { buildFiteraLogo(letterColor, accentColor) }
    Image(
        painter = rememberVectorPainter(logo),
        contentDescription = contentDescription,
        modifier = modifier
            .width(width)
            .aspectRatio(ViewportWidth / ViewportHeight),
    )
}

private fun buildFiteraLogo(letterColor: Color, accentColor: Color): ImageVector =
    ImageVector.Builder(
        name = "FiteraLogo",
        defaultWidth = DefaultLogoWidth,
        defaultHeight = DefaultLogoWidth * (ViewportHeight / ViewportWidth),
        viewportWidth = ViewportWidth,
        viewportHeight = ViewportHeight,
    )
        .addPath(
            pathData = PathParser().parsePathString(LettersPath).toNodes(),
            pathFillType = PathFillType.EvenOdd,
            name = "letters",
            fill = SolidColor(letterColor),
        )
        .addPath(
            pathData = PathParser().parsePathString(DotPath).toNodes(),
            name = "dot",
            fill = SolidColor(accentColor),
        )
        .build()

/** Açılış ekranındaki logo genişliği; ekran 1 referans görselinden ölçüldü (telefon iç genişliği ≈ 393 dp). */
private val DefaultLogoWidth = 140.dp

private const val ViewportWidth = 490.4f
private const val ViewportHeight = 134f

// docs/design/fitera_logo.svg ile aynı veri. Değişirse ikisi birlikte güncellenir.
private const val LettersPath =
    "M46.03,34 L96,34 L85.2,54 L41.87,54 Z M152.27,54 L156.43,34 L229.6,34 L212,54 Z M20,134 L0,134 L20.83,34 L40.83,34 Z M33.93,94 L38.1,74 L71.2,74 L61.2,94 Z M112.83,34 L132.83,34 L112,134 L92,134 Z M240,134 L220,134 L240.83,34 L260.83,34 Z M171.83,58 L191.83,58 L176,134 L156,134 Z M300.8,54 L262.67,54 L266.83,34 L312,34 Z M279.2,94 L254.33,94 L258.5,74 L290.8,74 Z M328,134 L308,134 L328.83,34 L348.83,34 Z M356.43,34 L396,34 L410.4,49.2 L404.4,77.2 L384,98 L383.12,98 L396,134 L374,134 L360.74,98 L343.1,98 L347.27,78 L386,78 L386,54 L352.27,54 Z M470.8,134 L470.8,115.2 L442.4,115.2 L432,134 L412,134 L458,34 L484.8,34 L490.4,44 L490.4,134 Z M470.8,68 L463.6,68 L449.2,98 L470.8,98 Z M293.6,134 L245.2,134 L249.03,115.6 L292.8,115.6 Z"
private const val DotPath =
    "M119.92,0 L139.92,0 L136.17,18 L116.17,18 Z"

@Preview(backgroundColor = 0xFF0B0B0B, showBackground = true)
@Composable
private fun FiteraLogoPreview() {
    FiteraTheme(appTheme = AppTheme.ONYX) {
        FiteraLogo(contentDescription = null)
    }
}
