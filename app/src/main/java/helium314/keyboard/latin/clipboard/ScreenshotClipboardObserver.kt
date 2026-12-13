// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.clipboard

import android.content.ClipDescription
import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.core.view.inputmethod.EditorInfoCompat
import androidx.core.view.inputmethod.InputConnectionCompat
import androidx.core.view.inputmethod.InputContentInfoCompat
import helium314.keyboard.latin.utils.Log

data class ScreenshotClip(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val dateAddedSec: Long,
)

class ScreenshotClipboardObserver(
    context: Context,
    private val onScreenshotCaptured: (ScreenshotClip) -> Unit,
) {
    private val resolver: ContentResolver = context.contentResolver
    private var registered = false
    private var lastObservedId = -1L

    private val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            super.onChange(selfChange, uri)
            queryLatestScreenshot()?.let(onScreenshotCaptured)
        }
    }

    fun register() {
        if (registered) return
        resolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
        registered = true
    }

    fun unregister() {
        if (!registered) return
        resolver.unregisterContentObserver(observer)
        registered = false
    }

    private fun queryLatestScreenshot(): ScreenshotClip? = try {
        val projection = buildList {
            add(MediaStore.Images.Media._ID)
            add(MediaStore.Images.Media.DISPLAY_NAME)
            add(MediaStore.Images.Media.MIME_TYPE)
            add(MediaStore.Images.Media.DATE_ADDED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                add(MediaStore.Images.Media.RELATIVE_PATH)
        }.toTypedArray()
        resolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_ADDED} DESC",
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return null
            val id = cursor.getLong(0)
            val name = cursor.getString(1) ?: return null
            val mimeType = cursor.getString(2) ?: return null
            val dateAdded = cursor.getLong(3)
            val relativePath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                cursor.getString(4).orEmpty() else ""
            val isScreenshot = relativePath.contains("screenshot", ignoreCase = true)
                    || name.contains("screenshot", ignoreCase = true)
            if (!isScreenshot || id == lastObservedId
                    || System.currentTimeMillis() / 1000 - dateAdded > MAX_SCREENSHOT_AGE_SEC)
                return null
            lastObservedId = id
            ScreenshotClip(
                Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()),
                name,
                mimeType,
                dateAdded,
            )
        }
    } catch (e: SecurityException) {
        Log.w(TAG, "Permission denied while checking for a screenshot", e)
        null
    }

    companion object {
        private const val TAG = "ScreenshotClipboard"
        private const val MAX_SCREENSHOT_AGE_SEC = 120L

        fun isImageSupported(editorInfo: EditorInfo?, mimeType: String): Boolean {
            if (editorInfo == null) return false
            return EditorInfoCompat.getContentMimeTypes(editorInfo).any { supported ->
                ClipDescription.compareMimeTypes(mimeType, supported)
            }
        }

        fun commitScreenshot(
            inputConnection: InputConnection?,
            editorInfo: EditorInfo?,
            screenshot: ScreenshotClip,
        ): Boolean {
            if (inputConnection == null || editorInfo == null
                    || !isImageSupported(editorInfo, screenshot.mimeType))
                return false
            val description = ClipDescription(screenshot.displayName, arrayOf(screenshot.mimeType))
            val content = InputContentInfoCompat(screenshot.uri, description, null)
            val grantReadPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1
            val flags = if (grantReadPermission)
                InputConnectionCompat.INPUT_CONTENT_GRANT_READ_URI_PERMISSION else 0
            return InputConnectionCompat.commitContent(inputConnection, editorInfo, content, flags, null)
        }
    }
}
