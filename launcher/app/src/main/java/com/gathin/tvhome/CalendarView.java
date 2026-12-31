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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * The calendar in the Settings menu: a whole year of twelve months, and one day large beside its month, with its
 * holiday or the next one. In the year the arrows pick a month and OK opens it; in a month they walk the days, on into the next
 * month. Back returns to the year and then to Home. A card of frosted glass in the middle
 * of the screen, over a blurred copy of Home.
 */
final class CalendarView extends View {
    private static final int GREEN = 0xFF34C759, WHITE = 0xFFFFFFFF, DIM = 0xB3FFFFFF;
    private static final int HOLIDAY = 0xFFFFA63D, HOLIDAY_WORDS = 0xFFFFC57D;
    private static final int BIRTHDAY = 0xFFFF6FB5, BIRTHDAY_WORDS = 0xFFFFB3D8;
    /** Where the large day's panel ends and its month begins. */
    private static final float PANEL = 358;
    /** The page's size on the screen: its card, 924 by 516 of 960 by 540, then covers 60 percent of it. */
    private static final float SCALE = 0.808f;
    private static final int BLUR_WIDTH = 320, BLUR_HEIGHT = 180;
    /** How far the blur reaches around the card, and the lighter one seen through it. */
    private static final int AROUND = 5, THROUGH = 2;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF box = new RectF();
    private final Shader sheen = new LinearGradient(0, 14, 0, 526, 0x1FFFFFFF, 0x08FFFFFF, Shader.TileMode.CLAMP);
    private final Typeface thin, light, regular, medium;
    private final Locale locale = Locale.getDefault();
    private final LocalDate today = LocalDate.now();
    private final Bitmap around;
    private final Shader behind;
    private LocalDate at = today;
    private boolean month = true;   // opens on today's month, today picked

    private CalendarView(Context context, Bitmap behind) {
        super(context);
        this.behind = behind == null ? null : lay(blur(behind, THROUGH));
        around = behind == null ? null : blur(behind, AROUND);
        thin = context.getResources().getFont(R.font.outfit_extralight);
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
        load(activity);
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

    /** Reads what the calendar and the home card show. */
    static void load(Context context) {
        java.io.File dir = Config.dir(context);
        Birthdays.load(dir);
        Events.load(dir);
        Holidays.load(dir);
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
        setContentDescription(month ? at.getDayOfMonth() + " " + words + (Birthdays.event(at) == null ? "" : ". " + Birthdays.event(at)) : words);
    }

    private String name(YearMonth m) {
        return m.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale);
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            event.startTracking();   // short or held shows on the way up
            return true;
        }
        LocalDate next = move(at, key, month);
        if (next.equals(at)) return super.onKeyDown(key, event);
        at = next;
        show(month);
        return true;
    }

    @Override public boolean onKeyLongPress(int key, KeyEvent event) {
        if (month) CalendarMenu.day(getContext(), at, this::changed);
        else CalendarMenu.lists(getContext(), this::changed);
        return true;
    }

    @Override public boolean onKeyUp(int key, KeyEvent event) {
        if (key != KeyEvent.KEYCODE_DPAD_CENTER && key != KeyEvent.KEYCODE_ENTER && key != KeyEvent.KEYCODE_NUMPAD_ENTER) return super.onKeyUp(key, event);
        if (event.isTracking() && !event.isCanceled()) show(!month);
        return true;
    }

    private void changed() {
        describe();
        invalidate();
    }

    /** The colour of the day's first event, birthday before holiday before the owner's own; 0 for a day without. */
    private static int colorOf(LocalDate day) {
        if (Birthdays.on(day) != null) return BIRTHDAY;
        if (Holidays.on(day) != null) return HOLIDAY;
        List<Events.Event> own = Events.on(day, false);
        return own.isEmpty() ? 0 : Events.color(own.get(0).tag);
    }

    private static int wordsOf(int color) {
        return color == BIRTHDAY ? BIRTHDAY_WORDS : color == HOLIDAY ? HOLIDAY_WORDS : GlassView.lift(color, 0.45f);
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
        canvas.drawColor(0x99000000);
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
        paint.setColor(0xF0101424);   // keeps the numbers readable over a bright photo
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
        words(canvas, String.valueOf(at.getYear()), 50, 64, 46, light, WHITE);
        legend(canvas, 58, 912);
        for (int i = 0; i < 12; i++) {
            YearMonth m = YearMonth.of(at.getYear(), i + 1);
            float left = 40 + (i % 4) * 220, top = 80 + (i / 4) * 141;
            if (m.equals(YearMonth.from(at))) {
                box.set(left, top, left + 216, top + 138);
                paint.setColor(0x24FFFFFF);
                canvas.drawRoundRect(box, 16, 16, paint);
                ring(0xB3FFFFFF, 1.5f);
                canvas.drawRoundRect(box, 16, 16, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            words(canvas, name(m), left + 17, top + 22, 16, medium, m.equals(YearMonth.from(today)) ? 0xFF4BE07A : WHITE);
            for (int number = 1, place = lead(m); number <= m.lengthOfMonth(); number++, place++) {
                LocalDate day = m.atDay(number);
                float cx = left + 10 + (place % 7 + 0.5f) * 28, line = top + 42 + place / 7 * 17.4f;
                boolean now = day.equals(today);
                int color = colorOf(day);
                if (now) {
                    paint.setColor(GREEN);
                    canvas.drawCircle(cx, line - 4.4f, 10, paint);
                }
                text(canvas, String.valueOf(number), cx, line, 12.5f, now || color != 0 ? medium : regular,
                        now ? 0xFF04210C : color != 0 ? color : 0xD9FFFFFF);
            }
        }
        hint(canvas, R.string.calendar_year_hint);
    }

    private void drawMonth(Canvas canvas) {
        YearMonth m = YearMonth.from(at);
        drawDay(canvas, m);
        words(canvas, name(m), 404, 66, 25, medium, WHITE);
        legend(canvas, 64, 908);
        float left = 394, w = 74, h = 62, size = 22;
        for (int i = 0; i < 7; i++) {
            text(canvas, DayOfWeek.of(i == 0 ? 7 : i).getDisplayName(TextStyle.NARROW_STANDALONE, locale),
                    left + (i + 0.5f) * w, 108, 16, medium, DIM);
        }
        for (int number = 1, place = lead(m); number <= m.lengthOfMonth(); number++, place++) {
            LocalDate day = m.atDay(number);
            float cx = left + (place % 7 + 0.5f) * w, line = 156 + place / 7 * h, cy = line - size * 0.35f;
            boolean now = day.equals(today);
            int color = colorOf(day);
            if (now || color != 0) {
                paint.setColor(now ? GREEN : (color == HOLIDAY ? 0x38000000 : 0x4D000000) | color & 0xFFFFFF);
                canvas.drawCircle(cx, cy, 25, paint);
            }
            if (day.equals(at)) {
                ring(WHITE, 2);
                canvas.drawCircle(cx, cy, now ? 29 : 26, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            text(canvas, String.valueOf(number), cx, line, size, now ? medium : regular,
                    now ? 0xFF04210C : color != 0 ? wordsOf(color) : WHITE);
        }
        hint(canvas, R.string.calendar_month_hint);
    }

    /** The picked day, large, on the card's left side: green for today, pink for a birthday, orange for a holiday, the tag's colour for an event, blue for the others. */
    private void drawDay(Canvas canvas, YearMonth m) {
        String event = Birthdays.event(at);
        int color = colorOf(at);
        boolean now = at.equals(today);
        canvas.save();
        canvas.clipRect(18, 12, PANEL, 528);
        box.set(18, 12, 942, 528);
        paint.setColor(WHITE);
        paint.setShader(new LinearGradient(18, 12, 150, 528, now ? 0xFF1F9D4D : color == BIRTHDAY ? 0xFFC93384 : color == HOLIDAY ? 0xFFC9731A : color != 0 ? darker(color, 0.62f) : 0xFF2C6CB0,
                now ? 0xFF0B4A33 : color == BIRTHDAY ? 0xFF4E1040 : color == HOLIDAY ? 0xFF5E2B0C : color != 0 ? darker(color, 0.25f) : 0xFF142B57, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(box, 30, 30, paint);
        paint.setShader(null);
        canvas.restore();
        words(canvas, at.getDayOfWeek().getDisplayName(TextStyle.FULL_STANDALONE, locale), 54, 70, 26, medium, WHITE);
        paint.setLetterSpacing(-0.04f);
        words(canvas, String.valueOf(at.getDayOfMonth()), 46, 268, 196, thin, WHITE);
        paint.setLetterSpacing(0);
        words(canvas, name(m) + " " + at.getYear(), 54, 316, 27, light, WHITE);

        LocalDate next = event != null ? at : Birthdays.nextEvent(at);
        if (next == null) return;
        String title = Birthdays.event(next);
        String kind = Birthdays.on(next) != null ? "Birthday" : Holidays.on(next) != null ? "Holiday" : Events.on(next, false).get(0).tag;
        String label = event != null ? kind : "Next " + kind.toLowerCase(locale);
        long days = ChronoUnit.DAYS.between(at, next);
        String under = title.contains("*") ? getResources().getString(R.string.calendar_moon)
                : days > 0 ? (days == 1 ? "in 1 day" : "in " + days + " days") : now ? "Today" : "";
        List<String> lines = wrap(title.replace("*", ""), 272, 22);
        float line = (under.isEmpty() ? 492 : 468) - (lines.size() - 1) * 27;
        words(canvas, label, 54, line - 28, 15, regular, 0xC8FFFFFF);
        for (int i = 0; i < lines.size(); i++) words(canvas, lines.get(i), 54, line + i * 27, 22, medium, WHITE);
        if (!under.isEmpty()) words(canvas, under, 54, 494, title.contains("*") ? 12 : 16, regular, 0xD9FFFFFF);
    }

    private static int darker(int color, float part) {
        return 0xFF000000 | Math.round((color >> 16 & 255) * part) << 16 | Math.round((color >> 8 & 255) * part) << 8 | Math.round((color & 255) * part);
    }

    /** The words in lines no wider than this. */
    private List<String> wrap(String words, float width, float size) {
        paint.setTypeface(medium);
        paint.setTextSize(size);
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : words.split(" ")) {
            String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && paint.measureText(longer) > width) {
                lines.add(line);
                line = word;
            } else {
                line = longer;
            }
        }
        lines.add(line);
        return lines;
    }

    /** What the colours mean, ending at {@code right}. */
    private void legend(Canvas canvas, float line, float right) {
        List<String> names = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        // Two of the owner's own tags fit beside the others.
        for (String tag : Events.tags().subList(0, Math.min(2, Events.tags().size()))) {
            names.add(tag);
            colors.add(Events.color(tag));
        }
        if (Birthdays.any()) {
            names.add(getResources().getString(R.string.calendar_birthday));
            colors.add(BIRTHDAY);
        }
        names.add(getResources().getString(R.string.calendar_holiday));
        colors.add(HOLIDAY);
        names.add(getResources().getString(R.string.calendar_today));
        colors.add(GREEN);
        for (int i = names.size() - 1; i >= 0; i--) {
            String word = names.get(i);
            paint.setTypeface(regular);
            paint.setTextSize(14);
            float x = right - paint.measureText(word);
            words(canvas, word, x, line, 14, regular, DIM);
            paint.setColor(colors.get(i));
            canvas.drawCircle(x - 11, line - 5, 4.5f, paint);
            right = x - 34;
        }
    }

    private void hint(Canvas canvas, int hint) {
        paint.setTypeface(regular);
        paint.setTextSize(12.5f);
        String words = getResources().getString(hint);
        words(canvas, words, 908 - paint.measureText(words), 513, 12.5f, regular, 0x99FFFFFF);
    }

    private void words(Canvas canvas, String words, float x, float line, float size, Typeface font, int color) {
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(font);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(words, x, line, paint);
    }

    private void text(Canvas canvas, String words, float x, float line, float size, Typeface font, int color) {
        paint.setTypeface(font);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(words, x, line, paint);
    }
}
