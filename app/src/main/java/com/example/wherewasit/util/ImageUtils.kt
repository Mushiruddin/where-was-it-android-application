package com.example.wherewasit.util

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

object ImageUtils {

    fun copyImageToAppStorage(context: Context, sourceUri: Uri): Uri? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(sourceUri)
            if (inputStream == null) {
                Log.e("ImageUtils", "Failed to open input stream for $sourceUri")
                return null
            }
            val fileName = "img_${UUID.randomUUID()}.jpg"
            val destFile = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(destFile)
            
            inputStream.copyTo(outputStream)
            
            inputStream.close()
            outputStream.close()
            
            Uri.fromFile(destFile)
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error copying image: ${e.message}", e)
            null
        }
    }

    fun deleteImage(context: Context, uriString: String) {
        try {
            val uri = Uri.parse(uriString)
            if (uri.scheme == "file") {
                val file = File(uri.path!!)
                if (file.exists()) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            Log.e("ImageUtils", "Error deleting image: ${e.message}", e)
        }
    }

    fun createTempImageFile(context: Context): File {
        val fileName = "temp_${UUID.randomUUID()}.jpg"
        return File(context.cacheDir, fileName)
    }
    
    fun getUriForFile(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
}
