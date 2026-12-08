package com.smartautoreply.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

/** Helpers for WhatsApp's text formatting: *bold*, _italic_, ~strike~, ```mono```, "> " quote, "- " list. */
object WaFormat {

    private val token = Regex("```([\\s\\S]+?)```|\\*([^*\\n]+)\\*|_([^_\\n]+)_|~([^~\\n]+)~")

    /** Renders WhatsApp formatting for the in-app preview, so it looks like it will in WhatsApp. */
    fun render(text: String, quoteColor: Color): AnnotatedString = buildAnnotatedString {
        text.split('\n').forEachIndexed { i, rawLine ->
            if (i > 0) append('\n')
            val isQuote = rawLine.startsWith("> ")
            val line = if (isQuote) rawLine.removePrefix("> ") else rawLine
            if (isQuote) {
                withStyle(SpanStyle(color = quoteColor, fontWeight = FontWeight.Bold)) { append("▎ ") }
            }
            var pos = 0
            token.findAll(line).forEach { m ->
                append(line.substring(pos, m.range.first))
                val (mono, bold, italic, strike) = m.destructured
                when {
                    mono.isNotEmpty() -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(mono) }
                    bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
                    italic.isNotEmpty() -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(italic) }
                    strike.isNotEmpty() -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) { append(strike) }
                }
                pos = m.range.last + 1
            }
            append(line.substring(pos))
        }
    }

    /** Wraps the selection in [mark] (or inserts a pair and puts the cursor between them). */
    fun wrap(v: TextFieldValue, mark: String): TextFieldValue {
        val s = v.selection.min
        val e = v.selection.max
        val t = v.text
        return if (s == e) {
            TextFieldValue(t.substring(0, s) + mark + mark + t.substring(s), TextRange(s + mark.length))
        } else {
            TextFieldValue(t.substring(0, s) + mark + t.substring(s, e) + mark + t.substring(e), TextRange(s, e + 2 * mark.length))
        }
    }

    /** Replaces the selection with [insert] and places the cursor after it. */
    fun insert(v: TextFieldValue, insert: String): TextFieldValue {
        val s = v.selection.min
        val e = v.selection.max
        val t = v.text
        return TextFieldValue(t.substring(0, s) + insert + t.substring(e), TextRange(s + insert.length))
    }

    /** Inserts [insert] on its own line at the cursor. */
    fun insertLine(v: TextFieldValue, insert: String): TextFieldValue {
        val s = v.selection.min
        val t = v.text
        val before = if (s > 0 && t[s - 1] != '\n') "\n" else ""
        val after = if (s < t.length && t[s] != '\n') "\n" else ""
        return insert(v, before + insert + after)
    }

    /** Adds [prefix] at the start of every selected line (or the current line). */
    fun prefixLines(v: TextFieldValue, prefix: String): TextFieldValue {
        val t = v.text
        val lineStart = t.lastIndexOf('\n', (v.selection.min - 1).coerceAtLeast(-1)).let { if (it < 0) 0 else it + 1 }
        val lineEndIdx = t.indexOf('\n', v.selection.max).let { if (it < 0) t.length else it }
        val block = t.substring(lineStart, lineEndIdx)
        val newBlock = block.split('\n').joinToString("\n") { if (it.startsWith(prefix)) it else prefix + it }
        val nt = t.substring(0, lineStart) + newBlock + t.substring(lineEndIdx)
        return TextFieldValue(nt, TextRange(lineStart + newBlock.length))
    }
}
