package kr.co.mky.smartsteps.core.designsystem.theme

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "색", widthDp = 400)
@Preview(name = "색, 다크", widthDp = 400, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ColorPreview() {
    PreviewColumn {
        val material = MaterialTheme.colorScheme
        val extra = SmartStepsTheme.colors

        ColorRow("background", material.background, material.onBackground)
        ColorRow("surface", material.surface, material.onSurface)
        ColorRow("on-surface-variant", material.surface, material.onSurfaceVariant)
        ColorRow("surface-container", material.surfaceContainer, material.onSurface)
        ColorRow("surface-container-high", material.surfaceContainerHigh, material.onSurface)
        ColorRow("inverse-surface", material.inverseSurface, material.inverseOnSurface)
        ColorRow("inverse-primary", material.inverseSurface, material.inversePrimary)
        ColorRow("primary", material.primary, material.onPrimary)
        ColorRow("primary-container", material.primaryContainer, material.onPrimaryContainer)
        ColorRow("error", material.error, material.onError)
        ColorRow("error-container", material.errorContainer, material.onErrorContainer)
        ColorRow("warning-container", extra.warningContainer, extra.onWarningContainer)
        ColorRow("success-container", extra.successContainer, extra.onSuccessContainer)
        ColorRow("info-container", extra.infoContainer, extra.onInfoContainer)
        ColorRow("field", extra.field, extra.onField)
        ColorRow("progress / progress-track", extra.progressTrack, extra.progress)
        ColorRow("outline", material.background, material.outline)
        ColorRow("outline-variant", material.outlineVariant, material.onSurface)
        ColorRow("focus-ring", material.background, extra.focusRing)
        ColorRow("scrim", material.scrim, Color.White)
    }
}

@Preview(name = "글자", widthDp = 400)
@Preview(name = "글자, 다크", widthDp = 400, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "글자, 200%", widthDp = 400, fontScale = 2f)
@Composable
private fun TypographyPreview() {
    PreviewColumn {
        val typography = MaterialTheme.typography

        TextSample("headline-lg", typography.headlineMedium)
        TextSample("headline", typography.headlineSmall)
        TextSample("title", typography.titleLarge)
        TextSample("title-sm", typography.titleMedium)
        TextSample("body", typography.bodyLarge)
        TextSample("body-sm", typography.bodyMedium)
        TextSample("label", typography.labelLarge)
        TextSample("caption", typography.bodySmall)
    }
}

@Preview(name = "숫자", widthDp = 400)
@Preview(name = "숫자, 다크", widthDp = 400, uiMode = UI_MODE_NIGHT_YES)
@Preview(name = "숫자, 200%", widthDp = 800, fontScale = 2f)
@Composable
private fun NumbersPreview() {
    PreviewColumn {
        val numbers = SmartStepsTheme.numbers

        Text("Smart Step", style = numbers.wordmark)
        Text("4,712", style = numbers.displayLg)
        // 두 줄의 폭이 같아야 한다.
        Text("4,712", style = numbers.display)
        Text("4,888", style = numbers.display)
        Text("13,692", style = numbers.displaySm)
        Text("11,111", style = numbers.displaySm)
        Text("3.3  188  47", style = numbers.metric)
    }
}

@Preview(name = "모서리", widthDp = 400)
@Preview(name = "모서리, 다크", widthDp = 400, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun ShapePreview() {
    PreviewColumn {
        val shapes = MaterialTheme.shapes

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ShapeSample("sm", shapes.extraSmall)
            ShapeSample("md", shapes.small)
            ShapeSample("lg", shapes.medium)
            ShapeSample("xl", shapes.extraLarge)
        }
    }
}

@Composable
private fun PreviewColumn(content: @Composable () -> Unit) {
    SmartStepsTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ColorRow(name: String, background: Color, content: Color) {
    Text(
        text = name,
        color = content,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
            .background(background, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun TextSample(name: String, style: TextStyle) {
    Text(text = "$name: 오늘 4,712걸음을 걸었어요. 목표까지 1,288걸음 남았어요.", style = style)
}

@Composable
private fun ShapeSample(name: String, shape: Shape) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = shape,
            color = MaterialTheme.colorScheme.primary,
            content = {},
        )
        Text(text = name, style = MaterialTheme.typography.bodySmall)
    }
}
