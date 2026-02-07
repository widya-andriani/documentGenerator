package com.example.documentgenerator.utils;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

import androidx.annotation.Nullable;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.util.Hashtable;

public class BitmapUtil {

    public static @Nullable
    Bitmap createViewBitmap(View v) {
        if (v == null)
            return null;
        int width = v.getWidth();
        int height = v.getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height,
                Bitmap.Config.ARGB_8888); //创建一个和View大小一样的Bitmap
        Canvas canvas = new Canvas(bitmap);  //使用上面的Bitmap创建canvas
        v.draw(canvas);  //把View画到Bitmap上
        return bitmap;
    }

    public static Bitmap createQRCodeBitmap(String content, int width, int height) throws WriterException {
        return createQrBitmap(content, width, height, "UTF-8", "H", "0", 0xff000000, 0xffffffff);
    }

    public static Bitmap createQrBitmap(String content, int width, int height, String characterSet, String errorLevel, String margin, int blackColor, int whiteColor) throws WriterException {
        Hashtable<EncodeHintType, String> hashtable = new Hashtable<>();
        hashtable.put(EncodeHintType.CHARACTER_SET, characterSet);
        hashtable.put(EncodeHintType.ERROR_CORRECTION, errorLevel);
        hashtable.put(EncodeHintType.MARGIN, margin);
        BitMatrix bitMatrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, width, height, hashtable);

        int[] pixels = new int[width * height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                boolean bool = bitMatrix.get(x, y);
                if (bool) {
                    pixels[y * width + x] = blackColor; // 黑色色块像素设置
                } else {
                    pixels[y * width + x] = whiteColor; // 白色色块像素设置
                }
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height);
        return bitmap;
    }

    public static @Nullable
    Bitmap createViewBitmap(Bitmap imagePrint, int width, int heightCrop, int height) {
        return Bitmap.createBitmap(imagePrint, 0, heightCrop, width, height);
    }

    public static byte[] toByte(Bitmap bitmap) {
        if (bitmap == null) {
            return new byte[0];
        }
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
        return stream.toByteArray();
    }
}
