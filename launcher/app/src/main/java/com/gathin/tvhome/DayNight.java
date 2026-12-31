package com.gathin.tvhome;

import android.content.SharedPreferences;

import java.time.LocalTime;
import java.util.Locale;

/** One wallpaper for the day and one for the night, changing at two times of the owner's choice. */
final class DayNight {
    static final String ON = "day_night", DAY = "day_wallpaper", NIGHT = "night_wallpaper", DAY_FROM = "day_from", NIGHT_FROM = "night_from";
    /** Turned by hand with the sun and moon button: "day" or "night", and until when (0 for until the next press). */
    private static final String HAND = "day_night_hand", HAND_UNTIL = "day_night_until";
    /** Which of the two is showing, to see when it turns. */
    private static final String SIDE = "day_night_side";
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
        String hand = byHand(choices);
        if (hand != null) return choices.getString("night".equals(hand) ? NIGHT : DAY, null);
        if (!on(choices) || !WallpaperRotation.clockSet(System.currentTimeMillis())) return null;
        return choices.getString(isDay(minute(), from(choices, true), from(choices, false)) ? DAY : NIGHT, null);
    }

    private static int minute() {
        LocalTime now = LocalTime.now();
        return now.getHour() * 60 + now.getMinute();
    }

    private static String byHand(SharedPreferences choices) {
        long until = choices.getLong(HAND_UNTIL, 0);
        return until != 0 && System.currentTimeMillis() >= until ? null : choices.getString(HAND, null);
    }

    /** What the button shows: as turned by hand, by the clock when that changes them, else as the picture in use. */
    static boolean isNight(SharedPreferences choices) {
        String hand = byHand(choices);
        if (hand != null) return "night".equals(hand);
        String now = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        if (!on(choices) && now != null) return dark(now);
        return !isDay(minute(), from(choices, true), from(choices, false));
    }

    /** The other one now. When they also change by themselves, only until the next change. */
    static void flip(SharedPreferences choices) {
        int now = minute();
        long until = on(choices) ? System.currentTimeMillis() + 60_000L * Math.min(left(now, from(choices, true)), left(now, from(choices, false))) : 0;
        choices.edit().putString(HAND, isNight(choices) ? "day" : "night").putLong(HAND_UNTIL, until).apply();
    }

    /** Minutes until this time of day comes again, never 0. */
    static int left(int now, int then) {
        int left = Math.floorMod(then - now, 1440);
        return left == 0 ? 1440 : left;
    }

    /** Another choice was made: what was turned by hand counts no more. */
    static SharedPreferences.Editor clear(SharedPreferences.Editor edit) {
        return edit.remove(HAND).remove(HAND_UNTIL).remove(SIDE);
    }

    /** The first time: the picture in use, and one of the other kind. */
    static void fill(SharedPreferences choices, java.util.List<java.io.File> pictures) {
        if (choices.contains(DAY) && choices.contains(NIGHT)) return;
        String now = choices.getString(Config.WALLPAPER_CHOICE_KEY, null), night = null;
        boolean dark = now != null && dark(now);
        for (java.io.File picture : pictures) if (night == null && dark(picture.getName())) night = picture.getName();
        String day = now != null && !dark && !now.equals("none") ? now : pictures.get(0).getName();
        choices.edit().putString(DAY, day)
                .putString(NIGHT, dark ? now : night != null ? night : pictures.get(pictures.size() - 1).getName()).apply();
    }

    /** Another picture at every change, unless the owner fixed one. */
    static boolean random(SharedPreferences choices, String which) {
        return !choices.getBoolean(which + "_fixed", false);
    }

    /** One picture for good; null for a random one each time. */
    static void fix(SharedPreferences choices, String which, String file) {
        SharedPreferences.Editor edit = choices.edit().putBoolean(which + "_fixed", file != null);
        if (file != null) edit.putString(which, file);
        edit.apply();
    }

    /** Whether this picture can come up for the day, or for the night. */
    static boolean belongs(SharedPreferences choices, String which, String file) {
        return random(choices, which) ? dark(file) == NIGHT.equals(which) : file.equals(choices.getString(which, null));
    }

    /** At each change between day and night, by hand or by the clock: a new random picture. */
    static void turn(SharedPreferences choices, java.util.List<java.io.File> pictures) {
        if (pictures.isEmpty() || byHand(choices) == null && !on(choices)) return;
        String which = isNight(choices) ? NIGHT : DAY;
        if (which.equals(choices.getString(SIDE, null))) return;
        choices.edit().putString(SIDE, which).apply();
        if (random(choices, which)) draw(choices, which, pictures);
    }

    static void draw(SharedPreferences choices, String which, java.util.List<java.io.File> pictures) {
        java.util.List<String> names = new java.util.ArrayList<>();
        for (java.io.File picture : pictures) names.add(picture.getName());
        choices.edit().putString(which, draw(names, NIGHT.equals(which), choices.getString(which, null), new java.util.Random())).apply();
    }

    /** Any of that kind but the last one; any at all when there is none of that kind. */
    static String draw(java.util.List<String> names, boolean night, String last, java.util.Random random) {
        java.util.List<String> pool = new java.util.ArrayList<>();
        for (String name : names) if (dark(name) == night) pool.add(name);
        if (pool.isEmpty()) pool.addAll(names);
        if (pool.size() > 1) pool.remove(last);
        return pool.get(random.nextInt(pool.size()));
    }

    static boolean dark(String file) {
        return file.matches("(?i).*(night|aurora|moon|star|milky|garibaldi).*");
    }

    static String time(int minutes) {
        int hour = minutes / 60;
        return String.format(Locale.US, "%d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minutes % 60, hour < 12 ? "AM" : "PM");
    }
}
