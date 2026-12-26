package com.example.share

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.PickedMedia
import com.example.model.SocialPlatform
import java.io.File

object ShareHelper {

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    /**
     * Always copies the tailored caption to clipboard FIRST before opening Android Share Sheet,
     * because apps like Instagram and TikTok frequently strip pre-filled EXTRA_TEXT on video shares.
     */
    fun copyAndLaunchShareSheet(
        context: Context,
        platform: SocialPlatform,
        caption: String,
        media: PickedMedia?,
        chooserTitle: String,
    ): Boolean {
        if (caption.isNotBlank()) {
            copyToClipboard(context, platform.labelEn, caption)
        }

        val mediaFile = media?.cachedFilePath?.let(::File)?.takeIf { it.exists() }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            if (mediaFile != null) {
                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    mediaFile,
                )
                type = media.mimeType
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newRawUri(media.fileName, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, caption)
            }
        }

        return try {
            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (mediaFile != null) {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }
}
