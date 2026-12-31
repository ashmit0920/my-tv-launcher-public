package com.gathin.tvhome;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;

/**
 * Darker glass and a soft shade for a bright wallpaper, so that white words stay readable on it. The brightness is
 * measured once, when a picture is loaded; the shade is painted into the picture and costs nothing afterwards.
 */
final class GlassTint {
    static final String KEY = "solid_cards";
    /** Home's cards in a deep colour of their own, as the weather is, instead of glass the picture shows through. */
    static volatile boolean solid = true;
    /** How much darker the glass of the picture on screen is, 0 to 1. */
    static volatile float amount;

    private GlassTint() {
    }

    static boolean solid(SharedPreferences choices) {
        return choices.getBoolean(KEY, true);
    }

    /** Nothing up to a brightness of 55 of 255, all of it from 140. */
    static float of(float brightness) {
        return Math.max(0, Math.min(1, (brightness - 55) / 85));
    }

    /** The mean brightness of the part with the clock and the cards on it: the upper half. */
    static float brightness(Bitmap picture) {
        Bitmap small = Bitmap.createScaledBitmap(picture, 32, 18, true);
        int[] pixels = new int[32 * 9];
        small.getPixels(pixels, 0, 32, 0, 0, 32, 9);
        if (small != picture) small.recycle();
        return mean(pixels);
    }

    static float mean(int[] pixels) {
        double sum = 0;
        for (int p : pixels) sum += 0.299 * (p >> 16 & 255) + 0.587 * (p >> 8 & 255) + 0.114 * (p & 255);
        return (float) (sum / Math.max(1, pixels.length));
    }

    /** The shade: deepest behind the clock, which has no glass of its own. */
    static void shade(Bitmap picture, float amount) {
        if (amount <= 0) return;
        Paint paint = new Paint();
        paint.setShader(new LinearGradient(0, 0, 0, picture.getHeight(),
                new int[] {alpha(0.55f * amount), alpha(0.42f * amount), alpha(0.30f * amount), alpha(0.22f * amount)},
                new float[] {0, 0.22f, 0.6f, 1}, Shader.TileMode.CLAMP));
        new Canvas(picture).drawPaint(paint);
    }

    private static int alpha(float part) {
        return Math.round(255 * part) << 24;
    }

    /** This transparency, or up to that one on a bright wallpaper. */
    static int between(int alpha, int most) {
        return Math.round(alpha + (most - alpha) * amount);
    }
}
