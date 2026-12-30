package com.gathin.tvhome;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Random;

/** Theme key roast_mode: the greeting above the clock judges whoever is watching. A new line on every return Home. */
final class Roast {
    /** Set from the theme by Config. */
    static volatile boolean on;

    private static final String[] LATE = {
            "Even the ads have gone to bed.",
            "The owls are worried about you.",
            "Sleep is free. You still can't manage it.",
            "Nothing good is on. You know this.",
            "Your alarm is laughing already.",
            "Tomorrow's you just filed a complaint.",
    };
    private static final String[] MORNING = {
            "Up already? Or still up?",
            "The sun is outside. You are not.",
            "Your alarm had higher hopes than this.",
            "Big day of sitting ahead, champ.",
            "TV before breakfast. Bold. Tragic.",
            "Early bird gets the... never mind.",
    };
    private static final String[] AFTERNOON = {
            "Other people have plans. Imagine that.",
            "The sofa has filed a complaint.",
            "Even your plants moved more today.",
            "It's daytime. Explain yourself.",
            "Your potential called. It gave up.",
            "The remote is your only cardio.",
    };
    private static final String[] EVENING = {
            "Did nothing all day. Now a break?",
            "40 minutes choosing. 10 watching. Classic.",
            "Your to-do list says hi. It's crying.",
            "The main character of doing nothing.",
            "Same sofa. Same dent. Same you.",
            "I've seen your watch history. Yikes.",
    };
    private static final String[] NIGHT = {
            "\"One more episode,\" said the liar.",
            "Tomorrow's you already hates this.",
            "Bedtime was a suggestion, apparently.",
            "Go on. Ruin tomorrow as well.",
            "You'll be asleep in 10 minutes. Mouth open.",
            "The phone AND the TV? Pick one.",
    };

    private static final Random RANDOM = new Random();
    private static String line = "", last = "";
    private static String[] from;

    private Roast() {
    }

    /** The current line, or "" for the ordinary greeting (one time in three, so the roasts land harder). */
    static String line(LocalDateTime now) {
        String[] lines = lines(now.getHour());
        if (lines != from) {
            from = lines;
            if (RANDOM.nextInt(3) == 0) return line = "";
            String before = last;
            if (now.getDayOfWeek() == DayOfWeek.MONDAY && RANDOM.nextInt(4) == 0) return line = last = "Monday. And here you are. Again.";
            do line = lines[RANDOM.nextInt(lines.length)]; while (line.equals(before));
            last = line;
        }
        return line;
    }

    /** The next call to line() picks another. */
    static void next() {
        from = null;
    }

    static String[] lines(int hour) {
        return hour < 5 ? LATE : hour < 12 ? MORNING : hour < 17 ? AFTERNOON : hour < 21 ? EVENING : NIGHT;
    }
}
