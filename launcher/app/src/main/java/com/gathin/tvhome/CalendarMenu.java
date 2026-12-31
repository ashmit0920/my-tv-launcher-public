package com.gathin.tvhome;

import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntConsumer;

/** Holding OK on a day of the calendar: a new birthday, holiday or event there, or one of the owner's own taken away. */
final class CalendarMenu {
    private static final int LONGEST_TAG = 14;

    private CalendarMenu() {
    }

    /** @param changed run after every change, to draw the calendar again */
    static void day(Context context, LocalDate day, Runnable changed) {
        File dir = Config.dir(context);
        RemoteMenu menu = new RemoteMenu(context, day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)));
        menu.row("Add Birthday", () -> RemoteMenu.type(context, "Whose birthday?", "", name -> said(context, Birthdays.add(dir, day, name), name + "'s Birthday added", changed)));
        menu.row("Add Holiday", () -> RemoteMenu.type(context, "Name of the holiday", "", name -> years(context, day, year -> add(context, dir, day, year, Events.HOLIDAY, name, changed))));
        menu.row("Add Event", () -> tag(context, tag -> RemoteMenu.type(context, tag + ": what is it?", "", name -> {
            if (tag.equalsIgnoreCase("Birthday")) said(context, Birthdays.add(dir, day, name), name + "'s Birthday added", changed);
            else years(context, day, year -> add(context, dir, day, year, tag.equalsIgnoreCase(Events.HOLIDAY) ? Events.HOLIDAY : tag, name, changed));
        })));
        for (String name : Birthdays.names(dir, day)) {
            menu.row("Remove " + name + "'s Birthday", () -> RemoteMenu.sure(context, "Remove " + name + "'s Birthday?",
                    () -> said(context, Birthdays.remove(dir, day, name), "Removed", changed)));
        }
        for (boolean holiday : new boolean[] {true, false}) {
            for (Events.Event event : Events.on(day, holiday)) {
                menu.row("Remove " + event.name, () -> RemoteMenu.sure(context, "Remove " + event.name + "?", () -> said(context, Events.remove(dir, event), "Removed", changed)));
            }
        }
        menu.row("Holiday Lists", () -> lists(context, changed));
        menu.open();
    }

    /** Each year's holidays: OK downloads the list, or deletes it. */
    static void lists(Context context, Runnable changed) {
        File dir = Config.dir(context);
        RemoteMenu menu = new RemoteMenu(context, "Holiday Lists");
        Set<Integer> busy = new HashSet<>();
        for (int year = 2026; year <= 2030; year++) {
            int y = year;
            if (y == 2027) {
                menu.row("2027", () -> Holidays.count(y) + " days, part of the app", () -> { }, null);
                continue;
            }
            File file = new File(dir, HolidayLists.file(y));
            menu.row(Integer.toString(y), () -> busy.contains(y) ? "Downloading\u2026" : file.isFile() ? Holidays.count(y) + " days, OK deletes" : "OK downloads", () -> {
                if (busy.contains(y)) return;
                if (file.isFile()) {
                    RemoteMenu.sure(context, "Delete the holidays of " + y + "?", () -> {
                        HolidayLists.delete(dir, y);
                        menu.refresh();
                        changed.run();
                    });
                    return;
                }
                busy.add(y);
                HolidayLists.download(dir, y, done -> {
                    busy.remove(y);
                    menu.refresh();
                    said(context, done, "Holidays of " + y + " added", "Couldn't download them. Is the internet on?", changed);
                });
            }, null);
        }
        menu.open();
    }

    private static void add(Context context, File dir, LocalDate day, int year, String tag, String name, Runnable changed) {
        said(context, Events.add(dir, new Events.Event(MonthDay.from(day), year, tag, name)), name + " added", changed);
    }

    private static void said(Context context, boolean done, String words, Runnable changed) {
        said(context, done, words, "Couldn't save it", changed);
    }

    private static void said(Context context, boolean done, String words, String failed, Runnable changed) {
        Toast.makeText(context, done ? words : failed, Toast.LENGTH_SHORT).show();
        changed.run();
    }

    private static void years(Context context, LocalDate day, IntConsumer year) {
        new RemoteMenu(context, "How often?").row("Every year", () -> year.accept(0)).row("Only in " + day.getYear(), () -> year.accept(day.getYear())).open();
    }

    /** One of the tags there are, or a new one. */
    private static void tag(Context context, java.util.function.Consumer<String> chosen) {
        Runnable fresh = () -> RemoteMenu.type(context, "Name of the new tag, such as Anniversary", "",
                words -> chosen.accept(words.length() > LONGEST_TAG ? words.substring(0, LONGEST_TAG).trim() : words));
        List<String> tags = Events.tags();
        if (tags.isEmpty()) {
            fresh.run();
            return;
        }
        RemoteMenu menu = new RemoteMenu(context, "Which tag?");
        for (String tag : tags.subList(0, Math.min(6, tags.size()))) menu.row(tag, () -> chosen.accept(tag));
        menu.row("New Tag", fresh).open();
    }
}
