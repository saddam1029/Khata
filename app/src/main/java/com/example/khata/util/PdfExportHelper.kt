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
import androidx.core.content.FileProvider
import com.example.khata.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object PdfExportHelper {

    fun showSaveOrShareDialog(
        context: Context,
        pdf: PdfReportGenerator.GeneratedPdf,
        fileName: String
    ) {
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.pdf_export_title)
            .setMessage(R.string.pdf_export_message)
            .setPositiveButton(R.string.share_pdf) { _, _ ->
                share(context, pdf.uri)
            }
            .setNeutralButton(R.string.save_pdf) { _, _ ->
                downloadAndOpen(context, pdf, fileName)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /**
     * Saves the PDF to Downloads, then opens it with an installed PDF viewer.
     * Opening uses the FileProvider URI so viewers always receive a readable grant.
     */
    fun downloadAndOpen(
        context: Context,
        pdf: PdfReportGenerator.GeneratedPdf,
        fileName: String
    ) {
        val saved = saveToDevice(context, pdf.file, fileName)
        if (saved == null) {
            Toast.makeText(context, R.string.pdf_failed, Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(context, R.string.pdf_saved_downloads, Toast.LENGTH_SHORT).show()
        // Prefer FileProvider URI for viewing — MediaStore URIs often fail to grant
        // read access / resolve viewers on many devices.
        open(context, pdf.uri)
    }

    fun share(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, "PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        grantUriToMatchers(context, uri, intent)
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_pdf)))
    }

    fun open(context: Context, uri: Uri) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addCategory(Intent.CATEGORY_DEFAULT)
            clipData = ClipData.newUri(context.contentResolver, "PDF", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        if (!hasPdfViewer(context)) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_LONG).show()
            return
        }

        grantUriToMatchers(context, uri, viewIntent)

        try {
            val chooser = Intent.createChooser(
                viewIntent,
                context.getString(R.string.open_pdf)
            ).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_LONG).show()
        } catch (_: Exception) {
            Toast.makeText(context, R.string.pdf_no_viewer, Toast.LENGTH_LONG).show()
        }
    }

    fun saveToDevice(context: Context, source: File, displayName: String): Uri? {
        if (!source.exists() || source.length() <= 0L) return null
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
                ) ?: return null
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(source).use { input -> input.copyTo(out) }
                        out.flush()
                    } ?: run {
                        context.contentResolver.delete(uri, null, null)
                        return null
                    }
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                    uri
                } catch (e: Exception) {
                    runCatching { context.contentResolver.delete(uri, null, null) }
                    throw e
                }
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

    /**
     * Checks for PDF viewers using MIME type only (no content URI).
     * Querying with a MediaStore/content URI often returns an empty list even when
     * viewers are installed.
     */
    private fun hasPdfViewer(context: Context): Boolean {
        val probe = Intent(Intent.ACTION_VIEW).apply {
            type = "application/pdf"
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        return queryActivities(context, probe).isNotEmpty()
    }

    private fun grantUriToMatchers(context: Context, uri: Uri, intent: Intent) {
        for (info in queryActivities(context, intent)) {
            context.grantUriPermission(
                info.activityInfo.packageName,
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    private fun queryActivities(context: Context, intent: Intent): List<android.content.pm.ResolveInfo> {
        val packageManager = context.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
    }
}
