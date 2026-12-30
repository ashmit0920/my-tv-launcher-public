package com.gathin.tvhome;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * The Wallpaper button under the dock: a page of small photos, each a wallpaper with Home on it as the TV would show it.
 * One small copy of Home is shared by all of them. OK keeps the focused one, Back leaves the old one.
 */
final class WallpaperPicker extends Dialog {
    static final int WIDTH = 200;
    private static final int HEIGHT = 112, COLUMNS = 4, GAP = 16;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
    /** The picture to keep; null to change through all of them as the theme says. */
    private final Consumer<File> chosen;
    private final float density;
    private final TextView name;
    private final Bitmap home;

    /** @param current the picked picture's file name, or null while they change by themselves */
    WallpaperPicker(Context context, List<File> pictures, String current, Bitmap home, Consumer<File> chosen) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.chosen = chosen;
        this.home = home;
        density = context.getResources().getDisplayMetrics().density;
        FrameLayout page = new FrameLayout(context);
        page.setBackgroundColor(0xFF090B13);
        TextView title = label(context, 32, R.font.outfit_light, Color.WHITE);
        title.setText(R.string.wallpaper_button);
        page.addView(title, place(56, 34, Gravity.START));
        name = label(context, 17, R.font.outfit_medium, Color.WHITE);
        page.addView(name, place(56, 36, Gravity.END));
        TextView hint = label(context, 13, R.font.outfit_regular, 0x99FFFFFF);
        hint.setText(R.string.wallpaper_hint);
        page.addView(hint, place(56, 60, Gravity.END));

        GridLayout photos = new GridLayout(context);
        photos.setColumnCount(COLUMNS);
        photos.setPadding(0, dp(8), 0, dp(30));
        Map<String, String> captions = WallpaperCaptions.read(pictures.get(0).getParentFile());
        View first = null;
        for (int i = 0; i <= pictures.size(); i++) {   // the last one: all of them in turn
            File picture = i == pictures.size() ? null : pictures.get(i);
            if (picture == null && pictures.size() < 2) break;
            boolean now = picture == null ? current == null : picture.getName().equals(current);
            String words = picture == null ? context.getString(R.string.wallpaper_auto)
                    : captions.containsKey(picture.getName()) ? captions.get(picture.getName()) : picture.getName().replaceFirst("\\.[^.]*$", "");
            View card = card(context, picture, words, now);
            photos.addView(card);
            if (now || first == null) first = card;
        }
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(photos, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        FrameLayout.LayoutParams low = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        low.topMargin = dp(94);
        page.addView(scroll, low);
        setContentView(page);
        View start = first;
        setOnShowListener(d -> start.requestFocus());
        setOnDismissListener(d -> decoder.shutdownNow());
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
            if (home != null) {
                ImageView over = new ImageView(context);
                over.setImageBitmap(home);
                over.setScaleType(ImageView.ScaleType.FIT_XY);
                card.addView(over);
            }
            decoder.execute(() -> {
                Bitmap small = small(picture);
                if (small != null) handler.post(() -> image.setImageBitmap(small));
            });
        }
        if (now) {   // the one in use
            View dot = new View(context);
            dot.setBackground(oval(0xFF34C759));
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(dp(13), dp(13), Gravity.TOP | Gravity.END);
            corner.topMargin = dp(8);
            corner.setMarginEnd(dp(8));
            card.addView(dot, corner);
        }
        card.setOnFocusChangeListener((v, focused) -> {
            card.setForeground(focused ? plate(0, 0xFFFFFFFF, 3) : null);
            card.animate().scaleX(focused ? 1.06f : 1f).scaleY(focused ? 1.06f : 1f).setDuration(120).start();
            if (focused) name.setText(title);
        });
        card.setOnClickListener(v -> {
            dismiss();
            chosen.accept(picture);
        });
        GridLayout.LayoutParams size = new GridLayout.LayoutParams();
        size.width = dp(WIDTH);
        size.height = dp(HEIGHT);
        size.setMargins(dp(GAP / 2), dp(GAP / 2), dp(GAP / 2), dp(GAP / 2));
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
