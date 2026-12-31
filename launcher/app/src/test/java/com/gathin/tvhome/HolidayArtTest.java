package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

public class HolidayArtTest {
    @Test public void eachItsOwn() {
        assertEquals("\uD83E\uDE94", HolidayArt.of("Diwali").emoji[0]);
        assertTrue(HolidayArt.of("Holi").powder);
        assertFalse(HolidayArt.of("Holika Dahan").powder);
        assertFalse(HolidayArt.of("Bank holiday").powder);
        assertEquals("\uD83C\uDF84", HolidayArt.of("Christmas").emoji[0]);
        assertEquals("\uD83C\uDFF9", HolidayArt.of("Ram Navami").emoji[0]);
    }

    @Test public void noPartyOnDaysOfMourning() {
        assertNull(HolidayArt.of("Muharram*"));
        assertNull(HolidayArt.of("Good Friday"));
    }

    @Test public void everyListedHolidayHasSomething() {
        for (LocalDate day = LocalDate.of(2027, 1, 1); day.getYear() == 2027; day = day.plusDays(1)) {
            String name = Holidays.on(day);
            if (name != null && !name.equals("Good Friday") && !name.startsWith("Muharram")) assertNotNull(name, HolidayArt.of(name));
        }
    }
}
