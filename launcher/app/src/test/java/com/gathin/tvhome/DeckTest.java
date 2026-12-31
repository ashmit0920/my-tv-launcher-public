package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class DeckTest {
    @Test public void everyTitleOnce() {
        Set<Integer> seen = new HashSet<>();
        for (int turn = 0; turn < 500; turn++) seen.add(Deck.card(42, 500, turn));
        assertEquals(500, seen.size());
        assertEquals(0, Deck.card(7, 1, 0));
    }

    @Test public void anotherSeedIsAnotherOrder() {
        int same = 0;
        for (int turn = 0; turn < 500; turn++) if (Deck.card(1, 500, turn) == Deck.card(2, 500, turn)) same++;
        assertNotEquals(500, same);
    }
}
