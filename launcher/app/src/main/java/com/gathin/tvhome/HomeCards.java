package com.gathin.tvhome;

import android.animation.ValueAnimator;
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
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Theme key home_cards: the weather, a pick of films and series, and the next holiday, side by side over the dock. OK
 * opens the weather to the whole width, and the other two then wait past the screen's edge for the row to scroll.
 */
final class HomeCards extends ViewGroup {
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
    private final WeatherStrip weather;
    private final Roulette roulette;
    private final Holiday holiday;
    /** How far the weather is open, and how far the row has scrolled on to the other two; both 0 to 1. */
    private float open, scroll;
    private boolean opened;
    private ValueAnimator animator;

    HomeCards(Context context, WeatherStrip weather, Listener listener) {
        super(context);
        this.listener = listener;
        this.weather = weather;
        setClipChildren(false);
        roulette = new Roulette(context);
        holiday = new Holiday(context);
        weather.setId(R.id.cardWeather);
        roulette.setId(R.id.cardRoulette);
        holiday.setId(R.id.cardHoliday);
        setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
        opened = weather.wasOpen();
        open = opened ? 1 : 0;
        weather.setOpen(open);
        weather.setOnClickListener(v -> {
            opened = !opened;
            weather.keepOpen(opened);
            move();
        });
        add(weather);
        add(roulette);
        add(holiday);
    }

    private void add(View card) {
        addView(card);
        card.setFocusable(true);
        card.setClickable(true);
        card.setOnFocusChangeListener((v, focused) -> {
            if (focused) {
                listener.onCardFocused(v, ROUND * density);
                move();
            } else {
                post(() -> {
                    if (hasFocus()) return;
                    setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
                    move();
                });
            }
        });
        card.setOnKeyListener((v, key, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            int at = indexOfChild(v);
            switch (key) {
                case KeyEvent.KEYCODE_DPAD_UP: listener.onLeave(true); return true;
                case KeyEvent.KEYCODE_DPAD_DOWN: listener.onLeave(false); return true;
                case KeyEvent.KEYCODE_DPAD_LEFT: if (at > 0) focus(getChildAt(at - 1)); return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT: if (at < 2) focus(getChildAt(at + 1)); return true;
                default: return false;
            }
        });
    }

    /** Brings the row to where the open weather and the focused card want it. */
    private void move() {
        float toOpen = opened ? 1 : 0, toScroll = opened && (roulette.isFocused() || holiday.isFocused()) ? 1 : 0;
        if (animator != null) animator.cancel();
        if (toOpen == open && toScroll == scroll) return;
        float fromOpen = open, fromScroll = scroll;
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.addUpdateListener(a -> {
            float t = (float) a.getAnimatedValue();
            open = fromOpen + (toOpen - fromOpen) * t;
            scroll = fromScroll + (toScroll - fromScroll) * t;
            weather.setOpen(open);
            place();
            View card = getFocusedChild();
            if (card != null && card.isFocused()) listener.onCardFocused(card, ROUND * density);   // its highlight comes along
        });
        animator.setInterpolator(new DecelerateInterpolator(1.6f));
        animator.setDuration(260).start();
    }

    @Override protected void onMeasure(int width, int height) {
        setMeasuredDimension(MeasureSpec.getSize(width), MeasureSpec.getSize(height));
    }

    @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        place();
    }

    private void place() {
        int width = getWidth(), height = getHeight(), gap = Math.round(GAP * density), small = (width - 2 * gap) / 3;
        if (width == 0) return;
        int wide = Math.round(small + (width - small) * open), low = Math.round((HEIGHT - WeatherStrip.HEIGHT) / 2f * density * open);
        int x = -Math.round(scroll * (wide + 2 * gap + 2 * small - width));
        put(weather, x, low, wide, height - 2 * low);
        put(roulette, x + wide + gap, 0, small, height);
        put(holiday, x + wide + 2 * gap + small, 0, small, height);
    }

    private static void put(View card, int x, int y, int width, int height) {
        card.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        card.layout(x, y, x + width, y + height);
    }

    /** The card over (or under) this view; the open weather is over everything. */
    boolean focusFrom(View from) {
        int[] at = new int[2], mine = new int[2];
        from.getLocationInWindow(at);
        getLocationInWindow(mine);
        int third = Math.max(0, Math.min(2, (at[0] + from.getWidth() / 2 - mine[0]) * 3 / Math.max(1, getWidth())));
        return focus(opened ? weather : getChildAt(third)) || focus(roulette);
    }

    /** Only the remote's arrows bring the focus here: left open, Android gave it to a card before the dock was ready. */
    private boolean focus(View card) {
        setDescendantFocusability(FOCUS_AFTER_DESCENDANTS);
        return card.requestFocus();
    }

    void tick() {
        holiday.invalidate();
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

    /** OK spins through the films and series of the TV's streaming apps and stops at one; OK again opens it, and holding OK spins again. */
    private final class Roulette extends FrameLayout {
        private static final int TURNS = 22;
        private final Random random = new Random();
        private final ImageView picture;
        private final View words;
        private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        private final Drawable dice = getContext().getDrawable(R.drawable.ic_dice);
        private final List<List<WatchNextItem>> pool = Picks.load(getContext());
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
            FrameLayout.LayoutParams all = new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            addView(picture, all);
            View shade = new View(context);
            shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {0xF0000000, 0xA0000000, 0x10000000}));
            shade.setVisibility(GONE);
            addView(shade, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, Math.round(100 * density), Gravity.BOTTOM));
            addView(words, new FrameLayout.LayoutParams(all));
            this.shade = shade;
            setContentDescription("Surprise me");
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
            if (pool.isEmpty()) return;
            picked = null;
            picture.setImageDrawable(null);
            shade.setVisibility(GONE);
            turn = 0;
            turn();
        }

        private void turn() {
            // The app first, so each has the same chance however many titles it has.
            List<WatchNextItem> app = pool.get(random.nextInt(pool.size()));
            shown = app.get(random.nextInt(app.size()));
            words.invalidate();
            if (++turn < TURNS) {
                postDelayed(spin, 45 + turn * turn / 2);   // slows down like a wheel
                return;
            }
            turn = -1;
            picked = shown;
            setContentDescription("Surprise me: " + picked.title + ", " + picked.applicationLabel + ", " + picked.mood);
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
                text(canvas, paint, picked.applicationLabel + "  ·  " + picked.mood, 22, 117, 13, medium, 0xFFCDBBFF, room);
                text(canvas, paint, "OK plays it · Hold OK to spin again", 22, 135, 12, regular, DIM, room);
                return;
            }
            WeatherStrip.glass(canvas, paint, width, HEIGHT, ROUND);
            text(canvas, paint, "Surprise Me", 22, 33, 14, medium, 0xFFB9A2FF, room);
            if (turn >= 0 && shown != null) {
                text(canvas, paint, shown.title, 22, 86, 24, regular, WHITE, room);
                text(canvas, paint, shown.applicationLabel + "  ·  " + shown.mood, 22, 108, 13, regular, DIM, room);
                return;
            }
            canvas.save();
            canvas.translate(22, 50);
            canvas.scale(0.42f, 0.42f);
            dice.setBounds(0, 0, 100, 100);
            dice.draw(canvas);
            canvas.restore();
            text(canvas, paint, pool.isEmpty() ? "Nothing to pick yet" : "Can't decide?", 76, 78, 20, regular, WHITE, width - 98);
            text(canvas, paint, pool.isEmpty() ? "No streaming app found" : "OK picks a film or series for you", 22, 120, 13, regular, DIM, room);
        }
    }
}
