package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ThumbsTest {
    @Test public void onlyHttps() {
        assertTrue(Thumbs.allowed("https://example.com/a.jpg"));
        assertFalse(Thumbs.allowed("http://example.com/a.jpg"));
        assertFalse(Thumbs.allowed("file:///data/x"));
        assertFalse(Thumbs.allowed(null));
    }

    @Test public void neverSmallerThanTheCard() {
        assertEquals(1, Thumbs.sample(400, 225, 336, 188));
        assertEquals(4, Thumbs.sample(1920, 1080, 336, 188));
    }
}
