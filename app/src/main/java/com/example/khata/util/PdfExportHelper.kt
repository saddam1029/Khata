package com.example.khata.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
                val saved = saveToDevice(context, pdf.file, fileName)
                if (saved != null) {
                    Toast.makeText(context, R.string.pdf_saved_downloads, Toast.LENGTH_LONG).show()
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
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_pdf)))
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
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(source).use { input -> input.copyTo(out) }
                }
                uri
            } else {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    ?: context.filesDir
                if (!dir.exists()) dir.mkdirs()
                val dest = File(dir, displayName)
                FileInputStream(source).use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                Uri.fromFile(dest)
            }
        } catch (_: Exception) {
            null
        }
    }
}
