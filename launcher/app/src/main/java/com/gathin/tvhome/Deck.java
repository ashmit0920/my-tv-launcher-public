package com.gathin.tvhome;

import android.content.SharedPreferences;

import java.util.Random;

/** Surprise Me's titles as a shuffled deck: none comes twice before all have come once, also after a restart. */
final class Deck {
    private static final String SEED = "deck_seed", TURN = "deck_turn", SIZE = "deck_size";

    private Deck() {
    }

    /** The place in the list of the next title. A list of another size is a new deck. */
    static int next(SharedPreferences kept, int size) {
        int turn = kept.getInt(TURN, 0);
        long seed = kept.getLong(SEED, 0);
        if (kept.getInt(SIZE, 0) != size || turn >= size) {
            turn = 0;
            seed = System.nanoTime();
        }
        kept.edit().putInt(SIZE, size).putLong(SEED, seed).putInt(TURN, turn + 1).apply();
        return card(seed, size, turn);
    }

    /** The card at this turn of the deck shuffled with this seed. */
    static int card(long seed, int size, int turn) {
        int[] cards = new int[size];
        for (int i = 0; i < size; i++) cards[i] = i;
        Random random = new Random(seed);
        for (int i = size - 1; i > 0; i--) {
            int j = random.nextInt(i + 1), card = cards[i];
            cards[i] = cards[j];
            cards[j] = card;
        }
        return cards[turn];
    }
}
