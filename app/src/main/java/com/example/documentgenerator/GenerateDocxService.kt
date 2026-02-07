package com.example.documentgenerator

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import org.apache.poi.xwpf.usermodel.Document
import org.apache.poi.xwpf.usermodel.ParagraphAlignment
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.*

class GenerateDocxService {

    fun bitmapToBytes(bitmap: Bitmap): ByteArray {
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
        return baos.toByteArray()
    }

    fun createDocxWithBitmaps(
        context: Context,
        bitmaps: List<Bitmap>,
        title: String,
        bodyText: String
    ) {
        val doc = XWPFDocument()

        // TITLE
        doc.createParagraph().apply {
            alignment = ParagraphAlignment.CENTER
            createRun().apply {
                setText(title)
                isBold = true
                fontSize = 16
            }
        }

        // BODY
        doc.createParagraph().createRun().apply {
            setText(bodyText)
            fontSize = 11
        }

        // IMAGES
        bitmaps.forEachIndexed { index, bitmap ->

            val bytes = bitmapToBytes(bitmap)
            val inputStream = ByteArrayInputStream(bytes)

            val para = doc.createParagraph()

            val run = para.createRun()
            val scaleBack = 0.5f

            run.addPicture(
                inputStream,
                Document.PICTURE_TYPE_PNG,
                "image_$index.png",
                pxToEmu(bitmap.width * scaleBack).toInt(), // width px
                pxToEmu(bitmap.height * scaleBack).toInt()  // height px
            )

            inputStream.close()
        }

        // SAVE DOCX (MediaStore)
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "Report_${System.currentTimeMillis()}.docx")
            put(
                MediaStore.MediaColumns.MIME_TYPE,
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            )
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOCUMENTS + "/GeneratedReports"
            )
        }

        val uri = context.contentResolver.insert(
            MediaStore.Files.getContentUri("external"),
            values
        ) ?: throw IOException("Gagal membuat docx")

        context.contentResolver.openOutputStream(uri)!!.use {
            doc.write(it)
        }

        doc.close()

        Toast.makeText(context, "DOCX berhasil dibuat!", Toast.LENGTH_LONG).show()
    }

    fun pxToEmu(px: Float): Long {
        return px.toLong() * 9525
    }



}