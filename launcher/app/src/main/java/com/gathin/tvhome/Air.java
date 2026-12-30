package com.gathin.tvhome;

/**
 * The air by the hour, as India's air quality index: the mean of the last 24 hours of fine (PM2.5) and coarse (PM10)
 * dust, each on its own scale, and the worse of the two. From a model, so a station near by can say something else.
 */
final class Air {
    private static final int[] INDEX = {0, 50, 100, 200, 300, 400, 500};
    private static final double[] FINE = {0, 30, 60, 90, 120, 250, 380}, COARSE = {0, 50, 100, 250, 350, 430, 510};
    private static final String[] WORDS = {"Good", "Satisfactory", "Moderate", "Poor", "Very poor", "Severe"};
    private static final int[] COLORS = {0xFF4CD07D, 0xFFA8D84E, 0xFFFFD84D, 0xFFFF9F43, 0xFFFF5F57, 0xFFD64BD0};

    private final long start;
    /** Micrograms in a cubic metre; NaN where the service has none. */
    private final double[] fine, coarse;

    Air(long start, double[] fine, double[] coarse) {
        this.start = start;
        this.fine = fine;
        this.coarse = coarse;
    }

    /** The index at this time, or -1 without enough hours to tell. */
    int index(long time) {
        long hour = Math.floorDiv(time - start, Weather.HOUR);
        if (hour < 0 || hour >= fine.length) return -1;
        double a = mean(fine, (int) hour), b = mean(coarse, (int) hour);
        if (Double.isNaN(a) && Double.isNaN(b)) return -1;
        return Math.max(scale(a, FINE), scale(b, COARSE));
    }

    /** This hour's fine (PM2.5) and coarse (PM10) dust in micrograms, -1 where there is none. */
    int[] dust(long time) {
        long hour = Math.floorDiv(time - start, Weather.HOUR);
        if (hour < 0 || hour >= fine.length) return new int[] {-1, -1};
        return new int[] {whole(fine[(int) hour]), whole(coarse[(int) hour])};
    }

    private static int whole(double dust) {
        return Double.isNaN(dust) ? -1 : (int) Math.round(dust);
    }

    /** The colour of a figure of dust() on its own scale. */
    static int dustColor(int dust, boolean isFine) {
        return color(scale(dust, isFine ? FINE : COARSE));
    }

    private static double mean(double[] values, int last) {
        double sum = 0;
        int n = 0;
        for (int i = Math.max(0, last - 23); i <= last; i++) {
            if (Double.isNaN(values[i])) continue;
            sum += values[i];
            n++;
        }
        return n < 12 ? Double.NaN : sum / n;
    }

    static int scale(double dust, double[] steps) {
        if (Double.isNaN(dust)) return -1;
        for (int i = 1; i < steps.length; i++) {
            if (dust <= steps[i]) return (int) Math.round(INDEX[i - 1] + (dust - steps[i - 1]) / (steps[i] - steps[i - 1]) * (INDEX[i] - INDEX[i - 1]));
        }
        return 500;
    }

    private static int step(int index) {
        for (int i = 1; i < INDEX.length; i++) if (index <= INDEX[i]) return i - 1;
        return WORDS.length - 1;
    }

    static String words(int index) {
        return WORDS[step(index)];
    }

    static int color(int index) {
        return COLORS[step(index)];
    }
}
