package com.gathin.tvhome;

import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.time.LocalDate;
import java.time.MonthDay;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/** Holding OK on a day of the calendar: a new birthday, holiday or event there, or one of the owner's own changed or taken away. */
final class CalendarMenu {
    private static final int LONGEST_TAG = 14;
    /** Always among the tags. */
    private static final String REMINDER = "Reminder";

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
            MonthDay on = MonthDay.from(day);
            menu.row("Edit " + name + "'s Birthday", () -> edit(new RemoteMenu(context, name + "'s Birthday"), context, name + "'s Birthday", name, on, 0,
                    fresh -> said(context, Birthdays.change(dir, day, name, on, fresh), "Changed", changed),
                    (date, year) -> said(context, Birthdays.change(dir, day, name, date, name), "Changed", changed),
                    () -> said(context, Birthdays.remove(dir, day, name), "Removed", changed)));
        }
        for (boolean holiday : new boolean[] {true, false}) {
            for (Events.Event event : Events.on(day, holiday)) {
                menu.row("Edit " + event.name, () -> event(context, day, event, changed));
            }
        }
        menu.open();
    }

    /** Holding OK on the home card: what is still open that day, done or on another date. */
    static void card(Context context, LocalDate day, Runnable changed) {
        List<Events.Event> open = Events.open(day);
        if (open.size() == 1) {
            event(context, day, open.get(0), changed);
            return;
        }
        RemoteMenu menu = new RemoteMenu(context, "Which one?");
        for (Events.Event event : open) menu.row(event.name, () -> event(context, day, event, changed));
        menu.open();
    }

    private static void event(Context context, LocalDate day, Events.Event event, Runnable changed) {
        File dir = Config.dir(context);
        boolean done = Events.isDone(event, day);
        RemoteMenu menu = new RemoteMenu(context, event.name);
        if (!Events.HOLIDAY.equals(event.tag)) menu.row(done ? "Not Done Yet" : "\u2713  Mark as Done",
                () -> said(context, Events.tick(dir, event, day, !done), done ? "Back on the list" : "Done \u2713", changed));
        edit(menu, context, event.name, event.name, event.day, event.year,
                fresh -> said(context, Events.change(dir, event, new Events.Event(event.day, event.year, event.tag, fresh)), "Changed", changed),
                (date, year) -> said(context, Events.change(dir, event, new Events.Event(date, year, event.tag, event.name)), "Changed", changed),
                () -> said(context, Events.remove(dir, event), "Removed", changed));
    }

    private static void edit(RemoteMenu menu, Context context, String title, String name, MonthDay on, int year, java.util.function.Consumer<String> named,
                             java.util.function.ObjIntConsumer<MonthDay> moved, Runnable removed) {
        menu.row("Change Date", () -> date(context, title, on, year, moved))
                .row("Change Name", () -> RemoteMenu.type(context, "The new name", name, named))
                .row("Remove", () -> RemoteMenu.sure(context, "Remove " + title + "?", removed)).open();
    }

    /** Left and right turn the day and the month, and the year of what happens only once. */
    private static void date(Context context, String title, MonthDay on, int once, java.util.function.ObjIntConsumer<MonthDay> moved) {
        int[] at = {on.getDayOfMonth(), on.getMonthValue(), once};
        RemoteMenu menu = new RemoteMenu(context, title + "  \u00B7  left and right change it");
        menu.row("Day", () -> "" + at[0], null, by -> at[0] = turned(at[0], by, days(at[1], at[2])));
        menu.row("Month", () -> java.time.Month.of(at[1]).getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH), null, by -> {
            at[1] = turned(at[1], by, 12);
            at[0] = Math.min(at[0], days(at[1], at[2]));
        });
        if (once != 0) menu.row("Year", () -> "" + at[2], null, by -> {
            at[2] = Math.max(2026, Math.min(2099, at[2] + by));
            at[0] = Math.min(at[0], days(at[1], at[2]));
        });
        menu.row("Save", () -> moved.accept(MonthDay.of(at[1], at[0]), at[2])).open();
    }

    /** From 1 to the last and round again. */
    static int turned(int now, int by, int last) {
        return Math.floorMod(now - 1 + by, last) + 1;
    }

    /** @param year 0 for every year, when 29 February counts */
    static int days(int month, int year) {
        return year == 0 ? java.time.Month.of(month).maxLength() : java.time.YearMonth.of(year, month).lengthOfMonth();
    }

    private static void add(Context context, File dir, LocalDate day, int year, String tag, String name, Runnable changed) {
        said(context, Events.add(dir, new Events.Event(MonthDay.from(day), year, tag, name)), name + " added", changed);
    }

    private static void said(Context context, boolean done, String words, Runnable changed) {
        Toast.makeText(context, done ? words : "Couldn't save it", Toast.LENGTH_SHORT).show();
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
        tags.remove(REMINDER);
        tags.add(0, REMINDER);
        RemoteMenu menu = new RemoteMenu(context, "Which tag?");
        for (String tag : tags.subList(0, Math.min(6, tags.size()))) menu.row(tag, () -> chosen.accept(tag));
        menu.row("New Tag", fresh).open();
    }
}
