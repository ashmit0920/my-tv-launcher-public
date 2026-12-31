package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Arrays;

public class EventsTest {
    private File dir;

    @Before public void folder() throws Exception {
        dir = Files.createTempDirectory("events").toFile();
        Events.load(dir);
        Birthdays.load(dir);
    }

    @After public void clean() {
        for (File file : dir.listFiles()) file.delete();
        dir.delete();
        Events.load(null);
        Birthdays.load(null);
    }

    @Test public void keepsWhatWasAdded() {
        LocalDate day = LocalDate.of(2027, 3, 24);
        assertTrue(Events.add(dir, new Events.Event(MonthDay.from(day), 0, "Anniversary", "Asha & Ravi")));
        assertTrue(Events.add(dir, new Events.Event(MonthDay.of(6, 2), 2027, "Trip", "Goa")));
        Events.load(dir);
        assertEquals(Arrays.asList("Anniversary", "Trip"), Events.tags());
        assertEquals("Asha & Ravi", Birthdays.event(day));
        assertEquals("Asha & Ravi", Birthdays.event(day.plusYears(3)));
        assertEquals("Goa", Birthdays.event(LocalDate.of(2027, 6, 2)));
        assertNull(Birthdays.event(LocalDate.of(2028, 6, 2)));
        assertEquals(LocalDate.of(2028, 3, 24), Events.next(LocalDate.of(2027, 6, 3), false));
        assertTrue(Events.remove(dir, Events.on(day, false).get(0)));
        Events.load(dir);
        assertNull(Birthdays.event(day));
    }

    @Test public void anOwnHolidayIsAHoliday() {
        LocalDate day = LocalDate.of(2027, 1, 5);
        assertTrue(Events.add(dir, new Events.Event(MonthDay.from(day), 2027, Events.HOLIDAY, "Office off")));
        assertEquals("Office off", Holidays.on(day));
        assertEquals(day, Holidays.next(LocalDate.of(2027, 1, 2)));
        assertTrue(Events.tags().isEmpty());
        assertTrue(Events.on(day, false).isEmpty());
    }

    @Test public void birthdaysWithTheRemote() {
        LocalDate day = LocalDate.of(2027, 7, 9);
        assertTrue(Birthdays.add(dir, day, "Asha"));
        assertTrue(Birthdays.add(dir, day, "Ravi Kumar"));
        assertEquals("Asha's Birthday, Ravi Kumar's Birthday", Birthdays.on(day));
        assertEquals(Arrays.asList("Asha", "Ravi Kumar"), Birthdays.names(dir, day));
        assertTrue(Birthdays.remove(dir, day, "Asha"));
        Birthdays.load(dir);
        assertEquals("Ravi Kumar's Birthday", Birthdays.on(day));
    }

    @Test public void whatIsThereCanBeChanged() {
        LocalDate day = LocalDate.of(2027, 7, 9);
        assertTrue(Birthdays.add(dir, day, "Asha"));
        assertTrue(Birthdays.add(dir, day, "Ravi"));
        assertTrue(Birthdays.change(dir, day, "Asha", MonthDay.of(7, 12), "Asha"));
        assertTrue(Birthdays.change(dir, day, "Ravi", MonthDay.of(7, 9), "Ravi Kumar"));
        Birthdays.load(dir);
        assertEquals("Asha's Birthday", Birthdays.on(LocalDate.of(2027, 7, 12)));
        assertEquals("Ravi Kumar's Birthday", Birthdays.on(day));
        assertEquals(false, Birthdays.change(dir, day, "Nobody", MonthDay.of(1, 1), "Nobody"));
        assertTrue(Events.add(dir, new Events.Event(MonthDay.from(day), 2027, "Trip", "Goa")));
        Events.Event trip = Events.on(day, false).get(0);
        assertTrue(Events.change(dir, trip, new Events.Event(MonthDay.of(8, 1), 2028, "Trip", "Goa")));
        Events.load(dir);
        assertTrue(Events.on(day, false).isEmpty());
        assertEquals("Goa", Birthdays.event(LocalDate.of(2028, 8, 1)));
        assertEquals(31, CalendarMenu.turned(1, -1, 31));
        assertEquals(3, LauncherSettingsActivity.step(0, -1, 4));
        assertEquals(0, LauncherSettingsActivity.step(-1, 1, 4));
        assertEquals("Misty Lake 2", LauncherSettingsActivity.tidy("04-misty-lake_2.jpg"));
        assertEquals(1, CalendarMenu.turned(12, 1, 12));
        assertEquals(29, CalendarMenu.days(2, 0));
        assertEquals(28, CalendarMenu.days(2, 2027));
    }

    @Test public void whatIsDoneLeavesTheHomeCard() {
        LocalDate day = LocalDate.of(2027, 7, 9);
        assertTrue(Events.add(dir, new Events.Event(MonthDay.from(day), 0, "Reminder", "Pay rent")));
        assertTrue(Events.add(dir, new Events.Event(MonthDay.of(7, 11), 2027, "Reminder", "Call")));
        Events.Event rent = Events.on(day, false).get(0);
        assertEquals(day, Events.soon(day.minusDays(5)));
        assertNull(Events.soon(day.minusDays(6)));
        assertTrue(Events.tick(dir, rent, day, true));
        Events.load(dir);
        rent = Events.on(day, false).get(0);
        assertTrue(Events.isDone(rent, day));
        assertEquals("\u2713 Pay rent", Birthdays.event(day));
        assertEquals(day.plusDays(2), Events.soon(day));
        assertEquals("Pay rent", Birthdays.event(day.plusYears(1)));
        assertTrue(Events.tick(dir, rent, day, false));
        assertEquals(day, Events.soon(day));
    }

    @Test public void brokenLinesAreLeftOut() {
        assertEquals(1, Events.parse("nonsense\n40-01 | A | B\n01-02 | | B\n01-02 | A | B | C\n").size());
        assertEquals("a b", RemoteMenu.clean(" a|\nb "));
    }
}
