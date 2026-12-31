package com.gathin.tvhome;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * India's holidays and main festivals of 2027. Dates are the central government's list for New Delhi where it names
 * the day, and Drik Panchang's otherwise. Those marked * follow the sighting of the moon and may move by a day.
 */
final class Holidays {
    private static final String LIST = "0101 New Year's Day|0114 Lohri|0115 Makar Sankranti, Pongal|0126 Republic Day|"
            + "0211 Vasant Panchami|0219 Shivaji Jayanti|0220 Guru Ravidas Jayanti|0306 Maha Shivaratri|0310 Eid al-Fitr*|"
            + "0321 Holika Dahan|0322 Holi|0326 Good Friday|0328 Easter|0407 Ugadi, Gudi Padwa, Chaitra Navratri begins|"
            + "0414 Baisakhi, Ambedkar Jayanti|0415 Ram Navami|0419 Mahavir Jayanti|0420 Hanuman Jayanti|0501 Labour Day|"
            + "0509 Akshaya Tritiya|0517 Bakrid (Eid al-Adha)*|0520 Buddha Purnima|0616 Muharram*|0705 Rath Yatra|"
            + "0718 Guru Purnima|0815 Independence Day, Milad-un-Nabi*|0817 Raksha Bandhan|0825 Janmashtami|"
            + "0904 Ganesh Chaturthi|0912 Onam|0930 Navratri begins|1002 Gandhi Jayanti|1007 Durga Ashtami|1008 Maha Navami|"
            + "1009 Dussehra|1015 Valmiki Jayanti|1018 Karwa Chauth|1027 Dhanteras|1029 Diwali|1030 Govardhan Puja|"
            + "1031 Bhai Dooj|1104 Chhath Puja|1114 Guru Nanak Jayanti|1225 Christmas";
    private static final Map<LocalDate, String> DAYS = new HashMap<>();
    /** The other years' lists on this TV (HolidayLists). */
    private static volatile Map<LocalDate, String> more = new HashMap<>();

    static {
        for (String entry : LIST.split("\\|")) {
            DAYS.put(LocalDate.of(2027, Integer.parseInt(entry.substring(0, 2)), Integer.parseInt(entry.substring(2, 4))),
                    entry.substring(5));
        }
    }

    private Holidays() {
    }

    /** Reads the years that were downloaded. */
    static void load(java.io.File dir) {
        Map<LocalDate, String> found = new HashMap<>();
        for (int year : HolidayLists.YEARS) {
            for (String line : Events.read(dir, HolidayLists.file(year)).split("\\R")) {
                if (!line.matches("\\d{4} .+")) continue;
                try {
                    found.put(LocalDate.of(year, Integer.parseInt(line.substring(0, 2)), Integer.parseInt(line.substring(2, 4))), line.substring(5));
                } catch (java.time.DateTimeException ignored) {
                    // Not a day.
                }
            }
        }
        more = found;
    }

    /** How many days of this year are listed. */
    static int count(int year) {
        int count = 0;
        for (LocalDate day : more.keySet()) if (day.getYear() == year) count++;
        for (LocalDate day : DAYS.keySet()) if (day.getYear() == year) count++;
        return count;
    }

    /** The first holiday from this day on, itself included; null after the last one listed. */
    static LocalDate next(LocalDate day) {
        LocalDate next = null;
        for (LocalDate each : DAYS.keySet()) if (!each.isBefore(day) && (next == null || each.isBefore(next))) next = each;
        for (LocalDate each : more.keySet()) if (!each.isBefore(day) && (next == null || each.isBefore(next))) next = each;
        return Birthdays.first(next, Events.next(day, true));
    }

    /** What the day is, or null. */
    static String on(LocalDate day) {
        String own = Events.names(Events.on(day, true));
        return Birthdays.join(DAYS.containsKey(day) ? DAYS.get(day) : more.get(day), own.isEmpty() ? null : own);
    }
}
