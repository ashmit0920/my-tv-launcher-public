package com.gathin.tvhome;

import android.content.SharedPreferences;

import java.time.LocalTime;
import java.util.Locale;

/** One wallpaper for the day and one for the night, changing at two times of the owner's choice. */
final class DayNight {
    static final String ON = "day_night", DAY = "day_wallpaper", NIGHT = "night_wallpaper", DAY_FROM = "day_from", NIGHT_FROM = "night_from";
    static final int STEP = 15;

    private DayNight() {
    }

    static boolean on(SharedPreferences choices) {
        return choices.getBoolean(ON, false);
    }

    /** Minutes after midnight; half past six in the morning and in the evening unless changed. */
    static int from(SharedPreferences choices, boolean day) {
        return choices.getInt(day ? DAY_FROM : NIGHT_FROM, day ? 390 : 1110);
    }

    static void move(SharedPreferences choices, boolean day, int step) {
        int to = Math.floorMod(from(choices, day) + step * STEP, 1440);
        if (to == from(choices, !day)) to = Math.floorMod(to + step * STEP, 1440);   // never both at once
        choices.edit().putInt(day ? DAY_FROM : NIGHT_FROM, to).apply();
    }

    static boolean isDay(int now, int day, int night) {
        return day < night ? now >= day && now < night : now >= day || now < night;
    }

    /** The file name of the picture for this moment, or null while this is off. */
    static String wanted(SharedPreferences choices) {
        if (!on(choices) || !WallpaperRotation.clockSet(System.currentTimeMillis())) return null;
        LocalTime now = LocalTime.now();
        return choices.getString(isDay(now.getHour() * 60 + now.getMinute(), from(choices, true), from(choices, false)) ? DAY : NIGHT, null);
    }

    static String time(int minutes) {
        int hour = minutes / 60;
        return String.format(Locale.US, "%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minutes % 60, hour < 12 ? "AM" : "PM");
    }
}
