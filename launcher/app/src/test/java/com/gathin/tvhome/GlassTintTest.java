package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GlassTintTest {
    @Test public void onlyBrightPicturesByThemselves() {
        assertEquals(0f, GlassTint.of(GlassTint.AUTO, 45), 0);
        assertEquals(0.5f, GlassTint.of(GlassTint.AUTO, 97.5f), 0.001f);
        assertEquals(1f, GlassTint.of(GlassTint.AUTO, 177), 0);
        assertEquals(1f, GlassTint.of(GlassTint.ON, 10), 0);
        assertEquals(0f, GlassTint.of(GlassTint.OFF, 250), 0);
    }

    @Test public void brightness() {
        assertEquals(0, GlassTint.mean(new int[] {0xFF000000}), 0.01);
        assertEquals(127.5, GlassTint.mean(new int[] {0xFF000000, 0xFFFFFFFF}), 0.01);
    }
}
