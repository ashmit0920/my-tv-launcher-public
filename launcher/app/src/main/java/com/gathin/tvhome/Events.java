package com.gathin.tvhome;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * What the owner added to the calendar with the remote: events.txt beside config.json, a line each such as
 * "24-03 | Anniversary | Mum and Dad", every year, or "24-03-2027 | Trip | Goa" once. Holidays of their own have the
 * tag Holiday and count as holidays everywhere. Never in the repository.
 */
final class Events {
    static final String FILE_NAME = "events.txt", DONE_NAME = "done.txt", HOLIDAY = "Holiday";
    private static final int[] COLORS = {0xFF6FC3FF, 0xFFC79BFF, 0xFFFFE066, 0xFF5CE0D0, 0xFFFF8A7A};
    private static volatile List<Event> all = new ArrayList<>();
    private static volatile Set<String> done = new LinkedHashSet<>();

    static final class Event {
        final MonthDay day;
        /** 0 for every year. */
        final int year;
        final String tag, name;

        Event(MonthDay day, int year, String tag, String name) {
            this.day = day;
            this.year = year;
            this.tag = tag;
            this.name = name;
        }

        boolean on(LocalDate date) {
            return (year == 0 || year == date.getYear()) && day.atYear(date.getYear()).equals(date);
        }

        String line() {
            return String.format(java.util.Locale.US, "%02d-%02d", day.getDayOfMonth(), day.getMonthValue()) + (year == 0 ? "" : "-" + year) + " | " + tag + " | " + name;
        }
    }

    private Events() {
    }

    static void load(File dir) {
        all = parse(read(dir, FILE_NAME));
        Set<String> ticked = new LinkedHashSet<>();
        for (String line : read(dir, DONE_NAME).split("\\R")) if (!line.trim().isEmpty()) ticked.add(line.trim());
        done = ticked;
    }

    private static String mark(Event event, LocalDate day) {
        return day + " | " + event.tag + " | " + event.name;
    }

    static boolean isDone(Event event, LocalDate day) {
        return done.contains(mark(event, day));
    }

    /** Ticked off for this day only: one of every year is there again the next. */
    static boolean tick(File dir, Event event, LocalDate day, boolean isDone) {
        Set<String> marks = new LinkedHashSet<>(done);
        if (isDone) marks.add(mark(event, day));
        else marks.remove(mark(event, day));
        if (!write(dir, DONE_NAME, String.join("\n", marks) + "\n")) return false;
        done = marks;
        return true;
    }

    /** The day's events still to come or to do, without the holidays. */
    static List<Event> open(LocalDate day) {
        List<Event> found = on(day, false);
        found.removeIf(event -> isDone(event, day));
        return found;
    }

    /** The first day with one of those among the next five, today included, or null. */
    static LocalDate soon(LocalDate today) {
        for (int i = 0; i <= 5; i++) if (!open(today.plusDays(i)).isEmpty()) return today.plusDays(i);
        return null;
    }

    /** The day's events for the calendar, a tick before what is done; null for none. */
    static String ticked(LocalDate day) {
        StringBuilder names = new StringBuilder();
        for (Event event : on(day, false)) names.append(names.length() == 0 ? "" : ", ").append(isDone(event, day) ? "\u2713 " : "").append(event.name);
        return names.length() == 0 ? null : names.toString();
    }

    static List<Event> parse(String text) {
        List<Event> found = new ArrayList<>();
        for (String line : text.split("\\R")) {
            String[] parts = line.split("\\|", 3);
            if (parts.length < 3 || parts[1].trim().isEmpty() || parts[2].trim().isEmpty()) continue;
            String[] date = parts[0].trim().split("-");
            try {
                found.add(new Event(MonthDay.of(Integer.parseInt(date[1]), Integer.parseInt(date[0])), date.length > 2 ? Integer.parseInt(date[2]) : 0,
                        parts[1].trim(), parts[2].trim()));
            } catch (NumberFormatException | DateTimeException | ArrayIndexOutOfBoundsException ignored) {
                // Not a day.
            }
        }
        return found;
    }

    /** The day's own events: the holidays among them, or all the others. */
    static List<Event> on(LocalDate day, boolean holidays) {
        List<Event> found = new ArrayList<>();
        for (Event event : all) if (event.on(day) && holidays == HOLIDAY.equals(event.tag)) found.add(event);
        return found;
    }

    /** The first day from this one on with such an event, itself included, or null. */
    static LocalDate next(LocalDate day, boolean holidays) {
        LocalDate next = null;
        for (Event event : all) {
            if (holidays != HOLIDAY.equals(event.tag)) continue;
            LocalDate date = event.day.atYear(event.year == 0 ? day.getYear() : event.year);
            if (event.year == 0 && date.isBefore(day)) date = event.day.atYear(day.getYear() + 1);
            if (!date.isBefore(day) && (next == null || date.isBefore(next))) next = date;
        }
        return next;
    }

    static String names(List<Event> events) {
        StringBuilder names = new StringBuilder();
        for (Event event : events) names.append(names.length() == 0 ? "" : ", ").append(event.name);
        return names.toString();
    }

    /** The owner's own tags, oldest first. */
    static List<String> tags() {
        Set<String> tags = new LinkedHashSet<>();
        for (Event event : all) if (!HOLIDAY.equals(event.tag)) tags.add(event.tag);
        return new ArrayList<>(tags);
    }

    static int color(String tag) {
        return COLORS[Math.max(0, tags().indexOf(tag)) % COLORS.length];
    }

    /** False when it could not be written; then nothing has changed. */
    static boolean add(File dir, Event event) {
        List<Event> more = new ArrayList<>(all);
        more.add(event);
        return keep(dir, more);
    }

    static boolean remove(File dir, Event event) {
        List<Event> fewer = new ArrayList<>(all);
        fewer.remove(event);
        return keep(dir, fewer);
    }

    /** The new one stands where the old one did. */
    static boolean change(File dir, Event old, Event fresh) {
        List<Event> events = new ArrayList<>(all);
        int at = events.indexOf(old);
        if (at < 0) return false;
        events.set(at, fresh);
        return keep(dir, events);
    }

    private static boolean keep(File dir, List<Event> events) {
        StringBuilder text = new StringBuilder();
        for (Event event : events) text.append(event.line()).append('\n');
        if (!write(dir, FILE_NAME, text.toString())) return false;
        all = events;
        return true;
    }

    static String read(File dir, String name) {
        try {
            if (dir != null) return new String(Files.readAllBytes(new File(dir, name).toPath()), StandardCharsets.UTF_8);
        } catch (IOException none) {
            // No file, nothing in it.
        }
        return "";
    }

    /** Whole or not at all: a power cut never leaves half a file. */
    static boolean write(File dir, String name, String text) {
        if (dir == null) return false;
        File fresh = new File(dir, name + ".new");
        try {
            Files.write(fresh.toPath(), text.getBytes(StandardCharsets.UTF_8));
            Files.move(fresh.toPath(), new File(dir, name).toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            fresh.delete();
            return false;
        }
    }
}
