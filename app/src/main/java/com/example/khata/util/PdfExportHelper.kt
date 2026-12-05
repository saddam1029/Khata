package com.example.khata.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import com.example.khata.R
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfExportHelper {

    fun showSaveOrShareDialog(
        context: Context,
        pdf: PdfReportGenerator.GeneratedPdf,
        fileName: String
    ) {
        AlertDialog.Builder(context)
            .setTitle(R.string.pdf_export_title)
            .setMessage(R.string.pdf_export_message)
            .setPositiveButton(R.string.share_pdf) { _, _ ->
                share(context, pdf.uri)
            }
            .setNeutralButton(R.string.save_pdf) { _, _ ->
                val savedUri = saveToDevice(context, pdf.file, fileName)
                if (savedUri != null) {
                    Toast.makeText(context, R.string.pdf_saved_downloads, Toast.LENGTH_SHORT).show()
                    open(context, savedUri)
                } else {
                    Toast.makeText(context, R.string.pdf_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    fun share(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, "PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_pdf)))
    }

    fun open(context: Context, uri: Uri) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            clipData = ClipData.newUri(context.contentResolver, "PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        if (!canResolvePdfViewer(context, viewIntent)) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_LONG).show()
            return
        }

        try {
            context.startActivity(
                Intent.createChooser(viewIntent, context.getString(R.string.open_pdf))
            )
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_LONG).show()
        }
    }

    fun saveToDevice(context: Context, source: File, displayName: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
                ) ?: return null
                val written = context.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(source).use { input -> input.copyTo(out) }
                    out.flush()
                    true
                } ?: false
                if (!written) {
                    context.contentResolver.delete(uri, null, null)
                    return null
                }
                uri
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    ?: context.filesDir
                if (!dir.exists()) dir.mkdirs()
                val dest = File(dir, displayName)
                FileInputStream(source).use { input ->
                    FileOutputStream(dest).use { output ->
                        input.copyTo(output)
                        output.flush()
                    }
                }
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    dest
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun canResolvePdfViewer(context: Context, intent: Intent): Boolean {
        val packageManager = context.packageManager
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfos.isNotEmpty()
    }
}
