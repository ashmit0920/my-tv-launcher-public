package com.gathin.tvhome;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.PixelCopy;
import android.view.View;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The calendar in the Settings menu: a whole year of twelve months, and one month large with the day's holiday
 * under it. In the year the arrows pick a month and OK opens it; in a month they walk the days, on into the next
 * month. Back returns to the year and then to Home. A card of frosted glass in the middle
 * of the screen, over a blurred copy of Home.
 */
final class CalendarView extends View {
    /** The first year it opens on; from then on it follows the TV's own date. */
    private static final int FIRST_YEAR = 2027;
    private static final int GREEN = 0xFF34C759, WHITE = 0xFFFFFFFF, DIM = 0xB3FFFFFF, SUNDAY = 0xFFFF9A90;
    /** The ring of a holiday. */
    private static final int HOLIDAY = 0xFFFF9F2E;
    /** The page's size on the screen: its card, 924 by 516 of 960 by 540, then covers 60 percent of it. */
    private static final float SCALE = 0.808f;
    private static final int BLUR_WIDTH = 320, BLUR_HEIGHT = 180;
    /** How far the blur reaches around the card, and the lighter one seen through it. */
    private static final int AROUND = 5, THROUGH = 2;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF();
    private final Shader sheen = new LinearGradient(0, 14, 0, 526, 0x3DFFFFFF, 0x12FFFFFF, Shader.TileMode.CLAMP);
    private final Typeface light, regular, medium;
    private final Locale locale = Locale.getDefault();
    private final LocalDate today = LocalDate.now();
    private final Bitmap around;
    private final Shader behind;
    private LocalDate at = start(today);
    private boolean month;

    private CalendarView(Context context, Bitmap behind) {
        super(context);
        this.behind = behind == null ? null : lay(blur(behind, THROUGH));
        around = behind == null ? null : blur(behind, AROUND);
        light = context.getResources().getFont(R.font.outfit_light);
        regular = context.getResources().getFont(R.font.outfit_regular);
        medium = context.getResources().getFont(R.font.outfit_medium);
        setFocusable(true);
        setFocusableInTouchMode(true);
        describe();
    }

    /** The copy of Home laid so that each part of the card shows what is behind it. */
    private static Shader lay(Bitmap copy) {
        BitmapShader shader = new BitmapShader(copy, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix place = new Matrix();
        place.setScale(960f / BLUR_WIDTH, 540f / BLUR_HEIGHT);
        place.postScale(1 / SCALE, 1 / SCALE, 480, 270);
        shader.setLocalMatrix(place);
        return shader;
    }

    /** Copies Home small and opens over it blurred; without a copy the glass lies on plain dark. */
    static void open(Activity activity, Consumer<Dialog> opened) {
        Bitmap copy = Bitmap.createBitmap(BLUR_WIDTH, BLUR_HEIGHT, Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(activity.getWindow(), copy, result -> {
                if (!activity.isFinishing() && activity.hasWindowFocus()) {
                    opened.accept(show(activity, result == PixelCopy.SUCCESS ? copy : null));
                }
            }, new Handler(Looper.getMainLooper()));
        } catch (IllegalArgumentException noSurface) {
            opened.accept(show(activity, null));
        }
    }

    private static Dialog show(Context context, Bitmap behind) {
        CalendarView view = new CalendarView(context, behind);
        Dialog dialog = new Dialog(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen) {
            @Override public void onBackPressed() {
                if (view.month) view.show(false);
                else super.onBackPressed();
            }
        };
        dialog.setContentView(view);
        dialog.show();
        view.requestFocus();
        return dialog;
    }

    private static Bitmap blur(Bitmap picture, int radius) {
        int[] pixels = new int[BLUR_WIDTH * BLUR_HEIGHT];
        picture.getPixels(pixels, 0, BLUR_WIDTH, 0, 0, BLUR_WIDTH, BLUR_HEIGHT);
        for (int pass = 0; pass < 3; pass++) {
            pixels = blurRows(pixels, BLUR_WIDTH, BLUR_HEIGHT, radius);   // each turns the picture on its side
            pixels = blurRows(pixels, BLUR_HEIGHT, BLUR_WIDTH, radius);
        }
        return Bitmap.createBitmap(pixels, BLUR_WIDTH, BLUR_HEIGHT, Bitmap.Config.ARGB_8888);
    }

    /** A box blur along the rows, the answer with rows and columns exchanged. */
    static int[] blurRows(int[] in, int width, int height, int radius) {
        int[] out = new int[in.length];
        int count = 2 * radius + 1;
        for (int y = 0; y < height; y++) {
            int r = 0, g = 0, b = 0;
            for (int x = -radius; x <= radius; x++) {
                int p = in[y * width + Math.max(0, Math.min(width - 1, x))];
                r += p >> 16 & 255; g += p >> 8 & 255; b += p & 255;
            }
            for (int x = 0; x < width; x++) {
                out[x * height + y] = 0xFF000000 | r / count << 16 | g / count << 8 | b / count;
                int in1 = in[y * width + Math.min(width - 1, x + radius + 1)], out1 = in[y * width + Math.max(0, x - radius)];
                r += (in1 >> 16 & 255) - (out1 >> 16 & 255);
                g += (in1 >> 8 & 255) - (out1 >> 8 & 255);
                b += (in1 & 255) - (out1 & 255);
            }
        }
        return out;
    }

    static LocalDate start(LocalDate today) {
        return today.getYear() < FIRST_YEAR ? LocalDate.of(FIRST_YEAR, 1, 1) : today;
    }

    /** Empty places before the 1st, the week starting on Sunday. */
    static int lead(YearMonth month) {
        return WeekRow.column(month.atDay(1).getDayOfWeek());
    }

    /** Where an arrow leads: by month and by row of four months in the year, by day and by week in a month. */
    static LocalDate move(LocalDate from, int key, boolean month) {
        int step = key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : key == KeyEvent.KEYCODE_DPAD_RIGHT ? 1
                : key == KeyEvent.KEYCODE_DPAD_UP ? (month ? -7 : -4) : key == KeyEvent.KEYCODE_DPAD_DOWN ? (month ? 7 : 4) : 0;
        return month ? from.plusDays(step) : from.plusMonths(step);
    }

    private void show(boolean oneMonth) {
        month = oneMonth;
        describe();
        invalidate();
    }

    private void describe() {
        String words = name(YearMonth.from(at)) + " " + at.getYear();
        setContentDescription(month ? at.getDayOfMonth() + " " + words + (Holidays.on(at) == null ? "" : ". " + Holidays.on(at)) : words);
    }

    private String name(YearMonth m) {
        return m.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale);
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            if (event.getRepeatCount() == 0) show(!month);
            return true;
        }
        LocalDate next = move(at, key, month);
        if (next.equals(at)) return super.onKeyDown(key, event);
        at = next;
        show(month);
        return true;
    }

    /** Drawn on a 960 by 540 page, set smaller in the middle of a blurred and slightly dimmed Home. */
    @Override protected void onDraw(Canvas canvas) {
        canvas.save();
        canvas.scale(getWidth() / 960f, getHeight() / 540f);
        if (around != null) {
            box.set(0, 0, 960, 540);
            paint.setColor(WHITE);
            canvas.drawBitmap(around, null, box, paint);
        }
        canvas.drawColor(0x59000000);
        canvas.scale(SCALE, SCALE, 480, 270);
        glass(canvas);
        if (month) drawMonth(canvas);
        else drawYear(canvas);
        canvas.restore();
    }

    private void glass(Canvas canvas) {
        box.set(18, 12, 942, 528);
        paint.setColor(0xFF10131C);
        paint.setShader(behind);
        canvas.drawRoundRect(box, 30, 30, paint);
        paint.setShader(null);
        paint.setColor(0x9E080A12);   // keeps the numbers readable over a bright photo
        canvas.drawRoundRect(box, 30, 30, paint);
        paint.setColor(WHITE);
        paint.setShader(sheen);
        canvas.drawRoundRect(box, 30, 30, paint);
        paint.setShader(null);
        ring(0x73FFFFFF, 1.2f);
        canvas.drawRoundRect(box, 30, 30, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void ring(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
    }

    private void drawYear(Canvas canvas) {
        text(canvas, String.valueOf(at.getYear()), 480, 46, 28, light, WHITE);
        for (int i = 0; i < 12; i++) {
            YearMonth m = YearMonth.of(at.getYear(), i + 1);
            float left = 40 + (i % 4) * 220, top = 58 + (i / 4) * 145;
            if (m.equals(YearMonth.from(at))) {
                box.set(left + 3, top, left + 217, top + 143);
                paint.setColor(0x33FFFFFF);
                canvas.drawRoundRect(box, 14, 14, paint);
                ring(0xCCFFFFFF, 1.5f);
                canvas.drawRoundRect(box, 14, 14, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            text(canvas, name(m), left + 110, top + 18, 14.5f, medium, WHITE);
            days(canvas, m, left + 12, top + 33, 28, 16.5f, 11.5f);
        }
        legend(canvas, 512, R.string.calendar_year_hint);
    }

    private void drawMonth(Canvas canvas) {
        YearMonth m = YearMonth.from(at);
        text(canvas, name(m) + " " + at.getYear(), 480, 56, 32, light, WHITE);
        days(canvas, m, 480 - 3.5f * 96, 88, 96, 54, 22);
        String holiday = Holidays.on(at);
        String day = at.getDayOfWeek().getDisplayName(TextStyle.FULL_STANDALONE, locale) + ", " + at.getDayOfMonth() + " " + name(m);
        text(canvas, holiday == null ? day : day + "  ·  " + holiday.replace("*", ""), 480, 464, 20, medium, holiday == null ? WHITE : HOLIDAY);
        if (holiday != null && holiday.contains("*")) {
            text(canvas, getResources().getString(R.string.calendar_moon), 480, 485, 12, regular, DIM);
        }
        legend(canvas, 511, R.string.calendar_month_hint);
    }

    /** What the colours mean, and the keys. */
    private void legend(Canvas canvas, float line, int hint) {
        int[] colors = {GREEN, HOLIDAY};
        int[] words = {R.string.calendar_today, R.string.calendar_holiday};
        float x = 52;
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(regular);
        paint.setTextSize(13);
        for (int i = 0; i < colors.length; i++) {
            if (i > 0) ring(colors[i], 1.6f);
            else paint.setColor(colors[i]);
            canvas.drawCircle(x, line - 4, 5, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(DIM);
            String word = getResources().getString(words[i]);
            canvas.drawText(word, x + 10, line, paint);
            x += paint.measureText(word) + 34;
        }
        paint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(getResources().getString(hint), 912, line, paint);
    }

    /** The weekday letters on the line {@code y}, then the days, in cells of {@code w} by {@code h}. */
    private void days(Canvas canvas, YearMonth m, float x, float y, float w, float h, float size) {
        for (int i = 0; i < 7; i++) {
            text(canvas, DayOfWeek.of(i == 0 ? 7 : i).getDisplayName(TextStyle.NARROW_STANDALONE, locale),
                    x + (i + 0.5f) * w, y, size * 0.8f, medium, i == 0 ? SUNDAY : DIM);
        }
        float radius = Math.min(h * 0.46f, size * 0.95f);
        for (int number = 1, place = lead(m); number <= m.lengthOfMonth(); number++, place++) {
            LocalDate day = m.atDay(number);
            float cx = x + (place % 7 + 0.5f) * w, line = y + (place / 7 + 1) * h, cy = line - size * 0.35f;
            boolean now = day.equals(today), explored = month && day.equals(at);
            if (now || explored) {
                paint.setColor(now ? GREEN : 0x80A9AFBD);
                canvas.drawCircle(cx, cy, radius, paint);
            }
            boolean holiday = Holidays.on(day) != null;
            if (holiday) {
                ring(HOLIDAY, Math.max(1.1f, size * 0.09f));
                canvas.drawCircle(cx, cy, radius, paint);
            }
            if (explored) {   // outside the holiday's own ring, so that one stays in sight
                ring(0xFFD5D9E2, 2);
                canvas.drawCircle(cx, cy, radius + (holiday || now ? 3.5f : 0), paint);
            }
            paint.setStyle(Paint.Style.FILL);
            text(canvas, String.valueOf(number), cx, line, size, now ? medium : regular,
                    now ? 0xFF04210C : place % 7 == 0 ? SUNDAY : WHITE);
        }
    }

    private void text(Canvas canvas, String words, float x, float line, float size, Typeface font, int color) {
        paint.setTypeface(font);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(words, x, line, paint);
    }
}
