package com.coursework.conferenceadmin.utils;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.core.content.FileProvider;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/**
 * Creates, shares and saves QR code images.
 * The QR image is drawn with the ZXing "core" library (https://github.com/zxing/zxing),
 * which only turns text into a grid of black and white squares (a BitMatrix).
 */
public class QrCodeUtils {

    /** Makes a square QR code image that contains the given text (here: the Session ID). */
    public static Bitmap createQrBitmap(String text, int size) throws WriterException {
        BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bitmap;
    }

    /**
     * Writes the image to the app's cache folder and returns a content:// Uri that other apps
     * may read (through the FileProvider declared in AndroidManifest.xml), for sharing.
     */
    public static Uri saveForSharing(Context context, Bitmap bitmap, String fileName) throws IOException {
        File folder = new File(context.getCacheDir(), "shared");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Could not create the folder for shared files");
        }
        File file = new File(folder, fileName);
        FileOutputStream out = new FileOutputStream(file);
        try {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } finally {
            out.close();
        }
        return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
    }

    /**
     * Saves the image in the phone's Pictures/ConferenceAdmin folder so it appears in the gallery.
     * Uses MediaStore, which needs no storage permission on Android 10 and newer.
     */
    public static void saveToGallery(Context context, Bitmap bitmap, String fileName) throws IOException {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            throw new IOException("Saving to the gallery needs Android 10 or newer. Please use Share instead.");
        }
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/ConferenceAdmin");

        Uri uri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) {
            throw new IOException("Could not create the image file");
        }
        OutputStream out = context.getContentResolver().openOutputStream(uri);
        if (out == null) {
            throw new IOException("Could not write the image file");
        }
        try {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } finally {
            out.close();
        }
    }
}
