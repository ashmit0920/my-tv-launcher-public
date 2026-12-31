package com.gathin.tvhome;

/** What each holiday's card wears: lamps at Diwali, colours at Holi. Days of mourning wear nothing. */
final class HolidayArt {
    /** The day before, and the day itself, as parts of everything there is. */
    static final float BEFORE = 0.4f, DAY = 0.8f;
    private static final int GOLD = 0xFFFFC94A, RED = 0xFFFF5A5A, GREEN = 0xFF4CD07D, WHITE = 0xFFFFFFFF, PINK = 0xFFFF6FB5, BLUE = 0xFF5DB8FF,
            VIOLET = 0xFFB57BFF, SAFFRON = 0xFFFF9933, INDIA_GREEN = 0xFF2FB24C;

    /** Emoji, the most important first, and the confetti's colours. */
    final String[] emoji;
    final int[] colors;
    /** Holi: clouds of colour instead of paper. */
    final boolean powder;

    private HolidayArt(boolean powder, int[] colors, String... emoji) {
        this.emoji = emoji;
        this.colors = colors;
        this.powder = powder;
    }

    private static HolidayArt art(int[] colors, String... emoji) {
        return new HolidayArt(false, colors, emoji);
    }

    /** The card's glass: the first of the colours that is one. */
    int color() {
        for (int color : colors) if (color != WHITE) return color;
        return GOLD;
    }

    /** For a holiday of this name; null for one that is not celebrated. */
    static HolidayArt of(String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        if (has(n, "muharram", "good friday", "martyrdom")) return null;
        if (has(n, "holika", "lohri")) return art(new int[] {GOLD, SAFFRON, RED}, "\uD83D\uDD25", "\u2728", "\uD83C\uDF3E");                               // fire, sparkles, grain
        if (n.contains("holi") && !n.contains("holiday")) return new HolidayArt(true, new int[] {PINK, GOLD, GREEN, BLUE, VIOLET, SAFFRON}, "\uD83C\uDFA8", "\uD83D\uDCA6", "\uD83C\uDF08");   // paint, water, rainbow
        if (has(n, "diwali", "dhanteras", "govardhan")) return art(new int[] {GOLD, SAFFRON, 0xFFFFE9A8, PINK}, "\uD83E\uDE94", "\u2728", "\uD83E\uDE94", "\uD83C\uDF1F"); // lamps, sparkles, star
        if (n.contains("christmas")) return art(new int[] {RED, GREEN, WHITE, GOLD}, "\uD83C\uDF84", "\uD83C\uDF85", "\u2744\uFE0F", "\uD83C\uDF81", "\uD83D\uDD14");      // tree, Santa, snow, present, bell
        if (n.contains("new year")) return art(new int[] {GOLD, PINK, BLUE, WHITE, VIOLET}, "\uD83C\uDF89", "\uD83E\uDD42", "\uD83C\uDF8A", "\uD83E\uDD73", "\u2728"); // popper, glasses, confetti ball, party face
        if (has(n, "republic", "independence")) return art(new int[] {SAFFRON, WHITE, INDIA_GREEN}, "\uD83C\uDDEE\uD83C\uDDF3", "\uD83E\uDE81", "\uD83C\uDF96\uFE0F");     // flag, kite, medal
        if (has(n, "makar", "pongal")) return art(new int[] {GOLD, SAFFRON, GREEN, BLUE}, "\uD83E\uDE81", "\u2600\uFE0F", "\uD83C\uDF3E");                      // kite, sun, grain
        if (has(n, "eid", "milad", "bakrid")) return art(new int[] {GREEN, GOLD, WHITE}, "\uD83C\uDF19", "\u2B50", "\uD83D\uDD4C");                              // moon, star, mosque
        if (has(n, "raksha", "bhai")) return art(new int[] {RED, GOLD, PINK}, "\uD83C\uDF80", "\uD83C\uDF6C", "\uD83D\uDC9B");                                    // ribbon, sweet, heart
        if (n.contains("janmashtami")) return art(new int[] {BLUE, GREEN, GOLD}, "\uD83E\uDD9A", "\uD83C\uDFFA", "\uD83E\uDEB7");                               // peacock, pot, lotus
        if (n.contains("ganesh")) return art(new int[] {SAFFRON, RED, GOLD}, "\uD83D\uDC18", "\uD83C\uDF3A", "\uD83E\uDD65");                                   // elephant, hibiscus, coconut
        if (has(n, "dussehra", "ram ", "rama", "hanuman")) return art(new int[] {SAFFRON, GOLD, RED}, "\uD83C\uDFF9", "\uD83D\uDD25", "\uD83C\uDF3C");            // bow, fire, marigold
        if (has(n, "navratri", "navami", "ashtami", "durga")) return art(new int[] {RED, PINK, GOLD, GREEN}, "\uD83C\uDF3A", "\uD83E\uDE94", "\uD83E\uDD41");    // hibiscus, lamp, drum
        if (has(n, "chhath", "karwa")) return art(new int[] {SAFFRON, GOLD, RED}, "\u2600\uFE0F", "\uD83C\uDF15", "\uD83E\uDE94");                              // sun, moon, lamp
        if (has(n, "shivaratri")) return art(new int[] {BLUE, WHITE, VIOLET}, "\uD83D\uDD31", "\uD83C\uDF19", "\uD83E\uDEB7");                                  // trident, moon, lotus
        if (has(n, "buddha", "mahavir", "gandhi", "guru", "valmiki", "ambedkar")) return art(new int[] {WHITE, GOLD, SAFFRON}, "\uD83E\uDEB7", "\uD83D\uDD4A\uFE0F", "\u2728"); // lotus, dove
        if (n.contains("easter")) return art(new int[] {PINK, GOLD, GREEN, BLUE}, "\uD83D\uDC23", "\uD83C\uDF37", "\uD83E\uDD5A");                              // chick, tulip, egg
        if (has(n, "valentine", "rose day", "propose", "promise", "hug day", "kiss day")) return art(new int[] {RED, PINK, WHITE}, "\u2764\uFE0F", "\uD83C\uDF39", "\uD83D\uDC95");
        if (has(n, "onam", "ugadi", "baisakhi", "panchami", "tritiya", "purnima")) return art(new int[] {GOLD, SAFFRON, GREEN}, "\uD83C\uDF3C", "\uD83C\uDF3E", "\u2728");   // flowers
        return art(new int[] {GOLD, PINK, BLUE, GREEN}, "\uD83C\uDF89", "\u2728", "\uD83C\uDF88");
    }

    private static boolean has(String name, String... parts) {
        for (String part : parts) if (name.contains(part)) return true;
        return false;
    }
}
