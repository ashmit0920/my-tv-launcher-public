package com.gathin.tvhome;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;

/** Theme key continue_row: what the TV's apps say is half watched, as a row of cards under the scrolling dock. */
final class ContinueRow extends LinearLayout {
    interface Listener {
        void onCardFocused(View card, float radius);
        void onLeave(boolean up);
        void onOpen(Intent intent);
    }

    private static final int WHITE = 0xFFFFFFFF, MATCH = LayoutParams.MATCH_PARENT;

    private final Listener listener;
    private final float density;
    private LinearLayout cards;
    private final TextView heading;
    private final HorizontalScrollView scroll;
    private int inset;
    private int last;
    private String shown = "";

    ContinueRow(Context ctx, String name, Typeface font, Listener listener) {
        super(ctx);
        this.listener = listener;
        density = getResources().getDisplayMetrics().density;
        setOrientation(VERTICAL);
        setClipChildren(false);
        setPadding(0, 0, 0, dp(6));
        setVisibility(GONE);
        heading = new TextView(ctx);
        heading.setText(name);
        heading.setTextColor(WHITE);
        heading.setTextSize(16);
        heading.setTypeface(font);
        heading.setPadding(dp(14), 0, 0, dp(8));
        addView(heading);
        scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFocusable(false);
        scroll.setSmoothScrollingEnabled(false);   // at rest before the bubble is told where to go
        // The row can move after a card took focus: send the bubble to where the card has ended up.
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> {
            View card = getFocusedCard();
            if (card != null) listener.onCardFocused(card, dp(15));
        });
        cards = new LinearLayout(ctx);
        cards.setPadding(dp(12), 0, dp(12), 0);
        scroll.addView(cards);
        addView(scroll);
    }

    /** Starts the row, name and cards alike, this far in: at the left edge of the dock's first tile. */
    void setInset(int px) {
        if (px == inset) return;
        inset = px;
        heading.setPadding(px, 0, 0, dp(8));
        cards.setPadding(px, 0, px, 0);
    }

    /** Brings a card inside the insets, so the row always comes to rest on the dock's edges. */
    private void align(View card) {
        int x = scroll.getScrollX(), room = scroll.getWidth();
        if (room == 0) return;
        if (card.getLeft() - inset < x) scroll.scrollTo(card.getLeft() - inset, 0);
        else if (card.getRight() + inset > x + room) scroll.scrollTo(card.getRight() + inset - room, 0);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    void show(List<WatchNextItem> items, Typeface font) {
        // Coming back to the same titles keeps the cards, their pictures and the place in the row.
        StringBuilder now = new StringBuilder();
        for (WatchNextItem item : items) now.append(item.packageName).append(item.displayTitle()).append(item.lastPlaybackPositionMillis).append('\n');
        if (now.toString().equals(shown)) return;
        shown = now.toString();
        boolean had = cards.hasFocus();
        cards.removeAllViews();
        for (WatchNextItem item : items) {
            Intent open = intent(getContext(), item);
            if (open != null) cards.addView(card(item, open, font));
        }
        setVisibility(cards.getChildCount() == 0 ? GONE : VISIBLE);
        if (had && !focusCard()) listener.onLeave(true);
    }

    private View getFocusedCard() {
        View focused = cards == null ? null : cards.getFocusedChild();
        return focused != null && focused.isFocused() ? focused : null;
    }

    boolean owns(View v) {
        return v != null && v.getParent() == cards;
    }

    boolean focusCard() {
        if (cards.getChildCount() == 0) return false;
        return cards.getChildAt(Math.min(last, cards.getChildCount() - 1)).requestFocus();
    }

    private View card(WatchNextItem item, Intent open, Typeface font) {
        int w = dp(186), h = dp(105), round = dp(15);
        FrameLayout card = new FrameLayout(getContext());
        card.setFocusable(true);
        card.setClickable(true);
        card.setContentDescription(item.displayTitle() + ", " + item.applicationLabel);
        LayoutParams lp = new LayoutParams(w, h);
        lp.setMarginEnd(dp(12));
        card.setLayoutParams(lp);
        card.setBackground(shape(0x9914161C, round));
        card.setClipToOutline(true);   // the picture takes the card's round corners

        ImageView picture = new ImageView(getContext());
        picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
        card.addView(picture, new FrameLayout.LayoutParams(MATCH, MATCH));
        View shade = new View(getContext());
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {0xE6000000, 0x99000000, 0x00000000}));
        card.addView(shade, new FrameLayout.LayoutParams(MATCH, dp(62), Gravity.BOTTOM));

        ImageView icon = new ImageView(getContext());
        try {
            icon.setImageDrawable(getContext().getPackageManager().getApplicationIcon(item.packageName));
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(dp(14), dp(14), Gravity.TOP | Gravity.START);
        iconLp.setMargins(dp(8), dp(8), 0, 0);
        card.addView(icon, iconLp);

        LinearLayout text = new LinearLayout(getContext());
        text.setOrientation(VERTICAL);
        text.setPadding(dp(10), 0, dp(10), dp(9));
        card.addView(text, new FrameLayout.LayoutParams(MATCH, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        text.addView(line(item.title, 13, WHITE, font));
        String full = item.displayTitle(), more = full.length() > item.title.length() ? full.substring(item.title.length() + 3) : "";
        text.addView(line(item.suggested ? item.applicationLabel : more.isEmpty() ? item.applicationLabel : more, 10.5f, 0xCCFFFFFF, font));
        if (item.durationMillis > 0 && item.lastPlaybackPositionMillis > 0) {
            ProgressBar bar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleHorizontal);
            LayerDrawable layers = new LayerDrawable(new Drawable[] {shape(0x66FFFFFF, dp(2)),
                    new ClipDrawable(shape(0xFFE5383B, dp(2)), Gravity.START, ClipDrawable.HORIZONTAL)});
            layers.setId(0, android.R.id.background);
            layers.setId(1, android.R.id.progress);
            bar.setProgressDrawable(layers);
            bar.setMax(1000);
            bar.setProgress((int) (1000 * item.lastPlaybackPositionMillis / item.durationMillis));
            LayoutParams barLp = new LayoutParams(MATCH, dp(3));
            barLp.topMargin = dp(5);
            text.addView(bar, barLp);
        }
        Thumbs.into(picture, item.pictureUri, w, h, () -> { });
        GradientDrawable edge = shape(0, round);
        edge.setStroke(dp(1), 0x4DFFFFFF);
        card.setForeground(edge);
        card.setOnClickListener(v -> listener.onOpen(open));
        card.setOnFocusChangeListener((v, focused) -> {
            v.setForeground(focused ? null : edge);   // the glass bubble is the focused card's edge
            if (!focused) return;
            last = cards.indexOfChild(v);
            align(v);
            v.post(() -> {
                if (v.isFocused()) align(v);
            });
            listener.onCardFocused(v, round);
        });
        card.setOnKeyListener((v, key, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            int at = cards.indexOfChild(v);
            switch (key) {
                case KeyEvent.KEYCODE_DPAD_UP: listener.onLeave(true); return true;
                case KeyEvent.KEYCODE_DPAD_DOWN: listener.onLeave(false); return true;
                case KeyEvent.KEYCODE_DPAD_LEFT: if (at > 0) cards.getChildAt(at - 1).requestFocus(); return true;
                case KeyEvent.KEYCODE_DPAD_RIGHT: if (at < cards.getChildCount() - 1) cards.getChildAt(at + 1).requestFocus(); return true;
                default: return false;
            }
        });
        return card;
    }

    private TextView line(String s, float sp, int color, Typeface font) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(font);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    private static GradientDrawable shape(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    /** The app's own link to the title, held to that app: a row in the shared table cannot start anything else. */
    static Intent intent(Context context, WatchNextItem item) {
        if (!WatchLaunch.validPackage(item.packageName)) return null;
        PackageManager pm = context.getPackageManager();
        if (item.intentUri != null) {
            try {
                Uri uri = Uri.parse(item.intentUri);
                Intent parsed = "intent".equalsIgnoreCase(uri.getScheme()) || item.intentUri.startsWith("#Intent")
                        ? Intent.parseUri(item.intentUri, Intent.URI_INTENT_SCHEME) : new Intent(Intent.ACTION_VIEW, uri);
                parsed.setSelector(null);
                parsed.setClipData(null);
                parsed.setComponent(null);
                parsed.setPackage(item.packageName);
                parsed.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                if (pm.resolveActivity(parsed, 0) != null) return parsed;
            } catch (java.net.URISyntaxException | RuntimeException ignored) {
                // Falls back to opening the app.
            }
        }
        Intent app = pm.getLeanbackLaunchIntentForPackage(item.packageName);
        return app != null ? app : pm.getLaunchIntentForPackage(item.packageName);
    }
}
