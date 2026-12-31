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

    /** The names of this day, as they stand in the file. */
    static java.util.List<String> names(File dir, LocalDate day) {
        java.util.List<String> names = new java.util.ArrayList<>();
        for (String line : Events.read(dir, FILE_NAME).split("\\R")) {
            if (parse(line).containsKey(MonthDay.from(day))) names.add(line.trim().split("[-/\\s]+", 3)[2]);
        }
        return names;
    }

    static boolean add(File dir, LocalDate day, String name) {
        String text = Events.read(dir, FILE_NAME);
        if (!text.isEmpty() && !text.endsWith("\n")) text += "\n";
        return keep(dir, text + line(MonthDay.from(day), name) + "\n");
    }

    static boolean remove(File dir, LocalDate day, String name) {
        return swap(dir, day, name, null);
    }

    static boolean change(File dir, LocalDate day, String name, MonthDay newDay, String newName) {
        return swap(dir, day, name, line(newDay, newName));
    }

    private static String line(MonthDay day, String name) {
        return String.format(java.util.Locale.US, "%02d-%02d %s", day.getDayOfMonth(), day.getMonthValue(), name);
    }

    /** Another line for this one, or none when null. */
    private static boolean swap(File dir, LocalDate day, String name, String fresh) {
        StringBuilder text = new StringBuilder();
        boolean gone = false;
        for (String line : Events.read(dir, FILE_NAME).split("\\R")) {
            if (!gone && parse(line).containsKey(MonthDay.from(day)) && line.trim().split("[-/\\s]+", 3)[2].equals(name)) {
                gone = true;
                if (fresh != null) text.append(fresh).append('\n');
            } else if (!line.isEmpty()) text.append(line).append('\n');
        }
        return gone && keep(dir, text.toString());
    }

    private static boolean keep(File dir, String text) {
        if (!Events.write(dir, FILE_NAME, text)) return false;
        days = parse(text);
        return true;
    }

    static boolean any() {
        return !days.isEmpty();
    }

    /** Whose birthday the day is, or null. */
    static String on(LocalDate day) {
        return days.get(MonthDay.from(day));
    }

    /** The first birthday, holiday or event from this day on, itself included; null when there is none. */
    static LocalDate nextEvent(LocalDate day) {
        return first(first(next(day), Holidays.next(day)), Events.next(day, false));
    }

    static LocalDate first(LocalDate one, LocalDate other) {
        return one == null || other != null && other.isBefore(one) ? other : one;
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
        String own = Events.names(Events.on(day, false));
        return join(join(on(day), Holidays.on(day)), own.isEmpty() ? null : own);
    }

    static String join(String one, String other) {
        return one == null ? other : other == null ? one : one + ", " + other;
    }
}
