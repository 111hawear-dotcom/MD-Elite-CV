package com.example.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

data class SavedDownloadResult(
    val uri: Uri,
    val displayLocation: String
)

object ExportHelper {
    const val MIME_PDF = "application/pdf"
    const val MIME_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

    fun saveToDownloads(context: Context, sourceFile: File, mimeType: String): SavedDownloadResult? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        if (!sourceFile.exists() || sourceFile.length() <= 0L) return null

        val resolver = context.contentResolver
        val relativeDir = "${Environment.DIRECTORY_DOWNLOADS}/MD_Elite_CV"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, sourceFile.name)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, relativeDir)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val itemUri = runCatching {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
        }.getOrNull() ?: return null

        val copied = runCatching {
            val out = resolver.openOutputStream(itemUri) ?: return@runCatching false
            out.use { output ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
            true
        }.getOrDefault(false)

        if (!copied) {
            runCatching { resolver.delete(itemUri, null, null) }
            return null
        }

        val doneValues = ContentValues().apply {
            put(MediaStore.MediaColumns.IS_PENDING, 0)
        }
        runCatching { resolver.update(itemUri, doneValues, null, null) }
        return SavedDownloadResult(
            uri = itemUri,
            displayLocation = "Downloads/MD_Elite_CV/${sourceFile.name}"
        )
    }

    fun shareFile(context: Context, file: File, mimeType: String): Boolean {
        return runCatching {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, file.name).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun openFile(context: Context, file: File, mimeType: String): Boolean {
        val opened = runCatching {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            openUri(context, uri, mimeType)
        }.getOrDefault(false)
        return if (opened) true else shareFile(context, file, mimeType)
    }

    fun openUri(context: Context, uri: Uri, mimeType: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, null).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun copyFileToUri(context: Context, source: File, destinationUri: Uri): Boolean {
        return runCatching {
            val out = context.contentResolver.openOutputStream(destinationUri) ?: return@runCatching false
            out.use { output ->
                source.inputStream().use { input ->
                    input.copyTo(output)
                }
            }
            true
        }.getOrDefault(false)
    }
}
