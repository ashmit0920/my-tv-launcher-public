package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PlaceTest {
    @Test public void labels() {
        assertEquals("Patiala, Punjab, India", new Place("Patiala", "Punjab", "India", 1, 2).label);
        assertEquals("Delhi, India", new Place("Delhi", "Delhi", "India", 1, 2).label);
        assertEquals("Atlantis", new Place("Atlantis", "", "", 1, 2).label);
    }

    @Test public void escapesWhatIsTyped() {
        assertTrue(Place.address("New Delhi&x=1").endsWith("name=New+Delhi%26x%3D1"));
    }

    @Test public void howOften() {
        assertEquals("Never", Roast.often(0));
        assertEquals("Every 5 min", Roast.often(5));
        assertEquals("Every hour", Roast.often(60));
    }
}
