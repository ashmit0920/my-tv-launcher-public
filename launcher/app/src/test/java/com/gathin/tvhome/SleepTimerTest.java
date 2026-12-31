package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SleepTimerTest {
    @Test public void leavesOtherServicesAlone() {
        assertEquals("", SleepTimer.without(null, "a/.B"));
        assertEquals("", SleepTimer.without("a/.B", "a/.B"));
        assertEquals("x/.Y:z/.W", SleepTimer.without("x/.Y:a/.B:z/.W", "a/.B"));
        assertEquals("a/.BB", SleepTimer.without("a/.BB", "a/.B"));
    }
}
