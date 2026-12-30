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
    final int[] code;
    final boolean[] day;

    Weather(long start, double[] temperature, int[] code, boolean[] day) {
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
        int i = at(time), next = Math.min(i + 1, temperature.length - 1);
        double part = (time - start - i * HOUR) / (double) HOUR;
        return (int) Math.round(temperature[i] + (temperature[next] - temperature[i]) * part);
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
