package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Locale;

/**
 * A strip of glass over the dock: the weather now, and every three hours from here (theme keys weather_city,
 * weather_latitude, weather_longitude). The forecast comes from Open-Meteo each morning and evening and is kept, so
 * the strip also works without the internet for the days it covers.
 */
final class WeatherStrip extends View {
    static final int HEIGHT = 92;
    private static final int MARKS = 7, WHITE = 0xFFFFFFFF, DIM = 0xA6FFFFFF;
    private static final long RETRY_MS = 15 * 60_000;

    private final float density = getResources().getDisplayMetrics().density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface thin = getResources().getFont(R.font.outfit_extralight), regular = getResources().getFont(R.font.outfit_regular),
            medium = getResources().getFont(R.font.outfit_medium);
    private final SharedPreferences kept = getContext().getSharedPreferences("weather", Context.MODE_PRIVATE);
    private final String city, address, airAddress;
    private Air air;
    private final WeatherSky sky = new WeatherSky();
    /** The sky moves; off with the launcher's animations. */
    private boolean moving;
    /** As the first of the three cards instead of the whole strip. */
    private final boolean card;
    /** The card's size: 0 as one of three, 1 as the whole strip. */
    private float open;
    private Weather weather;
    private final Path curve = new Path();
    private long tried;
    private boolean fetching;

    WeatherStrip(Context context, String city, double latitude, double longitude, boolean card) {
        super(context);
        this.card = card;
        this.city = city;
        // Two decimals: the city, about a kilometre, and nothing nearer.
        address = String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
                + "&hourly=temperature_2m,apparent_temperature,weather_code,is_day&timeformat=unixtime&timezone=auto&past_days=1&forecast_days=4", latitude, longitude);
        airAddress = String.format(Locale.US, "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%.2f&longitude=%.2f"
                + "&hourly=pm2_5,pm10&timeformat=unixtime&timezone=auto&past_days=1&forecast_days=4", latitude, longitude);
        if (address.equals(kept.getString("address", ""))) {
            weather = read(kept.getString("forecast", ""));
            air = readAir(kept.getString("air", ""));
        }
        tick();
    }

    /** Once a minute while Home shows: moves on with the clock, and fetches when the morning's or evening's turn has come. */
    void tick() {
        long now = System.currentTimeMillis();
        setVisibility(weather != null && weather.at(now) >= 0 ? VISIBLE : INVISIBLE);
        invalidate();
        long fetched = weather == null ? 0 : kept.getLong("fetched", 0);
        if (fetching || Math.abs(now - tried) < RETRY_MS || !Weather.due(fetched, now, ZoneId.systemDefault())) return;
        fetching = true;
        tried = now;
        new Thread(() -> {
            String text = fetch(address), dust = card ? fetch(airAddress) : "";
            Weather fresh = read(text);
            Air freshAir = readAir(dust);
            if (fresh != null) kept.edit().putString("address", address).putString("forecast", text).putString("air", dust).putLong("fetched", now).apply();
            post(() -> {
                fetching = false;
                if (fresh == null) return;
                weather = fresh;
                air = freshAir;
                tick();
            });
        }, "weather").start();
    }

    static String fetch(String address) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setConnectTimeout(10_000);
            connection.setReadTimeout(10_000);
            connection.setRequestProperty("User-Agent", "tv-launcher");
            if (connection.getResponseCode() != 200) return "";
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] part = new byte[8192];
                for (int n; (n = in.read(part)) > 0 && out.size() < 200_000; ) out.write(part, 0, n);
            }
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static Weather read(String text) {
        try {
            JSONObject hourly = new JSONObject(text).getJSONObject("hourly");
            JSONArray time = hourly.getJSONArray("time"), degrees = hourly.getJSONArray("temperature_2m"), felt = hourly.getJSONArray("apparent_temperature"),
                    codes = hourly.getJSONArray("weather_code"), days = hourly.getJSONArray("is_day");
            int n = time.length();
            double[] temperature = new double[n], feels = new double[n];
            int[] code = new int[n];
            boolean[] day = new boolean[n];
            for (int i = 0; i < n; i++) {
                temperature[i] = degrees.getDouble(i);
                feels[i] = felt.getDouble(i);
                code[i] = codes.getInt(i);
                day[i] = days.getInt(i) == 1;
            }
            return n == 0 ? null : new Weather(time.getLong(0) * 1000, temperature, feels, code, day);
        } catch (Exception e) {
            return null;
        }
    }

    private static Air readAir(String text) {
        try {
            JSONObject hourly = new JSONObject(text).getJSONObject("hourly");
            JSONArray time = hourly.getJSONArray("time"), a = hourly.getJSONArray("pm2_5"), b = hourly.getJSONArray("pm10");
            double[] fine = new double[time.length()], coarse = new double[time.length()];
            for (int i = 0; i < fine.length; i++) {
                fine[i] = a.optDouble(i);
                coarse[i] = b.optDouble(i);
            }
            return fine.length == 0 ? null : new Air(time.getLong(0) * 1000, fine, coarse);
        } catch (Exception e) {
            return null;
        }
    }

    void setMoving(boolean moving) {
        this.moving = moving;
        invalidate();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (focused) invalidate();   // moves on
    }

    void setOpen(float open) {
        this.open = open;
        invalidate();
    }

    boolean wasOpen() {
        return kept.getBoolean("open", false);
    }

    void keepOpen(boolean open) {
        kept.edit().putBoolean("open", open).apply();
    }

    /** Drawn in dp. */
    @Override protected void onDraw(Canvas canvas) {
        long now = System.currentTimeMillis();
        int hour = weather == null ? -1 : weather.at(now);
        if (hour < 0) return;
        ZoneId zone = ZoneId.systemDefault();
        float scale = card ? HomeCards.SCALE * density : density;
        canvas.scale(scale, scale);
        float width = getWidth() / scale;
        paint.setTextAlign(Paint.Align.LEFT);
        if (!card) {
            glass(canvas, paint, width, HEIGHT, 30, WHITE, false);
            drawStrip(canvas, width, now, hour, zone);
            return;
        }
        glass(canvas, paint, width, HomeCards.HEIGHT, HomeCards.ROUND, HomeCards.BLUE, isFocused());
        float small = HomeCards.CARD / HomeCards.SCALE;
        WeatherSky.Kind kind = WeatherSky.kind(weather.code[hour], weather.day[hour], weather.lowSun(now));
        sky.draw(canvas, kind, weather.code[hour] == 2, width, HomeCards.HEIGHT, HomeCards.ROUND, moving ? now % 86_400_000 : 0);
        drawCard(canvas, small, now, hour, zone);
        if (moving && hasWindowFocus()) postInvalidateDelayed(open > 0 && open < 1 ? 0 : kind.pause);
        if (open < 0.3f) return;
        // The hours come in to its right as it opens.
        int layer = canvas.saveLayerAlpha(0, 0, width, HomeCards.HEIGHT, Math.round(255 * (open - 0.3f) / 0.7f));
        canvas.clipRect(0, 0, width - 10, HomeCards.HEIGHT);
        drawHours(canvas, small, now, zone);
        canvas.restoreToCount(layer);
        paint.setTextAlign(Paint.Align.LEFT);
    }

    /** What the open card adds: the one useful line, tomorrow from the evening on, the hours, and their temperatures as a curve. */
    private void drawHours(Canvas canvas, float small, long now, ZoneId zone) {
        float left = small + 30, right = HomeCards.WIDTH / HomeCards.SCALE - 24;
        paint.setColor(0x33FFFFFF);
        canvas.drawRect(small + 6, 24, small + 7, HomeCards.HEIGHT - 24, paint);
        text(canvas, weather.line(now, zone), left, 33, 15, medium, WHITE);
        float dustEnd = right;
        if (Instant.ofEpochMilli(now).atZone(zone).getHour() >= 17 && weather.at(now + 24 * Weather.HOUR) >= 0) {
            int[] tomorrow = weather.range(now + 24 * Weather.HOUR, zone);
            paint.setTextAlign(Paint.Align.RIGHT);
            String words = "Tomorrow  " + tomorrow[1] + "° / " + tomorrow[0] + "°";
            text(canvas, words, right, 33, 14, regular, 0xD9FFFFFF);
            dustEnd -= paint.measureText(words) + 24;
        }
        drawDust(canvas, now, dustEnd);
        paint.setTextAlign(Paint.Align.CENTER);
        long mark = Weather.nextMark(now, zone);
        float from = left + 18, step = (right - 22 - from) / (MARKS - 1);
        int first = weather.at(mark), last = first < 0 ? -1 : Math.min(first + 3 * (MARKS - 1), weather.temperature.length - 1);
        double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
        for (int i = first; i >= 0 && i <= last; i++) {
            low = Math.min(low, weather.temperature[i]);
            high = Math.max(high, weather.temperature[i]);
        }
        curve.reset();
        for (int i = first; i >= 0 && i <= last; i++) {
            float x = from + (i - first) * step / 3, y = 136 - 18 * (float) ((weather.temperature[i] - low) / Math.max(4, high - low));
            if (i == first) curve.moveTo(x, y);
            else curve.lineTo(x, y);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xCCFFFFFF);
        canvas.drawPath(curve, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < MARKS; i++, mark += 3 * Weather.HOUR) {
            int at = weather.at(mark);
            if (at < 0) break;
            float middle = from + i * step;
            text(canvas, Weather.clock(mark, zone), middle, 58, 12, regular, 0xBFFFFFFF);
            icon(canvas, at, middle - 13, 64, 26);
            text(canvas, Math.round(weather.temperature[at]) + "°", middle, 109, 15, medium, WHITE);
            canvas.drawCircle(middle, 136 - 18 * (float) ((weather.temperature[at] - low) / Math.max(4, high - low)), 2.6f, paint);
        }
    }

    /** This hour's PM10 and PM2.5, each with the colour of its own scale, ending at this place. */
    private void drawDust(Canvas canvas, long now, float end) {
        if (air == null) return;
        int[] dust = air.dust(now);
        paint.setTextAlign(Paint.Align.LEFT);
        for (int i = 1; i >= 0; i--) {
            if (dust[i] < 0) continue;
            String words = (i == 0 ? "PM2.5  " : "PM10  ") + dust[i];
            paint.setTypeface(regular);
            paint.setTextSize(13);
            float from = end - paint.measureText(words);
            text(canvas, words, from, 33, 13, regular, 0xD9FFFFFF);
            paint.setColor(Air.dustColor(dust[i], i == 0));
            canvas.drawCircle(from - 9, 28.5f, 3.5f, paint);
            end = from - 28;
        }
    }

    private void drawStrip(Canvas canvas, float width, long now, int hour, ZoneId zone) {
        icon(canvas, hour, 28, 24, 44);
        String degrees = weather.degrees(now) + "°";
        text(canvas, degrees, 86, 64, 52, thin, WHITE);
        float x = 86 + paint.measureText(degrees) + 16;
        text(canvas, Weather.words(weather.code[hour], weather.day[hour]), x, 43, 16, medium, WHITE);
        float right = x + paint.measureText("Thunderstorm");
        int[] range = weather.range(now, zone);
        String line = city + " · H " + range[1] + "° L " + range[0] + "°";
        text(canvas, line, x, 62, 13, regular, DIM);
        right = Math.max(right, x + paint.measureText(line)) + 24;
        paint.setColor(0x33FFFFFF);
        canvas.drawRect(right, 22, right + 1, HEIGHT - 22, paint);

        paint.setTextAlign(Paint.Align.CENTER);
        long mark = Weather.nextMark(now, zone);
        float from = right + 40, step = (width - 46 - from) / (MARKS - 1);
        for (int i = 0; i < MARKS; i++, mark += 3 * Weather.HOUR) {
            int at = weather.at(mark);
            if (at < 0) break;
            float middle = from + i * step;
            int clock = Instant.ofEpochMilli(mark).atZone(zone).getHour();
            text(canvas, (clock % 12 == 0 ? 12 : clock % 12) + (clock < 12 ? " AM" : " PM"), middle, 26, 12, regular, DIM);
            icon(canvas, at, middle - 12, 33, 24);
            text(canvas, Math.round(weather.temperature[at]) + "°", middle, 76, 15, medium, WHITE);
        }
    }

    private void drawCard(Canvas canvas, float width, long now, int hour, ZoneId zone) {
        float room = width - 32;
        fit(canvas, city, 16, 30, 13, medium, GlassView.lift(HomeCards.BLUE, 0.6f), room - 50);
        text(canvas, weather.degrees(now) + "°", 14, 82, 52, thin, WHITE);
        icon(canvas, hour, width - 66, 20, 50);
        fit(canvas, Weather.words(weather.code[hour], weather.day[hour]) + ", feels " + weather.feels(now) + "°", 16, 102, 13, medium, WHITE, room);
        int[] range = weather.range(now, zone);
        int index = air == null ? -1 : air.index(now);
        String alert = weather.alert(now, index, zone);
        long clock = System.currentTimeMillis();
        float warning = alert == null ? 0 : Weather.warning(clock);
        if (warning < 1) text(canvas, "High " + range[1] + "° · Low " + range[0] + "°", 16, 119, 12, regular, Math.round(0xBF * (1 - warning)) << 24 | 0xFFFFFF);
        if (warning > 0) {
            int seen = Math.round(255 * warning) << 24;
            paint.setColor(seen | 0xFFD84D);
            canvas.drawCircle(20, 114.8f, 3.5f, paint);
            fit(canvas, alert, 29, 119, 12, medium, seen | 0xFFE07A, room - 13);
        }
        if (alert != null) postInvalidateDelayed(Math.max(16, Weather.steady(clock)));
        if (index < 0) return;
        paint.setColor(Air.color(index));
        canvas.drawCircle(20, 131.8f, 3.5f, paint);
        fit(canvas, "AQI " + index + " · " + Air.words(index), 29, 136, 12, medium, WHITE, room - 13);
    }

    /** As text(), a little smaller when it would not fit. */
    private void fit(Canvas canvas, String words, float x, float y, float size, Typeface font, int color, float room) {
        paint.setTypeface(font);
        paint.setTextSize(size);
        text(canvas, words, x, y, Math.min(size, size * room / Math.max(1, paint.measureText(words))), font, color);
    }

    /** The colour, dark enough for white words, and hardly see-through. */
    private static int deep(int color, float full, float bright) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.min(hsv[1] * 1.1f, full);
        hsv[2] = bright;
        return Color.HSVToColor(0xF2, hsv);
    }

    /** The dock's glass, white or stained, and when lit with its colour deep and glowing from the top left, over a tint that keeps small words readable on a bright photo. */
    static void glass(Canvas canvas, Paint paint, float width, float height, float round, int color, boolean lit) {
        int rgb = color & 0xFFFFFF;
        if (lit) {
            // The same hue at its fullest: more white would only look like mist over it.
            float[] hsv = new float[3];
            Color.colorToHSV(color, hsv);
            hsv[1] = 0.92f;
            hsv[2] = 0.88f;
            rgb = Color.HSVToColor(hsv) & 0xFFFFFF;
        }
        boolean stained = color != WHITE;
        RectF box = new RectF(0.5f, 0.5f, width - 0.5f, height - 0.5f);
        paint.setStyle(Paint.Style.FILL);
        if (GlassTint.solid) {
            paint.setColor(WHITE);   // its transparency counts for a gradient too
            paint.setShader(new LinearGradient(0, 0, 0, height, deep(color, 0.62f, 0.27f), deep(color, 0.48f, 0.42f), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(box, round, round, paint);
            paint.setShader(null);
        } else {
            paint.setColor(GlassTint.between(0x59, 0xB8) << 24 | 0x080A12);
            canvas.drawRoundRect(box, round, round, paint);
        }
        paint.setColor(GlassTint.solid && !lit ? 0x40FFFFFF : WHITE);
        paint.setShader(new LinearGradient(0, 0, stained ? width * 0.6f : 0, height,
                (lit ? 0xB3000000 : stained ? 0x5C000000 : 0x24000000) | rgb, (lit ? 0x4D000000 : stained ? 0x1A000000 : 0x0D000000) | rgb, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(box, round, round, paint);
        if (lit) {
            paint.setColor(WHITE);
            paint.setShader(new RadialGradient(width * 0.12f, 0, Math.min(width, 280) * 0.75f,
                    0x66000000 | color & 0xFFFFFF, color & 0xFFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(box, round, round, paint);
        }
        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1);
        paint.setColor((stained ? 0x73000000 : 0x38000000) | rgb);
        canvas.drawRoundRect(box, round, round, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void icon(Canvas canvas, int hour, float left, float top, int size) {
        Drawable icon = getContext().getDrawable(Weather.icon(weather.code[hour], weather.day[hour]));
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(size / 100f, size / 100f);
        icon.setBounds(0, 0, 100, 100);
        icon.draw(canvas);
        canvas.restore();
    }

    private void text(Canvas canvas, String words, float x, float y, float size, Typeface font, int color) {
        paint.setTypeface(font);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(words, x, y, paint);
    }
}
