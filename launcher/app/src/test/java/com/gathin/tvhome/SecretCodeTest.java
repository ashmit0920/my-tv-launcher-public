package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SecretCodeTest {
    private static final int U = 19, D = 20, L = 21, R = 22;

    private static int hits(long gap, int... keys) {
        SecretCode code = new SecretCode();
        int hits = 0;
        long t = 10_000;
        for (int k : keys) if (code.press(k, t += gap)) hits++;
        return hits;
    }

    @Test public void theCode() { assertEquals(1, hits(300, U, U, D, D, R, R, L, L)); }
    @Test public void extraUpFirst() { assertEquals(1, hits(300, U, U, U, D, D, R, R, L, L)); }
    @Test public void afterOtherKeys() { assertEquals(1, hits(300, R, R, U, L, U, U, D, D, R, R, L, L)); }
    @Test public void tooSlow() { assertEquals(0, hits(2500, U, U, D, D, R, R, L, L)); }
    @Test public void wrong() { assertEquals(0, hits(300, U, U, D, D, L, R, L, R)); }

    @Test public void alwaysSomethingNewToSay() {
        String before = "";
        for (int i = 0; i < 2000; i++) {
            Roast.next();
            String line = Roast.line(java.time.LocalDateTime.of(2026, 12, 30, 15, 0));
            assertFalse(line.isEmpty());
            assertFalse(line, line.equals(before));
            before = line;
        }
    }

    @Test public void everyRoastBeforeAnyAgain() {
        java.time.LocalDateTime morning = java.time.LocalDateTime.of(2026, 12, 30, 7, 0);
        java.util.Set<String> seen = new java.util.HashSet<>();
        int all = Roast.lines(7).length;
        assertEquals(138, all);
        for (int i = 0; i < all; i++) {
            Roast.next();
            assertTrue(seen.add(Roast.line(morning)));
        }
    }

    @Test public void jokesOfYourOwn() throws Exception {
        java.io.File dir = java.nio.file.Files.createTempDirectory("jokes").toFile();
        Roast.load(dir);
        assertTrue(Roast.add(dir, "One"));
        assertTrue(Roast.add(dir, "Two"));
        Roast.load(dir);
        assertEquals(java.util.Arrays.asList("One", "Two"), Roast.own());
        int mine = 0;
        for (int i = 0; i < 1000; i++) {
            Roast.next();
            if (Roast.own().contains(Roast.line(java.time.LocalDateTime.of(2026, 12, 30, 15, 0)))) mine++;
        }
        assertTrue("" + mine, mine > 150 && mine < 350);
        assertTrue(Roast.remove(dir, "One"));
        Roast.load(dir);
        assertEquals(java.util.Arrays.asList("Two"), Roast.own());
        new java.io.File(dir, Roast.FILE_NAME).delete();
        dir.delete();
        Roast.load(null);
    }

    @Test public void roastsFitTheBubble() {
        for (int h = 0; h < 24; h++) for (String s : Roast.lines(h)) assertTrue(s, s.length() <= 44);
        assertFalse(Roast.lines(3) == Roast.lines(14));
    }
}
