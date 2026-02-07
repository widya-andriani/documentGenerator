package com.example.documentgenerator.view

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.annotation.RequiresApi
import com.example.documentgenerator.GenerateDocxService
import com.example.documentgenerator.GenerateImageService
import com.example.documentgenerator.R
import java.util.*

class GenerateFileActivity : AppCompatActivity() {

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generate_file)

        findViewById<Button>(R.id.btn_generate).setOnClickListener({ l -> generateImage() })
        findViewById<Button>(R.id.btn_generate2).setOnClickListener({ l -> generateFile() })
    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun generateImage() {
        val inflater = LayoutInflater.from(this)
        val view = inflater.inflate(
            R.layout.layout_list_images,
            null,
            false
        )

        val img1 = view.findViewById<ImageView>(R.id.img1)
        val img2 = view.findViewById<ImageView>(R.id.img2)
        val img3 = view.findViewById<ImageView>(R.id.img3)
        val img4 = view.findViewById<ImageView>(R.id.img4)
        val img5 = view.findViewById<ImageView>(R.id.img5)

        val imageViews = listOf(img1, img2, img3, img4, img5)

        val startTimeMillis = Calendar.getInstance().apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            set(2026, Calendar.JANUARY, 28, 17, 40, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endTimeMillis = Calendar.getInstance().apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            set(2026, Calendar.JANUARY, 28, 17, 42, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val service = GenerateImageService()
        val screenshots = service.getLastScreenshots(this, startTimeMillis, endTimeMillis)

        val rows = screenshots.chunked(5)

        rows.forEachIndexed { rowIndex, rowBitmaps ->
            imageViews.forEachIndexed{ index, imageView ->
                if (index < rowBitmaps.size) {
                    imageView.visibility = View.VISIBLE
                    imageView.setImageBitmap(rowBitmaps[index])
                } else {
                    imageView.visibility = View.GONE
                }
            }

            view.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            view.setBackgroundColor(Color.WHITE)

            view.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )

            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            Log.d("VIEW_SIZE", "${view.measuredWidth} x ${view.measuredHeight}")

            if (view.measuredWidth == 0 || view.measuredHeight == 0) {
                throw RuntimeException("View size 0, layout belum siap")
            }

            val bitmap = Bitmap.createBitmap(
                view.measuredWidth,
                view.measuredHeight,
                Bitmap.Config.ARGB_8888
            )

            val canvas = Canvas(bitmap)
            view.draw(canvas)

            service.saveBitmapToPictures(
                this,
                bitmap,
                "result_${System.currentTimeMillis()}.png"
            )

        }



    }

    @RequiresApi(Build.VERSION_CODES.P)
    fun generateFile() {
        val imageService = GenerateImageService()
        val images = imageService.getAllImagesFromGeneratedReports(this)

        val bitmaps = imageService.urisToBitmaps(this, images)
        val fileService = GenerateDocxService()
        fileService.createDocxWithBitmaps(this, bitmaps, "SIT Evidence", "Transaksi 1")

    }


}