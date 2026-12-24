package com.shilapi.xcertplay

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import com.shilapi.xcertplay.host.R

/**
 * Prefer file locations; older head units may only provide a content picker. Head units without a
 * system document picker may still have an app that answers every intent, so there the content
 * picker goes first.
 */
internal fun launchCarButtonImagePicker(
    openDocument: () -> Unit,
    getContent: () -> Unit,
    documentPickerIsSystem: Boolean = true,
): Result<Unit> {
    val (first, second) = if (documentPickerIsSystem) openDocument to getContent else getContent to openDocument
    return runCatching {
        try {
            first()
        } catch (_: ActivityNotFoundException) {
            second()
        }
    }
}

/** False only when apps answer the image document intent and none of them is part of the system image. */
internal fun Context.documentPickerIsSystem(): Boolean {
    val handlers = packageManager.queryIntentActivities(
        ActivityResultContracts.OpenDocument().createIntent(this, arrayOf("image/*")),
        PackageManager.MATCH_DEFAULT_ONLY,
    )
    return handlers.isEmpty() ||
        handlers.any { it.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 }
}

internal data class LocalImage(val name: String, val uri: Uri)

internal fun imageReadPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Manifest.permission.READ_MEDIA_IMAGES
    else Manifest.permission.READ_EXTERNAL_STORAGE

/** Images already indexed by the head unit, plus files copied to DiPlay's own Pictures folder. */
internal fun Context.queryLocalImages(limit: Int = 100): List<LocalImage> {
    val images = mutableListOf<LocalImage>()
    runCatching {
        val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME)
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Images.Media.DATE_MODIFIED} DESC",
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            while (cursor.moveToNext() && images.size < limit) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn)?.takeIf { it.isNotBlank() } ?: "image"
                images += LocalImage(name, ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id))
            }
        }
    }
    val ownPictures = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
    ownPictures?.listFiles()
        ?.filter { it.isFile && it.extension.lowercase() in setOf("png", "jpg", "jpeg", "webp", "bmp") }
        ?.sortedByDescending { it.lastModified() }
        ?.forEach { file ->
            if (images.size < limit) images += LocalImage(file.name, Uri.fromFile(file))
        }
    return images.distinctBy { it.uri }
}

/** A picker for head units whose Android has no DocumentsUI or gallery. */
internal fun showLocalImagePicker(activity: Activity, onPicked: (Uri) -> Unit, onEmpty: () -> Unit) {
    Thread {
        val images = runCatching { activity.queryLocalImages() }.getOrDefault(emptyList())
        activity.runOnUiThread {
            if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
            if (images.isEmpty()) {
                onEmpty()
                return@runOnUiThread
            }
            AlertDialog.Builder(activity)
                .setTitle(R.string.choose_image)
                .setItems(images.map { it.name }.toTypedArray()) { _, which -> onPicked(images[which].uri) }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }.start()
}
