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
 * opens the weather to the whole width; OK again, or going on to the next card, makes it small.
 */
final class HomeCards extends ViewGroup {
    interface Listener {
        void onCardFocused(View card, float radius, int color);

        /** The highlighted card is changing its place or size: the highlight stays exactly on it. */
        void onCardMoved(View card, float radius, int color);

        void onLeave(boolean up);
        void onOpen(Intent intent);
        void onCalendar();
    }

    /** In dp; the width is the dock's. */
    static final int WIDTH = 846, HEIGHT = 150, ROUND = 28, GAP = 14;
    /** The cards are drawn for that height and shown this much smaller, words and all. */
    static final float SCALE = 0.9f;
    private static final int WHITE = 0xFFFFFFFF, DIM = 0xB3FFFFFF;
    /** Each card's own colour, in its glass and its name. */
    static final int BLUE = 0xFF5DB8FF, PINK = 0xFFFF6FB5, ORANGE = 0xFFFFA63D, VIOLET = 0xFFB57BFF;

    private final float density = getResources().getDisplayMetrics().density;
    private final Typeface thin = getResources().getFont(R.font.outfit_extralight), regular = getResources().getFont(R.font.outfit_regular),
            light = getResources().getFont(R.font.outfit_light),
            medium = getResources().getFont(R.font.outfit_medium);
    private final Listener listener;
    private final WeatherStrip weather;
    private final Roulette roulette;
    private final Holiday holiday;
    /** How far the weather is open, 0 to 1. */
    private float open;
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
            setOpened(!opened);
        });
        add(weather);
        add(roulette);
        add(holiday);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ((ViewGroup) getParent()).setClipChildren(false);   // for what reaches over the cards' edges
    }

    private void add(View card) {
        addView(card);
        card.setFocusable(true);
        card.setClickable(true);
        card.setOnFocusChangeListener((v, focused) -> {
            v.invalidate();   // lit, or no longer
            if (v == roulette) {
                if (!focused) roulette.rest();
                roulette.words.invalidate();
            }
            if (focused) {
                if (v != weather && opened) setOpened(false);
                else listener.onCardFocused(v, ROUND * SCALE * density, colorOf(v));
            } else {
                post(() -> {
                    if (!hasFocus()) setDescendantFocusability(FOCUS_BLOCK_DESCENDANTS);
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

    private int colorOf(View card) {
        return card == weather ? BLUE : card == roulette ? PINK : Next.from(LocalDate.now()).color;
    }

    /** What the third card is about: a birthday or event of the next days, else the next holiday. */
    private static final class Next {
        final LocalDate day;
        final String title, name;
        final int color;
        final boolean birthday;
        /** One of the owner's events, which can be ticked off. */
        boolean own;
        /** What the card wears for a holiday today or tomorrow, else null. */
        HolidayArt art;

        private Next(LocalDate day, String title, String name, int color, boolean birthday) {
            this.day = day;
            this.title = title;
            this.name = name;
            this.color = color;
            this.birthday = birthday;
        }

        static Next from(LocalDate today) {
            LocalDate birthday = Birthdays.soon(today), holiday = Holidays.next(today), event = Events.soon(today);
            if (event != null && holiday != null && !event.isBefore(holiday)) event = null;
            boolean near = holiday != null && !holiday.isAfter(today.plusDays(1));
            if (birthday != null && (event == null || !event.isBefore(birthday)) && !(near && holiday.isBefore(birthday)))
                return new Next(birthday, birthday.equals(today) ? "Happy Birthday!" : "Next Birthday", Birthdays.on(birthday), VIOLET, true);
            if (event != null) {
                Events.Event first = Events.open(event).get(0);
                Next next = new Next(event, event.equals(today) ? first.tag : "Next " + first.tag, Events.names(Events.open(event)), Events.color(first.tag), false);
                next.own = true;
                return next;
            }
            HolidayArt art = near ? HolidayArt.of(Holidays.on(holiday)) : null;
            Next next = new Next(holiday, near && holiday.equals(today) ? art != null && art.words != null ? art.words : "Today" : "Next Holiday", holiday == null ? "" : Holidays.on(holiday), art == null ? ORANGE : art.color, false);
            next.art = art;
            return next;
        }
    }

    private void setOpened(boolean opened) {
        if (this.opened == opened) return;
        this.opened = opened;
        weather.keepOpen(opened);
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(open, opened ? 1f : 0f);
        animator.addUpdateListener(a -> {
            open = (float) a.getAnimatedValue();
            weather.setOpen(open);
            place();
            View card = getFocusedChild();
            if (card != null && card.isFocused()) listener.onCardMoved(card, ROUND * SCALE * density, colorOf(card));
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
        int wide = Math.round(small + (width - small) * open);
        put(weather, 0, wide, height);
        put(roulette, wide + gap, small, height);
        put(holiday, wide + 2 * gap + small, small, height);
        // Nothing cuts the cards at the row's end (the birthday's decorations reach out), so they fade out there.
        float shown = Math.min(1f, (1f - open) * 4f);
        roulette.setAlpha(shown);
        holiday.setAlpha(shown);
    }

    private static void put(View card, int x, int width, int height) {
        card.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
        card.layout(x, 0, x + width, height);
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

    void redraw() {
        for (int i = 0; i < getChildCount(); i++) getChildAt(i).invalidate();
        roulette.words.invalidate();
    }

    private static int dim() {
        return (GlassTint.solid ? 0xD0 : GlassTint.between(0xB3, 0xE6)) << 24 | 0xFFFFFF;
    }

    /** What was left half watched, or null. */
    void setTonight(WatchNextItem item) {
        roulette.tonight = item;
        roulette.evening();
    }

    void tick() {
        holiday.invalidate();
        roulette.evening();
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
            CalendarView.load(context);
            setOnClickListener(v -> listener.onCalendar());
            setOnLongClickListener(v -> {
                Next now = Next.from(LocalDate.now());
                if (!now.own) return false;
                CalendarMenu.card(context, now.day, () -> {
                    invalidate();
                    if (isFocused()) listener.onCardFocused(this, ROUND * SCALE * density, colorOf(this));   // in the next one's colour
                });
                return true;
            });
        }

        @Override protected void onDraw(Canvas canvas) {
            canvas.scale(SCALE * density, SCALE * density);
            float width = getWidth() / (SCALE * density), room = width - 44;
            LocalDate today = LocalDate.now();
            Next event = Next.from(today);
            LocalDate next = event.day, birthday = event.birthday ? next : null;
            String title = event.title;
            int color = event.color;
            WeatherStrip.glass(canvas, paint, width, HEIGHT, ROUND, color, isFocused() || birthday != null);
            if (birthday != null) decorate(canvas, width, (int) ChronoUnit.DAYS.between(today, birthday));
            if (event.art != null) {
                event.art.draw(canvas, width, HEIGHT, next.equals(today) ? HolidayArt.DAY : HolidayArt.BEFORE);
                room = width - 134;   // beside the drawing
            }
            text(canvas, paint, title, 22, 33, 14, medium, isFocused() || birthday != null || event.art != null ? GlassView.lift(color, 0.6f) : GlassView.lift(color, GlassTint.solid ? 0.5f : 0.35f * GlassTint.amount), room);
            if (next == null) {
                text(canvas, paint, "None listed yet", 22, 84, 18, regular, WHITE, room);
                return;
            }
            long days = ChronoUnit.DAYS.between(today, next);
            String big = days == 0 ? "Today" : Long.toString(days);
            text(canvas, paint, big, 20, event.art != null && days == 0 ? 84 : 90, event.art != null && days == 0 ? 44 : 56, thin, WHITE, room);
            if (days > 0) text(canvas, paint, days == 1 ? "day to go" : "days to go", 20 + paint.measureText(big) + 12, 90, 16, regular, dim(), room);
            String name = event.name.replace("*", "");
            // On its days a holiday's name is larger, thin and in the card's light colour.
            if (event.art != null) text(canvas, paint, name, 21, 115, 20, light, GlassView.lift(color, 0.45f), room);
            else text(canvas, paint, name, 22, 114, 15, medium, WHITE, room);
            if (event.own && isFocused()) text(canvas, paint, "Hold OK when done, or to change it", 22, 133, 13, regular, dim(), room);
            else text(canvas, paint, next.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " + next.getDayOfMonth() + " "
                    + next.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH), 22, 133, 13, regular, dim(), room);
            setContentDescription(title + ": " + name + ", " + next);
        }
    }

    /** How much confetti with this many days to go: none at five, the most on the day. */
    private static final int[] CONFETTI = {110, 60, 40, 26, 14, 0};

    /** Confetti and party emoji, some of them over the card's edge; more each day as the birthday comes closer. */
    private static void decorate(Canvas canvas, float width, int days) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int[] colors = {0xFFFFD54A, 0xFFFF6FB5, 0xFF5DE0FF, 0xFF7DF08A, 0xFFFF8A5C, 0xFFFFFFFF};
        Random random = new Random(24);   // the same confetti at every drawing
        for (int i = 0; i < CONFETTI[days]; i++) {
            // Along the edge: top, bottom and both sides in turn, a little in or out.
            float off = random.nextFloat() * 20 - 8, along = random.nextFloat();
            float x = i % 4 < 2 ? along * width : i % 4 == 2 ? off : width - off;
            float y = i % 4 == 0 ? off : i % 4 == 1 ? HEIGHT - off : along * HEIGHT;
            paint.setColor(colors[i % colors.length]);
            canvas.save();
            canvas.rotate(random.nextInt(180), x, y);
            if (i % 3 == 0) canvas.drawCircle(x, y, 2.2f, paint);
            else canvas.drawRoundRect(x - 4, y - 1.6f, x + 4, y + 1.6f, 1, 1, paint);
            canvas.restore();
        }
        if (days <= 4) emoji(canvas, paint, "\uD83C\uDF88", width - 14, 22, 36, 14);     // balloon
        if (days <= 3) {
            emoji(canvas, paint, "\uD83C\uDF88", width - 42, 12, 27, -10);
            emoji(canvas, paint, "\uD83C\uDF89", 4, 6, 30, -14);                         // party popper
        }
        if (days <= 2) emoji(canvas, paint, "\uD83C\uDF82", width - 62, 82, 62, 0);      // cake
        if (days <= 1) {
            emoji(canvas, paint, "\uD83C\uDF81", width - 14, HEIGHT - 8, 32, 10);        // present
            emoji(canvas, paint, "\u2728", 6, HEIGHT - 6, 24, 0);                        // sparkles
        }
        if (days == 0) {
            emoji(canvas, paint, "\uD83E\uDD73", width - 56, HEIGHT - 10, 28, -8);       // party face
            emoji(canvas, paint, "\uD83C\uDF88", width - 72, 4, 22, 8);
            emoji(canvas, paint, "\uD83C\uDF8A", width * 0.4f, HEIGHT - 1, 24, -6);      // confetti ball
            emoji(canvas, paint, "\uD83C\uDF81", 34, HEIGHT - 1, 22, -8);
            emoji(canvas, paint, "\uD83C\uDF1F", width * 0.44f, 1, 20, 12);              // star
            emoji(canvas, paint, "\uD83C\uDF88", 0, 66, 26, -12);
        }
    }

    /** One emoji around this middle. */
    private static void emoji(Canvas canvas, Paint paint, String emoji, float x, float y, float size, float turn) {
        paint.setColor(WHITE);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.save();
        canvas.rotate(turn, x, y);
        canvas.drawText(emoji, x, y + size * 0.36f, paint);
        canvas.restore();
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
            shape.setCornerRadius(ROUND * SCALE * density);
            shape.setColor(0x01000000);
            setBackground(shape);
            setClipToOutline(true);
            picture = new ImageView(context);
            picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
            words = new View(context) {
                @Override protected void onDraw(Canvas canvas) {
                    drawWords(canvas, getWidth() / (SCALE * density));
                }
            };
            FrameLayout.LayoutParams all = new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT);
            addView(picture, all);
            View shade = new View(context);
            shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {0xF5000000, 0xD0000000, 0x00000000}));
            shade.setVisibility(GONE);
            addView(shade, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, Math.round(100 * SCALE * density), Gravity.BOTTOM));
            addView(words, new FrameLayout.LayoutParams(all));
            this.shade = shade;
            setContentDescription("Surprise me");
            setOnClickListener(v -> {
                if (turn >= 0) return;
                Intent play = evening == null ? null : ContinueRow.intent(getContext(), evening);
                if (play != null) listener.onOpen(play);
                else start();
            });
            setOnLongClickListener(v -> {
                if (turn >= 0) return true;
                Intent open = picked == null ? null : ContinueRow.intent(getContext(), picked);
                if (open != null) listener.onOpen(open);
                else start();
                return true;
            });
        }

        private final View shade;
        /** For the evening, and the one of them on the card now. */
        private WatchNextItem tonight, evening;

        /** Puts the evening's title on the card, or takes it off, as the clock says. */
        private void evening() {
            WatchNextItem wanted = turn < 0 && picked == null && Tonight.now() ? tonight : null;
            if (wanted != null && wanted != evening) {
                shade.setVisibility(VISIBLE);
                picture.setImageDrawable(null);
                // Before the first layout there is no size yet.
                Thumbs.into(picture, wanted.pictureUri, getWidth() > 0 ? getWidth() : 600, getHeight() > 0 ? getHeight() : 300, () -> { });
                setContentDescription("Tonight: " + wanted.displayTitle());
            } else if (wanted == null && evening != null && picked == null) {
                shade.setVisibility(GONE);
                picture.setImageDrawable(null);
                setContentDescription("Surprise me");
            }
            evening = wanted;
            words.invalidate();
        }

        private boolean held;

        /** A held OK is never also a press, however short the hold. */
        @Override public boolean onKeyDown(int key, android.view.KeyEvent event) {
            if (key != android.view.KeyEvent.KEYCODE_DPAD_CENTER && key != android.view.KeyEvent.KEYCODE_ENTER) return super.onKeyDown(key, event);
            if (event.getRepeatCount() == 0) {
                held = false;
                return super.onKeyDown(key, event);
            }
            if (!held && isPressed() && event.isLongPress()) {
                held = true;
                setPressed(false);
                performLongClick();
            }
            return true;
        }

        /** Left alone, the evening's title comes back after a spin. */
        private void rest() {
            if (picked == null || tonight == null || !Tonight.now()) return;
            picked = null;
            evening();
        }

        private void start() {
            if (pool.isEmpty()) return;
            picked = evening = null;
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
            canvas.scale(SCALE * density, SCALE * density);
            float room = width - 44;
            if (picked != null) {
                text(canvas, paint, picked.title, 22, 100, 18, medium, WHITE, room);
                text(canvas, paint, picked.applicationLabel + "  ·  " + picked.mood, 22, 117, 13, medium, 0xFFFFB3D8, room);
                text(canvas, paint, "OK spins again · Hold OK to play", 22, 135, 12, regular, dim(), room);
                return;
            }
            if (evening != null) {
                String top = "Tonight \u00B7 " + evening.applicationLabel;
                paint.setTypeface(medium);
                paint.setTextSize(12);
                paint.setColor(0x99000000);
                canvas.drawRoundRect(18, 17, 18 + paint.measureText(top) + 24, 39, 11, 11, paint);
                text(canvas, paint, top, 30, 32.3f, 12, medium, WHITE, room);
                java.time.LocalTime now = java.time.LocalTime.now();
                text(canvas, paint, evening.displayTitle(), 22, 100, 18, medium, WHITE, room);
                text(canvas, paint, Tonight.words(Tonight.left(evening), now.getHour() * 60 + now.getMinute()), 22, 117, 13, medium, 0xFFFFB3D8, room);
                text(canvas, paint, "OK plays \u00B7 Hold OK for Surprise Me", 22, 135, 12, regular, dim(), room);
                return;
            }
            WeatherStrip.glass(canvas, paint, width, HEIGHT, ROUND, PINK, Roulette.this.isFocused());
            text(canvas, paint, "Surprise Me", 22, 33, 14, medium, Roulette.this.isFocused() ? GlassView.lift(PINK, 0.6f) : GlassView.lift(PINK, GlassTint.solid ? 0.5f : 0.35f * GlassTint.amount), room);
            if (turn >= 0 && shown != null) {
                text(canvas, paint, shown.title, 22, 86, 24, regular, WHITE, room);
                text(canvas, paint, shown.applicationLabel + "  ·  " + shown.mood, 22, 108, 13, regular, dim(), room);
                return;
            }
            canvas.save();
            canvas.translate(22, 50);
            canvas.scale(0.42f, 0.42f);
            dice.setBounds(0, 0, 100, 100);
            dice.draw(canvas);
            canvas.restore();
            text(canvas, paint, pool.isEmpty() ? "Nothing to pick yet" : "Can't decide?", 76, 78, 20, regular, WHITE, width - 98);
            text(canvas, paint, pool.isEmpty() ? "No streaming app found" : "OK picks a film or series for you", 22, 120, 13, regular, dim(), room);
        }
    }
}
