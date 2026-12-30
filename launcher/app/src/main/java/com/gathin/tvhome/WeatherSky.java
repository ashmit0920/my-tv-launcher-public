package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/** The sky outside, behind the weather card's words: stars, a low sun, clouds, fog, rain or snow, moving a little. Drawn in dp. */
final class WeatherSky {
    enum Kind {
        NIGHT(0xE60B1238, 0xE62A2F6B, 200), DAY(0xE61F6FC4, 0xE65AA5E0, 200), LOW_SUN(0xE64A2C66, 0xE6D9743F, 200),
        CLOUDS(0xE63C4A60, 0xE66C7B90, 120), DARK_CLOUDS(0xE6171C2C, 0xE6343C52, 120), FOG(0xE6414954, 0xE67C848D, 120),
        RAIN(0xE61B2838, 0xE63A5068, 60), STORM(0xE6121426, 0xE63A3560, 60), SNOW(0xE63A4A66, 0xE68496B2, 80);

        private final int top, bottom;
        /** Milliseconds from one picture to the next: slow things need few. */
        final int pause;

        Kind(int top, int bottom, int pause) {
            this.top = top;
            this.bottom = bottom;
            this.pause = pause;
        }
    }

    /** @param low within an hour or so of sunrise or sunset */
    static Kind kind(int code, boolean day, boolean low) {
        switch (Weather.words(code, day)) {
            case "Sunny": case "Clear night": case "Partly cloudy": return low ? Kind.LOW_SUN : day ? Kind.DAY : Kind.NIGHT;
            case "Cloudy": return day ? Kind.CLOUDS : Kind.DARK_CLOUDS;
            case "Foggy": return Kind.FOG;
            case "Snow": return Kind.SNOW;
            case "Thunderstorm": return Kind.STORM;
            default: return Kind.RAIN;
        }
    }

    private static final int MANY = 90;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path edge = new Path();
    private final float[] x = new float[MANY], y = new float[MANY], z = new float[MANY];
    private final Shader puff = new RadialGradient(0, 0, 1, 0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
    private Shader air, sun;
    private Kind drawn;
    private float width;

    WeatherSky() {
        Random random = new Random(7);   // the same sky each time
        for (int i = 0; i < MANY; i++) {
            x[i] = random.nextFloat();
            y[i] = random.nextFloat();
            z[i] = random.nextFloat();
        }
    }

    /** @param cloudy some clouds in an otherwise clear sky */
    void draw(Canvas canvas, Kind kind, boolean cloudy, float width, float height, float round, long time) {
        if (kind != drawn || width != this.width) {
            air = new LinearGradient(0, 0, 0, height, kind.top, kind.bottom, Shader.TileMode.CLAMP);
            sun = new RadialGradient(0, 0, 1, kind == Kind.LOW_SUN ? 0x99FFC879 : 0x73FFE9A8, 0x00FFD27A, Shader.TileMode.CLAMP);
            edge.reset();
            edge.addRoundRect(1, 1, width - 1, height - 1, round, round, Path.Direction.CW);
            drawn = kind;
            this.width = width;
        }
        canvas.save();
        canvas.clipPath(edge);
        paint.setShader(air);
        paint.setColor(0xFFFFFFFF);
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);
        double s = time / 1000.0;
        // As many in the small card as fit there, and more as it opens.
        int some = Math.round(MANY * Math.min(1, width / 846));
        switch (kind) {
            case NIGHT:
                for (int i = 0; i < some; i++) {
                    double shine = 0.62 + 0.38 * Math.sin(s * (0.5 + z[i]) + i);
                    paint.setColor((int) (255 * (0.25 + 0.6 * z[i]) * shine) << 24 | 0xFFFFFF);
                    canvas.drawCircle(x[i] * width, y[i] * height * 0.9f, 0.5f + z[i] * 0.9f, paint);
                }
                break;
            case DAY:
                blob(canvas, sun, 217, 66, 120 + 5 * (float) Math.sin(s * 0.5), 1, 255);
                break;
            case LOW_SUN:
                blob(canvas, sun, 217, height - 20, 190 + 6 * (float) Math.sin(s * 0.5), 0.8f, 255);
                break;
            case RAIN: case STORM:
                clouds(canvas, s, 0x40, height * 0.15f);
                paint.setColor(0x66BFE0FF);
                paint.setStrokeWidth(1.1f);
                for (int i = 0; i < some; i++) {
                    float fall = (float) ((y[i] + s * (0.75 + 0.45 * z[i])) % 1) * (height + 24) - 12, at = x[i] * (width + 20) - fall * 0.12f;
                    canvas.drawLine(at, fall, at - 1.6f, fall + 9 + 5 * z[i], paint);
                }
                break;
            case SNOW:
                for (int i = 0; i < some; i++) {
                    paint.setColor((int) (120 + 110 * z[i]) << 24 | 0xFFFFFF);
                    canvas.drawCircle(x[i] * width + 7 * (float) Math.sin(s * 0.7 + i), (float) ((y[i] + s * (0.05 + 0.05 * z[i])) % 1) * (height + 8) - 4, 1 + 1.4f * z[i], paint);
                }
                break;
            case FOG:
                for (int i = 0; i < 6; i++) {
                    float drift = (float) Math.sin(s * (0.05 + 0.03 * z[i]) + i * 2) * 60;
                    blob(canvas, puff, x[i] * width + drift, height * (0.2f + 0.15f * i), 130 + width * 0.18f, 0.13f, 70);
                }
                break;
            default:
        }
        if (cloudy || kind == Kind.CLOUDS || kind == Kind.DARK_CLOUDS) clouds(canvas, s, kind == Kind.CLOUDS ? 0x48 : cloudy ? 0x38 : 0x26, height * 0.3f);
        // The words' side stays dark enough for white letters.
        paint.setColor(0x1F000000);
        canvas.drawRect(0, 0, width, height, paint);
        canvas.restore();
    }

    private void clouds(Canvas canvas, double s, int alpha, float middle) {
        int n = Math.max(3, Math.round(width / 110));
        for (int i = 0; i < n; i++) {
            float span = width + 200, at = (float) ((i / (double) n * span + s * (2.5 + 2 * z[i])) % span) - 100;
            float high = middle + (y[i] - 0.5f) * 50, size = 44 + 26 * z[i];
            blob(canvas, puff, at, high, size, 0.45f, alpha);
            blob(canvas, puff, at + size * 0.5f, high - 9, size * 0.7f, 0.55f, alpha);
        }
    }

    private void blob(Canvas canvas, Shader shader, float atX, float atY, float size, float flat, int alpha) {
        canvas.save();
        canvas.translate(atX, atY);
        canvas.scale(size, size * flat);
        paint.setColor(0xFFFFFFFF);
        paint.setAlpha(alpha);
        paint.setShader(shader);
        canvas.drawCircle(0, 0, 1, paint);
        paint.setShader(null);
        canvas.restore();
    }
}
