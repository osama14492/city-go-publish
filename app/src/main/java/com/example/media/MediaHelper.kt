package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import com.example.model.MediaKind
import com.example.model.PickedMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object MediaHelper {

    suspend fun processPickedMedia(context: Context, uri: Uri): PickedMedia? =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(uri) ?: "video/mp4"
                val kind = if (mimeType.startsWith("video/")) MediaKind.VIDEO else MediaKind.IMAGE

                var displayName = "media_${System.currentTimeMillis()}"
                var sizeBytes = 0L

                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) {
                            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let {
                                displayName = it
                            }
                        }
                        if (sizeIdx >= 0) {
                            sizeBytes = cursor.getLong(sizeIdx)
                        }
                    }
                }

                val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                    ?: if (kind == MediaKind.VIDEO) "mp4" else "jpg"
                val sanitizedBase = displayName
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    .take(40)
                    .ifBlank { "citygo_media" }
                val finalName = if (sanitizedBase.contains('.')) sanitizedBase else "$sanitizedBase.$ext"

                val sharedDir = File(context.cacheDir, "shared_media").apply { mkdirs() }
                // Keep cache lean by clearing older temporary files except last few
                sharedDir.listFiles()
                    ?.sortedByDescending { it.lastModified() }
                    ?.drop(6)
                    ?.forEach { it.delete() }

                val targetFile = File(sharedDir, "${System.currentTimeMillis()}_$finalName")
                resolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null

                if (sizeBytes <= 0L) {
                    sizeBytes = targetFile.length()
                }

                val durationMs = if (kind == MediaKind.VIDEO) {
                    extractVideoDuration(targetFile.absolutePath)
                } else {
                    null
                }

                PickedMedia(
                    cachedFilePath = targetFile.absolutePath,
                    fileName = displayName,
                    mimeType = mimeType,
                    kind = kind,
                    sizeBytes = sizeBytes,
                    durationMs = durationMs,
                )
            } catch (_: Exception) {
                null
            }
        }

    private fun extractVideoDuration(filePath: String): Long? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(filePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun extractVideoThumbnail(filePath: String): Bitmap? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", kb)
        }
    }

    fun formatDuration(durationMs: Long?): String? {
        if (durationMs == null || durationMs <= 0L) return null
        val totalSeconds = durationMs / 1000L
        val mins = totalSeconds / 60L
        val secs = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}
