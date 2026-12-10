package com.example.allergiscan.util;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.util.EnumMap;
import java.util.Map;

public class QrCode {

    public static Bitmap creer(String texte, int taille) throws WriterException {
        Map<EncodeHintType, Object> options = new EnumMap<>(EncodeHintType.class);
        options.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        options.put(EncodeHintType.MARGIN, 2);
        BitMatrix matrice = new QRCodeWriter().encode(texte, BarcodeFormat.QR_CODE, taille, taille, options);
        int[] pixels = new int[taille * taille];
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                pixels[y * taille + x] = matrice.get(x, y) ? Color.BLACK : Color.WHITE;
            }
        }
        return Bitmap.createBitmap(pixels, taille, taille, Bitmap.Config.RGB_565);
    }
}
