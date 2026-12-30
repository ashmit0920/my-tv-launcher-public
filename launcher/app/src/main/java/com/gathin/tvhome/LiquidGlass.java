package com.gathin.tvhome;

/** liquid_focus: the arithmetic of a highlight that behaves like a drop. */
final class LiquidGlass {
    private static final float MAX = 0.24f;

    private LiquidGlass() {
    }

    /** Stretch for a speed in dp per second: grows with it, and levels off so a held key cannot tear the drop. */
    static float stretch(float dpPerSecond) {
        float v = Math.abs(dpPerSecond) / 1500f;
        return MAX * v / (1f + v);
    }

    /** Scale along an axis: longer with its own stretch, thinner with the other's, so the drop keeps its volume. */
    static float scale(float along, float across) {
        return Math.max(0.8f, Math.min(1.3f, 1f + along - 0.55f * across));
    }
}
