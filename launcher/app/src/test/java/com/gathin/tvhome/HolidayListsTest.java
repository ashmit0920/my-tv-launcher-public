package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;

public class HolidayListsTest {
    private static String event(String date, String title, String about) {
        return "BEGIN:VEVENT\r\nDTSTART;VALUE=DATE:" + date + "\r\nDESCRIPTION:" + about + "\r\nSUMMARY:" + title + "\r\nEND:VEVENT\r\n";
    }

    private static final String CALENDAR = event("20281017", "Diwali/Deepavali", "Public holiday") + event("20280227", "Ramzan Id (tentative)", "Public holiday\\nDate is tenta\r\n tive")
            + event("20280115", "Pongal", "Observance") + event("20280115", "Makar Sankranti", "Observance") + event("20280813", "Janmashtami", "Public holiday")
            + event("20280813", "Janmashtami (Smarta)", "Observance") + event("20281224", "Christmas Eve", "Observance") + event("20270322", "Holi", "Public holiday");

    @Test public void theYearsHolidaysInOrder() {
        assertEquals("0115 Pongal, Makar Sankranti\n0227 Eid al-Fitr*\n0813 Janmashtami\n1017 Diwali\n", HolidayLists.list(CALENDAR, 2028));
        assertEquals("", HolidayLists.list(CALENDAR, 2029));
        assertEquals("", HolidayLists.list("<html>", 2028));
    }

    @Test public void keptAndDeleted() throws Exception {
        File dir = Files.createTempDirectory("lists").toFile();
        LocalDate diwali = LocalDate.of(2028, 10, 17);
        Events.write(dir, HolidayLists.file(2028), HolidayLists.list(CALENDAR, 2028));
        Holidays.load(dir);
        assertEquals("Diwali", Holidays.on(diwali));
        assertEquals(4, Holidays.count(2028));
        assertEquals(LocalDate.of(2028, 1, 15), Holidays.next(LocalDate.of(2027, 12, 26)));
        HolidayLists.delete(dir, 2028);
        assertNull(Holidays.on(diwali));
        assertEquals(0, dir.list().length);
        dir.delete();
    }
}
