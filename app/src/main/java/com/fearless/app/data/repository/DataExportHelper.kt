package com.fearless.app.data.repository

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DataExportHelper {

    fun exportAndShare(
        context: Context,
        content: String,
        extension: String,
        isEn: Boolean
    ) {
        try {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "FearLess_Research_$stamp.$extension"
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            file.writeText(content, Charsets.UTF_8)

            val msg = if (isEn) {
                "Saved: $fileName"
            } else {
                "Kaydedildi: $fileName"
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                putExtra(Intent.EXTRA_TEXT, content)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(
                shareIntent,
                if (isEn) "Export Research Data ($extension)" else "Deney Verisini Paylaş ($extension)"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEn) "Export error: ${e.message}" else "Dışa aktarma hatası: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
