package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Theme key home_cards: the weather, a roulette of films and series, and the next holiday, side by side over the dock. */
final class HomeCards extends LinearLayout {
    interface Listener {
        void onCardFocused(View card, float radius);
        void onLeave(boolean up);
        void onOpen(Intent intent);
        void onCalendar();
    }

    static final int HEIGHT = 150, ROUND = 28;
    private static final int GAP = 14, WHITE = 0xFFFFFFFF, DIM = 0xA6FFFFFF, ORANGE = 0xFFFF9F2E;

    private final float density = getResources().getDisplayMetrics().density;
    private final Typeface thin = getResources().getFont(R.font.outfit_extralight), regular = getResources().getFont(R.font.outfit_regular),
            medium = getResources().getFont(R.font.outfit_medium);
    private final Listener listener;
    private final Roulette roulette;
    private final Holiday holiday;

    HomeCards(Context context, WeatherStrip weather, Listener listener) {
        super(context);
        this.listener = listener;
        setClipChildren(false);
        roulette = new Roulette(context);
        holiday = new Holiday(context);
        roulette.setId(R.id.cardRoulette);
        holiday.setId(R.id.cardHoliday);
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
        add(weather, false);
        add(roulette, true);
        add(holiday, true);
    }

    private void add(View card, boolean focusable) {
        LayoutParams place = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1);
        if (getChildCount() > 0) place.leftMargin = Math.round(GAP * density);
        addView(card, place);
        if (!focusable) return;
        card.setFocusable(true);
        card.setClickable(true);
        card.setOnFocusChangeListener((v, focused) -> {
            if (focused) listener.onCardFocused(v, ROUND * density);
            else post(() -> {
                if (!hasFocus()) setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
            });
        });
        card.setOnKeyListener((v, key, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            switch (key) {
                case KeyEvent.KEYCODE_DPAD_UP: listener.onLeave(true); return true;
                case KeyEvent.KEYCODE_DPAD_DOWN: listener.onLeave(false); return true;
                case KeyEvent.KEYCODE_DPAD_LEFT: focus(roulette); return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT: focus(holiday); return true;
                default: return false;
            }
        });
    }

    /** The holiday from the dock's right end, else the roulette. */
    boolean focusFrom(float x) {
        return focus(x > getLeft() + holiday.getLeft() ? holiday : roulette);
    }

    /** Only the remote's arrows bring the focus here: left open, Android gave it to a card before the dock was ready. */
    private boolean focus(View card) {
        setDescendantFocusability(FOCUS_AFTER_DESCENDANTS);
        return card.requestFocus();
    }

    void tick() {
        holiday.invalidate();
    }

    void setPool(List<WatchNextItem> pool) {
        roulette.pool = pool;
    }

    void stop() {
        roulette.stop();
    }

    /** Fits the words in the width, with an ellipsis when they are too long. */
    private static void text(Canvas canvas, TextPaint paint, String words, float x, float y, float size, Typeface font, int color, float room) {
        paint.setTypeface(font);
        paint.setTextSize(size);
        paint.setColor(color);
        canvas.drawText(TextUtils.ellipsize(words, paint, room, TextUtils.TruncateAt.END).toString(), x, y, paint);
    }

    // ---- the next holiday ------------------------------------------------------------------------

    private final class Holiday extends View {
        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

        Holiday(Context context) {
            super(context);
            setOnClickListener(v -> listener.onCalendar());
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.scale(density, density);
            float width = getWidth() / density, room = width - 44;
            WeatherStrip.glass(canvas, paint, width, HEIGHT, ROUND);
            LocalDate today = LocalDate.now(), next = Holidays.next(today);
            text(canvas, paint, "Next Holiday", 22, 33, 14, medium, ORANGE, room);
            if (next == null) {
                text(canvas, paint, "None listed yet", 22, 84, 18, regular, WHITE, room);
                return;
            }
            long days = ChronoUnit.DAYS.between(today, next);
            String big = days == 0 ? "Today" : Long.toString(days);
            text(canvas, paint, big, 20, 90, 56, thin, WHITE, room);
            if (days > 0) text(canvas, paint, days == 1 ? "day to go" : "days to go", 20 + paint.measureText(big) + 12, 90, 16, regular, DIM, room);
            String name = Holidays.on(next).replace("*", "");
            text(canvas, paint, name, 22, 114, 15, medium, WHITE, room);
            text(canvas, paint, next.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " + next.getDayOfMonth() + " "
                    + next.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH), 22, 133, 13, regular, DIM, room);
            setContentDescription("Next holiday: " + name + ", " + next);
        }
    }

    // ---- the roulette ----------------------------------------------------------------------------

    /** OK spins through what the TV's apps suggest and stops at one; OK again opens it, and holding OK spins again. */
    private final class Roulette extends FrameLayout {
        private static final int TURNS = 22;
        private final Random random = new Random();
        private final ImageView picture;
        private final View words;
        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Drawable dice = getContext().getDrawable(R.drawable.ic_dice);
        private List<WatchNextItem> pool = new ArrayList<>();
        private WatchNextItem shown, picked;
        private int turn = -1;
        private final Runnable spin = this::turn;

        Roulette(Context context) {
            super(context);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(ROUND * density);
            shape.setColor(0x01000000);
            setBackground(shape);
            setClipToOutline(true);
            picture = new ImageView(context);
            picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
            words = new View(context) {
                @Override protected void onDraw(Canvas canvas) {
                    drawWords(canvas, getWidth() / density);
                }
            };
            LayoutParams all = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            addView(picture, all);
            View shade = new View(context);
            shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {0xF0000000, 0xA0000000, 0x10000000}));
            shade.setVisibility(GONE);
            addView(shade, new LayoutParams(LayoutParams.MATCH_PARENT, Math.round(100 * density), Gravity.BOTTOM));
            addView(words, new LayoutParams(all));
            this.shade = shade;
            setContentDescription("Movie roulette");
            setOnClickListener(v -> {
                if (turn >= 0) return;
                Intent open = picked == null ? null : ContinueRow.intent(getContext(), picked);
                if (open != null) listener.onOpen(open);
                else start();
            });
            setOnLongClickListener(v -> {
                if (turn < 0) start();
                return true;
            });
        }

        private final View shade;

        private void start() {
            if (pool.isEmpty()) {
                words.invalidate();
                return;
            }
            picked = null;
            picture.setImageDrawable(null);
            shade.setVisibility(GONE);
            turn = 0;
            turn();
        }

        private void turn() {
            WatchNextItem before = shown;
            do shown = pool.get(random.nextInt(pool.size())); while (pool.size() > 1 && shown == before);
            words.invalidate();
            if (++turn < TURNS) {
                postDelayed(spin, 45 + turn * turn / 2);   // slows down like a wheel
                return;
            }
            turn = -1;
            picked = shown;
            setContentDescription("Movie roulette: " + picked.title + ", " + picked.applicationLabel);
            shade.setVisibility(VISIBLE);
            Thumbs.into(picture, picked.pictureUri, getWidth(), getHeight(), () -> { });
        }

        private void stop() {
            removeCallbacks(spin);
            if (turn >= 0) shown = null;
            turn = -1;
            words.invalidate();
        }

        private void drawWords(Canvas canvas, float width) {
            canvas.scale(density, density);
            float room = width - 44;
            if (picked != null) {
                text(canvas, paint, picked.title, 22, 100, 18, medium, WHITE, room);
                text(canvas, paint, picked.applicationLabel, 22, 117, 13, regular, 0xCCFFFFFF, room);
                text(canvas, paint, "OK plays it · Hold OK to spin again", 22, 135, 12, regular, DIM, room);
                return;
            }
            WeatherStrip.glass(canvas, paint, width, HEIGHT, ROUND);
            text(canvas, paint, "Movie + Series Roulette", 22, 33, 14, medium, 0xFFB9A2FF, room);
            if (turn >= 0 && shown != null) {
                text(canvas, paint, shown.title, 22, 86, 24, regular, WHITE, room);
                text(canvas, paint, shown.applicationLabel, 22, 108, 13, regular, DIM, room);
                return;
            }
            canvas.save();
            canvas.translate(22, 50);
            canvas.scale(0.42f, 0.42f);
            dice.setBounds(0, 0, 100, 100);
            dice.draw(canvas);
            canvas.restore();
            text(canvas, paint, pool.isEmpty() ? "Nothing to pick yet" : "Can't decide?", 76, 78, 20, regular, WHITE, width - 98);
            text(canvas, paint, pool.isEmpty() ? "Open a streaming app once first" : "Press OK and I'll pick one", 22, 120, 13, regular, DIM, room);
        }
    }
}
