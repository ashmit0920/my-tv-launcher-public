package com.gathin.tvhome;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * India's holidays and main festivals of 2026 to 2030, about 1 KB a year, and Valentine week. 2027 is the central government's list for
 * New Delhi where it names the day, and Drik Panchang's otherwise; the other years are from Google's calendar of holidays in
 * India. Those marked * follow the sighting of the moon and may move by a day.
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
    private static final String LIST_2026 = "0101 New Year's Day|0114 Pongal, Makar Sankranti|0123 Vasant Panchami|0126 Republic Day|"
            + "0215 Maha Shivaratri|0219 Shivaji Jayanti|0303 Holika Dahan|0304 Holi|0319 Gudi Padwa, Ugadi|"
            + "0321 Eid al-Fitr|0326 Ram Navami|0331 Mahavir Jayanti|0403 Good Friday|0414 Baisakhi, Ambedkar Jayanti|"
            + "0501 Buddha Purnima, Labour Day|0528 Bakrid (Eid al-Adha)|0626 Muharram|0716 Rath Yatra|"
            + "0815 Independence Day|0826 Onam, Milad-un-Nabi|0828 Raksha Bandhan|0904 Janmashtami|"
            + "0914 Ganesh Chaturthi|1002 Gandhi Jayanti|1011 Navratri begins|1020 Dussehra|1029 Karwa Chauth|"
            + "1108 Diwali|1109 Govardhan Puja|1111 Bhai Dooj|1115 Chhath Puja|1124 Guru Nanak Jayanti|1225 Christmas";
    private static final String LIST_2028 = "0101 New Year's Day|0115 Pongal, Makar Sankranti|0126 Republic Day|0131 Vasant Panchami|"
            + "0219 Shivaji Jayanti|0223 Maha Shivaratri|0227 Eid al-Fitr*|0311 Holi|0327 Gudi Padwa, Ugadi|"
            + "0403 Ram Navami|0407 Mahavir Jayanti|0414 Ambedkar Jayanti, Good Friday|0501 Labour Day|"
            + "0506 Bakrid (Eid al-Adha)*|0604 Muharram*|0624 Rath Yatra|0805 Raksha Bandhan|0813 Janmashtami|"
            + "0815 Independence Day|0823 Ganesh Chaturthi|0901 Onam|0919 Navratri begins|0927 Dussehra|"
            + "1002 Gandhi Jayanti|1007 Karwa Chauth|1017 Diwali|1019 Bhai Dooj|1023 Chhath Puja|1225 Christmas";
    private static final String LIST_2029 = "0101 New Year's Day|0114 Makar Sankranti, Pongal|0119 Vasant Panchami|0126 Republic Day|"
            + "0211 Maha Shivaratri|0215 Eid al-Fitr*|0219 Shivaji Jayanti|0301 Holi|0330 Good Friday|"
            + "0414 Ambedkar Jayanti, Gudi Padwa, Ugadi|0422 Ram Navami|0425 Bakrid (Eid al-Adha)*|"
            + "0426 Mahavir Jayanti|0501 Labour Day|0525 Muharram*|0713 Rath Yatra|0815 Independence Day|0822 Onam|"
            + "0823 Raksha Bandhan|0901 Janmashtami|0911 Ganesh Chaturthi|1002 Gandhi Jayanti|1008 Navratri begins|"
            + "1016 Dussehra|1026 Karwa Chauth|1105 Diwali|1107 Bhai Dooj|1111 Chhath Puja|1225 Christmas";
    private static final String LIST_2030 = "0101 New Year's Day|0114 Makar Sankranti, Pongal|0126 Republic Day|0205 Eid al-Fitr*|"
            + "0207 Vasant Panchami|0219 Shivaji Jayanti|0302 Maha Shivaratri|0320 Holi|0403 Gudi Padwa, Ugadi|"
            + "0412 Ram Navami|0414 Ambedkar Jayanti, Bakrid (Eid al-Adha)*|0416 Mahavir Jayanti|0419 Good Friday|"
            + "0501 Labour Day|0514 Muharram*|0702 Rath Yatra|0813 Raksha Bandhan|0815 Independence Day|"
            + "0821 Janmashtami|0901 Ganesh Chaturthi|0909 Onam|0928 Navratri begins|1002 Gandhi Jayanti|1006 Dussehra|"
            + "1015 Karwa Chauth|1026 Diwali|1028 Bhai Dooj|1101 Chhath Puja|1225 Christmas";
    /** The same every year. */
    private static final String VALENTINE = "0207 Rose Day|0208 Propose Day|0209 Chocolate Day|0210 Teddy Day|0211 Promise Day|0212 Hug Day|"
            + "0213 Kiss Day|0214 Valentine's Day|0215 Slap Day";
    private static final Map<LocalDate, String> DAYS = new HashMap<>();

    static {
        String[] years = {LIST_2026, LIST, LIST_2028, LIST_2029, LIST_2030};
        for (int i = 0; i < years.length; i++) {
            put(2026 + i, years[i]);
            put(2026 + i, VALENTINE);
        }
    }

    private static void put(int year, String list) {
        for (String entry : list.split("\\|")) {
            DAYS.merge(LocalDate.of(year, Integer.parseInt(entry.substring(0, 2)), Integer.parseInt(entry.substring(2, 4))), entry.substring(5), (a, b) -> a + ", " + b);
        }
    }

    private Holidays() {
    }

    /** The first holiday from this day on, itself included; null after the last one listed. */
    static LocalDate next(LocalDate day) {
        LocalDate next = null;
        for (LocalDate each : DAYS.keySet()) if (!each.isBefore(day) && (next == null || each.isBefore(next))) next = each;
        return Birthdays.first(next, Events.next(day, true));
    }

    /** What the day is, or null. */
    static String on(LocalDate day) {
        String own = Events.names(Events.on(day, true));
        return Birthdays.join(DAYS.get(day), own.isEmpty() ? null : own);
    }
}
