package com.gathin.tvhome;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.DayOfWeek;

/** Seven small circles above the date, Sunday first, with today's filled green. */
final class WeekRow {
    private static final String LETTERS = "SMTWTFS";
    private static final int GREEN = 0xFF34C759;

    private WeekRow() {
    }

    /** Sunday is 0, Saturday 6. */
    static int column(DayOfWeek day) {
        return day.getValue() % 7;
    }

    static void show(LinearLayout row, DayOfWeek today, Typeface font) {
        int now = column(today);
        if (row.getChildCount() == 7 && Integer.valueOf(now).equals(row.getTag())) return;
        row.setTag(now);
        row.removeAllViews();
        float density = row.getResources().getDisplayMetrics().density;
        int side = Math.round(16.5f * density);
        for (int i = 0; i < 7; i++) {
            boolean on = i == now;
            TextView day = new TextView(row.getContext());
            day.setText(LETTERS.substring(i, i + 1));
            day.setTextSize(9);
            day.setTypeface(font, on ? Typeface.BOLD : Typeface.NORMAL);
            day.setGravity(Gravity.CENTER);
            day.setIncludeFontPadding(false);
            day.setTextColor(on ? 0xFF04210C : 0xE6FFFFFF);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(on ? GREEN : 0x3314161C);
            if (!on) circle.setStroke(Math.max(1, Math.round(density)), 0x4DFFFFFF);
            day.setBackground(circle);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(side, side);
            if (i > 0) lp.setMarginStart(Math.round(4 * density));
            row.addView(day, lp);
        }
    }
}
