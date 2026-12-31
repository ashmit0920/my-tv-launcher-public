package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class TonightTest {
    private static WatchNextItem item(long position, long duration) {
        return new WatchNextItem(1, "A", null, "a.b", "B", null, null, 0, position * 60_000, duration * 60_000, 0);
    }

    @Test public void evenings() {
        assertFalse(Tonight.evening(19, 20));
        assertTrue(Tonight.evening(20, 20));
        assertTrue(Tonight.evening(1, 20));
        assertFalse(Tonight.evening(4, 20));
        assertFalse(Tonight.evening(23, 0));
    }

    @Test public void onlyWithAKnownEnd() {
        WatchNextItem good = item(20, 45);
        assertSame(good, Tonight.choose(Arrays.asList(item(5, 0), item(0, 45), item(2, 8), item(44, 45), item(36, 45), good, item(1, 90))));
        assertNull(Tonight.choose(Arrays.asList(item(5, 0))));
    }

    @Test public void words() {
        assertEquals("25 min left \u00B7 Ends 10:45 PM", Tonight.words(25, 22 * 60 + 20));
        assertEquals("1 h 5 min left \u00B7 Ends 12:35 AM", Tonight.words(65, 23 * 60 + 30));
        assertEquals("2 h left \u00B7 Ends 10:00 PM", Tonight.words(120, 20 * 60));
    }
}
