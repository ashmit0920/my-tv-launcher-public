package com.gathin.tvhome;

import android.content.SharedPreferences;

import java.time.LocalTime;
import java.util.List;

/** In the evening the middle card is about the title left half watched, and when it would end. */
final class Tonight {
    static final String KEY = "tonight_from";
    static final int DEFAULT = 20;
    /** The hours to choose from; 0 is off. */
    static final int[] HOURS = {0, 18, 19, 20, 21, 22};
    /** Less than this and it is not worth offering, in minutes. */
    static final int LEAST = 10;
    /** The hour it starts at, or 0 for never. */
    static volatile int from = DEFAULT;

    private Tonight() {
    }

    static int from(SharedPreferences choices) {
        return choices.getInt(KEY, DEFAULT);
    }

    static String name(int from) {
        return from == 0 ? "Off" : "From " + (from - 12) + " PM";
    }

    static boolean now() {
        return evening(LocalTime.now().getHour(), from);
    }

    /** Until four in the morning. */
    static boolean evening(int hour, int from) {
        return from != 0 && (hour >= from || hour < 4);
    }

    /** The latest one with a known end: no short clips, and nothing that is as good as over. */
    static WatchNextItem choose(List<WatchNextItem> started) {
        for (WatchNextItem item : started) {
            if (item.durationMillis >= 15 * 60_000 && item.lastPlaybackPositionMillis > 0 && left(item) >= LEAST) return item;
        }
        return null;
    }

    static int left(WatchNextItem item) {
        return (int) Math.ceil((item.durationMillis - item.lastPlaybackPositionMillis) / 60_000.0);
    }

    static String words(int left) {
        return (left < 60 ? left + " min" : left / 60 + " h" + (left % 60 == 0 ? "" : " " + left % 60 + " min")) + " left";
    }

    static String ends(int left, int minuteNow) {
        return "Ends " + DayNight.time((minuteNow + left) % 1440);
    }
}
