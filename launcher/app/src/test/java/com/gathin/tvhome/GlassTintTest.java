package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GlassTintTest {
    @Test public void onlyBrightPicturesByThemselves() {
        assertEquals(0f, GlassTint.of(45), 0);
        assertEquals(0.5f, GlassTint.of(97.5f), 0.001f);
        assertEquals(1f, GlassTint.of(177), 0);
    }

    @Test public void brightness() {
        assertEquals(0, GlassTint.mean(new int[] {0xFF000000}), 0.01);
        assertEquals(127.5, GlassTint.mean(new int[] {0xFF000000, 0xFFFFFFFF}), 0.01);
    }
}
