package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LiquidGlassTest {
    @Test public void restsAtItsOwnShape() {
        assertEquals(0f, LiquidGlass.stretch(0f), 0f);
        assertEquals(1f, LiquidGlass.scale(0f, 0f), 0f);
    }

    @Test public void fasterIsLongerButNeverTears() {
        assertTrue(LiquidGlass.stretch(2000f) > LiquidGlass.stretch(500f));
        assertEquals(LiquidGlass.stretch(900f), LiquidGlass.stretch(-900f), 0f);
        assertTrue(LiquidGlass.stretch(1e6f) <= 0.24f);
    }

    @Test public void stretchedOneWayThinnerTheOther() {
        assertTrue(LiquidGlass.scale(0.2f, 0f) > 1f);
        assertTrue(LiquidGlass.scale(0f, 0.2f) < 1f);
    }
}
