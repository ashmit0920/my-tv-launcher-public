package com.gathin.tvhome;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.LinkedHashMap;
import java.util.Map;

/** Friends' birthdays, every year: birthdays.txt beside config.json, a line each such as "24-03 Name". Never in the repository. */
final class Birthdays {
    static final String FILE_NAME = "birthdays.txt";
    private static volatile Map<MonthDay, String> days = new LinkedHashMap<>();

    private Birthdays() {
    }

    static void load(File dir) {
        String text = "";
        try {
            if (dir != null) text = new String(Files.readAllBytes(new File(dir, FILE_NAME).toPath()), StandardCharsets.UTF_8);
        } catch (IOException none) {
            // No file, no birthdays.
        }
        days = parse(text);
    }

    static Map<MonthDay, String> parse(String text) {
        Map<MonthDay, String> found = new LinkedHashMap<>();
        for (String line : text.split("\\R")) {
            String[] parts = line.trim().split("[-/\\s]+", 3);
            if (parts.length < 3) continue;
            try {
                found.merge(MonthDay.of(Integer.parseInt(parts[1]), Integer.parseInt(parts[0])), parts[2] + "'s Birthday", (a, b) -> a + ", " + b);
            } catch (NumberFormatException | DateTimeException ignored) {
                // A comment, or not a day.
            }
        }
        return found;
    }

    static boolean any() {
        return !days.isEmpty();
    }

    /** Whose birthday the day is, or null. */
    static String on(LocalDate day) {
        return days.get(MonthDay.from(day));
    }

    /** The first birthday or holiday from this day on, itself included; null when there is none. */
    static LocalDate nextEvent(LocalDate day) {
        LocalDate holiday = Holidays.next(day), birthday = next(day);
        return holiday == null || birthday != null && birthday.isBefore(holiday) ? birthday : holiday;
    }

    /** The first birthday from this day on, itself included, or null. */
    static LocalDate next(LocalDate day) {
        LocalDate next = null;
        for (MonthDay each : days.keySet()) {
            LocalDate date = each.atYear(day.getYear());
            if (date.isBefore(day)) date = each.atYear(day.getYear() + 1);
            if (next == null || date.isBefore(next)) next = date;
        }
        return next;
    }

    /** The birthday to celebrate on the home card: one today or in the next five days, or null. */
    static LocalDate soon(LocalDate day) {
        LocalDate next = next(day);
        return next == null || next.isAfter(day.plusDays(5)) ? null : next;
    }

    /** What the day is, birthday first, or null. */
    static String event(LocalDate day) {
        String birthday = on(day), holiday = Holidays.on(day);
        return birthday == null ? holiday : holiday == null ? birthday : birthday + ", " + holiday;
    }
}
