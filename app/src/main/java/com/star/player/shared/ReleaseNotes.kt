package com.star.player.shared

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.star.player.core.theme.LocalStarPalette

/** قطعة نص من سطر في ملاحظات الإصدار، بتنسيقها. */
data class ReleaseNoteSegment(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val code: Boolean = false,
    val url: String? = null
)

private val INLINE_PATTERN = Regex(
    """\*\*(.+?)\*\*|\*(.+?)\*|`(.+?)`|\[(.+?)]\((https?://[^)\s]+)\)"""
)

/**
 * تنسيق بسيط شبه Markdown لملاحظات الإصدار في update.json:
 * **تخين** و*مائل* و`كود` و[رابط](https://example.com).
 */
fun parseReleaseNoteLine(line: String): List<ReleaseNoteSegment> {
    val segments = mutableListOf<ReleaseNoteSegment>()
    var lastIndex = 0
    for (match in INLINE_PATTERN.findAll(line)) {
        if (match.range.first > lastIndex) {
            segments += ReleaseNoteSegment(line.substring(lastIndex, match.range.first))
        }
        val (bold, italic, code, linkText, linkUrl) = match.destructured
        segments += when {
            bold.isNotEmpty() -> ReleaseNoteSegment(bold, bold = true)
            italic.isNotEmpty() -> ReleaseNoteSegment(italic, italic = true)
            code.isNotEmpty() -> ReleaseNoteSegment(code, code = true)
            else -> ReleaseNoteSegment(linkText, url = linkUrl)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < line.length) {
        segments += ReleaseNoteSegment(line.substring(lastIndex))
    }
    return segments
}

/**
 * عرض ملاحظات الإصدار بتنسيقها:
 * سطر يبدأ بـ # عنوان كبير، ## عنوان أصغر، - أو • نقطة،
 * وجوّه السطر **تخين** و*مائل* و`كود` وروابط قابلة للدوس.
 */
@Composable
fun ReleaseNotesText(notes: String, modifier: Modifier = Modifier) {
    val palette = LocalStarPalette.current
    Column(modifier = modifier) {
        notes.lines().forEach { rawLine ->
            val line = rawLine.trimEnd()
            when {
                line.isBlank() -> Spacer(Modifier.height(8.dp))
                line.startsWith("# ") -> Text(
                    text = annotatedLine(line.removePrefix("# "), palette.accent),
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.accent
                )
                line.startsWith("## ") -> Text(
                    text = annotatedLine(line.removePrefix("## "), palette.accent),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                line.startsWith("- ") || line.startsWith("• ") -> Text(
                    text = annotatedLine("•  " + line.substring(2), palette.accent),
                    style = MaterialTheme.typography.bodyMedium
                )
                else -> Text(
                    text = annotatedLine(line, palette.accent),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun annotatedLine(line: String, accent: Color) = buildAnnotatedString {
    parseReleaseNoteLine(line).forEach { segment ->
        val style = SpanStyle(
            fontWeight = if (segment.bold) FontWeight.Bold else null,
            fontStyle = if (segment.italic) FontStyle.Italic else null,
            fontFamily = if (segment.code) FontFamily.Monospace else null,
            background = if (segment.code) accent.copy(alpha = 0.15f) else Color.Unspecified
        )
        if (segment.url != null) {
            withLink(
                LinkAnnotation.Url(
                    segment.url,
                    TextLinkStyles(
                        SpanStyle(
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                )
            ) {
                append(segment.text)
            }
        } else {
            withStyle(style) { append(segment.text) }
        }
    }
}
