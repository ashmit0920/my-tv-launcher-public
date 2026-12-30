package com.gathin.tvhome;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.KeyEvent;
import android.view.View;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * The calendar behind the button in the bottom row: a whole year of twelve months, and one month large. The arrows
 * pick a month and carry on into the next or previous year, OK opens it, Back returns to the year and then to Home.
 */
final class CalendarView extends View {
    /** The first year it opens on; from then on it follows the TV's own date. */
    private static final int FIRST_YEAR = 2027;
    private static final int GREEN = 0xFF34C759, WHITE = 0xFFFFFFFF, DIM = 0x99FFFFFF, SUNDAY = 0xFFFF8A80;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface light, regular, medium;
    private final Locale locale = Locale.getDefault();
    private final LocalDate today = LocalDate.now();
    private YearMonth at = start(today);
    private boolean month;

    private CalendarView(Context context) {
        super(context);
        light = context.getResources().getFont(R.font.outfit_light);
        regular = context.getResources().getFont(R.font.outfit_regular);
        medium = context.getResources().getFont(R.font.outfit_medium);
        setFocusable(true);
        setFocusableInTouchMode(true);
        setBackgroundColor(0xFF080A12);
        describe();
    }

    static Dialog open(Context context) {
        CalendarView view = new CalendarView(context);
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

    static YearMonth start(LocalDate today) {
        return today.getYear() < FIRST_YEAR ? YearMonth.of(FIRST_YEAR, 1) : YearMonth.from(today);
    }

    /** Empty places before the 1st, the week starting on Sunday. */
    static int lead(YearMonth month) {
        return WeekRow.column(month.atDay(1).getDayOfWeek());
    }

    /** Where an arrow leads: by month and by row of four in the year, by month and by year in a month. */
    static YearMonth move(YearMonth from, int key, boolean month) {
        switch (key) {
            case KeyEvent.KEYCODE_DPAD_LEFT: return from.minusMonths(1);
            case KeyEvent.KEYCODE_DPAD_RIGHT: return from.plusMonths(1);
            case KeyEvent.KEYCODE_DPAD_UP: return from.minusMonths(month ? 12 : 4);
            case KeyEvent.KEYCODE_DPAD_DOWN: return from.plusMonths(month ? 12 : 4);
            default: return from;
        }
    }

    private void show(boolean oneMonth) {
        month = oneMonth;
        describe();
        invalidate();
    }

    private void describe() {
        setContentDescription(name(at) + " " + at.getYear());
    }

    private String name(YearMonth m) {
        return m.getMonth().getDisplayName(TextStyle.FULL_STANDALONE, locale);
    }

    @Override public boolean onKeyDown(int key, KeyEvent event) {
        if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER || key == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            if (event.getRepeatCount() == 0) show(!month);
            return true;
        }
        YearMonth next = move(at, key, month);
        if (next.equals(at)) return super.onKeyDown(key, event);
        at = next;
        show(month);
        return true;
    }

    /** Drawn on a 960 by 540 page and scaled to the screen. */
    @Override protected void onDraw(Canvas canvas) {
        canvas.save();
        canvas.scale(getWidth() / 960f, getHeight() / 540f);
        if (month) drawMonth(canvas);
        else drawYear(canvas);
        canvas.restore();
    }

    private void drawYear(Canvas canvas) {
        text(canvas, String.valueOf(at.getYear()), 480, 50, 34, light, WHITE);
        for (int i = 0; i < 12; i++) {
            YearMonth m = YearMonth.of(at.getYear(), i + 1);
            float left = 40 + (i % 4) * 220, top = 68 + (i / 4) * 144;
            boolean on = m.equals(at);
            if (on) {
                paint.setColor(0x26FFFFFF);
                canvas.drawRoundRect(left + 4, top, left + 216, top + 140, 14, 14, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.5f);
                paint.setColor(0xE6FFFFFF);
                canvas.drawRoundRect(left + 4, top, left + 216, top + 140, 14, 14, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            text(canvas, name(m), left + 110, top + 20, 14, medium, WHITE);
            days(canvas, m, left + 12, top + 36, 28, 15.4f, 11);
        }
        text(canvas, getResources().getString(R.string.calendar_year_hint), 480, 524, 12, regular, DIM);
    }

    private void drawMonth(Canvas canvas) {
        text(canvas, name(at) + " " + at.getYear(), 480, 62, 36, light, WHITE);
        days(canvas, at, 480 - 3.5f * 92, 106, 92, 58, 24);
        text(canvas, getResources().getString(R.string.calendar_month_hint), 480, 524, 12, regular, DIM);
    }

    /** The weekday letters on the line {@code y}, then the days, in cells of {@code w} by {@code h}. */
    private void days(Canvas canvas, YearMonth m, float x, float y, float w, float h, float size) {
        for (int i = 0; i < 7; i++) {
            text(canvas, DayOfWeek.of(i == 0 ? 7 : i).getDisplayName(TextStyle.NARROW_STANDALONE, locale),
                    x + (i + 0.5f) * w, y, size * 0.8f, medium, i == 0 ? SUNDAY : DIM);
        }
        for (int day = 1, place = lead(m); day <= m.lengthOfMonth(); day++, place++) {
            float cx = x + (place % 7 + 0.5f) * w, line = y + (place / 7 + 1) * h;
            boolean now = m.atDay(day).equals(today);
            if (now) {
                paint.setColor(GREEN);
                canvas.drawCircle(cx, line - size * 0.35f, size * 0.85f, paint);
            }
            text(canvas, String.valueOf(day), cx, line, size, now ? medium : regular,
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
