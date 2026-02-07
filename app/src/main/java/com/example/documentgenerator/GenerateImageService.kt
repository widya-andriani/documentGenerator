package com.example.documentgenerator

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.TypedValue
import androidx.annotation.RequiresApi

class GenerateImageService {

    @RequiresApi(Build.VERSION_CODES.P)
    fun getLastScreenshots(context: Context, startTimeMillis: Long, endTimeMillis: Long): List<Bitmap> {
        val images = mutableListOf<Bitmap>()

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATA
        )

        val selection =
            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.Images.Media.DATE_TAKEN} BETWEEN ? AND ?"

        val selectionArgs = arrayOf(
            "%Pictures/Screenshots%",
            startTimeMillis.toString(),
            endTimeMillis.toString(),
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_TAKEN} ASC"

        val cursor = context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )

        Log.d("GenerateFile", "jumlah gambar : ${cursor?.count}")

        cursor?.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)

                val uri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                try {
                    val imageWidthDp = 200f
                    val scaleFactor = 2f

                    val targetWidthPx = TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        imageWidthDp * scaleFactor,
                        context.resources.displayMetrics
                    ).toInt()

                    val source = ImageDecoder.createSource(
                        context.contentResolver, uri
                    )
                    val bmp = ImageDecoder.decodeBitmap(
                        source
                    ) { decoder, info, _ ->
                        val ratio = info.size.height.toFloat() / info.size.width
                        decoder.setTargetSize(
                            targetWidthPx,
                            (targetWidthPx * ratio).toInt()
                        )
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                    images.add(bmp)
                    continue
                } catch (_: Exception) {}

            }
        }

        return images
    }

    fun saveBitmapToPictures(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): Uri? {

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "Pictures/GeneratedReports"
                )
            }
        }

        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        )

        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
        }

        return uri
    }

    fun getAllImagesFromGeneratedReports(context: Context): List<Uri> {

        val images = mutableListOf<Uri>()

        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.RELATIVE_PATH
        )

        val selection =
            "${MediaStore.Images.Media.RELATIVE_PATH}=?"

        val selectionArgs = arrayOf(
            Environment.DIRECTORY_PICTURES + "/GeneratedReports/"
        )

        context.contentResolver.query(
            collection,
            projection,
            selection,
            selectionArgs,
            "${MediaStore.Images.Media.DATE_ADDED} ASC"
        )?.use { cursor ->

            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = ContentUris.withAppendedId(collection, id)
                images.add(uri)
            }
        }

        return images
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun urisToBitmaps(
        context: Context,
        uris: List<Uri>
    ): List<Bitmap> {

        return uris.mapNotNull { uri ->
            try {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                val hw = ImageDecoder.decodeBitmap(source)
                hw.copy(Bitmap.Config.ARGB_8888, false)
            } catch (e: Exception) {
                null
            }
        }
    }



}