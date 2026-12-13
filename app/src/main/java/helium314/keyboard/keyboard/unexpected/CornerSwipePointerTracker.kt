// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard.unexpected

import helium314.keyboard.keyboard.Key
import helium314.keyboard.keyboard.internal.keyboard_parser.floris.KeyCode
import helium314.keyboard.latin.common.Constants
import kotlin.math.abs
import kotlin.math.hypot

enum class CornerDirection { NW, NE, SW, SE }

data class CornerKey(val label: String, val code: Int)

class CornerSwipePointerTracker {
    fun direction(startX: Int, startY: Int, x: Int, y: Int, deadzonePx: Float): CornerDirection? {
        val dx = x - startX
        val dy = y - startY
        if (hypot(dx.toDouble(), dy.toDouble()) < deadzonePx
                || abs(dx) < deadzonePx / 2 || abs(dy) < deadzonePx / 2)
            return null
        return when {
            dx < 0 && dy < 0 -> CornerDirection.NW
            dx >= 0 && dy < 0 -> CornerDirection.NE
            dx < 0 -> CornerDirection.SW
            else -> CornerDirection.SE
        }
    }

    fun keyFor(key: Key, direction: CornerDirection, flags: UnexpectedFeatureFlags): CornerKey? {
        if (key.code == KeyCode.VOICE_INPUT && direction == CornerDirection.NW && flags.micCorner)
            return CornerKey("Mic", KeyCode.VOICE_INPUT)
        if (key.code == KeyCode.DELETE && direction == CornerDirection.NE && flags.forwardDeleteCorner)
            return CornerKey("Del", KeyCode.FORWARD_DELETE)
        if (key.code == Constants.CODE_SPACE && flags.spacebarArrows) {
            val arrow = when (direction) {
                CornerDirection.NW -> KeyCode.ARROW_UP
                CornerDirection.NE -> KeyCode.ARROW_RIGHT
                CornerDirection.SW -> KeyCode.ARROW_LEFT
                CornerDirection.SE -> KeyCode.ARROW_DOWN
            }
            val arrowLabel = when (arrow) {
                KeyCode.ARROW_UP -> "↑"
                KeyCode.ARROW_RIGHT -> "→"
                KeyCode.ARROW_DOWN -> "↓"
                else -> "←"
            }
            return CornerKey(arrowLabel, arrow)
        }
        val label = key.label ?: return null
        val normalized = label.lowercase()
        when (normalized) {
            "q" -> if (direction == CornerDirection.SE && flags.escCorner)
                return CornerKey("Esc", KeyCode.ESCAPE)
            "a" -> if (direction == CornerDirection.NW && flags.tabCorner)
                return CornerKey("Tab", KeyCode.TAB)
            "c", "v" -> {
                if (direction == CornerDirection.SE && flags.copyPasteCorners)
                    return if (normalized == "c") CornerKey("Copy", KeyCode.CLIPBOARD_COPY)
                    else CornerKey("Paste", KeyCode.CLIPBOARD_PASTE)
                return symbol(
                    direction, flags, null, if (normalized == "c") "<" else ">", null, null
                )
            }
            "w" -> return symbol(direction, flags, "~", null, "@", null)
            "e" -> return symbol(direction, flags, "!", null, "#", null)
            "r" -> return symbol(direction, flags, null, null, "\$", null)
            "t" -> return symbol(direction, flags, null, null, "%", null)
            "y" -> return symbol(direction, flags, null, null, "^", null)
            "u" -> return symbol(direction, flags, null, null, "&", null)
            "i" -> return symbol(direction, flags, null, null, "*", null)
            "o" -> return when (direction) {
                CornerDirection.NW -> symbol(flags, "(")
                CornerDirection.SE -> symbol(flags, ")")
                else -> null
            }
            "g" -> return symbol(direction, flags, null, null, "_", "-")
            "h" -> return symbol(direction, flags, null, "=", "+", null)
            "j" -> return symbol(direction, flags, null, null, "{", "}")
            "k" -> return symbol(direction, flags, null, null, "[", "]")
            "l" -> return symbol(direction, flags, "|", null, "\\", null)
            "b" -> return symbol(direction, flags, null, "?", "/", null)
            "n" -> return symbol(direction, flags, null, ":", ";", null)
            "m" -> return symbol(direction, flags, null, "\"", "'", null)
            "ctrl" -> if (flags.ctrlKey) return when (direction) {
                CornerDirection.SW -> CornerKey("Clip", KeyCode.CLIPBOARD)
                CornerDirection.SE -> CornerKey("123+", KeyCode.SYMBOL)
                else -> null
            }
            "fn" -> if (flags.fnKey) return when (direction) {
                CornerDirection.SW -> CornerKey("Emoji", KeyCode.EMOJI)
                CornerDirection.SE -> CornerKey("Settings", KeyCode.SETTINGS)
                else -> null
            }
        }
        if (flags.deadKeys) {
            val deadKey = when {
                normalized == "p" && direction == CornerDirection.NW -> "\u0301"
                normalized == "p" && direction == CornerDirection.SW -> "\u0300"
                else -> null
            }
            if (deadKey != null) return CornerKey(deadKey, deadKey.codePointAt(0))
        }
        return null
    }

    fun cornersFor(key: Key, flags: UnexpectedFeatureFlags): List<Pair<CornerDirection, CornerKey>> =
        CornerDirection.entries.mapNotNull { direction ->
            keyFor(key, direction, flags)?.let { direction to it }
        }

    private fun symbol(
        direction: CornerDirection,
        flags: UnexpectedFeatureFlags,
        nw: String?,
        ne: String?,
        sw: String?,
        se: String?,
    ): CornerKey? =
        when (direction) {
            CornerDirection.NW -> nw?.let { symbol(flags, it) }
            CornerDirection.NE -> ne?.let { symbol(flags, it) }
            CornerDirection.SW -> sw?.let { symbol(flags, it) }
            CornerDirection.SE -> se?.let { symbol(flags, it) }
        }

    private fun symbol(flags: UnexpectedFeatureFlags, value: String): CornerKey? =
        if (flags.cornerSymbols) CornerKey(value, value.codePointAt(0)) else null
}
