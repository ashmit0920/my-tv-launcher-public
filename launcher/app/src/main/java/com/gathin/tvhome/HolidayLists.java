package com.gathin.tvhome;

import android.os.Handler;
import android.os.Looper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Other years' holidays, fetched when the owner asks for one: from Google's public calendar of India's holidays, the
 * national ones and the well-known festivals. Each year is a file of about 1 KB, holidays-2028.txt beside config.json.
 */
final class HolidayLists {
    /** 2027 is part of the app. */
    static final int[] YEARS = {2026, 2028, 2029, 2030};
    private static final String ADDRESS = "https://calendar.google.com/calendar/ical/en.indian%23holiday%40group.v.calendar.google.com/public/basic.ics";
    /** Festivals the calendar has only as observances, by a part of their name, and what they are called here. */
    private static final String[][] FESTIVALS = {{"New Year's Day", "New Year's Day"}, {"Lohri", "Lohri"}, {"Makar Sankranti", "Makar Sankranti"}, {"Pongal", "Pongal"},
            {"Vasant Panchami", "Vasant Panchami"}, {"Holika", "Holika Dahan"}, {"Ugadi", "Ugadi"}, {"Gudi Padwa", "Gudi Padwa"}, {"Vaisakhi", "Baisakhi"},
            {"Ambedkar", "Ambedkar Jayanti"}, {"Easter Day", "Easter"}, {"Rath Yatra", "Rath Yatra"}, {"Raksha Bandhan", "Raksha Bandhan"}, {"Ganesh Chaturthi", "Ganesh Chaturthi"},
            {"Onam", "Onam"}, {"Sharad Navratri", "Navratri begins"}, {"Karaka Chaturthi", "Karwa Chauth"}, {"Govardhan", "Govardhan Puja"}, {"Bhai Duj", "Bhai Dooj"},
            {"Chhat Puja", "Chhath Puja"}, {"Shivaji Jayanti", "Shivaji Jayanti"}};
    /** National holidays with another name there. */
    private static final String[][] NAMES = {{"Diwali", "Diwali"}, {"Ramzan Id", "Eid al-Fitr"}, {"Bakrid", "Bakrid (Eid al-Adha)"}, {"Muharram", "Muharram"},
            {"Gandhi Jayanti", "Gandhi Jayanti"}, {"Milad", "Milad-un-Nabi"}, {"Janmashtami", "Janmashtami"}, {"Maha Shivaratri", "Maha Shivaratri"}, {"Buddha Purnima", "Buddha Purnima"}};

    private HolidayLists() {
    }

    static String file(int year) {
        return "holidays-" + year + ".txt";
    }

    /** True and saved, or false, on the main thread. */
    static void download(File dir, int year, Consumer<Boolean> done) {
        new Thread(() -> {
            String list = list(fetch(), year);
            boolean saved = !list.isEmpty() && Events.write(dir, file(year), list);
            if (saved) Holidays.load(dir);
            new Handler(Looper.getMainLooper()).post(() -> done.accept(saved));
        }, "holidays").start();
    }

    static void delete(File dir, int year) {
        if (dir != null) new File(dir, file(year)).delete();
        Holidays.load(dir);
    }

    /** The year's lines, "1017 Diwali", in order; "" when the calendar has nothing for it. A * follows the moon. */
    static String list(String calendar, int year) {
        Map<String, String> days = new TreeMap<>();
        for (String entry : calendar.replaceAll("\\r?\\n[ \\t]", "").split("BEGIN:VEVENT")) {
            String date = value(entry, "DTSTART;VALUE=DATE:"), title = value(entry, "SUMMARY:").replace("\\", "");
            if (date.length() != 8 || !date.startsWith(Integer.toString(year))) continue;
            String name = null;
            if (value(entry, "DESCRIPTION:").startsWith("Public holiday")) {
                name = known(NAMES, title);
                if (name == null) name = known(FESTIVALS, title);
                if (name == null) name = title.replaceAll("\\s*\\(.*\\)", "");
            } else if (!title.contains("(Smarta)")) {
                name = known(FESTIVALS, title);
            }
            if (name == null || name.isEmpty()) continue;
            if (title.contains("tentative")) name += "*";
            String day = date.substring(4), before = days.get(day);
            if (before == null) days.put(day, name);
            else if (!before.contains(name)) days.put(day, before + ", " + name);
        }
        StringBuilder list = new StringBuilder();
        for (Map.Entry<String, String> day : days.entrySet()) list.append(day.getKey()).append(' ').append(day.getValue()).append('\n');
        return list.toString();
    }

    private static String known(String[][] names, String title) {
        for (String[] name : names) if (title.contains(name[0])) return name[1];
        return null;
    }

    private static String value(String entry, String key) {
        int at = entry.indexOf("\n" + key);
        if (at < 0) return "";
        int from = at + 1 + key.length(), end = entry.indexOf('\n', from);
        return entry.substring(from, end < 0 ? entry.length() : end).trim();
    }

    private static String fetch() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(ADDRESS).openConnection();
            connection.setConnectTimeout(15_000);
            connection.setReadTimeout(15_000);
            connection.setRequestProperty("User-Agent", "tv-launcher");
            if (connection.getResponseCode() != 200) return "";
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = connection.getInputStream()) {
                byte[] part = new byte[16384];
                for (int n; (n = in.read(part)) > 0; ) {
                    out.write(part, 0, n);
                    if (out.size() > 2_000_000) return "";
                }
            }
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
