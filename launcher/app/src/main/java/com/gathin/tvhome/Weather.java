package com.gathin.tvhome;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** An hourly forecast, read by the clock: it is fetched twice a day and still knows the hours in between. */
final class Weather {
    static final long HOUR = 3_600_000L;
    /** The first hour, and each hour's temperature, WMO weather code and daylight from there. */
    final long start;
    final double[] temperature;
    /** What it feels like, by the hour. */
    final double[] feels;
    final int[] code;
    final boolean[] day;

    Weather(long start, double[] temperature, int[] code, boolean[] day) {
        this(start, temperature, temperature, code, day);
    }

    Weather(long start, double[] temperature, double[] feels, int[] code, boolean[] day) {
        this.feels = feels;
        this.start = start;
        this.temperature = temperature;
        this.code = code;
        this.day = day;
    }

    /** The hour's place in the forecast, or -1 outside it. */
    int at(long time) {
        long i = Math.floorDiv(time - start, HOUR);
        return i >= 0 && i < temperature.length ? (int) i : -1;
    }

    /** The temperature between two whole hours. */
    int degrees(long time) {
        return (int) Math.round(between(temperature, time));
    }

    int feels(long time) {
        return (int) Math.round(between(feels, time));
    }

    private double between(double[] values, long time) {
        int i = at(time), next = Math.min(i + 1, values.length - 1);
        double part = (time - start - i * HOUR) / (double) HOUR;
        return values[i] + (values[next] - values[i]) * part;
    }

    /** Within an hour and a quarter of sunrise or sunset. */
    boolean lowSun(long time) {
        int before = at(time - HOUR * 5 / 4), after = at(time + HOUR * 5 / 4);
        return before >= 0 && after >= 0 && day[before] != day[after];
    }

    /** The one thing to know: when the bad weather ends, or comes within twelve hours, or how today compares with yesterday. */
    String line(long time, ZoneId zone) {
        int now = at(time);
        if (now < 0) return "";
        String wet = foul(code[now]);
        for (int i = now + 1; i < code.length && i <= now + (wet == null ? 12 : 18); i++) {
            String then = foul(code[i]);
            if (wet == null && then != null) return then + " at " + clock(start + i * HOUR, zone);
            if (wet != null && then == null) return wet + " until " + clock(start + i * HOUR, zone);
        }
        if (wet != null) return wet + " for many hours";
        int yesterday = at(time - 24 * HOUR);
        if (yesterday < 0) return "";
        int warmer = degrees(time) - degrees(time - 24 * HOUR);
        return Math.abs(warmer) < 2 ? "About the same as yesterday" : Math.abs(warmer) + "° " + (warmer > 0 ? "warmer" : "colder") + " than yesterday";
    }

    static final int BAD_AIR = 300;
    /** A warning comes for seven seconds in every twenty, and fades in and out. */
    static final int ROUND = 20_000, STAYS = 7_000, FADE = 500;

    /** How much of the warning shows, 0 to 1. */
    static float warning(long time) {
        long at = Math.floorMod(time, (long) ROUND);
        if (at >= STAYS) return 0;
        return Math.min(1, Math.min(at, STAYS - at) / (float) FADE);
    }

    /** Milliseconds until it looks different; 0 while it fades. */
    static long steady(long time) {
        long at = Math.floorMod(time, (long) ROUND);
        return at >= STAYS ? ROUND - at : at >= FADE && at < STAYS - FADE ? STAYS - FADE - at : 0;
    }

    /** Only what is worth a warning: rain within six hours, air to keep out, fog within twelve; else null. */
    String alert(long time, int air, ZoneId zone) {
        int now = at(time);
        if (now < 0) return null;
        String rain = coming(now, 6, 51, 99, zone);
        if (rain != null) return rain;
        if (air >= BAD_AIR) return "Bad air, keep windows shut";
        return coming(now, 12, 45, 48, zone);
    }

    /** "Rain at 6 PM", or "Rain until 8 PM" when it is already there. */
    private String coming(int now, int hours, int from, int to, ZoneId zone) {
        boolean here = code[now] >= from && code[now] <= to;
        for (int i = now + 1; i < code.length && i <= now + (here ? 18 : hours); i++) {
            boolean then = code[i] >= from && code[i] <= to;
            if (then != here) return foul(code[here ? now : i]) + (here ? " until " : " at ") + clock(start + i * HOUR, zone);
        }
        return here ? foul(code[now]) + " for many hours" : null;
    }

    private static String foul(int code) {
        if (code < 45) return null;
        String words = words(code, true);
        return words.equals("Foggy") ? "Fog" : words;
    }

    static String clock(long time, ZoneId zone) {
        int hour = Instant.ofEpochMilli(time).atZone(zone).getHour();
        return (hour % 12 == 0 ? 12 : hour % 12) + (hour < 12 ? " AM" : " PM");
    }

    /** The day's lowest and highest. */
    int[] range(long time, ZoneId zone) {
        java.time.LocalDate today = Instant.ofEpochMilli(time).atZone(zone).toLocalDate();
        double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
        for (int i = 0; i < temperature.length; i++) {
            if (!Instant.ofEpochMilli(start + i * HOUR).atZone(zone).toLocalDate().equals(today)) continue;
            low = Math.min(low, temperature[i]);
            high = Math.max(high, temperature[i]);
        }
        return new int[] {(int) Math.round(low), (int) Math.round(high)};
    }

    /** The next hour of the clock that 3 divides: 12, 3, 6, 9. */
    static long nextMark(long time, ZoneId zone) {
        LocalDateTime hour = Instant.ofEpochMilli(time).atZone(zone).toLocalDateTime().withMinute(0).withSecond(0).withNano(0);
        return hour.plusHours(3 - hour.getHour() % 3).atZone(zone).toInstant().toEpochMilli();
    }

    /** Whether the late morning's (11:00) or the evening's (18:00) forecast is still to be fetched. */
    static boolean due(long fetched, long now, ZoneId zone) {
        LocalDateTime time = Instant.ofEpochMilli(now).atZone(zone).toLocalDateTime();
        LocalDateTime turn = time.getHour() < 11 ? time.toLocalDate().minusDays(1).atTime(18, 0)   // last evening's
                : time.toLocalDate().atTime(time.getHour() < 18 ? 11 : 18, 0);
        return fetched > now || fetched < turn.atZone(zone).toInstant().toEpochMilli();
    }

    static String words(int code, boolean day) {
        if (code <= 1) return day ? "Sunny" : "Clear night";
        if (code == 2) return "Partly cloudy";
        if (code == 3) return "Cloudy";
        if (code <= 48) return "Foggy";
        if (code <= 57) return "Drizzle";
        if (code <= 67 || code >= 80 && code <= 82) return "Rain";
        if (code <= 77 || code == 85 || code == 86) return "Snow";
        return "Thunderstorm";
    }

    static int icon(int code, boolean day) {
        switch (words(code, day)) {
            case "Sunny": return R.drawable.ic_weather_sun;
            case "Clear night": return R.drawable.ic_weather_moon;
            case "Partly cloudy": return day ? R.drawable.ic_weather_part_day : R.drawable.ic_weather_part_night;
            case "Cloudy": return R.drawable.ic_weather_cloud;
            case "Foggy": return R.drawable.ic_weather_fog;
            case "Snow": return R.drawable.ic_weather_snow;
            case "Thunderstorm": return R.drawable.ic_weather_storm;
            default: return R.drawable.ic_weather_rain;
        }
    }
}
