package com.example.happywool.model

import androidx.compose.ui.graphics.Color

enum class YarnColor(
    val displayName: String,
    val baseColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val accentGlyph: String
) {
    YELLOW(
        displayName = "Sunny",
        baseColor = Color(0xFFF6CF42),
        highlightColor = Color(0xFFFFE98A),
        shadowColor = Color(0xFFC99B19),
        accentGlyph = "●"
    ),
    GREEN(
        displayName = "Mint",
        baseColor = Color(0xFF5DBE63),
        highlightColor = Color(0xFF8FE094),
        shadowColor = Color(0xFF398C3F),
        accentGlyph = "▲"
    ),
    BLUE(
        displayName = "Sky",
        baseColor = Color(0xFF4F9BE8),
        highlightColor = Color(0xFF89C4FF),
        shadowColor = Color(0xFF2E6CB0),
        accentGlyph = "◆"
    ),
    PINK(
        displayName = "Blossom",
        baseColor = Color(0xFFF27EA6),
        highlightColor = Color(0xFFFFB2CE),
        shadowColor = Color(0xFFC44D78),
        accentGlyph = "♥"
    ),
    PURPLE(
        displayName = "Lavender",
        baseColor = Color(0xFF9E72DC),
        highlightColor = Color(0xFFC8A9F5),
        shadowColor = Color(0xFF6E47AA),
        accentGlyph = "★"
    ),
    ORANGE(
        displayName = "Peach",
        baseColor = Color(0xFFF48C3B),
        highlightColor = Color(0xFFFFBA7A),
        shadowColor = Color(0xFFC46017),
        accentGlyph = "■"
    ),
    RED(
        displayName = "Berry",
        baseColor = Color(0xFFE65359),
        highlightColor = Color(0xFFFF8A8F),
        shadowColor = Color(0xFFB33036),
        accentGlyph = "✚"
    ),
    BROWN(
        displayName = "Cocoa",
        baseColor = Color(0xFF9D6B43),
        highlightColor = Color(0xFFC8976F),
        shadowColor = Color(0xFF6F4524),
        accentGlyph = "▬"
    ),
    TEAL(
        displayName = "Aqua",
        baseColor = Color(0xFF3DB7B2),
        highlightColor = Color(0xFF7BE0DC),
        shadowColor = Color(0xFF228783),
        accentGlyph = "◈"
    ),
    CREAM(
        displayName = "Oat",
        baseColor = Color(0xFFEFDFC5),
        highlightColor = Color(0xFFFFF6E5),
        shadowColor = Color(0xFFC2AF91),
        accentGlyph = "○"
    );

    companion object {
        fun fromName(raw: String): YarnColor? = entries.firstOrNull { it.name == raw }
    }
}
