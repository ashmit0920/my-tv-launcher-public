package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Locale;
import java.util.Random;

/**
 * What each holiday's card wears: a few emoji that belong to it, lamps at Diwali or kites at Makar Sankranti, or a
 * drawing in thin lines, and a little gold dust. Quiet the day before, clearer on the day. Days of mourning wear nothing.
 */
final class HolidayArt {
    enum Motif { FIREWORK, LAMP, COLOURS, SNOW, WHEEL, MOON, KITE, LOTUS, FLAME, HEART, BOW, RANGOLI }

    /** The day before, and the day itself, as parts of everything there is. */
    static final float BEFORE = 0.3f, DAY = 0.6f;
    private static final int GOLD = 0xFFFFD98A, WHITE = 0xFFFFFFFF, PINK = 0xFFFF8FC4, BLUE = 0xFF9CCBFF, VIOLET = 0xFFC9A6FF, SAFFRON = 0xFFFFB066, GREEN = 0xFF7FDCA4,
            RED = 0xFFFF8A80;

    /** Valentine week, a day each. */
    private static final String[][] LOVE = {{"rose day", "\uD83C\uDF39"}, {"propose", "\uD83D\uDC8D"}, {"chocolate", "\uD83C\uDF6B"}, {"teddy", "\uD83E\uDDF8"}, {"promise", "\uD83E\uDD1E"}, {"hug day", "\uD83E\uDD17"}, {"kiss day", "\uD83D\uDC8B"}, {"valentine", "\u2764\uFE0F"}, {"slap day", "\uD83D\uDC4B"}};

    final Motif motif;
    /** Where the emoji go, the first in the middle: x, y, size, turn. */
    private static final float[][] PLACES = {{0, 2, 58, 0}, {38, -42, 25, 12}, {-44, 40, 25, -12}, {40, 46, 22, 10}};
    /** Emoji that belong to the day, the main one first, or "" where the lines say it all; and what the card says on the day, or null. */
    final String emoji, words;
    /** The lines' colour, and the card's glass. */
    final int color;

    private HolidayArt(Motif motif, int color, String emoji, String words) {
        this.motif = motif;
        this.color = color;
        this.emoji = emoji;
        this.words = words;
    }

    /** For a holiday of this name; null for one that is not celebrated. */
    static HolidayArt of(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (has(n, "muharram", "good friday", "martyrdom")) return null;
        if (has(n, "holika", "lohri")) return new HolidayArt(Motif.FLAME, SAFFRON, "\uD83D\uDD25 \uD83C\uDF3E \u2728 \uD83D\uDD25", n.contains("lohri") ? "Happy Lohri!" : null);
        if (n.contains("holi") && !n.contains("holiday")) return new HolidayArt(Motif.COLOURS, PINK, "\uD83C\uDFA8 \uD83D\uDCA6 \uD83C\uDF08 \uD83D\uDCA6", "Bura Na Mano, Holi Hai!");
        if (has(n, "diwali", "dhanteras", "govardhan")) return new HolidayArt(Motif.LAMP, GOLD, "\uD83E\uDE94 \u2728 \uD83E\uDE94 \uD83C\uDF38", "Shubh Diwali!");
        if (n.contains("christmas")) return new HolidayArt(Motif.SNOW, BLUE, "\uD83C\uDF84 \uD83C\uDF85 \u2744\uFE0F \uD83C\uDF81", "Yeshu Di Balle Balle!");
        if (n.contains("new year")) return new HolidayArt(Motif.FIREWORK, GOLD, "", "Happy New Year!");
        if (has(n, "republic", "independence")) return new HolidayArt(Motif.WHEEL, BLUE, "\uD83C\uDDEE\uD83C\uDDF3 \uD83E\uDE81 \uD83D\uDD4A\uFE0F \uD83E\uDE81", "Jai Hind!");
        if (n.contains("easter")) return new HolidayArt(Motif.RANGOLI, PINK, "\uD83D\uDC23 \uD83C\uDF37 \uD83E\uDD5A \uD83C\uDF37", null);
        if (n.contains("janmashtami")) return new HolidayArt(Motif.LOTUS, BLUE, "\uD83E\uDD9A \uD83E\uDE88 \uD83C\uDF38 \u2728", "Jai Shri Krishna!");
        if (n.contains("ganesh")) return new HolidayArt(Motif.RANGOLI, SAFFRON, "\uD83D\uDC18 \uD83C\uDF3A \uD83E\uDD65 \uD83C\uDF3A", "Ganpati Bappa Morya!");
        if (n.contains("vasant panchami")) return new HolidayArt(Motif.KITE, GOLD, "\uD83E\uDE81 \uD83C\uDF3C \uD83E\uDE81 \u2600\uFE0F", null);
        if (has(n, "makar", "pongal")) return new HolidayArt(Motif.KITE, SAFFRON, "\uD83E\uDE81 \u2600\uFE0F \uD83E\uDE81 \uD83C\uDF3E", null);
        if (n.contains("karwa")) return new HolidayArt(Motif.MOON, RED, "\uD83C\uDF15 \uD83E\uDE94 \u2764\uFE0F \u2728", null);
        if (n.contains("chhath")) return new HolidayArt(Motif.RANGOLI, SAFFRON, "\u2600\uFE0F \uD83E\uDE94 \uD83C\uDF3E \uD83E\uDE94", null);
        if (has(n, "navratri", "navami", "ashtami") && !n.contains("ram ")) return new HolidayArt(Motif.RANGOLI, PINK, "\uD83D\uDC83 \uD83E\uDE94 \uD83C\uDF3A \u2728", null);
        if (has(n, "eid", "milad", "bakrid")) return new HolidayArt(Motif.MOON, GREEN, "\uD83C\uDF19 \u2B50 \uD83D\uDD4C \u2728", null);
        if (has(n, "dussehra", "ram ", "rama", "hanuman")) return new HolidayArt(Motif.BOW, SAFFRON, "\uD83C\uDFF9 \uD83D\uDD25 \uD83C\uDF3C \u2728", null);
        for (String[] day : LOVE) if (n.contains(day[0])) return new HolidayArt(Motif.HEART, RED, day[1] + (day[0].equals("slap day") ? " \uD83D\uDE02" : " \uD83D\uDC95 \u2764\uFE0F \u2728"), null);
        if (has(n, "raksha", "bhai")) return new HolidayArt(Motif.RANGOLI, RED, "\uD83C\uDF80 \uD83D\uDC9B \uD83C\uDF6C \u2728", null);
        if (has(n, "buddha", "mahavir", "gandhi", "guru", "valmiki", "ambedkar", "shivaratri")) return new HolidayArt(Motif.LOTUS, VIOLET, "\uD83E\uDEB7 \uD83D\uDD4A\uFE0F \u2728 \uD83E\uDEB7", null);
        return new HolidayArt(Motif.RANGOLI, GOLD, "\uD83C\uDF3C \uD83C\uDF38 \u2728 \uD83C\uDF3C", null);
    }

    private static boolean has(String name, String... parts) {
        for (String part : parts) if (name.contains(part)) return true;
        return false;
    }

    /** On the card's right side, on a card this large. */
    void draw(Canvas canvas, float width, float height, float part) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float x = width - 62, y = height / 2 - 3;
        int save = canvas.save();
        Path card = new Path();
        card.addRoundRect(0, 0, width, height, HomeCards.ROUND, HomeCards.ROUND, Path.Direction.CW);
        canvas.clipPath(card);
        glow(canvas, paint, x, y, 92, color, 0.45f * part);
        if (motif == Motif.COLOURS) {
            int[] colors = {PINK, GOLD, GREEN, BLUE, VIOLET, SAFFRON};
            float[][] clouds = {{-30, -34, 46}, {18, -22, 40}, {-4, 8, 50}, {34, 26, 42}, {-46, 30, 38}, {8, 46, 40}};
            for (int i = 0; i < clouds.length; i++) glow(canvas, paint, x + clouds[i][0], y + clouds[i][1], clouds[i][2], colors[i], 1.1f * part);
        }
        dust(canvas, paint, width, height, part);
        canvas.translate(x, y);
        // Behind the emoji only what goes round it: a wheel, a rangoli.
        if (!emoji.isEmpty()) {
            if (motif == Motif.WHEEL || motif == Motif.RANGOLI) {
                pen(paint, 0.7f * part);
                canvas.save();
                canvas.scale(1.35f, 1.35f);
                lines(canvas, paint);
                canvas.restore();
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(clear(WHITE, part < DAY ? 0.75f : 1));   // smaller, fewer and a little faint the day before
            paint.setTextAlign(Paint.Align.CENTER);
            String[] all = emoji.split(" ");
            for (int i = 0; i < Math.min(all.length, part < DAY ? 2 : 4); i++) {
                float[] at = PLACES[i];
                float size = part < DAY ? at[2] * 0.8f : at[2];
                paint.setTextSize(size);
                canvas.save();
                canvas.rotate(at[3], at[0], at[1]);
                canvas.drawText(all[i], at[0], at[1] + size * 0.36f, paint);
                canvas.restore();
            }
        } else {
            pen(paint, 1.5f * part);
            lines(canvas, paint);
        }
        canvas.restoreToCount(save);
    }

    private void pen(Paint paint, float strength) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(1.3f);
        paint.setColor(clear(GlassView.lift(color, 0.25f), Math.min(1, strength)));
    }

    /** Fine specks, most of them near the drawing. */
    private void dust(Canvas canvas, Paint paint, float width, float height, float part) {
        Random random = new Random(7);
        for (int i = 0; i < Math.round(70 * part); i++) {
            float far = random.nextFloat(), x = width - 6 - far * far * width * 0.52f, y = 8 + random.nextFloat() * (height - 16), size = 0.5f + random.nextFloat() * 0.9f;
            paint.setColor(clear(i % 3 == 0 ? WHITE : GlassView.lift(color, 0.3f), 0.35f + random.nextFloat() * 0.5f));
            canvas.drawCircle(x, y, size, paint);
        }
    }

    private void lines(Canvas canvas, Paint paint) {
        Path path = new Path();
        switch (motif) {
            case FIREWORK:
                burst(canvas, paint, 2, 4, 42, 20);
                burst(canvas, paint, -44, -30, 17, 12);
                burst(canvas, paint, 36, -46, 13, 10);
                break;
            case LAMP:
                path.moveTo(-36, 14);                            // the bowl
                path.cubicTo(-30, 42, 30, 42, 40, 10);
                path.cubicTo(24, 20, -18, 22, -36, 14);
                path.moveTo(-14, 37);
                path.lineTo(14, 37);
                flame(path, 4, 12, 40);
                flame(path, 4, 9, 20);
                canvas.drawPath(path, paint);
                break;
            case FLAME:
                flame(path, 0, 38, 82);
                flame(path, 0, 36, 52);
                flame(path, 0, 34, 26);
                canvas.drawPath(path, paint);
                break;
            case SNOW:
                for (int i = 0; i < 6; i++) {
                    canvas.save();
                    canvas.rotate(i * 60);
                    canvas.drawLine(0, 0, 0, -42, paint);
                    for (int at : new int[] {14, 25, 34}) {
                        float arm = at == 25 ? 12 : 8;
                        canvas.drawLine(0, -at, arm * 0.8f, -at - arm * 0.6f, paint);
                        canvas.drawLine(0, -at, -arm * 0.8f, -at - arm * 0.6f, paint);
                    }
                    canvas.restore();
                }
                break;
            case WHEEL:
                canvas.drawCircle(0, 0, 40, paint);
                canvas.drawCircle(0, 0, 6, paint);
                for (int i = 0; i < 24; i++) spoke(canvas, paint, 0, 0, 6, 40, i * 15);
                break;
            case MOON:
                Path cut = new Path();
                path.addCircle(-4, 0, 38, Path.Direction.CW);
                cut.addCircle(13, -7, 31, Path.Direction.CW);
                path.op(cut, Path.Op.DIFFERENCE);
                star(path, 20, -8, 10);
                canvas.drawPath(path, paint);
                break;
            case KITE:
                canvas.rotate(24);
                path.moveTo(0, -44);
                path.lineTo(30, -8);
                path.lineTo(0, 28);
                path.lineTo(-30, -8);
                path.close();
                path.moveTo(0, -44);
                path.lineTo(0, 28);
                path.moveTo(-30, -8);
                path.quadTo(0, -26, 30, -8);
                path.moveTo(0, 28);
                path.cubicTo(-14, 38, 12, 46, -4, 60);
                canvas.drawPath(path, paint);
                break;
            case LOTUS:
                for (int turn : new int[] {-78, -52, -26, 0, 26, 52, 78}) petal(canvas, paint, 0, 28, 56 - Math.abs(turn) * 0.12f, 12, turn);
                break;
            case HEART:
                heart(path, 1);
                heart(path, 0.62f);
                canvas.drawPath(path, paint);
                break;
            case BOW:
                path.moveTo(-8, -46);
                path.cubicTo(38, -26, 38, 26, -8, 46);
                path.lineTo(-24, 0);
                path.close();
                path.moveTo(-24, 0);
                path.lineTo(46, 0);
                path.moveTo(38, -6);
                path.lineTo(46, 0);
                path.lineTo(38, 6);
                canvas.drawPath(path, paint);
                break;
            case RANGOLI:
                for (int i = 0; i < 12; i++) petal(canvas, paint, 0, 0, 42, 8, i * 30);
                for (int i = 0; i < 12; i++) petal(canvas, paint, 0, 0, 24, 5, i * 30 + 15);
                canvas.drawCircle(0, 0, 5, paint);
                break;
            default:   // Holi is all colour
        }
    }

    private static void burst(Canvas canvas, Paint paint, float x, float y, float size, int rays) {
        for (int i = 0; i < rays; i++) {
            float turn = i * 360f / rays, long1 = i % 2 == 0 ? size : size * 0.72f;
            spoke(canvas, paint, x, y, size * 0.3f, long1, turn);
            double a = Math.toRadians(turn);
            canvas.drawPoint(x + (float) Math.cos(a) * (long1 + 4), y + (float) Math.sin(a) * (long1 + 4), paint);
        }
    }

    private static void spoke(Canvas canvas, Paint paint, float x, float y, float from, float to, float turn) {
        double a = Math.toRadians(turn);
        float c = (float) Math.cos(a), s = (float) Math.sin(a);
        canvas.drawLine(x + c * from, y + s * from, x + c * to, y + s * to, paint);
    }

    private static void petal(Canvas canvas, Paint paint, float x, float y, float size, float wide, float turn) {
        Path path = new Path();
        path.moveTo(x, y);
        path.quadTo(x - wide * 1.6f, y - size * 0.55f, x, y - size);
        path.quadTo(x + wide * 1.6f, y - size * 0.55f, x, y);
        canvas.save();
        canvas.rotate(turn, x, y);
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    /** Standing on this point. */
    private static void flame(Path path, float x, float bottom, float size) {
        path.moveTo(x, bottom);
        path.cubicTo(x - size * 0.42f, bottom - size * 0.18f, x - size * 0.22f, bottom - size * 0.6f, x + size * 0.04f, bottom - size);
        path.cubicTo(x + size * 0.1f, bottom - size * 0.66f, x + size * 0.44f, bottom - size * 0.3f, x, bottom);
    }

    private static void heart(Path path, float size) {
        path.moveTo(0, 36 * size);
        path.cubicTo(-62 * size, -4 * size, -34 * size, -46 * size, 0, -18 * size);
        path.cubicTo(34 * size, -46 * size, 62 * size, -4 * size, 0, 36 * size);
    }

    private static void star(Path path, float x, float y, float size) {
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * i / 5 - Math.PI / 2;
            float r = i % 2 == 0 ? size : size * 0.42f, px = x + (float) Math.cos(a) * r, py = y + (float) Math.sin(a) * r;
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.close();
    }

    private static void glow(Canvas canvas, Paint paint, float x, float y, float size, int color, float strength) {
        paint.setShader(new RadialGradient(x, y, size, clear(color, Math.min(1, strength)), clear(color, 0), Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, size, paint);
        paint.setShader(null);
    }

    private static int clear(int color, float part) {
        return Math.round(255 * part) << 24 | color & 0xFFFFFF;
    }
}
