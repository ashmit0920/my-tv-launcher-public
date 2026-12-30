package com.gathin.tvhome;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The Wallpaper button under the dock: the theme's pictures in a strip along the bottom. Home itself, made smaller above
 * it by MainActivity, shows the focused one behind its own cards and apps. OK keeps it, Back returns to the old one.
 */
final class WallpaperPicker extends Dialog {
    interface Listener {
        void onPreview(File picture);

        /** The picture to keep; null to change through all of them as the theme says. */
        void onChosen(File picture);

        /** Closed, whatever was chosen. */
        void onClosed(boolean chosen);
    }

    private static final int WIDTH = 144, HEIGHT = 81;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
    private final Listener listener;
    private final float density;
    private final TextView name;
    private Runnable waiting;
    private boolean chosen;

    /** @param current the picked picture's file name, or null while they change by themselves */
    WallpaperPicker(Context context, List<File> pictures, String current, Listener listener) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.listener = listener;
        density = context.getResources().getDisplayMetrics().density;
        FrameLayout page = new FrameLayout(context);
        name = label(context, 19, R.font.outfit_medium, Color.WHITE);
        page.addView(name, place(56, 402, Gravity.START));
        TextView hint = label(context, 13, R.font.outfit_regular, 0xB3FFFFFF);
        hint.setText(R.string.wallpaper_hint);
        page.addView(hint, place(56, 407, Gravity.END));

        LinearLayout strip = new LinearLayout(context);
        strip.setPadding(dp(50), dp(6), dp(50), dp(6));
        Map<String, String> captions = WallpaperCaptions.read(pictures.get(0).getParentFile());
        View first = null;
        for (int i = pictures.size() > 1 ? -1 : 0; i < pictures.size(); i++) {
            File picture = i < 0 ? null : pictures.get(i);
            boolean now = picture == null ? current == null : picture.getName().equals(current);
            String title = picture == null ? context.getString(R.string.wallpaper_auto)
                    : captions.containsKey(picture.getName()) ? captions.get(picture.getName()) : picture.getName().replaceFirst("\\.[^.]*$", "");
            View card = card(context, picture, title, now);
            strip.addView(card);
            if (now || first == null) first = card;
        }
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        scroll.addView(strip);
        FrameLayout.LayoutParams low = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        low.topMargin = dp(432);
        page.addView(scroll, low);
        setContentView(page);
        View start = first;
        setOnShowListener(d -> start.requestFocus());
        setOnDismissListener(d -> {
            if (waiting != null) handler.removeCallbacks(waiting);
            decoder.shutdownNow();
            listener.onClosed(chosen);
        });
    }

    private View card(Context context, File picture, String title, boolean now) {
        FrameLayout card = new FrameLayout(context);
        card.setFocusable(true);
        card.setClickable(true);
        card.setContentDescription(title);
        card.setBackground(plate(0xFF252A3A, 0, 0));
        card.setClipToOutline(true);
        if (picture == null) {
            TextView word = label(context, 15, R.font.outfit_medium, Color.WHITE);
            word.setText(R.string.wallpaper_auto_short);
            Drawable icon = context.getDrawable(R.drawable.ic_wallpaper);
            word.setCompoundDrawablesRelativeWithIntrinsicBounds(null, icon, null, null);
            word.setCompoundDrawablePadding(dp(5));
            word.setGravity(Gravity.CENTER);
            card.addView(word, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        } else {
            ImageView image = new ImageView(context);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            card.addView(image);
            decoder.execute(() -> {
                Bitmap small = small(picture);
                if (small != null) handler.post(() -> image.setImageBitmap(small));
            });
        }
        if (now) {   // the one in use
            View dot = new View(context);
            dot.setBackground(new LayerDrawable(new Drawable[] {oval(0xFF34C759)}));
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(dp(13), dp(13), Gravity.TOP | Gravity.END);
            corner.topMargin = dp(8);
            corner.setMarginEnd(dp(8));
            card.addView(dot, corner);
        }
        card.setOnFocusChangeListener((v, focused) -> {
            card.setForeground(focused ? plate(0, 0xFFFFFFFF, 3) : null);
            if (!focused) return;
            name.setText(title);
            // The focused one stays in the middle, so there is always a next one to see.
            HorizontalScrollView scroll = (HorizontalScrollView) card.getParent().getParent();
            scroll.post(() -> scroll.smoothScrollTo(card.getLeft() - (scroll.getWidth() - card.getWidth()) / 2, 0));
            if (waiting != null) handler.removeCallbacks(waiting);
            // Held-down arrows run past the pictures without loading each at full size.
            if (picture != null) handler.postDelayed(waiting = () -> listener.onPreview(picture), 160);
        });
        card.setOnClickListener(v -> {
            chosen = true;
            listener.onChosen(picture);
            dismiss();
        });
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(WIDTH), dp(HEIGHT));
        size.setMargins(dp(6), 0, dp(6), 0);
        card.setLayoutParams(size);
        return card;
    }

    private Bitmap small(File picture) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(picture.getPath(), options);
        options.inSampleSize = Math.max(1, Integer.highestOneBit(Math.max(1, options.outWidth / dp(WIDTH))));
        options.inJustDecodeBounds = false;
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        try {
            return BitmapFactory.decodeFile(picture.getPath(), options);
        } catch (OutOfMemoryError tooBig) {
            return null;
        }
    }

    private GradientDrawable plate(int fill, int line, int width) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(12 * density);
        if (width > 0) shape.setStroke(dp(width), line);
        return shape;
    }

    private static GradientDrawable oval(int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(color);
        return shape;
    }

    private static TextView label(Context context, int size, int font, int color) {
        TextView text = new TextView(context);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setTypeface(context.getResources().getFont(font));
        text.setIncludeFontPadding(false);
        return text;
    }

    private FrameLayout.LayoutParams place(int side, int top, int gravity) {
        FrameLayout.LayoutParams at = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | gravity);
        at.topMargin = dp(top);
        at.setMarginStart(dp(side));
        at.setMarginEnd(dp(side));
        return at;
    }

    private int dp(float value) {
        return Math.round(value * density);
    }
}
