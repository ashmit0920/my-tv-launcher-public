package com.gathin.tvhome;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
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
import java.util.ArrayList;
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
    private File shown;
    private final SharedPreferences choices;
    private final List<File> pictures;
    private final Map<String, String> captions;
    /** Puts each picture's sun, moon or green dot right again. */
    private final List<Runnable> marks = new ArrayList<>();
    private boolean chosen;

    WallpaperPicker(Context context, List<File> pictures, SharedPreferences choices, Listener listener) {
        super(context, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        this.listener = listener;
        this.choices = choices;
        this.pictures = pictures;
        // The picked picture's file name, or null while they change by themselves.
        String current = choices.getString(Config.WALLPAPER_CHOICE_KEY, null);
        density = context.getResources().getDisplayMetrics().density;
        FrameLayout page = new FrameLayout(context);
        name = label(context, 19, R.font.outfit_medium, Color.WHITE);
        page.addView(name, place(56, 402, Gravity.START));
        TextView hint = label(context, 13, R.font.outfit_regular, 0xB3FFFFFF);
        hint.setText(R.string.wallpaper_hint);
        page.addView(hint, place(56, 407, Gravity.END));

        LinearLayout strip = new LinearLayout(context);
        strip.setPadding(dp(50), dp(6), dp(50), dp(6));
        captions = WallpaperCaptions.read(pictures.get(0).getParentFile());
        View first = null;
        strip.addView(optionsCard(context));
        for (int i = pictures.size() > 1 ? -1 : 0; i < pictures.size(); i++) {
            File picture = i < 0 ? null : pictures.get(i);
            boolean now = picture == null ? current == null : picture.getName().equals(current);
            String title = picture == null ? context.getString(R.string.wallpaper_auto)
                    : caption(picture.getName());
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

    private String caption(String file) {
        return file == null ? "" : captions.containsKey(file) ? captions.get(file) : file.replaceFirst("\\.[^.]*$", "");
    }

    /** Before the pictures: day and night, and the glass. */
    private View optionsCard(Context context) {
        FrameLayout card = plain(context, "Options", R.drawable.ic_settings);
        card.setContentDescription("Wallpaper options");
        card.setOnFocusChangeListener((v, focused) -> {
            card.setForeground(focused ? plate(0, 0xFFFFFFFF, 3) : null);
            if (!focused) return;
            name.setText("Day and night, stronger glass");
            ((HorizontalScrollView) card.getParent().getParent()).smoothScrollTo(0, 0);
        });
        card.setOnClickListener(v -> options());
        return card;
    }

    private void options() {
        new RemoteMenu(getContext(), "Wallpaper Options")
                .row("Day and night pictures", () -> DayNight.on(choices) ? "On" : "Off", null, step -> setDayNight(!DayNight.on(choices)))
                .row("Day starts", () -> DayNight.time(DayNight.from(choices, true)), null, step -> DayNight.move(choices, true, step))
                .row("Night starts", () -> DayNight.time(DayNight.from(choices, false)), null, step -> DayNight.move(choices, false, step))
                .row("Day picture", () -> caption(choices.getString(DayNight.DAY, null)), null, step -> turn(DayNight.DAY, step))
                .row("Night picture", () -> caption(choices.getString(DayNight.NIGHT, null)), null, step -> turn(DayNight.NIGHT, step))
                .row("Stronger glass", () -> GlassTint.name(choices), null, step -> {
                    GlassTint.turn(choices, step);
                    if (shown != null) preview(shown);
                })
                .open();
    }

    private void setDayNight(boolean on) {
        fill();
        choices.edit().putBoolean(DayNight.ON, on).apply();
        for (Runnable mark : marks) mark.run();
    }

    /** The first time: the picture in use, and one of the other kind. */
    private void fill() {
        if (choices.contains(DayNight.DAY) && choices.contains(DayNight.NIGHT)) return;
        String now = choices.getString(Config.WALLPAPER_CHOICE_KEY, null), night = null;
        boolean dark = now != null && isNight(now);
        for (File picture : pictures) if (night == null && isNight(picture.getName())) night = picture.getName();
        String day = now != null && !dark && !now.equals("none") ? now : pictures.get(0).getName();
        choices.edit().putString(DayNight.DAY, day)
                .putString(DayNight.NIGHT, dark ? now : night != null ? night : pictures.get(pictures.size() - 1).getName()).apply();
    }

    private static boolean isNight(String file) {
        return file.matches("(?i).*(night|aurora|moon|star|milky).*");
    }

    private void turn(String which, int step) {
        fill();
        int at = 0;
        for (int i = 0; i < pictures.size(); i++) if (pictures.get(i).getName().equals(choices.getString(which, null))) at = i;
        File next = pictures.get(Math.floorMod(at + step, pictures.size()));
        choices.edit().putString(which, next.getName()).apply();
        for (Runnable mark : marks) mark.run();
        preview(next);
    }

    /** Held-down arrows run past the pictures without loading each at full size. */
    private void preview(File picture) {
        shown = picture;
        if (waiting != null) handler.removeCallbacks(waiting);
        handler.postDelayed(waiting = () -> listener.onPreview(picture), 160);
    }

    /** With day and night on, a picture is for one of them. */
    private void useFor(File picture) {
        new RemoteMenu(getContext(), "Use " + caption(picture.getName()) + " for")
                .row("Day", () -> use(DayNight.DAY, picture))
                .row("Night", () -> use(DayNight.NIGHT, picture))
                .row("Both, all day long", () -> {
                    choices.edit().putBoolean(DayNight.ON, false).apply();
                    pick(picture);
                }).open();
    }

    private void use(String which, File picture) {
        choices.edit().putString(which, picture.getName()).apply();
        for (Runnable mark : marks) mark.run();
    }

    private void pick(File picture) {
        chosen = true;
        listener.onChosen(picture);
        dismiss();
    }

    /** A card with an icon and a word instead of a picture. */
    private FrameLayout plain(Context context, String text, int icon) {
        FrameLayout card = new FrameLayout(context);
        card.setFocusable(true);
        card.setClickable(true);
        card.setBackground(plate(0xFF252A3A, 0, 0));
        card.setClipToOutline(true);
        TextView word = label(context, 15, R.font.outfit_medium, Color.WHITE);
        word.setText(text);
        word.setCompoundDrawablesRelativeWithIntrinsicBounds(null, context.getDrawable(icon), null, null);
        word.setCompoundDrawablePadding(dp(5));
        word.setGravity(Gravity.CENTER);
        card.addView(word, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(WIDTH), dp(HEIGHT));
        size.setMargins(dp(6), 0, dp(6), 0);
        card.setLayoutParams(size);
        return card;
    }

    private View card(Context context, File picture, String title, boolean now) {
        FrameLayout card = picture == null ? plain(context, context.getString(R.string.wallpaper_auto_short), R.drawable.ic_wallpaper) : new FrameLayout(context);
        card.setFocusable(true);
        card.setClickable(true);
        card.setContentDescription(title);
        card.setBackground(plate(0xFF252A3A, 0, 0));
        card.setClipToOutline(true);
        if (picture != null) {
            ImageView image = new ImageView(context);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            card.addView(image);
            decoder.execute(() -> {
                Bitmap small = small(picture);
                if (small != null) handler.post(() -> image.setImageBitmap(small));
            });
        }
        if (picture != null) {
            TextView badge = label(context, 13, R.font.outfit_regular, Color.WHITE);
            badge.setBackground(plate(0xB3101018, 0, 0));
            badge.setPadding(dp(5), dp(3), dp(5), dp(3));
            FrameLayout.LayoutParams corner = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
            corner.setMargins(dp(6), dp(6), 0, 0);
            card.addView(badge, corner);
            Runnable mark = () -> {
                String file = picture.getName();
                String signs = (file.equals(choices.getString(DayNight.DAY, null)) ? "\u2600\uFE0F" : "") + (file.equals(choices.getString(DayNight.NIGHT, null)) ? "\uD83C\uDF19" : "");
                badge.setText(signs);
                badge.setVisibility(DayNight.on(choices) && !signs.isEmpty() ? View.VISIBLE : View.GONE);
            };
            marks.add(mark);
            mark.run();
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
            if (picture != null) preview(picture);
        });
        card.setOnClickListener(v -> {
            if (picture != null && DayNight.on(choices)) useFor(picture);
            else pick(picture);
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
