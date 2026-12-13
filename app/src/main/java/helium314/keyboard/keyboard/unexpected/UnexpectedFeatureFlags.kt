// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard.unexpected

import android.content.Context
import android.content.SharedPreferences
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.settings.SettingsValues
import helium314.keyboard.latin.utils.prefs

data class UnexpectedFeatureFlags(
    val numberRow: Boolean,
    val cornerSymbols: Boolean,
    val ctrlKey: Boolean,
    val fnKey: Boolean,
    val arrowDpad: Boolean,
    val escCorner: Boolean,
    val tabCorner: Boolean,
    val micCorner: Boolean,
    val altKey: Boolean,
    val metaKey: Boolean,
    val copyPasteCorners: Boolean,
    val forwardDeleteCorner: Boolean,
    val deadKeys: Boolean,
    val spacebarArrows: Boolean,
    val fKeysRow: Boolean,
    val showSuggestionStrip: Boolean,
    val autoCorrect: Boolean,
    val autoCapitalize: Boolean,
    val doubleSpacePeriod: Boolean,
    val nextWordPrediction: Boolean,
    val glideTyping: Boolean,
    val spacebarCursorSlide: Boolean,
    val backspaceSwipeDelete: Boolean,
    val autoScreenshotSuggest: Boolean,
    val keyboardHeightScale: Float,
    val bottomPaddingDp: Int,
    val oneHandedMode: String,
    val swipeDeadzonePx: Float,
) {
    companion object {
        const val PREF_PREFIX = "unexpected_"
        const val PREF_CTRL_KEY = "${PREF_PREFIX}ctrl_key"
        const val PREF_FN_KEY = "${PREF_PREFIX}fn_key"
        const val PREF_CORNER_SYMBOLS = "${PREF_PREFIX}corner_symbols"
        const val PREF_ESC_CORNER = "${PREF_PREFIX}esc_corner"
        const val PREF_TAB_CORNER = "${PREF_PREFIX}tab_corner"
        const val PREF_MIC_CORNER = "${PREF_PREFIX}mic_corner"
        const val PREF_ALT_KEY = "${PREF_PREFIX}alt_key"
        const val PREF_META_KEY = "${PREF_PREFIX}meta_key"
        const val PREF_COPY_PASTE_CORNERS = "${PREF_PREFIX}copy_paste_corners"
        const val PREF_FORWARD_DELETE_CORNER = "${PREF_PREFIX}forward_delete_corner"
        const val PREF_DEAD_KEYS = "${PREF_PREFIX}dead_keys"
        const val PREF_SPACEBAR_ARROWS = "${PREF_PREFIX}spacebar_arrows"
        const val PREF_F_KEYS_ROW = "${PREF_PREFIX}f_keys_row"
        const val PREF_SHOW_SUGGESTION_STRIP = "${PREF_PREFIX}show_suggestion_strip"
        const val PREF_SPACEBAR_CURSOR_SLIDE = "${PREF_PREFIX}spacebar_cursor_slide"
        const val PREF_BACKSPACE_SWIPE_DELETE = "${PREF_PREFIX}backspace_swipe_delete"
        const val PREF_AUTO_SCREENSHOT_SUGGEST = "${PREF_PREFIX}auto_screenshot_suggest"
        const val PREF_CORNER_SWIPE_DEADZONE = "${PREF_PREFIX}corner_swipe_deadzone"

        fun from(context: Context): UnexpectedFeatureFlags = from(context.prefs())

        fun from(prefs: SharedPreferences): UnexpectedFeatureFlags {
            val settingsValues: SettingsValues? = Settings.getValues()
            return UnexpectedFeatureFlags(
            numberRow = prefs.getBoolean(Settings.PREF_SHOW_NUMBER_ROW, Defaults.PREF_SHOW_NUMBER_ROW),
            cornerSymbols = prefs.getBoolean(PREF_CORNER_SYMBOLS, true),
            ctrlKey = prefs.getBoolean(PREF_CTRL_KEY, true),
            fnKey = prefs.getBoolean(PREF_FN_KEY, true),
            arrowDpad = prefs.getBoolean(Settings.PREF_SHOW_DPAD_KEY, Defaults.PREF_SHOW_DPAD_KEY),
            escCorner = prefs.getBoolean(PREF_ESC_CORNER, true),
            tabCorner = prefs.getBoolean(PREF_TAB_CORNER, true),
            micCorner = prefs.getBoolean(PREF_MIC_CORNER, true),
            altKey = prefs.getBoolean(PREF_ALT_KEY, false),
            metaKey = prefs.getBoolean(PREF_META_KEY, false),
            copyPasteCorners = prefs.getBoolean(PREF_COPY_PASTE_CORNERS, true),
            forwardDeleteCorner = prefs.getBoolean(PREF_FORWARD_DELETE_CORNER, true),
            deadKeys = prefs.getBoolean(PREF_DEAD_KEYS, false),
            spacebarArrows = prefs.getBoolean(PREF_SPACEBAR_ARROWS, true),
            fKeysRow = prefs.getBoolean(PREF_F_KEYS_ROW, false),
            showSuggestionStrip = prefs.getBoolean(PREF_SHOW_SUGGESTION_STRIP, true),
            autoCorrect = prefs.getBoolean(Settings.PREF_AUTO_CORRECTION, Defaults.PREF_AUTO_CORRECTION),
            autoCapitalize = prefs.getBoolean(Settings.PREF_AUTO_CAP, Defaults.PREF_AUTO_CAP),
            doubleSpacePeriod = prefs.getBoolean(Settings.PREF_KEY_USE_DOUBLE_SPACE_PERIOD, Defaults.PREF_KEY_USE_DOUBLE_SPACE_PERIOD),
            nextWordPrediction = prefs.getBoolean(Settings.PREF_BIGRAM_PREDICTIONS, Defaults.PREF_BIGRAM_PREDICTIONS),
            glideTyping = prefs.getBoolean(Settings.PREF_GESTURE_INPUT, Defaults.PREF_GESTURE_INPUT),
            spacebarCursorSlide = prefs.getBoolean(PREF_SPACEBAR_CURSOR_SLIDE, true),
            backspaceSwipeDelete = prefs.getBoolean(PREF_BACKSPACE_SWIPE_DELETE, true),
            autoScreenshotSuggest = prefs.getBoolean(PREF_AUTO_SCREENSHOT_SUGGEST, true),
            keyboardHeightScale = settingsValues?.mKeyboardHeightScale ?: 1f,
            bottomPaddingDp = 4,
            oneHandedMode = if (settingsValues?.mOneHandedModeEnabled == true) "on" else "off",
            swipeDeadzonePx = prefs.getFloat(PREF_CORNER_SWIPE_DEADZONE, 18f),
        )
        }
    }
}
